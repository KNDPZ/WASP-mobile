# WASP v0.4.21 — Cloudflare workers.dev Telemetry Ping

**Release title:** `WASP v0.4.21 — Android Installation & Update Telemetry`

**Release description (copy-ready):**

This is a **telemetry-only Android update** based on v0.4.20. It preserves music playback, encrypted offline downloads, playlists, server settings, UI, updater, and package identity.

- Reports the first successful app launch per installation and the first launch after each later higher-version APK installation.
- Sends a minimal POST containing a random per-install UUID, `version_name`, and `version_code` to **`https://playy.kirbydepaz1236834.workers.dev/api/wasp-android/telemetry`** only. No telemetry events are sent to `playy.online`.
- Runs natively in Android (never through the WASP website, WebView JS, or another installed WASP server).
- Successful events are acknowledged and stored locally to prevent repeat pings on normal launches; failures retry on the next launch without blocking playback.
- Redirect following is disabled, so a redirect cannot silently send telemetry to another host.
- No contacts, account credentials, music activity, phone hardware identifier or precise location requested. The Worker hashes the installation UUID before storing it in D1. Internet transport metadata may still be processed by Cloudflare.

**Version:** `0.4.21` (`versionCode 26`); **application ID:** `online.playy.waspslate`; Android 8.0+; signed APK asset: `WASP-Mobile-Slate.apk`.

**Compatibility:** In-place upgrade from a compatible signed v0.4.20 build; uses the same package/signing key; does not clear saved music, settings, or credentials. Requires the Cloudflare Worker POST endpoint, D1 migration and `TELEMETRY_HASH_SECRET` to be configured. v0.4.21 is the first instrumented version and cannot backfill historical downloads/installs.

**Validation:** New telemetry source/protocol contract test, existing regression tests, Worker-format review. A real signed APK build and on-device live POST are not claimed until GitHub Actions and device verification complete.

**Deployment caveat:** Push this version to `KNDPZ/WASP-mobile` main, allow the existing signed-release workflow to build the APK with your existing GitHub signing secrets, then install and open it. Check the read-only public statistics endpoint for an increase; see `TELEMETRY_TEST.md`.
