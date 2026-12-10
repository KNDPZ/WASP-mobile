# Deploy WASP Android v0.4.24 from Windows PowerShell 5.1

Save the **update-only** ZIP to `D:\Project\WASP mobile 2\v.0.4.24\WASP-v0.4.24-smart-offline-update-only.zip`.
Run in PowerShell:

```powershell
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
$zip = "D:\Project\WASP mobile 2\v.0.4.24\WASP-v0.4.24-smart-offline-update-only.zip"
if (-not (Test-Path -LiteralPath $zip)) { throw "ZIP not found: $zip" }
git status --short
# Commit/stash any unrelated modifications before extracting this update.
git pull --ff-only origin main
Expand-Archive -LiteralPath $zip -DestinationPath "." -Force
python tests/check_slate_identity.py
python tests/check_queue_engine_jvm.py
python tests/check_smart_offline_0424.py
git add app tests RELEASE_NOTES.md DEPLOY_POWERSHELL.md UPDATE_SETUP.md README.md APPLY-TO-GITHUB.ps1
git diff --cached --check
git commit -m "feat(android): v0.4.24 smart shared offline downloads"
git push origin main
```

If CI shows an error, inspect the specific failing step before publishing the APK.
The signed release APK must use the existing signing key; upgrade in place to retain downloaded audio and local preferences.
