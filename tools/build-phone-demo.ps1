param(
    [ValidatePattern('^(?:(?:10\.[0-9]{1,3}|192\.168|172\.(?:1[6-9]|2[0-9]|3[01]))\.[0-9]{1,3}\.[0-9]{1,3})$')]
    [string]$LanIp,
    [ValidateRange(1, 65535)]
    [int]$Port = 8080
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$apiHost = if ($LanIp) { $LanIp } else { '127.0.0.1' }
$apiUrl = "http://${apiHost}:${Port}/api/"
$transport = if ($LanIp) { 'WiFi' } else { 'USB' }

try {
    $health = Invoke-RestMethod -Uri "${apiUrl}health" -TimeoutSec 5
} catch {
    throw "API is not reachable at ${apiUrl}health. Check Docker and GREENLIGHT_BIND_IP."
}
if ($health.database -ne $true -or $health.error -ne $false) {
    throw "API health check failed at ${apiUrl}health. Check the backend and PostgreSQL."
}

Push-Location -LiteralPath $root
try {
    & .\gradlew.bat :app:assembleDebug "-PgreenlightBackendUrl=$apiUrl"
    if ($LASTEXITCODE -ne 0) { throw "Android build failed with exit code $LASTEXITCODE." }

    $output = New-Item -ItemType Directory -Path 'build\phone-demo' -Force
    $apk = Join-Path $output.FullName "GreenLight-$transport.apk"
    Copy-Item -LiteralPath 'app\build\outputs\apk\debug\app-debug.apk' -Destination $apk -Force
    Write-Output "APK: $apk"
    Write-Output "API: $apiUrl"
    if (!$LanIp) {
        Write-Output "On USB run: adb -d reverse tcp:$Port tcp:$Port"
    }
} finally {
    Pop-Location
}
