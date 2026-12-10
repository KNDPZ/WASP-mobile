# WASP Android v0.4.23 — Windows PowerShell 5.1

After deploying the website **and** applying D1 migration 0002, download the Android update-only ZIP to:
`D:\Project\WASP mobile 2\v.0.4.23\WASP-v0.4.23-hourly-presence-update-only.zip`

```powershell
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
git status --short
# Commit/stash your own unfinished changes before extracting the update.
$zip = "D:\Project\WASP mobile 2\v.0.4.23\WASP-v0.4.23-hourly-presence-update-only.zip"
if (-not (Test-Path -LiteralPath $zip)) { throw "ZIP not found: $zip" }
Expand-Archive -LiteralPath $zip -DestinationPath "." -Force
python tests/check_android_telemetry_0421.py
python tests/check_slate_identity.py
git add app tests README.md RELEASE_NOTES.md DEPLOY_POWERSHELL.md UPDATE_SETUP.md APPLY-TO-GITHUB.ps1
git diff --cached --check
git commit -m "feat(android): v0.4.23 anonymous hourly presence telemetry"
git push origin main
```

GitHub Actions should publish a new **signed** APK; check that both debug and signed workflows pass. Install v0.4.23 over the signed v0.4.22 APK. Do not uninstall the existing app or delete app data.

To inspect live reporting, connect your phone using ADB and run:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
& $adb logcat -s "WaspTelemetry:I" "*:S"
```

An accepted post logs `Presence acknowledged; version 0.4.23; kind=updated` (or `first_launch` for a new device, and `checkin` later). This log includes no device identifier.
