# WASP Mobile Slate v0.4.2 — Standalone Offline-Installed Player

This is **our WASP Slate** (`online.playy.waspslate`), **not** the reference Android Studio app (`online.playy.wasp`). Its original WASP v18.8.0c frontend is bundled inside the APK. Music, artwork, accounts and playlists are retrieved only from user-registered WASP servers. A server is never preconfigured.

## Features
- **Set up later** → bundled offline WASP site and empty catalogue
- Multiple servers; Main on startup, optional Fallback, unlimited additional saved servers
- In-player **Server** quick selector
- Separate server-specific sign-in/sign-out and roles; per-origin cookie persistence (Android cookies are hostname scoped)
- Native General, Servers and Accounts pages with Back to general settings, Back to WASP
- Installed version/status below **Check for updates**; Github Releases signed APK download progress and Android installer
- No backend, server-side Docker, media library, accounts or default music is shipped in this Android project

## Build / update
- Open the project in Android Studio and run `gradlew.bat assembleDebug`; output: `app/build/outputs/apk/debug/app-debug.apk`.
- For released APKs, use `.github/workflows/publish-signed-release.yml`, and **keep the same permanent signing key**.
- The release flow requires a public GitHub Release with `WASP-Mobile-Slate.apk`, a SHA-256 checksum asset and `RELEASE_NOTES.md`.
- `tests/check_slate_identity.py` and APK asset checks fail release generation if the reference Android Studio APK/project is accidentally used.

## Apply to your PC
See `APPLY-TO-GITHUB.ps1` and `DEPLOY_POWERSHELL.md`. The script never pushes or commits on your behalf. It copies this complete source into a clean Git clone, verifies that the project is WASP Slate, then prints review-and-push commands.

## Compatibility
- minSdk 26; targetSdk 36; source compatible with JDK 17; app ID `online.playy.waspslate`, version `0.4.2`/6.
- Offline audio is not included. Background playback via WebView is not guaranteed; it depends on OS/Android WebView behavior.
