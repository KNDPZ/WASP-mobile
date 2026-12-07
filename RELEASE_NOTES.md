# WASP v0.4.9 — Floating Player, Instant Radio & Inline Albums

## Changes
- Added a WASP-themed, dismissible floating track-control panel for browsing outside Now Playing; leaving Now Playing restores it.
- Added instant track radio seeded by the current track, using the existing WASP catalogue and radio selection code.
- Added inline album-track expansion in the Albums grid and Artists discography, with click again to collapse and select another album to switch.
- Corrected album track clicks so the exact selected track plays in an album-specific queue, not the artist's Popular queue.
- Added both opt-in test server presets, `wasp.playy.online` and `s1.playy.online`, with a warning that users should prefer their own servers.
- Reduced unused space in the Android mobile bottom navigation, while leaving the OS navigation bar unchanged.
- Preserved offline downloads, unified offline/online UI, same package ID, signing configuration, media controls, and updater.

## Webapp companion patch
A separate patch for WASP v18.8.0c public assets includes the same inline album/queue fix and instant track-radio action. Do not upload Android Java files into the webapp repo. No backend, D1 schema, or music collection changes are required.

## Compatibility, validation and caveats
- Android `versionName 0.4.9`, `versionCode 14`, package `online.playy.waspslate`.
- Published signed APK must be signed with the same permanent key; the APK asset remains `WASP-Mobile-Slate.apk`.
- Source-level Python/Java and JavaScript syntax checks run locally. Android compilation, live radio suggestions, actual playback, offline browsing, and UI appearance require GitHub CI and real-device testing.
- Album expansion follows CSS grid rows: detail appears after the selected card's row, not at the bottom of the full discography.

**GitHub Release title:** `WASP v0.4.9 — Floating Player, Instant Radio & Inline Albums`
