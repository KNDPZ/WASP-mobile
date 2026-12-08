# WASP v0.4.17 — Lock-Screen Navigation & Offline Artwork Fix

This Android-only maintenance update fixes two problems reported after opening lyrics and Up Next from Android lock-screen media controls.

## Fixes
- **Lock-screen lyrics and Up Next navigation:** Notification taps now open the existing Android Playing page and its Lyrics or Up Next section, rather than opening the legacy desktop player panel. Leaving Playing for Home, Playlists, Settings or another page dismisses the expanded content normally.
- **Back navigation:** Native and in-app Back dismisses the Playing subpanel or the Playing page without trapping navigation behind an old full-screen lyrics/queue overlay.
- **Offline lock-screen album artwork:** The Android MediaSession now uses existing locally cached cover images for downloaded music. No network connection is needed for those images. Online album artwork still uses the registered server origin.
- **Regression checks:** Added a local artwork URL/path guard and test for notification navigation; kept the corrected v0.4.16 CI test and signed-release test-trigger behavior.

## Compatibility and limitations
- Android version **0.4.17**, `versionCode 22`, package `online.playy.waspslate`, display name **WASP**; release asset `WASP-Mobile-Slate.apk`.
- In-place update from a compatible signed v0.4.16 APK. No database migration, signing-key change, server change, or encrypted song-format change is required.
- Offline lock-screen art requires the song to have an existing cached cover image. If no local cover was saved, Android may show a placeholder.
- Android 8.0 or later. GitHub Actions still needs to build and sign the release; physical-phone notification and offline-art behavior remain to be verified.

**GitHub Release title:** `WASP v0.4.17 — Lock-Screen Navigation & Offline Artwork Fix`
