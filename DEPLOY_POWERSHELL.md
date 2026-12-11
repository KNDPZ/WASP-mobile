# Deploy WASP Android v0.4.25 — Windows PowerShell 5.1

1. Save `WASP-v0.4.25-pause-continue-cancel-update-only.zip` in `D:\Project\WASP mobile 2\v.0.4.25`.
2. Ensure the Git checkout is clean. The update is based on v0.4.24.
3. Run:

```powershell
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
git status --short
git pull --ff-only origin main
$zip = "D:\Project\WASP mobile 2\v.0.4.25\WASP-v0.4.25-pause-continue-cancel-update-only.zip"
if (-not (Test-Path -LiteralPath $zip)) { throw "ZIP file not found: $zip" }
Expand-Archive -LiteralPath $zip -DestinationPath "." -Force
python tests/check_pause_continue_cancel_0425.py
python tests/check_queue_engine_jvm.py
python tests/compile_offline_store_stubs_0424.py
git add .
git diff --cached --check
git commit -m "feat(android): v0.4.25 pause resume and safe cancel cleanup"
git push origin main
```

4. After GitHub Actions succeeds, upgrade the existing signed APK without uninstalling WASP. In-place upgrade preserves encrypted offline recordings.
