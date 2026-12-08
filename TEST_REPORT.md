# WASP v0.4.15 — Validation report

## Local tests passed
- 39 executable Java checks: 15 server/address, 3 HTTP probe, 12 version comparator, 9 AES-GCM codec.
- All 15 Python source/contract checks, including the executable JVM `OfflineDownloadQueue` test for duplicate active jobs, immediate cancel, distinct artist batches, percentage updates, and playlist persistence.
- Chromium UI smoke checks for server switcher and Offline mode, floating download notices and progress indicators.
- Touch-screen computed-style check: the downloaded-playlist Play button has `opacity: 1`.
- JavaScript syntax checks on all top-level bundled `.js` and `.mjs` files.
- GitHub Actions YAML parsed successfully; both release and debug workflows include `check_v0415_fixes.py`.
- Complete source ZIP CRC/integrity verified.

## Not run / device testing required
- Actual Android Gradle compile, signed APK build and installation (no Android SDK in the local test environment).
- Physical Android test of WebView history across online/offline source changes, playlist cover download and local playback, and quick double tapping under a live network connection.
- A playlist cover is retained only if it is an accessible image on the active approved server origin; third-party/cross-origin covers use the existing mosaic fallback.
- No migration of pre-existing downloaded playlist images: re-download their playlist to populate its own cover cache; existing encrypted audio files are reused.
