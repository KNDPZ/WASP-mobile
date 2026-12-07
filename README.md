# WASP for Android

**Your WASP music, your servers — online or offline, in one familiar player.**

[**Download the latest signed WASP APK**](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk) · [Releases and changelog](https://github.com/KNDPZ/WASP-mobile/releases)

WASP for Android bundles the familiar WASP frontend, with optional connection to your own music server. Authorized songs can be saved in encrypted app-local storage and played in the same interface while offline.

## What's new in v0.4.12 — download hotfix

- **Fix encrypted music downloads on Android:** eliminates the **"Caller-provided IV not permitted"** failure.
- Uses an Android Keystore-generated AES-GCM initialization vector (IV), then stores the IV with each encrypted block for later playback.
- Preserves the existing encrypted `.wasp` format, Keystore key alias, SHA-256 download integrity, and offline playlists.
- Adds executable encryption regression tests: block roundtrip, random seeking, authenticated metadata, tampering, and backward-readable file layout.
- Focused Android update: no UI or server changes. The v0.4.11 mobile Up Next queue behavior stays intact.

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
- Version: **0.4.12**, code **17**
- Signed release asset: `WASP-Mobile-Slate.apk`
- Minimum Android: Android 8.0 (API 26)
- WASP webapp baseline: v18.8.0c with Android additions

No copyrighted audio is included in this project. Download or stream only music that you are authorized to use. Connect your own WASP server for your personal collection.
