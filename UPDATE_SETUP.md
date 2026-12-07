# WASP Android v0.4.8 — Signed Release and Offline Library

1. Apply the ZIP to your existing `KNDPZ/WASP-mobile` main branch using `DEPLOY_POWERSHELL.md`.
2. Check that GitHub **Build WASP debug APK** passes (Java/JS/offline tests and APK compilation).
3. The **Publish signed WASP Slate update** workflow should build and publish `v0.4.8` automatically if the same four permanent signing secrets are configured. If it fails from an intermittent Maven 429, a re-run of failed jobs may work.
4. Confirm the published release includes `WASP-Mobile-Slate.apk` with its SHA-256 checksum and release notes. Do not substitute a debug-signed APK.
5. From v0.4.6, open the Android app's **Check for updates** and accept Android's installer confirmation. Use the same signing certificate so local settings and downloads remain.
6. Test offline: download a track and a short playlist, use `Server → Use downloaded music (offline)`, enable airplane mode, confirm playback, seeking, artist bio and playlist browsing; then clear cache and ensure downloaded audio remains.

## Format and privacy

Offline music uses AES-256-GCM authenticated `.wasp` files protected by an Android Keystore key plus SHA-256 hashes. That protects files at rest and is not DRM. The native download feature uses same-origin server endpoints only. Invalid, redirected, oversized or inaccessible audio is skipped. The app never uploads encryption keys or song files to GitHub.

## Compatibility

Application ID: `online.playy.waspslate`; version: `0.4.7`; Android versionCode: `12`; minimum SDK 26. Release APK filename stays `WASP-Mobile-Slate.apk` for older updater compatibility.
