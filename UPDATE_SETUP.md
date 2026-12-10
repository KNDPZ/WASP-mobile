# v0.4.23 compatibility
Deploy `playy` Worker migration 0002 and new stats/POST handler before installing v0.4.23 on phones.

Version name `0.4.23`; version code `28`; package `online.playy.waspslate`. Signed in-place upgrade from v0.4.22 retains app-private installation identity and music downloads. New WorkManager network-only scheduled job submits a lightweight report around every hour (Android can delay work). The initial report after a new APK is installed occurs on app launch. No listening activity or phone hardware identifiers are collected.

Use `DEPLOY_POWERSHELL.md` for Windows commands. Existing telemetry HMAC secret must be retained.
