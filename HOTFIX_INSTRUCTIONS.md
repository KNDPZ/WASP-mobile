# WASP v0.4.21 — Telemetry-only Android update

The Android app now sends a one-time native HTTPS POST when a new installation/version first opens, directly to the Cloudflare workers.dev Worker. This does not change the on-device web player or stored music. See TELEMETRY_TEST.md.
