param([string]$BaseUrl = "http://localhost:8080/api")
$ErrorActionPreference = "Stop"
$BaseUrl = $BaseUrl.TrimEnd('/')

function Call-Api($Method, $Path, $Token = '', $Payload = $null, [switch]$AllowError) {
    $args = @{ Uri = "$BaseUrl/$Path"; Method = $Method; TimeoutSec = 10 }
    if ($Token) { $args.Headers = @{ token = $Token } }
    if ($null -ne $Payload) {
        $args.ContentType = "application/json; charset=utf-8"
        $args.Body = [Text.Encoding]::UTF8.GetBytes(($Payload | ConvertTo-Json -Depth 8 -Compress))
    }
    try {
        $result = Invoke-RestMethod @args
    } catch {
        if (!$_.Exception.Response) {
            Write-Warning "Connection failed for $Method $BaseUrl/$Path"
        }
        throw
    }
    if ($result.error -and !$AllowError) { throw "API error at ${Path}: $($result.msg)" }
    return $result
}
function Assert($Condition, $Message) { if (!$Condition) { throw $Message } }

$deadline = (Get-Date).AddSeconds(45)
$health = $null
do {
    try {
        $health = Invoke-RestMethod -Uri "$BaseUrl/health" -TimeoutSec 3
    } catch {
        $health = $null
    }
    if ($health.database) { break }
    Start-Sleep -Seconds 2
} while ((Get-Date) -lt $deadline)
Assert $health.database "Backend is not ready at $BaseUrl/health. Check the API container logs."

$fiveTrees = (Call-Api Get "mobile/config/estimate?tree_id=lim&count=5").data
$tenTrees = (Call-Api Get "mobile/config/estimate?tree_id=lim&count=10").data
Assert (($fiveTrees.estimate.total -join ',') -eq '40000,80000,120000,160000,200000') "Incorrect cumulative profit for five Lim trees."
Assert ($fiveTrees.total -eq 200000 -and $tenTrees.total -eq 400000) "Incorrect five-year estimated profit."
Assert ((Call-Api Get "mobile/config/estimate?tree_id=lim&count=1000000").data.total -eq 40000000000) "The maximum count was rejected."
foreach ($invalid in @('0','-1','1.5','abc','1000001','99999999999999999999')) {
    Assert (Call-Api Get "mobile/config/estimate?tree_id=lim&count=$invalid" -AllowError).error "Invalid count was accepted: $invalid."
}

try {
    Invoke-RestMethod -Uri "$BaseUrl/mobile/user/favorites" -TimeoutSec 5 | Out-Null
} catch {
    if ($_.Exception.Response -and [int]$_.Exception.Response.StatusCode -eq 404) {
        throw "The running backend does not include flows 9-11. Rebuild the API image first."
    }
    throw
}
$admin = (Call-Api Post "mobile/account/login" '' @{ account = "0944088601"; password = "123456" }).access_token
$otherUser = (Call-Api Post "mobile/account/login" '' @{ account = "0346578599"; password = "123456" }).access_token
$phone = "09" + (Get-Random -Minimum 10000000 -Maximum 99999999)
$oldPassword = "demo-test-123"
$newPassword = "demo-test-456"
Call-Api Post "mobile/account/registry" '' @{ account = $phone; name = "Backend QA"; password = $oldPassword } | Out-Null
$initial = Call-Api Post "mobile/account/verify_otp" '' @{ account = $phone; otp = "123456" }
Assert ($initial.user.account_role -eq "user") "Registration assigned the wrong role."
$seedAfterOtp = (Call-Api Get "mobile/seed" $initial.access_token).data
Assert (!$seedAfterOtp.checkedIn -and $seedAfterOtp.balance -eq 0) "Registration OTP must not grant Seed."
Call-Api Post "mobile/account/forgotpassword" '' @{ account = $phone } | Out-Null
Call-Api Post "mobile/account/verify_otp_forgotpassword" '' @{ account = $phone; otp = "123456" } | Out-Null
Call-Api Post "mobile/account/changePasswordForgot" '' @{ account = $phone; otp = "123456"; password = $newPassword } | Out-Null
Assert (Call-Api Post "mobile/account/checktoken" $initial.access_token -AllowError).error "Password reset must revoke the old session."
Assert (Call-Api Post "mobile/account/changePasswordForgot" '' @{ account = $phone; otp = "123456"; password = $oldPassword } -AllowError).error "OTP was reused."
$user = (Call-Api Post "mobile/account/login" '' @{ account = $phone; password = $newPassword }).access_token
$seedStatus = (Call-Api Get "mobile/seed" $user).data
Assert (!$seedStatus.checkedIn -and $seedStatus.cycleDay -eq 1 -and
    $null -eq $seedStatus.earnedToday -and $seedStatus.balance -eq 0) "Login and status must leave check-in available."
$claimed = (Call-Api Post "mobile/seed/check-in" $user).data
$retried = (Call-Api Post "mobile/seed/check-in" $user).data
Assert ($claimed.checkedIn -and $claimed.cycleDay -eq 1 -and $claimed.earnedToday -eq 100 -and
    $claimed.balance -eq 100 -and $retried.balance -eq $claimed.balance) "Check-in must grant exactly 100 Seed once."
$seedHistory = (Call-Api Get "mobile/user/history_seed" $user).list
Assert (@($seedHistory | Where-Object kind -eq 'CHECK_IN').Count -eq 1) "Repeated daily check-in granted duplicate Seed."
Call-Api Post "mobile/user/kyc" $user @{ name = "Backend QA Updated"; email = "qa@example.test"; address = "Test address" } | Out-Null
Assert ((Call-Api Get "mobile/user/kyc" $user).info.name -eq "Backend QA Updated") "Profile was not saved."

$referralCode = (Call-Api Get "mobile/share/info" $user).data.code
$otherCode = (Call-Api Get "mobile/share/info" $otherUser).data.code
Assert ($referralCode -and $otherCode -and $referralCode -ne $otherCode) "Each account must have a unique referral code."
Assert ((Call-Api Get "mobile/share/sum" $user).data.count_people -eq 0) "A new account should have no referrals."
$guestPhone = "07" + (Get-Random -Minimum 10000000 -Maximum 99999999)
$signup = @{ account = $guestPhone; name = "Referral QA"; password = $newPassword; code_ref = "UNKNOWN-REFERENCE-CODE" }
Assert ((Call-Api Post "mobile/account/registry" '' $signup -AllowError).code -eq "400") "Invalid referral code was accepted."
$signup.code_ref = $referralCode.ToLowerInvariant()
Call-Api Post "mobile/account/registry" '' $signup | Out-Null
Assert ((Call-Api Get "mobile/share/sum" $user).data.count_people -eq 0) "Unverified signup was counted."
$guestToken = (Call-Api Post "mobile/account/verify_otp" '' @{ account = $guestPhone; otp = "123456" }).access_token
Assert (Call-Api Post "mobile/account/verify_otp" '' @{ account = $guestPhone; otp = "123456" } -AllowError).error "Replayed signup OTP was accepted."
$guestOpeningBalance = (Call-Api Get "mobile/user/wallet" $guestToken).data.vnd
Assert ($guestOpeningBalance -eq (Call-Api Get "mobile/user/wallet" $user).data.vnd) "OTP granted a reward before KYC."
$referrals = (Call-Api Get "mobile/share/list?index=0" $user).list
Assert (@($referrals | Where-Object id -eq $guestPhone).Count -eq 1) "Verified referral did not appear exactly once."
Assert ((Call-Api Get "mobile/share/sum" $user).data.count_people -eq 1) "Referral count did not increase once."
Assert (@((Call-Api Get "mobile/share/list?user_id=$phone" $otherUser).list | Where-Object id -eq $guestPhone).Count -eq 0) "Other account read private referrals."
Assert (@((Call-Api Get "mobile/share/list?index=1" $user).list).Count -eq 0 -and
    (Call-Api Get "mobile/share/sum" $user).data.count_people -eq 1) "Paging changed the referral total."

$banks = (Call-Api Get "config/banks").list
Assert ($banks.Count -ge 10 -and ($banks | Where-Object code -eq "VCB").name -eq "Vietcombank") "Bank catalog is missing. Rebuild the API image with migration V3."
$bankRequest = @{ bank_code = "VCB"; bank_owner = "Backend Demo"; bank_account = "0000001234" }
$depositRequest = @{ total = 75000; request_id = [guid]::NewGuid() }
$blockedWithdrawal = @{ id = [guid]::NewGuid(); total = 75000; request_id = [guid]::NewGuid() }
$protectedActions = [ordered]@{
    'mobile/user/add_bank' = $bankRequest
    'mobile/user/deposit_demo' = $depositRequest
    'mobile/withdraw/add' = $blockedWithdrawal
    'mobile/transaction/add' = @{ project_id = "lam-dong"; tree_id = "lim"; package_quantities = @{ "lam-dong:one" = 1 } }
    'mobile/transaction/confirm_demo_payment?id=not-an-order' = $null
}
foreach ($status in @(-1, 0)) {
    Assert ((Call-Api Get "mobile/user/kyc" $user).info.status -eq $status) "Incorrect KYC status."
    foreach ($action in $protectedActions.Keys) {
        Assert ((Call-Api Post $action $user $protectedActions[$action] -AllowError).code -eq "403") "KYC was bypassed at $action."
    }
    if ($status -eq -1) { Call-Api Post "mobile/user/kyc/request" $user | Out-Null }
}
Call-Api Post "admin/kyc/$phone/approve" $admin | Out-Null
$bankBalance = (Call-Api Get "mobile/user/wallet" $user).data.vnd
Call-Api Post "mobile/user/add_bank" $user $bankRequest | Out-Null
Assert ((Call-Api Post "mobile/user/add_bank" $user $bankRequest -AllowError).code -eq "409") "Duplicate bank account was accepted."
$bankRequest.bank_code = "INVALID"
Assert ((Call-Api Post "mobile/user/add_bank" $user $bankRequest -AllowError).code -eq "400") "Unknown bank was accepted."
$bankRequest.bank_code = "TCB"
Call-Api Post "mobile/user/add_bank" $user $bankRequest | Out-Null
$bankSession = (Call-Api Post "mobile/account/login" '' @{ account = $phone; password = $newPassword }).access_token
$linkedBanks = (Call-Api Get "mobile/user/bank" $bankSession).data
$vcb = $linkedBanks | Where-Object bank_code -eq "VCB"
$tcb = $linkedBanks | Where-Object bank_code -eq "TCB"
Assert ($linkedBanks.Count -eq 2 -and $vcb.is_default -and $vcb.bank_account -match '^\D+1234$') "Saved bank accounts did not persist or leaked the full account number."
1..2 | ForEach-Object { Call-Api Post "mobile/user/deposit_demo" $user $depositRequest | Out-Null }
Assert ((Call-Api Get "mobile/user/wallet" $user).data.vnd -eq ($bankBalance + 75000)) "Deposit was missing or duplicated."
$withdrawal = @{ id = $vcb.id; total = 75000; request_id = [guid]::NewGuid() }
Assert ((Call-Api Post "mobile/withdraw/add" $user $blockedWithdrawal -AllowError).code -eq "400") "Withdrawal used a bank account outside the wallet."
1..2 | ForEach-Object { Call-Api Post "mobile/withdraw/add" $user $withdrawal | Out-Null }
Assert ((Call-Api Get "mobile/user/wallet" $user).data.vnd -eq $bankBalance) "Withdrawal was missing or duplicated."
$movements = (Call-Api Get "mobile/user/history_vn" $user).list
Assert (@($movements | Where-Object kind -eq 'DEPOSIT').Count -eq 1 -and
    @($movements | Where-Object kind -eq 'WITHDRAWAL').Count -eq 1) "Deposit or withdrawal history missing."
Assert ((Call-Api Post "mobile/user/default_bank_account" $otherUser @{ id = $tcb.id } -AllowError).code -in @("403", "404")) "Another user changed the account."
Assert ((Call-Api Post "mobile/user/delete_bank_account" $otherUser @{ id = $tcb.id } -AllowError).code -eq "404") "Another user deleted the account."
Call-Api Post "mobile/user/default_bank_account" $user @{ id = $tcb.id } | Out-Null
$defaults = @((Call-Api Get "mobile/user/bank" $user).data | Where-Object is_default)
Assert ($defaults.Count -eq 1 -and $defaults[0].id -eq $tcb.id) "Expected exactly one default account."
Call-Api Post "mobile/user/delete_bank_account" $user @{ id = $tcb.id } | Out-Null
$remaining = (Call-Api Get "mobile/user/bank" $user).data
Assert (@($remaining).Count -eq 1 -and $remaining[0].id -eq $vcb.id -and $remaining[0].is_default) "Deleting the default did not promote the remaining account."
Call-Api Post "mobile/user/delete_bank_account" $user @{ id = $vcb.id } | Out-Null
Assert ((Call-Api Get "mobile/user/wallet" $user).data.vnd -eq $bankBalance) "Bank account management changed wallet balance."

try {
    Call-Api Get "admin/registrations" $user | Out-Null
    throw "User reached admin API."
} catch {
    if (!$_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 403) { throw }
}

$projectId = "qa-" + [guid]::NewGuid().ToString("N").Substring(0, 12)
$project = @{
    id = $projectId; title = "Smoke Project"; address = "Demo"; description = "Integration test";
    image = "image_home_banner_1"; area = 20; lat = 11.56; lng = 108.42; hidden = $false
}
$pack = @{ id = "${projectId}:five"; title = "Five original trees"; trees = 5; sale = 5; max = 100; hidden = $false; projectId = $projectId }
Call-Api Put "admin/projects" $admin $project | Out-Null
Call-Api Put "admin/packs" $admin $pack | Out-Null
try {
    $choices = (Call-Api Get "mobile/config/get_package?project_id=$projectId" $user).data
    Assert ($choices[0]._id -eq $pack.id) "User catalog did not return the new pack."
    $secondSession = (Call-Api Post "mobile/account/login" '' @{ account = $phone; password = $newPassword }).access_token
    1..2 | ForEach-Object { Call-Api Put "mobile/user/favorites/$projectId" $user | Out-Null }
    $favorites = (Call-Api Get "mobile/user/favorites" $secondSession).data
    Assert (@($favorites | Where-Object _id -eq $projectId).Count -eq 1) "Favorite is missing in the second session or was duplicated."
    Assert (!(Call-Api Get "mobile/user/favorites/$projectId" $otherUser).data.saved) "Favorite leaked to another user."
    1..2 | ForEach-Object { Call-Api Delete "mobile/user/favorites/$projectId" $secondSession | Out-Null }
    Assert (!(Call-Api Get "mobile/user/favorites/$projectId" $user).data.saved) "Favorite removal did not reach the first session."
    $quantities = @{}
    $quantities[$pack.id] = 1
    $payload = @{ project_id = $projectId; tree_id = "lim"; total = 475000; package_quantities = $quantities }
    $seedPack = @{ id = "${projectId}:seed"; title = "Seed QA"; trees = 1; sale = 99; max = 1; hidden = $false; projectId = $projectId }
    Call-Api Put "admin/packs" $admin $seedPack | Out-Null
    $offer = (Call-Api Get "mobile/seed/offers" $user).data | Where-Object { $_.packId -eq $seedPack.id -and $_.treeId -eq "lim" }
    Assert ($offer.points -eq 10 -and $offer.vnd -eq 1000) "Seed conversion must use the discounted package price."
    $seedRequest = @{ projectId = $projectId; packId = $seedPack.id; treeId = "lim"; points = $offer.points; requestId = [guid]::NewGuid() }
    Assert ((Call-Api Post "mobile/seed/redeem" $guestToken $seedRequest -AllowError).code -eq "403") "Unverified user redeemed a tree pack."
    $seedWalletBefore = (Call-Api Get "mobile/user/wallet" $user).data
    $seedOrder = (Call-Api Post "mobile/seed/redeem" $user $seedRequest).data.registrationId
    Assert ((Call-Api Post "mobile/seed/redeem" $user $seedRequest).data.registrationId -eq $seedOrder) "Retried redemption created a second order."
    $seedWalletAfter = (Call-Api Get "mobile/user/wallet" $user).data
    Assert ($seedWalletAfter.seed -eq ($seedWalletBefore.seed - 10) -and $seedWalletAfter.vnd -eq $seedWalletBefore.vnd) "Redemption deducted the wrong wallet or points."
    1..2 | ForEach-Object { Call-Api Post "admin/registrations/$seedOrder/status" $admin @{ status = "REJECTED"; reason = "Seed QA refund" } | Out-Null }
    $seedWalletRefund = (Call-Api Get "mobile/user/wallet" $user).data
    Assert ($seedWalletRefund.seed -eq $seedWalletBefore.seed -and $seedWalletRefund.vnd -eq $seedWalletBefore.vnd) "Seed order rejection did not restore exactly the spent Seed."
    $seedAudit = (Call-Api Get "admin/registrations/$seedOrder/audit" $admin).data
    Assert (@($seedAudit | Where-Object event -eq 'SEED_REFUNDED').Count -eq 1) "Expected one Seed refund audit event."
    $seedPack.hidden = $true
    Call-Api Put "admin/packs" $admin $seedPack | Out-Null
    $referrerOpeningBalance = (Call-Api Get "mobile/user/wallet" $user).data.vnd
    Call-Api Post "mobile/user/kyc/request" $guestToken | Out-Null
    Assert (@((Call-Api Get "admin/kyc" $admin).data | Where-Object phone -eq $guestPhone).Count -eq 1) "Requested KYC is absent."
    1..2 | ForEach-Object { Call-Api Post "admin/kyc/$guestPhone/approve" $admin | Out-Null }
    Assert ((Call-Api Get "mobile/user/wallet" $guestToken).data.vnd -eq ($guestOpeningBalance + 50000)) "KYC did not grant exactly one signup reward."
    $progress = (Call-Api Get "mobile/share/member/$guestPhone" $user).data
    Assert ($progress.kyc_status -eq 1 -and !$progress.paid -and !$progress.rewarded) "Verified member should be waiting for payment."
    Assert ((Call-Api Get "mobile/share/member/$guestPhone" $otherUser -AllowError).code -eq "404") "Progress leaked to a non-referrer."
    $giftOnly = $payload.Clone()
    $giftOnly.give = $true
    $giftOnly.info_send = @{ phone = "0346578599"; message = "Referral QA gift"; timer = "" }
    $giftOnlyOrder = (Call-Api Post "mobile/transaction/add" $guestToken $giftOnly).transaction.id
    Call-Api Post "mobile/transaction/confirm_demo_payment?id=$giftOnlyOrder" $guestToken | Out-Null
    Assert (!(Call-Api Get "mobile/share/member/$guestPhone" $user).data.paid) "A gift unlocked a referral reward."
    $eligible = (Call-Api Post "mobile/transaction/add" $guestToken $payload).transaction.id
    1..2 | ForEach-Object { Call-Api Post "mobile/transaction/confirm_demo_payment?id=$eligible" $guestToken | Out-Null }
    $progress = (Call-Api Get "mobile/share/member/$guestPhone" $user).data
    Assert ($progress.paid -and $progress.rewarded) "The first paid order did not unlock the reward."
    Assert ((Call-Api Get "mobile/user/wallet" $user).data.vnd -eq ($referrerOpeningBalance + 100000)) "Repeated payment changed the referral reward."
    $signupRewards = @((Call-Api Get "mobile/user/history_vn" $guestToken).list | Where-Object kind -eq "REFERRAL_SIGNUP")
    $successRewards = @((Call-Api Get "mobile/user/history_vn" $user).list | Where-Object kind -eq "REFERRAL_SUCCESS")
    Assert ($signupRewards.Count -eq 1 -and $signupRewards[0].diff -eq 50000 -and
        $successRewards.Count -eq 1 -and $successRewards[0].diff -eq 100000 -and
        !$successRewards[0].registration_id) "Wallet reward entries are missing, duplicated, or expose the referred order."

    $paidFirstPhone = "08" + (Get-Random -Minimum 10000000 -Maximum 99999999)
    Call-Api Post "mobile/account/registry" '' @{ account = $paidFirstPhone; name = "Referral Paid First QA"; password = $newPassword; code_ref = $referralCode } | Out-Null
    $paidFirstToken = (Call-Api Post "mobile/account/verify_otp" '' @{ account = $paidFirstPhone; otp = "123456" }).access_token
    Assert ((Call-Api Post "mobile/transaction/add" $paidFirstToken $payload -AllowError).code -eq "403") "Unverified referral created a tree registration."
    $progress = (Call-Api Get "mobile/share/member/$paidFirstPhone" $user).data
    Assert (!$progress.paid -and $progress.kyc_status -eq -1 -and !$progress.rewarded) "Unverified referral has an unexpected progress state."
    Call-Api Post "mobile/user/kyc/request" $paidFirstToken | Out-Null
    Call-Api Post "admin/kyc/$paidFirstPhone/approve" $admin | Out-Null
    $paidFirstOrder = (Call-Api Post "mobile/transaction/add" $paidFirstToken $payload).transaction.id
    Call-Api Post "mobile/transaction/confirm_demo_payment?id=$paidFirstOrder" $paidFirstToken | Out-Null
    $bothRewarded = (Call-Api Get "mobile/share/member/$paidFirstPhone" $user).data.rewarded -and
        (Call-Api Get "mobile/user/wallet" $user).data.vnd -eq ($referrerOpeningBalance + 200000) -and
        (Call-Api Get "mobile/user/wallet" $paidFirstToken).data.vnd -eq ($guestOpeningBalance - 475000 + 50000)
    Assert $bothRewarded "Payment after KYC did not credit both sides."
    $wrongPrice = $payload.Clone()
    $wrongPrice.total = 1
    Assert (Call-Api Post "mobile/transaction/add" $user $wrongPrice -AllowError).error "Server accepted the client price."
    $openingBalance = (Call-Api Get "mobile/user/wallet" $user).data.vnd
    $first = (Call-Api Post "mobile/transaction/add" $user $payload).transaction.id
    $createdAudit = @((Call-Api Get "admin/registrations/$first/audit" $admin).data)
    Assert ($createdAudit.Count -eq 1 -and $createdAudit[0].event -eq "CREATED" -and
        $createdAudit[0].status -eq "UNPAID" -and $createdAudit[0].actorName -eq "Backend QA Updated") "Incorrect creation audit."
    try {
        Call-Api Get "admin/registrations/$first/audit" $user | Out-Null
        throw "User reached registration audit."
    } catch {
        if (!$_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 403) { throw }
    }
    1..2 | ForEach-Object { Call-Api Post "mobile/transaction/confirm_demo_payment?id=$first" $user | Out-Null }
    Assert ((Call-Api Get "mobile/user/wallet" $user).data.vnd -eq ($openingBalance - 475000)) "Repeated payment changed the balance twice."
    $pending = (Call-Api Get "admin/registrations" $admin).registrations | Where-Object id -eq $first
    Assert ($pending.status -eq "PENDING" -and $pending.total -eq 475000) "Admin did not receive the paid order."
    Call-Api Post "admin/registrations/$first/status" $admin @{ status = "APPROVED" } | Out-Null
    $approved = (Call-Api Get "mobile/user/history_invest" $user).list | Where-Object _id -eq $first
    Assert ($approved.registration_status_code -eq "APPROVED") "User history did not map the approved status."
    $balanceBeforeForest = (Call-Api Get "mobile/user/wallet" $user).data.vnd
    Call-Api Post "admin/registrations/$first/status" $admin @{ status = "COMPLETED" } | Out-Null
    $completedAudit = @((Call-Api Get "admin/registrations/$first/audit" $admin).data)
    Assert (($completedAudit.event -join ',') -eq "COMPLETED,APPROVED,PAID,CREATED") "Incorrect completed order timeline."
    Assert ($completedAudit[0].actorName -and $completedAudit[0].actorName -eq $completedAudit[1].actorName -and
        $completedAudit[0].status -eq "COMPLETED" -and $completedAudit[1].status -eq "APPROVED") "Incorrect decision actor or status."
    Assert ($completedAudit[2].amount -eq 475000 -and $completedAudit[2].walletEntryId -and
        $completedAudit[2].status -eq "PENDING") "Incorrect payment audit."
    $forestResponse = Call-Api Get "mobile/transaction/sum2" $user
    $forest = $forestResponse.list_history | Where-Object id -eq $first
    Assert ($forest.count_tree -eq 5 -and $forest.certification) "Completed order is missing from the forest."
    Assert ($forest.profit.completedOn -eq $forestResponse.data.profit.asOf -and $null -ne $forest.profit.amount -and
        $forest.profit.days -eq 0 -and $forest.profit.amount -eq 0 -and $forest.profit.paidAmount -eq 475000) "Incorrect day-zero profit or settled amount."
    Assert ($forestResponse.data.profit.countedOrders -eq 1 -and $forestResponse.data.profit.total -eq 0) "Incorrect forest profit summary."
    Assert ((Call-Api Get "mobile/user/wallet" $user).data.vnd -eq $balanceBeforeForest) "Reading forest profit changed the wallet balance."
    $origin = $BaseUrl -replace '/api$', ''
    $certificate = Invoke-WebRequest -UseBasicParsing -Uri "$origin$($forest.certification)" -Headers @{ token = $user }
    Assert ($certificate.Headers["Content-Type"] -like "image/png*") "Certificate is not an image."
    $statusNotices = @((Call-Api Get "mobile/user/notification" $user).data | Where-Object registration_id -eq $first)
    Assert ($statusNotices.Count -eq 2 -and "APPROVED" -in $statusNotices.status -and "COMPLETED" -in $statusNotices.status) "Approval/completion notifications missing."

    $second = (Call-Api Post "mobile/transaction/add" $user $payload).transaction.id
    Call-Api Post "mobile/transaction/confirm_demo_payment?id=$second" $user | Out-Null
    Assert (Call-Api Post "admin/registrations/$second/status" $admin @{ status = "REJECTED"; reason = "" } -AllowError).error "Empty rejection reason was accepted."
    $pendingAudit = @((Call-Api Get "admin/registrations/$second/audit" $admin).data)
    Assert (($pendingAudit.event -join ',') -eq "PAID,CREATED") "Invalid rejection produced an audit event."
    1..2 | ForEach-Object {
        Call-Api Post "admin/registrations/$second/status" $admin @{ status = "REJECTED"; reason = "Limited capacity" } | Out-Null
    }
    $rejected = (Call-Api Get "mobile/user/history_invest" $user).list | Where-Object _id -eq $second
    Assert ($rejected.rejection_reason -eq "Limited capacity") "Rejection reason is missing."
    Assert ((Call-Api Get "mobile/user/wallet" $user).data.vnd -eq ($openingBalance - 475000)) "Repeated rejection refunded more than once."
    $notices = @((Call-Api Get "mobile/user/notification" $user).data | Where-Object registration_id -eq $second)
    Assert ($notices.Count -eq 1 -and $notices[0].status -eq "REJECTED" -and $notices[0].rejection_reason -eq "Limited capacity" -and !$notices[0].isRead) "Rejection notification is wrong or duplicated."
    $noticeId = $notices[0].id
    Assert (Call-Api Post "mobile/user/readNotification" $otherUser @{ id = $noticeId } -AllowError).error "Another user marked the notification as read."
    $read = (Call-Api Post "mobile/user/readNotification" $secondSession @{ id = $noticeId }).data
    $readAgain = (Call-Api Post "mobile/user/readNotification" $user @{ id = $noticeId }).data
    Assert ($read.isRead -and $read.read_at -and $readAgain.read_at -eq $read.read_at) "Read state was not persisted or replay changed the timestamp."
    $orderDetail = (Call-Api Get "mobile/user/registrations/$($read.registration_id)" $user).data
    Assert ($orderDetail._id -eq $second -and $orderDetail.rejection_reason -eq "Limited capacity") "Notification did not resolve to the correct order."
    Assert (Call-Api Get "mobile/user/registrations/$second" $otherUser -AllowError).error "Another user opened the order."

    $balanceBeforeFeedback = (Call-Api Get "mobile/user/wallet" $user).data.vnd
    $threadPath = "mobile/user/registrations/$second/feedback"
    Assert (Call-Api Post $threadPath $otherUser @{ content = "Not my order" } -AllowError).error "Another user sent feedback on the order."
    Assert (Call-Api Post $threadPath $user @{ content = " " } -AllowError).error "Blank feedback was accepted."
    $submitted = (Call-Api Post $threadPath $user @{ content = "Can you explain the rejection?" }).data
    Assert ($submitted.status -eq "WAITING") "New feedback is not waiting."
    $adminRows = (Call-Api Get "admin/registrations/$second/feedback" $admin).data
    Assert (@($adminRows | Where-Object id -eq $submitted.id).Count -eq 1) "Admin cannot see the feedback."
    $responsePath = "admin/registrations/$second/feedback/$($submitted.id)/reply"
    try {
        Call-Api Put $responsePath $user @{ reply = "Unauthorized reply" } | Out-Null
        throw "User sent an admin reply."
    } catch {
        if (!$_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 403) { throw }
    }
    $response = (Call-Api Put $responsePath $admin @{ reply = "This project has no remaining capacity." }).data
    $sameReply = (Call-Api Put $responsePath $admin @{ reply = "This project has no remaining capacity." }).data
    Assert ($response.status -eq "ANSWERED" -and $sameReply.replied_at -eq $response.replied_at) "Retry changed the reply timestamp."
    try {
        Call-Api Put $responsePath $admin @{ reply = "Unexpected replacement" } | Out-Null
        throw "Admin overwrote an existing reply."
    } catch {
        if (!$_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 409) { throw }
    }
    $readBack = (Call-Api Get $threadPath $secondSession).data | Where-Object id -eq $submitted.id
    Assert ($readBack.status -eq "ANSWERED" -and $readBack.reply -eq "This project has no remaining capacity.") "User did not receive the reply."
    $afterFeedback = (Call-Api Get "mobile/user/registrations/$second" $user).data
    Assert ($afterFeedback.registration_status_code -eq "REJECTED" -and (Call-Api Get "mobile/user/wallet" $user).data.vnd -eq $balanceBeforeFeedback) "Feedback changed the order status or wallet."
    $entries = (Call-Api Get "mobile/user/history_vn" $user).list
    Assert ($entries.Count -eq 3) "Wallet should contain two payments and one refund."
    $rejectedAudit = @((Call-Api Get "admin/registrations/$second/audit" $admin).data)
    Assert (($rejectedAudit.event -join ',') -eq "REFUNDED,REJECTED,PAID,CREATED") "Incorrect or duplicate rejection timeline."
    Assert ($rejectedAudit[1].reason -eq $rejected.rejection_reason -and $rejectedAudit[1].status -eq "REJECTED") "Audit reason differs from order history."
    $refund = @($entries | Where-Object id -eq $rejectedAudit[0].walletEntryId)
    Assert ($refund.Count -eq 1 -and $refund[0].diff -eq 475000 -and
        $refund[0].diff -eq $rejectedAudit[0].amount) "Audit refund differs from the wallet transaction."

    $giftRecipient = (Call-Api Post "mobile/account/login" '' @{ account = $guestPhone; password = $newPassword }).access_token
    $giftWallet = (Call-Api Get "mobile/user/wallet" $giftRecipient).data.vnd
    $giftPayload = $payload.Clone()
    $giftPayload.give = $true
    $giftPayload.info_send = @{ phone = $guestPhone; message = "Demo gift"; timer = "" }
    $giftTransaction = (Call-Api Post "mobile/transaction/add" $user $giftPayload).transaction
    Assert $giftTransaction.gift_recorded "Server did not confirm the recipient was saved."
    $giftOrder = $giftTransaction.id
    Call-Api Post "mobile/transaction/confirm_demo_payment?id=$giftOrder" $user | Out-Null
    Assert (!(Call-Api Get "mobile/transaction/check_give" $giftRecipient).gift) "Gift appeared before approval."
    $pendingInbox = (Call-Api Get "mobile/user/gifts" $giftRecipient).data
    Assert (@($pendingInbox | Where-Object id -eq $giftOrder).Count -eq 0) "Unapproved gift was listed in My Gifts."
    Call-Api Post "admin/registrations/$giftOrder/status" $admin @{ status = "APPROVED" } | Out-Null
    Assert (!(Call-Api Get "mobile/transaction/check_give" $otherUser).gift) "Gift leaked to a different account."
    $inboxGift = Call-Api Get "mobile/transaction/check_give" $giftRecipient
    Assert ($inboxGift.gift -and $inboxGift.user.id -eq $giftOrder -and $inboxGift.user.message -eq "Demo gift") "Approved gift did not reach the recipient."
    $unopened = @((Call-Api Get "mobile/user/gifts" $giftRecipient).data | Where-Object id -eq $giftOrder)
    Assert ($unopened.Count -eq 1 -and $unopened[0].opened -eq $false) "My Gifts did not show one unopened gift."
    $otherInbox = (Call-Api Get "mobile/user/gifts" $otherUser).data
    Assert (@($otherInbox | Where-Object id -eq $giftOrder).Count -eq 0) "My Gifts leaked to another account."
    $unopenedForest = (Call-Api Get "mobile/transaction/sum2" $giftRecipient).list_history
    Assert (@($unopenedForest | Where-Object id -eq $giftOrder).Count -eq 0) "An unopened gift appeared in the recipient forest."
    1..2 | ForEach-Object { Call-Api Post "mobile/transaction/update_gift" $giftRecipient @{id = $giftOrder} | Out-Null }
    Assert (!(Call-Api Get "mobile/transaction/check_give" $giftRecipient).gift) "The opened gift appeared again."
    $opened = @((Call-Api Get "mobile/user/gifts" $giftRecipient).data | Where-Object id -eq $giftOrder)
    Assert ($opened.Count -eq 1 -and $opened[0].opened -eq $true) "Opened gift did not move to received in My Gifts."
    $received = (Call-Api Get "mobile/user/history_invest" $giftRecipient).list | Where-Object _id -eq $giftOrder
    Assert ($received.received_gift -and $received.count_tree -eq 5) "Opened gift is missing from recipient history."
    $approvedForest = Call-Api Get "mobile/transaction/sum2" $giftRecipient
    $approvedGift = @($approvedForest.list_history | Where-Object id -eq $giftOrder)
    Assert ($approvedGift.Count -eq 1 -and $approvedGift[0].received_gift -and $approvedGift[0].project_id -eq $projectId -and
        $approvedGift[0].count_tree -eq 5 -and $approvedForest.data.profit.countedOrders -eq 0) "An opened approved gift must appear in the forest without accruing profit."
    Call-Api Post "admin/registrations/$giftOrder/status" $admin @{ status = "COMPLETED" } | Out-Null
    $giftForest = @((Call-Api Get "mobile/transaction/sum2" $giftRecipient).list_history | Where-Object id -eq $giftOrder)
    Assert ($giftForest.Count -eq 1 -and $giftForest[0].received_gift -and $giftForest[0].count_tree -eq 5) "Completed gift is missing or duplicated in the recipient forest."
    Assert ((Call-Api Get "mobile/user/wallet" $giftRecipient).data.vnd -eq $giftWallet) "Receiving a gift changed recipient balance."

    $pack.hidden = $true
    $pack.title = "Renamed package"
    Call-Api Put "admin/packs" $admin $pack | Out-Null
    Assert (@((Call-Api Get "mobile/config/get_package?project_id=$projectId" $user).data).Count -eq 0) "Hidden pack still appeared."
    Assert (Call-Api Post "mobile/transaction/add" $user $payload -AllowError).error "Hidden pack was still orderable."
    $snapshot = (Call-Api Get "mobile/user/history_invest" $user).list | Where-Object _id -eq $first
    Assert ($snapshot.package_title -like "*Five original trees*") "Old order changed with the catalog."
    "PASS - accounts, roles, catalog, payment, approval, completion, certificate, rejection, wallet, notifications, favorites, feedback, bank accounts, referrals, and Seed rewards."
} finally {
    $project.hidden = $true
    Call-Api Put "admin/projects" $admin $project | Out-Null
}
