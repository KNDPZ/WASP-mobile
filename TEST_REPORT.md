# WASP v0.4.7 — Verification report

## Local source validation

- Python offline-shell and registered-origin checks: passed.
- Updater / signed release workflow contract: passed.
- WASP application package identity checks: passed.
- Media session / update cleanup source checks: passed.
- Six-tab navigation / Now Playing checks: passed.
- AES-GCM / Keystore / SHA-256 / native offline-library source contract: passed.
- JavaScript syntax checks (Node): passed.

## Build and device verification still required

Android SDK is not installed in the source-generation environment. GitHub Actions must compile, sign and inspect the APK. Device tests must verify:

1. Encrypted download completes and remains available after going offline.
2. HTTP byte-range seeking in downloaded audio works on the target phone's WebView.
3. Real device album art is loaded from app storage; missing art gracefully falls back.
4. Cached biography opens in airplane mode.
5. Batch playlist download shows the downloaded playlist with only locally stored tracks.
6. Server selection back-and-forth does not leave stale audio playing.
7. Repeat count and existing WASP colors appear correctly in the full-screen player.

No production server/database files are modified by this mobile release.
