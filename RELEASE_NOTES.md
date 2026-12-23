# WASP Mobile v0.4.30 - Social Profiles & Seamless Listening

New: in-player member profiles, sticky profile tabs, public-playlist creator links, own listening telemetry, profile photos, native sign-up/login without reloading WebView, mobile boot diagnostics and ten default featured slides. The existing v0.4.29 features, encrypted downloads, player and APK workflows are retained. Upgrade from v0.4.29 (versionCode 34) to v0.4.30 (versionCode 35).

---

# WASP Mobile v0.4.29 — Featured Marque, Artist Telemetry & Mobile Navigation

This is one consolidated Android update based on v0.4.28. It preserves the existing WASP mobile player, downloaded library, encryption, multi-server routing, and signed in-app updater.

## What's new

- **Server marquee on Home:** When the selected WASP server enables Featured Slides Marque, display it directly beneath the Home search bar, ignoring the server's top/bottom slider position. Message, background, text color, and 20–200 px/s speed follow the server. The marque is never shown on other screens or in offline mode.
- **Artist listening history:** Show an artist-specific, transparent last-12-month HIVE trend on artist pages using the selected server's `/api/telemetry?artist=...` endpoint. Only confirmed listening activity is displayed.
- **Offline artist trend cache:** Save successfully retrieved artist trends in the app's private on-device data. Offline artist pages can show the last saved snapshot with a clear saved-date label. An artist not previously opened online shows “No saved HIVE history” rather than invented data. No network is used in Offline mode.
- **Refresh selected server:** Tapping the already-selected server in the server menu reloads the current page; selecting Offline mode when already offline reloads that view.
- **Pull-down navigation:** A downward swipe started at the top of a page opens the menu. Horizontal swipes still work for carousels.
- **Downloaded library navigation:** Add floating Up/Down page-jump controls for downloaded songs, albums, artists, and playlists. Add a dedicated Albums sorting view in the native Downloaded Songs screen; existing Songs, Artists, Size, and Playlists remain. Web/offline list pages also gain page-jump controls.

## Build and install

- Android version: **0.4.29** (`versionCode` **34**).
- Pushing this update to the `main` branch runs existing debug and signed-release GitHub Actions workflows.
- When signing secrets, build checks, APK integrity and release verification succeed, the signed APK is published to the GitHub v0.4.29 release with these notes and a SHA-256 checksum.
- WASP's existing in-app updater can discover the published release and install it through the normal Android user-approved installation flow. It cannot silently install an APK.
- The Android app does not require a WASP server redeploy. The server must expose the optional marque settings and artist-specific telemetry API to display their data.

## Compatibility and limitations

- All downloads remain encrypted on the phone; no music files or server settings are modified.
- Offline trends represent last-synced confirmed HIVE activity, not offline play counts. Cached trends require an earlier successful online artist visit.
- The marquee is exclusively server-backed and absent in Offline mode.
- Server re-selection refreshes the current page but does not clear encrypted downloaded music.
- Native Downloaded Songs keeps the existing compact playlist accordion and adds Albums grouping plus the navigation controls.

## Verification

- Existing 28 Python regression checks pass with v0.4.29 version expectations.
- JVM standalone test suite passes.
- Bundled JavaScript syntax checks pass.
- Headless Chromium smoke test exercises Home-only marquee placement, artist trend rendering, native cache call, and pull-down menu.
- Full signed Android build and physical-device integration are **not yet verified** in this development environment; GitHub Actions will perform build and signing checks on push.
