param(
    [Parameter(Mandatory = $true)]
    [string]$Version,
    [string]$Notes = "Cap nhat Ngoc Rong Offline APK"
)

$apk = "c:\Users\as\Downloads\NRO-OFFLINE\Ngoc Rong Offline_mod.apk"
if (-not (Test-Path $apk)) {
    Write-Error "Khong tim thay file APK: $apk"
    exit 1
}

gh release create $Version $apk `
    --repo duykhang020806/DragonBallOffline `
    --title "Ngoc Rong Offline $Version" `
    --notes $Notes
