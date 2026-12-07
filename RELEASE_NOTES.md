# WASP v0.4.7 — Encrypted Offline Music & Theme Consistency

## What changed
- Reverted WASP Android mobile navigation, Now Playing, buttons, lyrics and cards to the **existing WASP dark / lime-green theme** rather than introducing purple/coral accent values.
- The full-screen Repeat button now shows a badge with the active repeat count (2× or 3×), matching the existing web player's Repeat behavior.
- Enabled the previously inactive **Download song** button in Now Playing. Downloads are initiated by the user and are stored in app-private `.wasp` files, **not as plaintext MP3s**.
- The Android Keystore protects an AES-256-GCM encryption key; downloaded audio is encrypted and authenticated in 256 KiB blocks. A SHA-256 checksum is recorded for integrity. This is at-rest protection, not DRM and not a promise against root-level extraction.
- Downloaded songs retain album, artist, genre, year, source, cover art when available and the available artist biography. Tapping a downloaded artist opens a local artist page with its cached biography, without requesting the server.
- Added a **Download playlist** control alongside **Copy to my playlists** on playlist details. It saves available same-origin tracks as a locally browseable playlist.
- Added a **Downloaded playlists** tab and the `/#playlists/downloaded` route. This links to the offline-only catalogue.
- Added **Downloaded songs** to Local storage management. The local library can be selected as a playback source in the Server menu and needs no Wi-Fi or mobile data to browse and play its stored audio.
- Added the supplied micro-SD card icon to identify songs held on the phone.
- Adjusted mobile playlist track rows so the source icon, song title and artist are grouped together beside the cover.
- Added **Use default server** on initial setup (opt-in only), targeting `https://wasp.playy.online`, with a disclaimer recommending the user's own server and music collection.
- Kept the existing APK update cleanup, six-button bottom navigation, Android lock-screen media controls, account management and install identity.
- Version bumped to **0.4.7** (`versionCode 12`) with the same package ID and release APK filename for update compatibility.

## Download limitations
- Songs must be accessible through the selected, approved **same-origin WASP server**. Cross-origin peers/CDN redirects and restricted media are intentionally not fetched directly to the native store.
- Downloaded playlist batches retain playable successfully downloaded songs; some entries may be skipped if unavailable. The app reports download/skip counts.
- Previously created plaintext files in the old download folder are **not automatically migrated**. Future downloads through the WASP action use the encrypted format. Users can clear legacy files using Local storage.
- Artist biographies are saved only when the server supplies them at download time; offline playback will not fabricate missing biographies.
- Offline songs are preserved when temporary cache is cleared, and have their own explicit deletion option.
- Only download material you are authorized to keep. Android-specific playback and seeking of encrypted files, media notification behavior, and signed upgrade require testing on a physical Android device.

## Compatibility / upgrade
- Package ID remains `online.playy.waspslate` and release asset remains `WASP-Mobile-Slate.apk`.
- Same permanent signing keystore is required to update in place from v0.4.6. User data should be retained during compatible upgrades.
- Android 8.0+ (API 26+), Java 17 build, GitHub Actions signing secrets unchanged.
- No server or database changes. No login is required to browse previously downloaded, authorized local music.

## Checks
- Static source checks, existing Java tests, offline-shell checks, updater tests, WASP APK-identity checks, media-service contract checks, mobile navigation tests and new encrypted-download/offline UI contract checks are included.
- An actual Android Gradle build, secure file playback, and physical offline/screen-off tests **have not** been run in this environment and must be checked by GitHub Actions and on-device.

**GitHub Release title:** `WASP v0.4.7 — Encrypted Offline Music & WASP Theme`
