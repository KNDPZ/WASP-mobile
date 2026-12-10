# v0.4.24 Upgrade

Use the update-only archive with PowerShell commands in `DEPLOY_POWERSHELL.md`. The ZIP contains repository-relative file paths and should be extracted into your existing Git checkout. Do not upload the ZIP directly as a GitHub repository file.

- Android package: `online.playy.waspslate`
- Version name/code: `0.4.24` / `29`
- Upgrade in place with the same APK signing key; do **not** uninstall the existing app or clear app data.
- No Cloudflare Worker, WASP server, or D1 migration is required.
- Saved songs stay in the old encrypted format; the new local identity and song associations are stored additively when downloads are requested.
