# WASP v0.4.21 — Telemetry-only update validation

Baseline: user library `WASP-v0.4.20-source.zip` (versionCode 25) with unchanged signed-release process and bundled WASP frontend.

Tested: Java-source telemetry client, endpoint hardcoding, payload and ack fields, local version-based dedup, no redirect following, Worker API schema match, existing regression tests and ZIP integrity.

Not tested: Android SDK build (not available in this environment), signed APK generation, live Android POST to your account, actual phone installation. Verify using GitHub Actions signed release and the live Worker statistics endpoint.
