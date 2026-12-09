# WASP v0.4.19 — Offline Playlist UI Fixes

- The **Public playlist** checkbox is no longer shown in Offline mode. Personal offline playlists remain private to the phone, with no account or publishing involved.
- Personal offline playlist tiles now display the same lower-right **Play** button as downloaded server playlists, including on touch-screen Android devices.
- The button plays the selected playlist through WASP's existing player and queue without changing its track order.
- The same Play affordance remains visible in **My Playlists** and **Playlists → Downloaded playlists** in Offline mode.
- Online playlist visibility controls remain unchanged. Existing encrypted downloaded songs, personal and server playlists, account settings and signing configuration are preserved.

**Version:** `0.4.19` (`versionCode 24`) · Android 8.0+ · package `online.playy.waspslate` · signed APK `WASP-Mobile-Slate.apk`.

**GitHub release title:** `WASP v0.4.19 — Offline Playlist UI Fixes`

**Validation:** Local regression and browser CSS checks; Android CI release build and real-phone playback tests remain required.
