# WASP Android updates — v0.4.4

## Why v0.4.4 instead of v0.4.3b?

The **already-installed v0.4.3** app supports numeric GitHub release tags like `v0.4.4` but throws `Invalid release version` on `v0.4.3a`. The on-device app cannot be patched before it downloads the new release. Publishing v0.4.4 as the latest release allows the installed updater to read the version and then download the signed APK.

## Requirements

- Release tag **`v0.4.4`**, app version name **`0.4.4`**, version code **`9`**.
- Same app ID: **`online.playy.waspslate`**.
- Same permanent Android signing key and four existing GitHub repository signing secrets.
- Same release asset name: **`WASP-Mobile-Slate.apk`** plus its SHA-256 checksum.
- Public GitHub Releases feed at **`KNDPZ/WASP-mobile`**.
- The GitHub workflow must finish publishing the signed APK before the phone can discover it.

## Deploy

Follow `DEPLOY_POWERSHELL.md` from your archived ZIP in `D:\Project\WASP mobile 2\v.0.4.4`.

After publication, use **General settings → Check for updates → Update now** in v0.4.3. Android will ask for approval to install the APK. Avoid uninstalling the app: in-place updates preserve local settings when package ID and signing certificate match.

## Important

- **Do not alter** v0.4.3a to pretend its APK is v0.4.4 or rename its GitHub tag; its embedded version remains 0.4.3a.
- The workflow now rejects future letter-suffixed tag versions.
- For future feature releases use numeric versions such as **v0.4.5**, **v0.4.6** and so on.
- Play Store-distributed builds would need Google Play In-App Updates rather than the GitHub sideload updater.
