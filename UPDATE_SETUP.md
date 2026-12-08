# Signed WASP Android updates

App name WASP · Android package `online.playy.waspslate` · v0.4.17 (`versionCode 22`). Signing secrets remain configured in GitHub Actions. The release workflow publishes a signed `WASP-Mobile-Slate.apk` and checks its SHA-256 before making the release visible. Do not reuse a debug APK as an in-app update. Android requires installer confirmation. Check the GitHub Actions signed-release workflow and release asset before testing the update.

For CI-only corrections, the signed-release workflow responds to changes in `tests/**`, avoiding the v0.4.16 deployment-document test mismatch.
