# WASP v0.4.4 — Restore One-Tap Updates

The installed **WASP v0.4.3** app cannot parse a GitHub tag containing a letter suffix, such as `v0.4.3a`. When that tag is the latest release, **Check for updates** fails with `Invalid release version: v0.4.3a`.

This version contains **the same WASP branding and app features as v0.4.3a** but uses the numeric version `0.4.4` so that users on v0.4.3 can discover it through the normal updater.

## Changes
- Android app version: **0.4.4**, version code **9** (higher than v0.4.3 and v0.4.3a)
- Application launcher name remains **WASP**
- Internal package ID remains `online.playy.waspslate` for existing installations
- GitHub workflow now **rejects future letter-suffix release versions** to preserve compatibility with existing apps
- In-app updater in this new build retains support for previously created suffix versions when comparing versions
- Retains General Settings, Local storage manager, multi-server configuration, accounts, offline-installed WASP shell and signed-update verification
- Does not change WASP server, database, music library or Docker installations

## Important compatibility
- The already-installed v0.4.3 app cannot be changed remotely. Publish **v0.4.4 as the latest release** so its existing updater sees a numeric tag.
- Do not rename the existing v0.4.3a tag or attach mismatching APKs to it.
- Use your existing four GitHub Actions signing secrets; **do not generate another signing key**.
- Preserve GitHub asset name `WASP-Mobile-Slate.apk` to match existing installed updaters, even though the launcher name is now WASP.
- After the signed release is published, use **General settings → Check for updates → Update now** on the phone.

## Deployment
See `DEPLOY_POWERSHELL.md` for commands targeting `D:\Project\WASP mobile 2\v.0.4.4`.
