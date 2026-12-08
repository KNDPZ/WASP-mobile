# WASP for Android

WASP's original dark/lime music interface, with encrypted local song downloads, multiple server sources, Offline mode, and system media controls. This is the independent WASP Android app, not the Android Studio reference project.

**[Download the latest signed WASP APK](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk)** · [All releases](https://github.com/KNDPZ/WASP-mobile/releases)

## v0.4.14 additions

- Track, playlist and full-artist encrypted download jobs with native progress notifications
- Downloading queue under General Settings (cancel, progress and completed results)
- Floating download-status notice that can be dismissed without canceling downloads
- Progress rings on Playing and artist download controls, plus playlist progress bars
- Downloaded songs manager: compact rows, individual delete, alphabetical Songs/Artists/Playlists and ascending Size sorts

See `RELEASE_NOTES.md` and `DEPLOY_POWERSHELL.md` for details.

## Requirements
Android 8.0+; WASP server for streaming and fresh downloads. Offline mode uses previously saved encrypted tracks. The app ID and release signing identity are unchanged.

## Updating
The app checks the official GitHub release channel in General Settings → App updates. Android asks you to confirm APK installation. Keep the permanent signing key unchanged for in-place updates.

## Privacy and download limitations
Music stays on the user's selected server unless they explicitly download it. Downloaded audio is stored in app-private encrypted files; the app checks integrity, and retains artist metadata when available. Download jobs are active only while the app process is running; they do not automatically resume after the app is killed. Only use downloads for music you are authorized to access.

## v0.4.14 improvements
- Downloaded tracks display the micro-SD card location indicator across WASP views.
- Downloaded playlist headings have a red delete action that removes the playlist and its exclusive local tracks.
- Downloaded songs sorting includes the supplied reverse-order toggle, without changing song order inside playlists.
