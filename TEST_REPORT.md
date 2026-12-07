# WASP Mobile Slate v0.2.0 · Test report

**Source:** WASP v18.8.0c complete public frontend and WASP Android v0.1.0 Java/Gradle baseline. New Android package `online.playy.waspslate`.

## Completed in this environment

- Java address normalization/navigation/security: **15 passed**.
- Local HTTP server detection, unrecognized server, cross-origin redirect: **3 passed**.
- Static bundle/wiring checks: **passed** (bundled player, source version, settings tile, native URL callback, multi-server dropdown, local static interception, no server backend).
- `node --check` on `app.js` and `slate.js`: **passed**.
- Isolated Chromium DOM test on server dropdown at 393px: **passed**. Opened dropdown, rendered Main and Fallback entries, closed dropdown.

## Not executed here

- Android Gradle compilation or a device/emulator install (Android SDK not present).
- Complete WASP frontend page integration through Android WebView (sandboxed Chromium cannot open HTTP pages, local or otherwise).
- Live `/api/login`, `/api/me`, `/api/logout`, playlist streaming, peer relay playback or cookies across multiple domains.
- Audio playback with Android in background or lock screen.
- GitHub Actions CI run or signed Google Play release.

## Manual QA checklist for first APK

1. Start with airplane mode on. Verify the native welcome/settings screens appear without network.
2. Add two domains (Main and Fallback), plus an Additional server; relaunch and verify Main is selected.
3. Connect to Main, use the upper-right Server menu, change to Fallback and back.
4. Log in as regular user on Main and as admin on a different hostname; ensure roles and sessions survive switching.
5. Log out on only one host and verify the other host remains signed in.
6. Verify browser WASP album art, playback, queue, navigation, request flow and existing mobile player arrows.
7. Disconnect network, check offline status and manual fallback, reconnect and retry.
8. Verify invalid TLS fails, HTTP requires explicit opt-in, and non-WASP server identity cannot receive credentials from the native login form.
9. Run all offline tests and the GitHub Action on the new repository.
