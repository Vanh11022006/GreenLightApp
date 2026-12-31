package com.greenlightvietnam.greenlight.data.rest;

import com.greenlightvietnam.greenlight.BuildConfig;
import com.greenlightvietnam.greenlight.data.model.base.ProfileUserModel;
import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import com.greenlightvietnam.greenlight.data.model.base.TermsOfServiceModel;
import com.greenlightvietnam.greenlight.data.model.base.UploadFileModel;
import com.greenlightvietnam.greenlight.data.model.contract.ContractModel;
import com.greenlightvietnam.greenlight.data.model.home.AdsModel;
import com.greenlightvietnam.greenlight.data.model.home.ComplainModel;
import com.greenlightvietnam.greenlight.data.model.home.DetailTreeModel;
import com.greenlightvietnam.greenlight.data.model.home.NewsModel;
import com.greenlightvietnam.greenlight.data.model.home.PackageInvestModel;
import com.greenlightvietnam.greenlight.data.model.home.TreePackageModel;
import com.greenlightvietnam.greenlight.data.model.home.ProjectDetailModel;
import com.greenlightvietnam.greenlight.data.model.home.ProjectModel;
import com.greenlightvietnam.greenlight.data.model.home.QuestionModel;
import com.greenlightvietnam.greenlight.data.model.home.TransactionTreeModel;
import com.greenlightvietnam.greenlight.data.model.home.TreeModel;
import com.greenlightvietnam.greenlight.data.model.profit.ProfitModel;
import com.greenlightvietnam.greenlight.data.model.request.PointContentModel;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadInfoModel;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadMemberModel;
import com.greenlightvietnam.greenlight.data.model.spread.ReferralProgressModel;
import com.greenlightvietnam.greenlight.data.model.spread.SpreadTotalModel;
import com.greenlightvietnam.greenlight.data.model.gift.CheckGiftModel;
import com.greenlightvietnam.greenlight.data.model.gift.GiftInboxModel;
import com.greenlightvietnam.greenlight.data.model.home.NewsDetailModel;
import com.greenlightvietnam.greenlight.data.model.notification.NotificationModel;
import com.greenlightvietnam.greenlight.data.model.profile.ContactModel;
import com.greenlightvietnam.greenlight.data.model.profile.ForestModel;
import com.greenlightvietnam.greenlight.data.model.profit.InfoKYCModel;
import com.greenlightvietnam.greenlight.data.model.request.CertificationRequestModel;
import com.greenlightvietnam.greenlight.data.model.wallet.TransactionHistoryModel;
import com.greenlightvietnam.greenlight.data.model.wallet.WalletBalanceModel;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedOffersModel;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedRedemptionModel;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedRedemptionRequest;
import com.greenlightvietnam.greenlight.data.model.wallet.SeedStatusModel;
import android.util.Log;
import com.google.gson.JsonParseException;
import io.reactivex.rxjava3.core.Single;
import java.io.EOFException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.ProtocolException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import javax.net.ssl.SSLException;
import static com.greenlightvietnam.greenlight.data.rest.JavaHttpService.*;
import com.greenlightvietnam.greenlight.utils.custom.InputStreamRequestBody;

public final class RestAPI {
    public static final String URLS3 = "https://acvnapps.s3.ap-southeast-1.amazonaws.com/";
    public static final boolean serverMode = !BuildConfig.BACKEND_URL.isEmpty();

    private static final JavaHttpService HTTP = new JavaHttpService(
            serverMode ? BuildConfig.BACKEND_URL : "https://greenlight.invalid/api/", !serverMode);
    private static final IRequestService API = new IRequestService(HTTP);
    private static final AdminRemoteApi ADMIN = new AdminRemoteApi(HTTP);
    private static final EngagementApi ENGAGEMENT = new EngagementApi(HTTP);
    private static final IRequestService UPLOAD = new IRequestService(new JavaHttpService(URLS3, true));

    private RestAPI() {}

    public static IRequestService getRestAPI() { return API; }
    public static AdminRemoteApi getAdminAPI() { return ADMIN; }
    static EngagementApi getEngagementAPI() { return ENGAGEMENT; }
    public static IRequestService getRestAPIUpFile() { return UPLOAD; }

    public static final class IRequestService {
        private final JavaHttpService http;

        private IRequestService(JavaHttpService http) {
            this.http = http;
        }

        public Single<ProfileUserModel> verifyOtp(Object json) {
            return http.request(post("mobile/account/verify_otp").body(json), ProfileUserModel.class);
        }

        public Single<ResponseBase> forgotPassword(Object json) {
            return http.request(post("mobile/account/forgotpassword").body(json), ResponseBase.class);
        }

        public Single<ProfileUserModel> registryAccount(Object json) {
            return http.request(post("mobile/account/registry").body(json), ProfileUserModel.class);
        }

        public Single<ProfileUserModel> checkToken(String token) {
            return http.request(post("mobile/account/checktoken").header("token", token), ProfileUserModel.class);
        }

        public Single<ProfileUserModel> refreshToken(Object json) {
            return http.request(post("mobile/refresh_token").body(json), ProfileUserModel.class);
        }

        public Single<ProfileUserModel> loginAccount(Object json) {
            return http.request(post("mobile/account/login").body(json), ProfileUserModel.class);
        }

        public Single<com.greenlightvietnam.greenlight.data.model.base.EmailAuthResponse> verifyOtpForgotPassword(Object json) {
            return http.request(post("mobile/account/verify_otp_forgotpassword").body(json),
                    com.greenlightvietnam.greenlight.data.model.base.EmailAuthResponse.class);
        }

        public Single<com.greenlightvietnam.greenlight.data.model.base.EmailAuthResponse> verifiedEmail(String token) {
            return http.request(get("mobile/user/verified-email").header("token", token),
                    com.greenlightvietnam.greenlight.data.model.base.EmailAuthResponse.class);
        }

        public Single<ResponseBase> requestEmailVerification(String token, Object body) {
            return http.request(post("mobile/user/verified-email/request").header("token", token).body(body), ResponseBase.class);
        }

        public Single<ResponseBase> confirmEmailVerification(String token, Object body) {
            return http.request(post("mobile/user/verified-email/confirm").header("token", token).body(body), ResponseBase.class);
        }

        public Single<ResponseBase> changePasswordForgot(Object json) {
            return http.request(post("mobile/account/changePasswordForgot").body(json), ResponseBase.class);
        }

        public Single<TermsOfServiceModel> getTermsOfService(String id) {
            return http.request(get("/api/article/detail").query("id", id), TermsOfServiceModel.class);
        }

        public Single<PackageInvestModel> getPackageInvest(String token) {
            return http.request(get("mobile/config/get_package_invest").header("token", token), PackageInvestModel.class);
        }

        public Single<ResponseBase> getCO2(String token) {
            return http.request(get("mobile/transaction/sum").header("token", token), ResponseBase.class);
        }

        public Single<TreeModel> getTree(String token) {
            return http.request(get("mobile/config/tree").header("token", token), TreeModel.class);
        }

        public Single<AdsModel> getAds(String token) {
            return http.request(get("mobile/config/ads").header("token", token), AdsModel.class);
        }

        public Single<QuestionModel> getQuestion(String token) {
            return http.request(get("mobile/config/qa").header("token", token), QuestionModel.class);
        }

        public Single<NewsModel> getNews(String token, int index) {
            return http.request(get("mobile/config/news").header("token", token).query("index", index), NewsModel.class);
        }

        public Single<NewsDetailModel> getDetailNews(String token, String id) {
            return http.request(get("article/detail").header("token", token).query("id", id), NewsDetailModel.class);
        }

        public Single<SpreadInfoModel> getSpreadInfo(String token) {
            return http.request(get("mobile/share/info").header("token", token), SpreadInfoModel.class);
        }

        public Single<SpreadTotalModel> getSpreadTotal(String token, String user_id) {
            return http.request(get("mobile/share/sum")
                    .header("token", token)
                    .query("user_id", user_id),
                    SpreadTotalModel.class);
        }

        public Single<SpreadMemberModel> getSpreadMember(String token, String user_id, int index) {
            return http.request(get("mobile/share/list")
                    .header("token", token)
                    .query("user_id", user_id)
                    .query("index", index),
                    SpreadMemberModel.class);
        }

        public Single<ReferralProgressModel> referralProgress(String token, String phone) {
            return http.request(get("mobile/share/member/{phone}")
                    .header("token", token)
                    .path("phone", phone),
                    ReferralProgressModel.class);
        }

        public Single<DetailTreeModel> treeDetail(String token, String id) {
            return http.request(get("mobile/config/tree_dettail")
                    .header("token", token)
                    .query("id", id),
                    DetailTreeModel.class);
        }

        public Single<ProjectModel> project(String token) {
            return http.request(get("mobile/config/projects").header("token", token), ProjectModel.class);
        }

        public Single<ProjectDetailModel> projectDetail(String token, String id) {
            return http.request(get("mobile/config/project_dettail")
                    .header("token", token)
                    .query("id", id),
                    ProjectDetailModel.class);
        }

        public Single<TransactionTreeModel> createTransaction(String token, Object json) {
            return http.request(post("mobile/transaction/add")
                    .header("token", token)
                    .body(json),
                    TransactionTreeModel.class);
        }

        public Single<TreePackageModel> getTreePackage(String token, String type, String projectId) {
            return http.request(get("mobile/config/get_package")
                    .header("token", token)
                    .query("type", type)
                    .query("project_id", projectId),
                    TreePackageModel.class);
        }

        public Single<ComplainModel> addComplain(String token, Object json) {
            return http.request(post("mobile/transaction/add_complain")
                    .header("token", token)
                    .body(json),
                    ComplainModel.class);
        }

        public Single<UploadFileModel> uploadToServer(String contentType, String url, InputStreamRequestBody video) {
            return http.request(put(url).header("Content-Type", contentType).body(video), UploadFileModel.class);
        }

        public Single<UploadFileModel> uploadFileName(String token, Object json) {
            return http.request(post("mobile/transaction/getKeyUploadS3")
                    .header("token", token)
                    .body(json),
                    UploadFileModel.class);
        }

        public Single<ProfitModel> getProfit(String token, String treeId, int index) {
            return http.request(get("mobile/config/estimate")
                    .header("token", token)
                    .query("tree_id", treeId)
                    .query("count", index),
                    ProfitModel.class);
        }

        public Single<ResponseBase> checkStatusTransaction(String token, String id) {
            return http.request(get("mobile/transaction/check_status_transaction")
                    .header("token", token)
                    .query("id", id),
                    ResponseBase.class);
        }

        public Single<ResponseBase> confirmDemoPayment(String token, String id) {
            return http.request(post("mobile/transaction/confirm_demo_payment")
                    .header("token", token)
                    .query("id", id),
                    ResponseBase.class);
        }

        public Single<ContractModel> contractList(String token, int page) {
            return http.request(get("mobile/user/history_invest")
                    .header("token", token)
                    .query("page", page),
                    ContractModel.class);
        }

        public Single<CheckGiftModel> checkGive(String token) {
            return http.request(get("mobile/transaction/check_give").header("token", token), CheckGiftModel.class);
        }

        public Single<GiftInboxModel> giftInbox(String token) {
            return http.request(get("mobile/user/gifts").header("token", token), GiftInboxModel.class);
        }

        public Single<ResponseBase> updateGift(String token, Object json) {
            return http.request(post("mobile/transaction/update_gift")
                    .header("token", token)
                    .body(json),
                    ResponseBase.class);
        }

        public Single<ResponseBase> contractCreate(String token, Object json) {
            return http.request(post("mobile/econtract/create").header("token", token).body(json), ResponseBase.class);
        }

        public Single<TransactionHistoryModel> transactionHistory(
                String token,
                String part,
                int index,
                String start_time,
                String start_end
        ) {
            return http.request(get("mobile/user/{part}")
                    .header("token", token)
                    .path("part", part)
                    .query("index", index)
                    .query("start_time", start_time)
                    .query("start_end", start_end),
                    TransactionHistoryModel.class);
        }

        public Single<WalletBalanceModel> walletBalance(String token) {
            return http.request(get("mobile/user/wallet").header("token", token), WalletBalanceModel.class);
        }

        public Single<com.greenlightvietnam.greenlight.data.model.bank.UserBankModel> bank(String token) {
            return http.request(get("mobile/user/bank")
                    .header("token", token),
                    com.greenlightvietnam.greenlight.data.model.bank.UserBankModel.class);
        }

        public Single<PointContentModel> pointContent(String token, String part) {
            return http.request(get("mobile/user/{part}")
                    .header("token", token)
                    .path("part", part),
                    PointContentModel.class);
        }

        public Single<com.greenlightvietnam.greenlight.data.model.bank.ConfigBackModel> configBanks(String token) {
            return http.request(get("config/banks")
                    .header("token", token),
                    com.greenlightvietnam.greenlight.data.model.bank.ConfigBackModel.class);
        }

        public Single<ResponseBase> addBank(String token, Object json) {
            return http.request(post("mobile/user/add_bank").header("token", token).body(json), ResponseBase.class);
        }

        public Single<ResponseBase> addWithdraw(String token, Object json) {
            return http.request(post("mobile/withdraw/add").header("token", token).body(json), ResponseBase.class);
        }

        public Single<ResponseBase> depositDemo(String token, Object json) {
            return http.request(post("mobile/user/deposit_demo").header("token", token).body(json), ResponseBase.class);
        }

        public Single<SeedStatusModel> seedStatus(String token) {
            return http.request(get("mobile/seed").header("token", token), SeedStatusModel.class);
        }

        public Single<SeedStatusModel> seedCheckIn(String token) {
            return http.request(post("mobile/seed/check-in").header("token", token), SeedStatusModel.class);
        }

        public Single<SeedOffersModel> seedOffers(String token) {
            return http.request(get("mobile/seed/offers").header("token", token), SeedOffersModel.class);
        }

        public Single<SeedRedemptionModel> redeemSeed(String token, SeedRedemptionRequest request) {
            return http.request(post("mobile/seed/redeem")
                    .header("token", token)
                    .body(request),
                    SeedRedemptionModel.class);
        }

        public Single<ResponseBase> deleteBankAccount(String token, Object json) {
            return http.request(post("mobile/user/delete_bank_account")
                    .header("token", token)
                    .body(json),
                    ResponseBase.class);
        }

        public Single<ResponseBase> defaultBankAccount(String token, Object request) {
            return http.request(post("mobile/user/default_bank_account")
                    .header("token", token)
                    .body(request),
                    ResponseBase.class);
        }

        public Single<ForestModel> forest(String token) {
            return http.request(get("mobile/transaction/sum2").header("token", token), ForestModel.class);
        }

        public Single<ResponseBase> updateKyc(String token, Object json) {
            return http.request(post("mobile/user/kyc").header("token", token).body(json), ResponseBase.class);
        }

        public Single<ResponseBase> submitKyc(String token, Object json) {
            return http.request(post("mobile/user/kyc/application").header("token", token)
                            .timeouts(20_000, 75_000).body(json), ResponseBase.class)
                    .onErrorResumeNext(error -> {
                        Log.w("GreenLightKyc", "Submission response: " + error.getClass().getSimpleName());
                        return Single.error(new IOException(kycUploadFailure(error), error));
                    });
        }

        private static String kycUploadFailure(Throwable error) {
            if (error instanceof JavaHttpService.HttpFailure response) {
                return switch (response.status) {
                    case 413 -> "Hai ảnh giấy tờ vượt giới hạn tải lên. Hãy chọn ảnh nhẹ hơn.";
                    case 502, 503, 504 -> "Máy chủ đang khởi động hoặc tạm thời bận. Vui lòng thử lại sau.";
                    default -> "Máy chủ không tiếp nhận hồ sơ KYC (HTTP " + response.status + ").";
                };
            }
            for (Throwable cause = error; cause != null; cause = cause.getCause()) {
                if (cause instanceof SocketTimeoutException) {
                    return "Quá thời gian chờ máy chủ xác nhận hồ sơ KYC. Vui lòng thử lại.";
                }
                if (cause instanceof SSLException) return "Không thiết lập được kết nối bảo mật tới máy chủ.";
                if (cause instanceof UnknownHostException || cause instanceof ConnectException) {
                    return "Không kết nối được tới máy chủ KYC. Vui lòng kiểm tra mạng và thử lại.";
                }
                if (cause instanceof SocketException || cause instanceof EOFException || cause instanceof ProtocolException) {
                    return "Kết nối bị ngắt khi gửi hồ sơ KYC. Vui lòng thử lại.";
                }
                if (cause instanceof JsonParseException) {
                    return "Máy chủ trả phản hồi KYC không hợp lệ. Vui lòng thử lại sau.";
                }
            }
            return "Không nhận được phản hồi khi gửi hồ sơ KYC. Vui lòng kiểm tra kết nối và thử lại.";
        }

        public Single<ResponseBase> changePassword(String token, Object json) {
            return http.request(post("mobile/account/change_password")
                    .header("token", token)
                    .body(json),
                    ResponseBase.class);
        }

        public Single<InfoKYCModel> getKYC(String token) {
            return http.request(get("mobile/user/kyc").header("token", token), InfoKYCModel.class);
        }

        public Single<InfoKYCModel> getKycDetails(String token, boolean images) {
            return http.request(get("mobile/user/kyc").header("token", token)
                    .query("details", true).query("images", images), InfoKYCModel.class);
        }

        public Single<InfoKYCModel> reviewKyc(String token, String phone) {
            return http.request(get("admin/kyc/{phone}").path("phone", phone).header("token", token), InfoKYCModel.class);
        }

        public Single<ResponseBase> approveReviewedKyc(String token, String phone) {
            return http.request(post("admin/kyc/{phone}/approve").path("phone", phone).header("token", token), ResponseBase.class);
        }

        public Single<ResponseBase> requestKyc(String token) {
            return http.request(post("mobile/user/kyc/request").header("token", token), ResponseBase.class);
        }

        public Single<CertificationRequestModel> certification(String token) {
            return http.request(get("mobile/user/certification").header("token", token), CertificationRequestModel.class);
        }

        public Single<ContactModel> contact(String token) {
            return http.request(get("mobile/user/contact").header("token", token), ContactModel.class);
        }

        public Single<NotificationModel> notification(String token, int index) {
            return http.request(get("mobile/user/notification")
                    .header("token", token)
                    .header("index", index),
                    NotificationModel.class);
        }

        public Single<ContractModel.Detail> registrationDetail(String token, String id) {
            return http.request(get("mobile/user/registrations/{id}")
                    .header("token", token)
                    .path("id", id),
                    ContractModel.Detail.class);
        }

        public Single<ResponseBase> updateAvatar(String token, Object json) {
            return http.request(post("mobile/account/saveAvatar").header("token", token).body(json), ResponseBase.class);
        }

        public Single<ResponseBase> readNotification(String token, Object json) {
            return http.request(post("mobile/user/readNotification")
                    .header("token", token)
                    .body(json),
                    ResponseBase.class);
        }

        public Single<ResponseBase> submitCtv(String token, Object json) {
            return http.request(post("mobile/account/submit_ctv").header("token", token).body(json), ResponseBase.class);
        }
    }
}
