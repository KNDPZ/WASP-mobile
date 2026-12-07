# WASP v0.4.4 — Restore One-Tap Updates

## Fixed
- Resolved the update path for devices running v0.4.3, which reject letter-suffixed release tags such as `v0.4.3a`.
- Publish this version with a numeric GitHub release tag (`v0.4.4`) and Android version `0.4.4` / version code `9`.
- Prevent future signed releases from using non-numeric version tags that older WASP builds cannot read.

## Preserved
- Launcher/app name **WASP** (renamed in v0.4.3a)
- On-device WASP player, multi-server selection, accounts, Local storage manager, and in-app updates
- `online.playy.waspslate` package ID, signing continuity, and release asset name `WASP-Mobile-Slate.apk`

## Upgrade
- Publish this update using **the same signing key**, without deleting the installed WASP app.
- Open **General settings → Check for updates** on a v0.4.3 install after the signed v0.4.4 release is published.
- Android displays its normal installation approval; saved server settings should remain when signing identity matches.

## Validation
Source-level Java, UI-shell, updater, identity and workflow checks should pass. The GitHub-signed APK and actual on-device update must be verified in GitHub Actions and on an Android device.

**GitHub Release title:** `WASP v0.4.4 — Restore One-Tap Updates`
