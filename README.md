# WASP for Android

**Your WASP music, your servers — online or offline, in one familiar player.**

[**Download the latest signed WASP APK**](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk) · [Releases and changelog](https://github.com/KNDPZ/WASP-mobile/releases)

WASP for Android bundles the familiar WASP frontend, with optional connection to your own music server. Authorized songs can be saved in encrypted app-local storage and played in the same interface while offline.

## What's new in v0.4.10

- A more balanced **floating track-control bar** with **Up Next**, **Add to playlist**, and **Close** aligned at the top right.
- **Up Next** opens the queue inside the complete Playing view, instead of creating an unrelated pop-up.
- The Download action remains on **Playing**, but is removed from the compact floating control.
- The instant-radio button now uses the provided radio artwork and inherits WASP's theme color.
- The six-button bottom navigator displays the supplied **vinyl.gif animation** when a song is *actively playing*, and the existing icon while paused, ended, or when no song is loaded.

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
- Version: **0.4.10**, code **15**
- Signed release asset: `WASP-Mobile-Slate.apk`
- Minimum Android: Android 8.0 (API 26)
- WASP webapp baseline: v18.8.0c with Android additions

No copyrighted audio is included in this project. Download or stream only music that you are authorized to use. Connect your own WASP server for your personal collection.
