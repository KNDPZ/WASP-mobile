# WASP for Android

**Your WASP music, your servers — online or offline, in one familiar player.**

[**Download the latest signed WASP APK**](https://github.com/KNDPZ/WASP-mobile/releases/latest/download/WASP-Mobile-Slate.apk) · [Releases and changelog](https://github.com/KNDPZ/WASP-mobile/releases)

WASP for Android packages the original WASP music interface on your phone. Connect to your own WASP server to stream and download authorized music. Switch to **Offline mode** to browse and play the songs and playlists you've already downloaded, without requesting any WASP server.

## What's new in v0.4.8

**One interface, two music sources.** The app no longer opens a different-looking standalone downloaded-music player. The same WASP Home, Now Playing, artist views, playlists, search and bottom navigation are used in both modes. Only the source of songs and artwork changes.

- **Server menu:** all saved servers plus a matching **Offline mode** entry; the selected source is clearly marked.
- **Offline mode:** WASP's on-device catalogue adapter exposes authorized downloaded songs, downloaded playlists and cached biographies to the bundled WASP UI. Network requests for browsing offline content are blocked.
- **General settings → Downloaded songs:** a separate management page listing saved songs and allowing individual deletion, without switching your music source.
- **Downloaded playlists:** saved playlists are browsable and playable through WASP's existing `/#playlists/downloaded` route and familiar playlist cards.
- **Persistent selection:** if you choose Offline mode, WASP remembers it on next launch; it won't silently reconnect to a previous main server for browsing.
- **WASP styling:** the same existing dark, lime-accented WASP controls are used online and offline.

## Features

| Connected server | Offline mode |
|---|---|
| Your WASP music server and configured peers | Only tracks stored on this phone |
| Normal WASP interface and navigation | Same interface and navigation |
| Server account login and playlists | Local encrypted downloads and saved playlist metadata |
| Stream and download permitted tracks | Play encrypted local audio through WASP's on-device decoder |
| Artist details from your server | Saved artist biography when available at download time |

Downloaded audio is kept in private `.wasp` encrypted blocks (AES-256-GCM using the Android Keystore); SHA-256 provides integrity information. This is local at-rest protection, **not DRM**. Server music is not included in the APK.

## First use

Install the signed APK on Android 8+; choose your own WASP server, or opt into the example public server with the displayed disclaimer. Use **Set up later** to inspect the bundled player before selecting a server. Download permitted songs or playlists, then open the top-right source selector and choose **Offline mode**.

## Build and releases

Android package name: `online.playy.waspslate` (retained for upgrade compatibility). The signed APK asset is still named `WASP-Mobile-Slate.apk`, and releases are published from GitHub Actions using the same permanent signing key.

This is the independent WASP Android project, not the Android Studio reference application. For the v0.4.8 local build workflow see `DEPLOY_POWERSHELL.md`. The embedded frontend is WASP v18.8.0c.

**License, legal compliance and music rights:** only stream or download recordings you are authorized to access. Neither a public catalogue nor any music rights are provided by this APK.
