# WASP v0.4.20 — Personal Offline Playlist Play Button Fix

- Fixed the missing Play control on **user-created personal playlists** in Android Offline mode.
- Added a dedicated, permanently visible, lime-green Play button anchored at the lower-right of each personal playlist's cover, in both **My Playlists** and **Playlists → Downloaded playlists**.
- The button plays that specific playlist's downloaded tracks in their saved order, without signing in or requesting server content.
- Downloaded server playlists retain their existing Play control. No online app/server changes, music-file changes, or local playlist migration.

**Version:** `0.4.20` (`versionCode 25`) · Android 8.0+ · package `online.playy.waspslate` · signed APK `WASP-Mobile-Slate.apk`.

**GitHub release title:** `WASP v0.4.20 — Personal Offline Playlist Play Button Fix`

**Validation:** Existing standalone and regression tests plus new browser card-position and playback tests. Android release build and actual device testing remain required.
