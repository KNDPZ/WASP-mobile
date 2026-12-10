# WASP Android v0.4.22 — Telemetry Ping Test

## Exact destination

`POST https://playy.kirbydepaz1236834.workers.dev/api/wasp-android/telemetry`

**Never:** `playy.online` or the user-selected music server for telemetry. The Android app's GitHub updater and music servers still use their existing unrelated URLs.

## What is sent

A randomly generated installation UUID stored in Android app-private preferences, the installed `version_name` (0.4.22) and `version_code` (26). No user account, contact, song title, or hardware identifier. The Worker hashes the ID before D1 storage. The underlying HTTPS request necessarily has ordinary network metadata.

## One-time server prerequisites

The live Worker needs the `ANDROID_TELEMETRY` D1 binding and the migration already applied. Verify the Worker secret is configured with a 32+ character random string (do not share it or put it in GitHub):

`npx wrangler secret put TELEMETRY_HASH_SECRET`

The read-only GET endpoint can return 0 correctly even when the POST secret is absent. POST will fail until the secret exists.

## Device test

1. Open `https://playy.kirbydepaz1236834.workers.dev/api/wasp-android/telemetry/stats?period=weekly` and note `total_installs` and `total_successful_updates`.
2. Build/publish a **signed** v0.4.22 APK from the existing GitHub Actions workflow. Download `WASP-Mobile-Slate.apk` from the official release.
3. Install it *over* your existing compatible signed WASP mobile app. **Do not uninstall or clear data**; that would erase your saved offline content and rotate the app identifier. Open WASP with Internet connectivity.
4. If this is the first telemetry-enabled version the installation has run, `total_installs` should rise by 1 within a few seconds of the POST succeeding. An upgrade from v0.4.20 is counted as its initial telemetry registration, not yet an `updated` event. `total_successful_updates` can remain zero.
5. Close/open the same app again: there should be **no increase**. When a future APK with a higher versionCode launches, it should add one update for that installation.
6. Optional on your Windows PC, with ADB enabled: `adb logcat -s WaspTelemetry:I` to see a success message without installation UUID. A warning means it will retry next launch.

If counts remain zero: verify the Worker secret; confirm the Android build contains `WaspTelemetry.java` and the call in `MainActivity`; check phone Internet access, Cloudflare Worker tail logs, and `adb logcat`. Do not submit fabricated installation POSTs just to inflate the public counts.

The public website is read-only for telemetry and does not interrogate Android devices.
