# WASP v0.4.12 — Offline Download Encryption Hotfix

## Fixed
- Resolved **"Download unavailable: Caller-provided IV not permitted"** on Android when saving tracks for offline listening.
- AES-256-GCM encryption now requests a new IV directly from the cryptographic provider / Android Keystore (`Cipher.init(ENCRYPT_MODE, key)`), instead of passing a caller-created IV.
- Persist the returned IV (`Cipher.getIV()`) with the encrypted block, preserving the existing `.wasp` block layout, per-block authenticated metadata (song ID and index), and the reader's decryption behavior.
- No changes to the user's Keystore key alias or the stored download catalogue. Incomplete downloads can be retried normally.

## Regression protection
- Added JVM-based tests exercising **the same block encryption and decryption codec** used by Android: round-trip, random block seeking, unique IVs, tamper/AAD detection, and old-format readability.
- Added an explicit source contract check to both debug and signed GitHub Actions workflows to prevent the original caller-IV bug from returning.

## Preserved
- WASP mobile theme, floating player, full Up Next history, offline source, downloads management, and playlists.
- App package `online.playy.waspslate`, display name **WASP**, and release APK filename `WASP-Mobile-Slate.apk`.
- Android `versionName 0.4.12` / `versionCode 17`; existing permanent signing setup.
- No changes to the main WASP webapp, Worker, Docker, Cloudflare D1, or server music collection.

## Verification status
The executable Java crypto checks and source regression suite passed locally. The Android Keystore integration, a signed APK build, and download/playback on a real phone still require verification after GitHub Actions publishes the update.

**GitHub Release title:** `WASP v0.4.12 — Android Offline Download Encryption Hotfix`
