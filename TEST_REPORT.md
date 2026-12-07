# WASP Slate v0.4.0 — Validation

Baseline: v0.3.0 with both CI fixes and the Java lambda compilation hotfix.

Source checks: see `tests/check_offline_shell.py` and `tests/check_updater.py`.
Java URL/server probes/version-order: `bash tests/run-tests.sh`.
JavaScript syntax: `node --check app/src/main/assets/web/{app.js,slate.js}` (run separately per file).
Chromium DOM/server dropdown: `python tests/smoke_browser.py` (Playwright + Chromium).

Known limits: no local Android SDK/Gradle APK build. Live WebView navigation and network requests have not been device-tested. A full Chromium test cannot navigate to the reserved HTTPS origin in this sandbox; the isolated UI test is not a substitute for Android integration. The direct-to-peer/third-party URL restriction may affect federation; verify against the actual connected WASP instance.
