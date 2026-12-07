# GitHub release

**Title:** `WASP Mobile Slate v0.2.0 — Offline App Shell, Multi-Server & Accounts`

**Description:**

This is a **separate Android application**, not an update to the original WASP server or prior WASP-Android repository. Based on the real WASP **v18.8.0c** mobile frontend.

### New

- Bundled WASP frontend (HTML, JS modules, CSS, player, icons) stored inside the APK; remote servers supply APIs, music, playlists, artwork and login sessions.
- Offline-accessible native WASP Mobile settings, with **General / Servers / Accounts** tabs.
- Unlimited named WASP domains, independent Main and Fallback role assignment, and manual switching.
- Offline banner with Retry and a one-tap Fallback option when the active server cannot be reached.
- Top-right **Server** dropdown in the mobile player replaces the site's **Sign In** entry; displays all configured servers and last-known account identities.
- Native per-domain WASP login, logout, account refresh and original account-settings access via existing server endpoints. No saved passwords.
- New Android package ID `online.playy.waspslate` so it installs alongside the previous WASP Android app.
- Separate GitHub Actions debug APK workflow.

### Compatibility and safeguards

- Designed for WASP server **v18.8.0c** and compatible APIs; no backend changes or database migrations.
- Main is selected at cold start; fallback is manually selectable, not automatic.
- HTTPS first, explicit HTTP opt-in. No invalid TLS bypass. Login requires WASP identity verification.
- WebView cookie sessions follow hostname boundaries, **not port** boundaries. Use different hostnames for independent logins on different ports.
- Android API 26+, SDK 36, Java 17+, baseline AGP 9.5.0/Gradle 9.6.0.

### Validation

- 15 address/security checks and 3 local HTTP-probe tests passed.
- Offline static content/wiring checks passed.
- Bundled WASP and Slate JavaScript syntax checks passed.
- Isolated Chromium mobile server-dropdown DOM check passed.
- **Android SDK build, live multi-server authentication, music playback, lock-screen behavior and physical device testing have not been performed here.** GitHub Actions is supplied but not executed.

### Upgrade

This is an **independent v0.2.0 project**, not a patch to `WASP-Android` or `KNDPZ/WASP`. Create a new repository and build a debug APK through Android Studio or the supplied Action. Do not overwrite your existing Android Studio working tree or server code. Existing WASP servers require **no changes**.
