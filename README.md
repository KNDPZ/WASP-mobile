# WASP Mobile Slate v0.4.1 — Update Version Indicator

A **standalone Android app** that bundles the WASP v18.8.0c frontend. This is **not** the WASP music server. It does not bundle tracks, passwords, a default music server, the Cloudflare backend, Docker, or a public catalogue.

## What is new in v0.4.1

- **Update status indicator:** Native General settings now shows the installed APK version (read from Android PackageManager) directly below **Check for updates**. Beside it, the latest GitHub check status shows Not checked, Checking…, Up to date, vX.Y.Z available, or Check failed. The status persists when navigating between native settings pages during a session.
- **Version bump:** 0.4.1 / versionCode 5 to test GitHub release detection with a published signed v0.4.1 APK. No changes to the WASP backend or music player.

## Previous v0.4.0 changes

- **Set up later** opens the actual bundled WASP UI (with an empty catalogue) without supplying a server.
- The user's choice persists across restarts until they add a server.
- The offline-only state uses a reserved HTTPS origin, locally supplied empty API data, and blocks network fetches to unregistered origins. It displays an Add server button. The UI and bundled icons/JS/CSS live inside the APK.
- The original WASP mobile player and navigation remain, with no music until a server is connected.
- The former `Mobile settings` title/tab strip is hidden. General settings, Server settings, and Account management are separate native screens. The latter two offer **Back to general settings** immediately above **Back to WASP**.
- Standard WebView caching is enabled for dynamic content according to each server's HTTP headers. WASP website resources load directly from APK assets (and may be WebView-cached as well). No offline audio download or whole catalogue snapshot is included.
- Live third-party resource requests are blocked unless they come from an explicitly registered server origin. **Important:** WASP federation direct-to-peer audio/album art hosted on unregistered domains may not play. Use the peer's registered domain or server-side relay as appropriate. Music content must remain licensed/authorized by its origin operator.
- When a configured server is offline, the APK's original frontend still loads, but remote data/playback is unavailable; you can use Retry or select a configured Fallback.
- Signed-release publishing can now trigger automatically on a **versioned source push** to `main` when all GitHub Actions signing secrets are present. It checks whether a matching release already exists and skips duplicates.

## Automatic updates: release workflow

1. Your **current v0.3.0 app checks published GitHub Releases**, not commits. A source push alone cannot update that installed APK.
2. Set four GitHub repository secrets before publishing (`WASP_KEYSTORE_BASE64`, `WASP_KEYSTORE_PASSWORD`, `WASP_KEY_ALIAS`, `WASP_KEY_PASSWORD`). Keep a permanent backup of your release JKS *outside* GitHub and never commit it. See `UPDATE_SETUP.md`.
3. For each new APK update, increment `versionCode` and `versionName` in `app/build.gradle`, update release notes and push sources to `main`. With signing configured, `.github/workflows/publish-signed-release.yml` publishes `vX.Y.Z` with asset `WASP-Mobile-Slate.apk` automatically. A push with an unchanged version is **not** a new update.
4. When the user opens the app (daily automatic check) or presses **Check for updates**, the app queries `https://api.github.com/repos/KNDPZ/WASP-mobile/releases/latest`. A newer published signed APK displays an update prompt; after consent it downloads with a progress indicator and verifies the GitHub SHA-256 digest and APK package. Android then requests final installation approval.
5. **The repo/releases must be publicly readable** (or the distribution feed must be changed). An installed debug APK often has a different certificate: you may have to uninstall it **once** and install the first consistently signed release. That uninstall removes the app's local settings and cookies. Every subsequent signed release must use the **same package ID and release key** and increment the versionCode.

This is for direct/sideload distribution. Google Play distribution must use Google Play's official in-app update flow rather than this self-installer. No bypass of Android's install approval is provided.

## Build a debug APK

1. Extract the full source ZIP and open the project root in Android Studio.
2. Run `gradlew.bat assembleDebug` on Windows (or `bash ./gradlew assembleDebug` on Linux).
3. The debug APK is `app/build/outputs/apk/debug/app-debug.apk`. It does not represent an updatable signed public release.
4. Or upload source to the separate `KNDPZ/WASP-mobile` repository and open **Actions → Build WASP Mobile Slate debug APK**; download its artifact ZIP after a successful build.

## Files

- `MainActivity.java` — offline entry point, native settings pages, registration/login, Android WebView, origin allowlist
- `StaticWaspAssets.java` — APK-served web assets and empty local offline responses
- `slate.js`/`slate.css` — mobile server dropdown, empty-offline UI, custom styling
- `app.js`/`index.html`/`style.css` — WASP v18.8.0c frontend (locally bundled)
- `AppUpdater.java` — GitHub Releases signed APK updater with visible progress
- `.github/workflows/android-debug-apk.yml` — debug build
- `.github/workflows/publish-signed-release.yml` — automatic signed release upon version bump, manual dispatch also supported

## Validation and caveats

Standalone Java tests and source checks are provided under `tests/`. Chromium verifies the local server-dropdown UI but this environment does **not** have Android SDK, and actual APK installation/playback/network routing are not proven until CI/device testing. Opening WASP without any server gives an empty catalogue, not cached downloads. The server and users retain responsibility for what they make available.

**App ID:** `online.playy.waspslate`. **Version:** `0.4.1` / code `5`. **Min API:** 26; **target API:** 36. **Bundled frontend:** WASP v18.8.0c.
