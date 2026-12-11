# WASP v0.4.26 — Windows PowerShell 5.1 GitHub deployment

Save the **update-only** archive in:

`D:\Project\WASP mobile 2\v.0.4.26\WASP-v0.4.26-instant-download-crash-recovery-update-only.zip`

Use a clean working tree first. Do not uninstall WASP or clear its data.

```powershell
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
git status --short
git pull --ff-only origin main
$zip = "D:\Project\WASP mobile 2\v.0.4.26\WASP-v0.4.26-instant-download-crash-recovery-update-only.zip"
if (-not (Test-Path -LiteralPath $zip)) { throw "Missing file: $zip" }
Expand-Archive -LiteralPath $zip -DestinationPath "." -Force
python tests/check_instant_download_resume_0426.py
python tests/check_queue_engine_jvm.py
python tests/check_slate_identity.py
git add .
git diff --cached --check
git commit -m "feat(android): v0.4.26 instant download feedback and persistent queue"
git push origin main
```

After GitHub Actions publishes the signed APK, install it **over** the existing package `online.playy.waspslate` with the original release keystore. Check that the GitHub Releases asset is `WASP-Mobile-Slate.apk`.
