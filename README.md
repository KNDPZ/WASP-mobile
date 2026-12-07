# WASP v0.4.3a — App Name Update

This is the independent WASP Android app (formerly displayed as **WASP Slate**). The Android app label, onboarding title, offline banner, settings labels and update dialogs now display **WASP**.

## Compatibility
- Existing application ID **`online.playy.waspslate`** is deliberately unchanged: it must remain stable to support in-place Android updates and preserve server/account settings.
- GitHub release APK asset filename **`WASP-Mobile-Slate.apk`** is unchanged for compatibility with older installed updaters. It is a technical filename, not the Android app's visible name.
- Version name **0.4.3a** / version code **8**, signed with the existing permanent key.
- Supports alphabetic hotfix tags such as `v0.4.3a` and correctly considers them newer than `v0.4.3`.
- All previously introduced local storage, offline shell, server registry, account sessions and update features are retained. No new facelift/design is part of this release.

## Deployment
Read `DEPLOY_POWERSHELL.md` for the exact commands for your `D:\Project\WASP mobile 2\v.0.4.3a` archive folder.
