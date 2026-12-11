# WASP Android v0.4.27 — Downloaded Songs artwork

Apply the update-only ZIP over a clean v0.4.26 repository checkout. `app/build.gradle` is bumped to versionName `0.4.27`, versionCode `32`. Preserve existing signing configuration. Signed upgrades retain encrypted tracks, cached `.cover` files and persisted download jobs.

Do not clear app data or uninstall the old APK. No Cloudflare or backend changes are needed.

See `DEPLOY_POWERSHELL.md` for copy-ready deployment commands.
