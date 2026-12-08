# WASP v0.4.13 — Download Queue & Live Progress

## Android changes
- Native encrypted-download queue with ongoing jobs, completed/failed/canceled status, actual bytes received, and per-file progress when the server supplies Content-Length.
- General Settings → Local storage → **Downloading**: persistent entry to the in-session queue with status bars, cancellation and clear-finished action. Previously completed tracks are retained if a multi-track job is stopped.
- A dismissible, tappable floating download notification within the WASP mobile web UI. Tapping opens Downloading; closing dismisses only the notice, not the download.
- Playing: animated counterclockwise circular download progress around the track-download icon.
- Playlist: progress bar under the Download playlist button while its batch is running.
- Artist: Android-only circular download button adjacent to Radio; queues all available same-origin artist tracks and shows a circular download progress ring.
- Downloaded songs: compact rows, red trash icon with delete confirmation, and alphabetical Songs/Artists/Playlists sorting; Size sorts ascending.
- Original WASP dark/lime theme retained, encrypted `.wasp` audio and Android Keystore IV fix retained.

## Compatibility and limits
- Same signed Android package ID `online.playy.waspslate`, versionName 0.4.13, versionCode 18.
- Download jobs run while the app process remains alive; unfinished jobs are not automatically resumed after a force-stop, crash or phone restart. Completed encrypted files remain in the device catalogue.
- Percentage for the current file requires Content-Length from the server; unknown-size downloads show bytes received and a batch-item count.
- Downloads still require same-origin WASP audio; external or cross-origin peer redirects are not automatically fetched.
- This is a mobile-only update; no WASP webapp/server changes are required.

**Release title:** WASP v0.4.13 — Download Queue, Progress & Download Management
