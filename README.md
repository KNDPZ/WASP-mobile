# WASP for Android

WASP's familiar dark-and-lime music interface for Android, with private encrypted offline music, a multi-server switcher, and playback controls. This is the independent WASP app, not the Android Studio example project.

**[Download the latest signed WASP APK](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk)** · [GitHub Releases](https://github.com/KNDPZ/WASP-mobile/releases)

## What's new in v0.4.15

- Atomic duplicate-download prevention (double taps cannot queue a second active job).
- Immediate cancellation for queued downloads and deep-red canceled-job history.
- Saved playlist artwork and visible offline playlist Play controls.
- Micro-SD badges across all offline songs and artists.
- Safer Android system Back navigation between local and online sources.

Read `RELEASE_NOTES.md` for detailed changes and cover-download compatibility.

## Requirements & safety
Android 8.0+; connect a WASP server to stream and save music. Offline mode uses only already-downloaded encrypted files. Download music only when authorized. The installed APK contains the WASP interface, not a bundled music catalogue.

## Updates
Settings → App updates checks published signed GitHub Releases. Android confirms each APK installation. Permanent signing credentials and the Android package ID remain unchanged to support in-place updates.

## Release files
- `DEPLOY_POWERSHELL.md`: commands for GitHub checkout on Windows PowerShell 5.1.
- `TEST_REPORT.md`: local validations and remaining device tests.
- `UPDATE_SETUP.md`: update and signing prerequisites.
