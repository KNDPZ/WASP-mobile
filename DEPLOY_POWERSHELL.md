# WASP Android v0.4.27 — PowerShell 5.1

Download `WASP-v0.4.27-offline-artwork-update-only.zip` into `D:\Project\WASP mobile 2\v.0.4.27`.

```powershell
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
git status --short
git pull --ff-only origin main
$zip = "D:\Project\WASP mobile 2\v.0.4.27\WASP-v0.4.27-offline-artwork-update-only.zip"
if (-not (Test-Path -LiteralPath $zip)) { throw "Update ZIP not found: $zip" }
Expand-Archive -LiteralPath $zip -DestinationPath "." -Force
python tests/check_downloaded_artwork_0427.py
python tests/check_slate_identity.py
git add .
git diff --cached --check
git commit -m "feat(android): v0.4.27 show cached artwork in Downloaded songs"
git push origin main
```

Do not overwrite an existing published GitHub Release tag: this source is v0.4.27 and should produce a new signed APK.
