# WASP Mobile Slate v0.4.3 — Local Storage Manager

This is **WASP Slate** (`online.playy.waspslate`), the separate Android app that bundles the WASP frontend locally and connects only to user-added WASP servers. It is **not** the Android Studio reference app.

## What changed in v0.4.3
- Added a new **Local storage** section in **General settings**.
- Added a **Manage** page that reports device-side storage used by:
  - **App data**
  - **Cache**
  - **Downloaded tracks**
- Added **clear** actions for each storage section.
- Downloaded tracks are now stored in an app-managed folder so Slate can report and clear them directly.
- Kept the installed version indicator below **Check for updates**.

## Main behavior
- **Set up later** keeps Slate usable offline with the bundled WASP shell and no server configured.
- Music, playlists, artwork, sessions and accounts come only from the user's registered WASP servers.
- No default server or bundled music catalogue is shipped.
- Signed APK updates continue to come from the GitHub Releases flow.

## Build / release
- Android app ID: `online.playy.waspslate`
- Version: `0.4.3`
- Version code: `7`
- Min SDK: `26`
- Target SDK: `36`
- Java: `17`

## Apply on your PC
Use `APPLY-TO-GITHUB.ps1` from this package. It copies this source tree into your Git checkout safely and then prints the Git commands you should review and run manually.
