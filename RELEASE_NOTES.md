# WASP Mobile Slate v0.4.2 — Restore Slate Identity & Protect Releases

## Changes
- Restore the **independently developed WASP Mobile Slate** codebase from our v0.4.1 source, not the Android Studio reference archive.
- Preserve locally bundled WASP v18.8.0c music UI, offline **Set up later**, multi-server Main/Fallback selection, per-server account management, Server quick switcher and native standalone General / Server / Account pages.
- Preserve **Check for updates** with native installed version and live status immediately below the button.
- Add unobtrusive Slate-specific labels in General Settings and the server switcher, to distinguish the offline-installed Slate app from a WebView wrapper.
- Increase Android app version to **0.4.2** (`versionCode 6`). No server code, D1 database or Docker changes.
- Strengthen GitHub debug and signed release workflows: verify exact `online.playy.waspslate` package, app label **WASP Slate**, and bundled `web/index.html`, `web/slate.js`, `web/slate.css` before uploading/publishing an APK.
- Keep the signed GitHub Releases updater (download/progress, checksum, Android installation confirmation) and draft release verification. **Do not publish an APK from the Android Studio reference project**.

## Upgrade & compatibility
- Apply the full independent Slate source to `KNDPZ/WASP-mobile` using the included PowerShell helper, review the exact Git changes, then commit and push. No existing WASP server deployment is touched.
- Publishing `v0.4.2` requires your already-configured permanent signing secrets and the same signing key as earlier signed Slate releases.
- If a prior APK used a different package ID or signature, Android cannot install this as an in-place update; install WASP Slate separately or back up app data before a one-time replacement.
- The v0.4.1 draft can be left unpublished. This v0.4.2 release must contain the separately built and verified `WASP-Mobile-Slate.apk` (do not attach the Android Studio APK).
- **Offline means the site shell and settings are installed on-device, not offline song streaming.** APIs, audio, and art still require the configured server; direct unregistered peer/CDN resources may be blocked.

## Validation
- Java standalone tests, offline shell checks, updater checks, Slate identity checks and web JS syntax verified locally.
- No Android SDK/Gradle APK build or live update was executed in this environment. GitHub Actions must verify the signed APK and users should device-test server switching, accounts, playback, and update installation.

**GitHub Release title:** `WASP Mobile Slate v0.4.2 — Restore Slate Identity & Protect Releases`
