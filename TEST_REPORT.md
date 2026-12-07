# WASP v0.4.11 — Validation report

## Passed locally
- 30 standalone Java tests: URL/address handling, HTTP probing and release version sorting.
- All previous native media, updater, bundled shell, offline downloads, unified offline source, app identity, floating controls and album interaction contract checks.
- New `tests/check_v0411_queue_history.py`: verifies a complete nonrotating queue, currentIndex, stable queue-slot selection including repeated song IDs, status classes and viewport behavior.
- Browser interaction test with ten sample tracks (headless Chromium): displays all ten rows, highlights the fourth current track, retains all earlier/later tracks, preserves row order when choosing an earlier track and when playback moves to a later track.
- JavaScript syntax checks on `app.js` and `slate-mobile.js`.
- Source ZIP integrity checked.

## Not yet verified
- Android Gradle APK assembly/signing on GitHub Actions.
- On-device behavior with a real WASP server and real offline downloads; Android-specific resource/performance on long playlists.

No backend or main webapp source files changed.
