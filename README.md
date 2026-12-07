# WASP for Android

**Your WASP music, your servers — online or offline, in one familiar player.**

[**Download the latest signed WASP APK**](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk) · [Releases and changelog](https://github.com/KNDPZ/WASP-mobile/releases)

WASP for Android bundles the familiar WASP frontend, with optional connection to your own music server. Authorized songs can be saved in encrypted app-local storage and played in the same interface while offline.

## What's new in v0.4.11

- **Full Up Next queue:** show previously played entries, the currently playing song, and all remaining tracks in their original order.
- **Current position stays visible:** the current row is highlighted using the WASP theme; the panel scrolls near it when opened.
- **Stable queue:** songs do not rotate to the top when playback advances. Earlier songs stay in the list; selecting a song respects its original queue slot, including duplicate song entries.
- **Mobile only:** the Android app's bundled WASP frontend is updated. The hosted WASP webapp is untouched.

## Core features

- Six-item mobile navigation: Home, Playing, Recently Listened, Playlists, Menu, Settings
- Full Playing screen with playback, shuffle, repeat, lyrics, Up Next, song radio, track metadata and artwork
- Dismissible compact player with persistent playback when browsing
- Server selection, a recommended own-server setup, and optional testing presets
- AES-GCM encrypted music downloads and unified online/offline browsing
- Downloaded playlists and locally cached artist information
- Lock-screen and Quick Settings media controls through Android MediaSession, where supported
- Signed APK updates downloaded from GitHub Releases, with installation confirmation and cache cleanup

## Install and update

Open [the newest release](https://github.com/KNDPZ/WASP-mobile/releases/latest) or use the **Download APK** link at the top. Install the signed APK using Android's package installer. To update, use **Settings → App updates → Check for updates**. If Android reports a signature mismatch, the installed app is signed with a different certificate; back up any app-local music and settings before considering a replacement.

- Android package: `online.playy.waspslate`
- Display name: **WASP**
- Version: **0.4.11**, code **16**
- Signed release asset: `WASP-Mobile-Slate.apk`
- Minimum Android: Android 8.0 (API 26)
- WASP webapp baseline: v18.8.0c with Android additions

No copyrighted audio is included in this project. Download or stream only music that you are authorized to use. Connect your own WASP server for your personal collection.
