# WASP Android v0.4.14 release

Use `publish-signed-release.yml` with the same four WASP_* permanent signing secrets. Keep the artifact filename `WASP-Mobile-Slate.apk` and Android app ID `online.playy.waspslate`. This source uses versionName 0.4.14 and versionCode 19; no server migration is necessary.

The app preserves the encrypted download queue from v0.4.13 and adds local-storage icon priority, playlist deletion, and reverse sorting. An interrupted download batch is not persisted for automatic restart.
