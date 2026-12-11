# WASP Android v0.4.28 — downloaded playlist accordion

Save `WASP-v0.4.28-compact-playlists-update-only.zip` under `D:\Project\WASP mobile 2\v.0.4.28`.

```powershell
cd "D:\Project\WASP mobile 2\WASP-mobile-repo"
git status --short
git pull --ff-only origin main
$zip = "D:\Project\WASP mobile 2\v.0.4.28\WASP-v0.4.28-compact-playlists-update-only.zip"
if (-not (Test-Path -LiteralPath $zip)) { throw "ZIP not found: $zip" }
Expand-Archive -LiteralPath $zip -DestinationPath "." -Force
python tests/check_downloaded_playlist_accordion_0428.py
python tests/check_slate_identity.py
git add .
git diff --cached --check
git commit -m "feat(android): v0.4.28 compact single-expanded downloaded playlists"
git push origin main
```

In-place upgrade with same signing key; never uninstall or wipe data.
