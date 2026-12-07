<div align="center">

# 🎵 WASP for Android

**Your music. Your server. Your pocket.**

A lightweight Android companion for your own WASP music server, featuring an on-device interface, six-button mobile navigation, dedicated Now Playing view, multi-server management, and Android media controls.

[![Latest release](https://img.shields.io/github/v/release/KNDPZ/WASP-mobile?style=flat-square&label=Latest%20APK)](https://github.com/KNDPZ/WASP-mobile/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Self-hosted](https://img.shields.io/badge/Music-self--hosted-CEF378?style=flat-square)

### [⬇️ Download the latest WASP APK](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk)

[All releases](https://github.com/KNDPZ/WASP-mobile/releases) · [Report a problem](https://github.com/KNDPZ/WASP-mobile/issues) · [WASP server project](https://github.com/KNDPZ/WASP)

</div>

---

## What is WASP for Android?

**WASP** is a standalone Android app for the WASP music ecosystem. It installs the player interface **on your device**. You provide the WASP server URL that holds your songs, playlists, account, artwork, and media streams. The app does **not** include a public music catalogue or secretly connect to a default server.

| Feature | What you get |
|---|---|
| 📱 **On-device player interface** | Browse the bundled WASP shell, even before configuring a server |
| 🧭 **Six-button mobile navigation** | Home, Playing, Recently Listened, Playlists, Menu, and Settings |
| 🎵 **Now Playing** | Artwork, artist details, star rating, album/year/genre/source, seek, queue, and expandable lyrics |
| 🌐 **Multiple servers** | Add your own Main, Fallback, and additional WASP instances |
| 🔐 **Separate accounts** | Sign into each server; switch or sign out independently |
| 🎛️ **System playback controls** | Play/pause, previous/next, and progress in Android's media notification, lock screen, and Quick Settings, where supported |
| 📝 **Lyrics and Up Next previews** | Request expandable notifications from the media controls; availability and lock-screen visibility depend on Android and your notification settings |
| 💾 **Local storage manager** | See app data, cache, downloaded tracks; clear each on demand |
| ⬆️ **Signed self-updates** | Check GitHub Releases, verify APK SHA-256, and confirm installation using Android's installer |
| 🧹 **Update cleanup** | Removes successfully installed update APKs from the app's cache |

> **Offline interface ≠ offline server music.** The app's navigation and settings are installed locally, but streaming, artwork, lyrics, playlists, and user accounts need the WASP server. Tracks downloaded explicitly to the phone are managed separately.

## Install in three steps

1. **[Download the signed APK](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk).** The historical release filename remains `WASP-Mobile-Slate.apk` so older installations can update correctly. The home-screen app name is simply **WASP**.
2. Open the file on your Android phone and approve the Android installer prompts. You may need to allow your browser/file manager to install apps from this source.
3. Launch WASP. Add your WASP server URL, or choose **Set up later** to explore the empty offline interface.

To update an installed compatible version, open **General settings → Check for updates**. Keep the same Android application ID and signing key for in-place updates.

## New in v0.4.6

The old mobile bottom player bar has been replaced by a permanent **six-button navigation bar**. Tap **Playing** for a full-screen view of the active track, cover artwork, information and playback controls. Tap the artist-information icon on the artwork for server-provided biography text; expand the lyrics panel when the server has lyrics, or open **Up Next** to inspect the queue. The displayed Download icon is intentionally inactive in this first overhaul.

This redesign does **not** create a second audio player. The existing WASP playback engine and native Android media controls continue playing when you switch between Home, Playing, Recently Listened, Playlists, Menu, and Settings.

## Android playback and privacy

While music is playing, WASP publishes a native Android **MediaSession** with previous, play/pause, next, and seek support. Android decides exactly where and how to display its media controls across different devices and OS versions. The underlying audio continues to come from the selected WASP server via the bundled player.

**Lyrics** and **Up Next** can be requested from the media notification as **separate expandable previews**; they are not guaranteed to appear as dropdowns inside Android's own media panel. A phone may require notification permission, and OEM lock-screen privacy settings can hide their contents. An explicit setting in WASP controls whether these preview notifications may show their details on the lock screen. Lyrics are sourced from the configured WASP server, not bundled in the APK.

## Requirements

- Android **8.0 (API 26)** or newer
- A WASP server you control or have permission to access, for online music features
- Internet/LAN connection to that server for streaming, metadata, and lyrics
- Optional notification permission for expandable lyrics/queue previews on Android 13+

**Security:** The app does not store your WASP password. HTTP endpoints require an explicit warning/opt-in. Releases must be signed with the project's permanent signing key; Android still asks for permission before installing updates.

## Developers

The source uses Java 17, Android Gradle Plugin, and the `online.playy.waspslate` package ID (retained for upgrade continuity). The user-facing app name is **WASP**.

```powershell
# Open this repository folder in PowerShell:
.\gradlew.bat assembleDebug
```

Installable debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

The official signed release is created by the GitHub Actions workflow **Publish signed WASP Slate update**. Required repository secrets: `WASP_KEYSTORE_BASE64`, `WASP_KEYSTORE_PASSWORD`, `WASP_KEY_ALIAS`, and `WASP_KEY_PASSWORD`. Never commit a keystore, Base64 secret, or signing password. Debug APKs are not eligible for signed in-place release updates.

For reproducible source changes, run `bash tests/run-tests.sh`, `python tests/check_updater.py`, `python tests/check_offline_shell.py`, `python tests/check_slate_identity.py`, and `python tests/check_mobile_navigation.py` in the repository before committing.

## Support development

WASP is an independent project. If you find it useful, you can [support WASP development](https://buymeacoffee.com/kndpz).

---

<sub>WASP for Android is a client, not a hosted music library. Only stream or download content you are authorized to access.</sub>
