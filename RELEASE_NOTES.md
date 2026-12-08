# WASP v0.4.15 — Download Reliability & Offline Playlist Polish

## Fixes
- **One download job per active request.** Rapid double taps on a track, playlist or artist download now return the same active job token instead of queuing duplicates. Cancellation of a waiting job is immediate.
- **Canceled jobs** remain in Downloading history with a deep muted red card until **Clear finished jobs** is used. Completed encrypted songs are preserved.
- **Playlist cover artwork** is cached separately from song artwork when its image is accessible on the selected WASP origin. Offline mode serves the saved cover without network access; unavailable/missing covers use the existing song-cover mosaic.
- **Downloaded playlist cards** show the same lower-right Play control as online playlists, including touch-only WebViews.
- **Local icon consistency.** Offline mode uses the supplied micro-SD-card icon for song, artist and home/artist-page storage indicators. No server/peer storage badges are shown for local-only music.
- **Android Back history guard.** Repeated phone Back taps cannot navigate into a previous server's WebView history while using Offline mode; navigation stays inside the selected source instead of surfacing a raw `Network disabled in offline Slate` response.

## Compatibility and limits
- Version **0.4.15**, Android version code **20**; application ID `online.playy.waspslate`, display name **WASP**; release APK `WASP-Mobile-Slate.apk`.
- No changes to existing encryption keys or `.wasp` audio format; no server, webapp, D1, or database migration.
- **Playlist cover limitation:** Only same-origin accessible image URLs are cached; cross-origin peer/third-party artwork uses the existing cover mosaic. Already-downloaded playlists acquire their original artwork when downloaded again from a supported source; existing encrypted tracks are reused.
- Jobs remain in-process and do not resume automatically after the app is killed. Signed GitHub Actions build and real-device tests are still required.

**GitHub Release title:** `WASP v0.4.15 — Duplicate Download Fix, Offline Playlist Art & Navigation`
