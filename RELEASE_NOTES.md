# WASP Android v0.4.23 — Hourly Presence & Installation Telemetry

## Release title
WASP v0.4.23 — Hourly Presence & Version Adoption

## What's new
- WASP submits a lightweight, anonymous installation/version/presence event to the fixed Cloudflare `workers.dev` telemetry endpoint on first launch and after a version upgrade.
- Network-connected **WorkManager hourly periodic check-in** keeps a registered installation's last-seen timestamp and version current. Android chooses the actual run time and may defer work for battery restrictions, offline periods, or Doze. The app never forces the phone awake.
- Every same-version check-in reuses the original random app-private installation ID and **does not add a new installation or update event**. Upgrading a version updates that same installation ID.
- Telemetry runs on background threads, outside WebView/music playback and UI, with short HTTP timeouts. It never reads music, playlists, identity details, or hardware IDs.
- Keeps the v0.4.22 full-width icon-only Share button under **Back to WASP**, the in-app updater, encrypted downloads, playlists, and existing audio controls.
- No extra permissions beyond the existing INTERNET and ACCESS_NETWORK_STATE permissions. Uses Jetpack WorkManager 2.12.0.

## Release compatibility
- Version name: `0.4.23`, version code: `28`, package: `online.playy.waspslate`.
- Same release-signing key required. Install over existing signed WASP v0.4.22 to retain downloads, installation UUID, accounts, and preferences. Do not uninstall.
- **Deploy Cloudflare website/Worker update and apply additive D1 migration `0002_wasp_android_presence.sql` first.** An earlier Worker would acknowledge a same-version check-in but not record its presence; a newer Worker without its migration may return HTTP 503.
- The v0.4.23 release requires the existing private `TELEMETRY_HASH_SECRET` to remain unchanged.

## Verification
- `python tests/check_android_telemetry_0421.py` compiles telemetry Java + scheduled Worker against interface stubs and checks the network-only endpoint and dedup contract.
- Local source checks passed. Full Android SDK build and actual phone/background-hour behavior require GitHub Actions + a physical-phone test after deployment.

## Notes
- No automatic uninstall reporting is possible; last-seen time can only indicate recent reports.
- WorkManager scheduling is approximate, not an exact hourly guarantee; force-stopped apps are not awakened for reporting.
