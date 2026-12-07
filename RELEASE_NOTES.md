# WASP Mobile Slate v0.4.0 — Offline Slate, Setup Later and Auto-Publish Updates

**GitHub Release title:** `WASP Mobile Slate v0.4.0 — Offline-Ready Player and Streamlined Settings`

## Added
- **Set up later** on first-run onboarding. Opens the locally installed WASP v18.8.0c mobile interface without songs, servers or accounts. Preference persists across restarts.
- Empty-state panel inside the WASP player with an Add server shortcut.
- Local empty read-only API responses on a reserved offline origin, without making calls to a default server.
- Block off-origin fetches in offline mode and unregistered remote resource requests when browsing a configured server.
- WebView response caching for bundled CSS/JS/images; no server database, credentials or media is packaged.
- Dedicated **Back to general settings** on the Server Settings and Account Management pages, above Back to WASP.
- Automated version-aware GitHub Releases publishing on pushes to main when signing secrets are configured and no release exists for the version.

## Changed
- Hid the redundant settings tab strip and `Mobile settings` heading. General, Server and Account settings remain accessible from the existing buttons.
- Application version `0.4.0` (`versionCode 4`); Android app package remains `online.playy.waspslate`.
- Versioned local Slate CSS/JS references to avoid retaining old assets across app updates.
- Updated debug build artifact name.

## Compatible / unchanged
- Source WASP frontend v18.8.0c, original player and navigation, server-only streaming, separate accounts and domains.
- The remote WASP web server/Cloudflare Worker/Docker deployment is not modified.
- No offline songs or media download. Login and live metadata require a registered server.

## Deployment
1. Replace files in your **separate** `KNDPZ/WASP-mobile` repo (not `KNDPZ/WASP`). Commit on main.
2. The debug APK workflow runs for tests. If signing secrets are configured, an additional workflow can publish the signed `v0.4.0` GitHub Release automatically.
3. Installed v0.3.0 users see the update through the app only if a **published public signed release** is available. Same signing certificate and higher versionCode are required; switching from debug to release signing may require a one-time reinstall.
4. Android final install approval is still required.
5. If peer music or artwork uses unregistered domains, the stricter origin policy can block it. Register the origin or use a suitable server-side relay.

## Verification
- 24 standalone Java tests passed, APK static asset tests passed, updater/workflow checks passed, JS syntax checks passed, server-switcher isolated Chromium check passed.
- Android compilation, live server login/playback and automatic APK installation have **not** been tested in this environment. Use GitHub Actions and Android phone validation before public distribution.
