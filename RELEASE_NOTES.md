# WASP v0.4.14 — Local Music Indicators & Downloaded Playlist Management

## Android changes
- Shows the supplied micro-SD card icon instead of local-server/peer location icons when a song is already available in encrypted storage on the phone, in online and offline music views.
- Downloaded songs → Playlists: adds a red playlist-level trash button. Deleting a downloaded playlist also removes encrypted track files exclusive to that playlist, while preserving files referenced by other downloaded playlists. No remote WASP playlist or server audio is altered.
- Downloaded songs: adds the supplied up/down-arrow button beside the sort tabs. Songs and Artists reverse alphabetical ordering; Size reverses smallest-to-largest into largest-to-smallest; Playlists reverses playlist-name order only while preserving the stored order of songs within each playlist.
- Retains all v0.4.13 encrypted downloading, progress UI, floating notices, Android audio service, offline/online UI, and original WASP dark/lime theme.

## Release and compatibility
- Version `0.4.14`, version code `19`, package ID `online.playy.waspslate`, signed APK `WASP-Mobile-Slate.apk`.
- In-place signed upgrade; no WASP server change, database migration, or download encryption-key reset.
- Offline files remain app-private AES-GCM-encrypted `.wasp` files. Playlist deletion is destructive for exclusive local files and requires confirmation.
- GitHub Actions must build and sign the APK; real-device deletion, playback and icon display still require validation.

**GitHub Release title:** `WASP v0.4.14 — Offline Storage Icons, Playlist Deletion & Reverse Sorting`
