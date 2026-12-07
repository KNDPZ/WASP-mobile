# WASP v0.4.3a — Application Name Update

## What's changed
- Renamed the Android launcher/display name from **WASP Slate** to **WASP**.
- Updated user-facing native settings, onboarding, update dialogs, offline interface labels and server selection heading to show **WASP**.
- Incremented Android version to **0.4.3a** (version code **8**).
- Updated GitHub signed release validation and Android version comparison to support the `v0.4.3a` hotfix tag.

## Unchanged
- Application package ID: `online.playy.waspslate` (needed for in-place updates)
- Release asset: `WASP-Mobile-Slate.apk` (needed for existing in-app updaters)
- Signing key, all WASP server data, locally bundled frontend, offline mode, multi-server settings, accounts, downloads and local storage management
- No interface overhaul/facelift in this build; that is planned separately.

## Compatibility and deployment
Push the source using the included PowerShell helper. Use the existing permanent signing secrets to build a signed APK. A build with a different signing certificate cannot update an existing signed installation.

**GitHub Release title:** `WASP v0.4.3a — Application Name Update`
