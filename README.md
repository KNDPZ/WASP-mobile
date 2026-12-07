# WASP Mobile Slate · v0.3.0

**Independent Android project** built from the actual **WASP v18.8.0c** mobile frontend, with no WASP backend bundled. It does not replace `KNDPZ/WASP` or the previous Android Studio `WASP-Android` repository.

**NEW v0.3.0: In-app updates.** The app checks a public GitHub Releases feed for newer signed app versions, downloads updates inside the app with a progress bar, verifies the SHA-256 digest and hands the verified APK to the Android installer. Users do not need to manually download APK files each time. **Read `UPDATE_SETUP.md` before publishing**: public release access, stable signing credentials and Android confirmation are mandatory.

## Concept: app installed, content remains on servers

WASP's `index.html`, `app.js`, `style.css`, icons, modules, mobile menu and player are **installed inside the APK**. The Android `WebView` opens the selected origin and intercepts *only* the known static WASP files, supplying the bundled version from Android assets. That leaves the usual **same-origin** WASP API (`/api/...`), generated cover art (`/art/...`), media streams, uploads, playlists, session cookies and federation requests on the real network.

The app opens its server/settings/account-management pages when offline. The bundled WASP frontend can appear without a reachable server; **music, live lists, session verification, lyrics, server settings and streams still require a reachable server**. This is *not* a downloaded/offline-music player. There is no built-in public catalogue or default domain.

### Why this architecture?

A local `file://` or independent `appassets.androidplatform.net` origin could make credentialed requests to WASP subject to browser CORS restrictions. Serving the **APK's static assets only** under the selected server's actual origin preserves existing WASP API paths, account cookies and streaming logic. The Java WebView interceptor never handles POST bodies, passwords or media data. Backend code, database migrations, Docker and music files are not part of this Android repo.

## Requested features

- **Multiple addresses:** Save unlimited named `https://domain` or explicit opt-in legacy `http://IP:port` WASP servers. Duplicate URLs are refused. Main and Fallback can be changed; additional entries are unrestricted.
- **Main default:** The Main server is selected when the app is opened afresh. Manual changes apply to the current use session; on the next app start the Main server is selected again.
- **Fallback:** When the active server is unreachable, an offline banner offers **Retry** and **Fallback** (if one is set). Fallback is **one-tap, not automatic**, to avoid silently changing account/server context.
- **Server switcher:** On the *bundled mobile web player*, the upper-right **Sign In** entry is hidden and replaced with **Server ▾**. The dropdown lists configured Main, Fallback and additional domains; a tap switches without deleting other accounts. The previous player stops on an intentional server switch.
- **Mobile Settings:** The WASP mobile hamburger's Settings entry opens Android-native **Mobile settings**, with **General / Servers / Accounts** tabs. General has **Server settings**, **Account management**, **Reload WASP**, About and Back. Update-check buttons are intentionally omitted.
- **Account Management:** Each saved server has a sign-in form, a sign-out action, live account refresh, a stored *last-seen* username/role indicator, and an option to open that server's original WASP account settings. You can be a normal user on one host and admin on another.
- **No password storage:** Username/password are posted directly to the server's existing `/api/login`. The returned session cookie is installed into Android WebView's cookie store. Log out sends `/api/logout`; the local cookie is cleared. No password, token or song is stored in app preferences. If offline, you can explicitly forget a local cookie; remote logout then cannot be confirmed.
- **App updates:** General → Check for updates. Automatic check at launch (at most daily), in-app download progress and Android installer prompt. Signed release publishing requires one-time key setup; see `UPDATE_SETUP.md`.
- **App identity:** `online.playy.waspslate` so it can be installed *beside* the prior `online.playy.wasp` build.

## Build from scratch in Android Studio

1. Extract this source zip and open the folder containing `settings.gradle` as a **new** Android Studio project (do not paste files into the old Android project).
2. Use **JDK 17+**, Android SDK **36**, and Android Studio Gradle synchronization. The project retains the baseline AGP **9.5.0** / Gradle **9.6.0** setup.
3. If Studio says the Gradle wrapper JAR is missing, open the project Terminal and run `./gradlew assembleDebug` on Linux/macOS or `gradlew.bat assembleDebug` on Windows. The supplied bootstrap scripts download the official Gradle wrapper before building. First build requires internet access.
4. The debug APK should appear at `app/build/outputs/apk/debug/app-debug.apk`. Install on Android 8.0+ (API 26+) or run in the emulator.
5. On first launch, tap **Add your first server**. Enter a trusted WASP domain, then use **Back to WASP**. Navigate **☰ → Mobile settings** to add more domains and sign in to their respective accounts.
6. To compare with your previous build, you can install both; their different application IDs prevent a package collision.

### GitHub Actions APK build

Create an entirely separate repository, such as **`WASP-Mobile-Slate`**. Upload **this project's contents** to its `main` branch (without a new remote README). Go to **Actions → Build WASP Mobile Slate debug APK → Run workflow**. After a successful build, download the artifact named **`WASP-Mobile-Slate-v0.3.0-debug-APK`**.

No GitHub repository was created or pushed by this package. The debug APK workflow was supplied but **not run here**.

**Debug APKs are not for ongoing updates.** For in-app updating, publish a consistently **signed release APK** using `.github/workflows/publish-signed-release.yml` and the four GitHub Actions signing secrets documented in `UPDATE_SETUP.md`. This project uses the public `KNDPZ/WASP-mobile` releases feed by default. A private repo cannot serve updates to anonymous clients.

## Security and compatibility notes

- HTTPS is strongly preferred. HTTP is deliberately opt-in *per server*, with warnings before saving and signing in. The app never bypasses invalid TLS certificates. Login is **blocked unless the server's landing page is verified as WASP** by the original source probe.
- Session cookies are isolated by **hostname** as specified by web browser cookie rules; **cookies are not port-scoped**. If you run unrelated WASP instances on `IP:8081` and `IP:8082`, use separate hostnames (not merely different ports) when you need different simultaneous logins.
- Last-seen account *display labels* (username and role) are kept in local app preferences for offline display. They may be stale while offline. Session tokens stay in Android's standard WebView cookie storage, not the registry JSON.
- The app retains the exact WASP **v18.8.0c** static frontend snapshot. Server APIs may evolve; update the bundled assets and release a newer Android APK for compatibility. Changing data on the server does **not** change the APK's interface. The updater handles that APK download inside the app, but Android still presents the installation confirmation.
- WebView uses the existing WASP player. Background/lock-screen media control and reliable playback while the OS suspends WebView are **not guaranteed**; full native `MediaSession` / media service are later work.
- Media requests may also contact WASP federation peers according to the server's existing peer configuration. No peer or WASP music is downloaded for offline playback.
- No data migration or modification to existing WASP servers, Cloudflare, Docker or AWS configurations.
- No signed Play Store build, real device playback test, live authenticated server test or completed Android SDK build occurred in this development environment.

## Architecture / file map

| File | Purpose |
| --- | --- |
| `app/src/main/assets/web/` | Actual WASP v18.8.0c public frontend, bundled in the APK |
| `web/slate.css`, `web/slate.js` | Top-right server dropdown and native-settings link |
| `MainActivity.java` | Android settings UI, navigation, WebView, server switching, offline banner |
| `ServerRegistry.java` | Local list of domains, Main/Fallback, last-seen account labels |
| `ServerSessionClient.java` | Network calls to existing WASP `/api/login`, `/api/logout`, `/api/me` |
| `StaticWaspAssets.java` | Serve only exact static paths from APK; all dynamic endpoints stay remote |
| `ServerAddress.java`, `ServerProbe.java` | Existing URL validation and WASP detection |
| `AppUpdater.java`, `VersionOrder.java` | GitHub latest release detection, verified download progress, Android installer handoff |
| `app/src/main/res/xml/update_file_paths.xml` | Scoped file URI sharing with the Android package installer |
| `UPDATE_SETUP.md` | Stable release signing key, workflow, update rollout and policy guide |
| `tests/` | URL/probe tests, bundle checks, version tests and isolated dropdown DOM smoke |
| `.github/workflows/android-debug-apk.yml` | Build installable debug APK in GitHub Actions (for development only) |
| `.github/workflows/publish-signed-release.yml` | Build and publish official consistently signed in-app updates |

## Tests run here

- `bash tests/run-tests.sh` — **15 URL/security checks + 3 local HTTP-probe checks passed**.
- `python3 tests/check_offline_shell.py` — **static source/bundle checks passed**.
- `node --check` on bundled `app.js` and new `slate.js` — passed.
- `python3 tests/smoke_browser.py` — **isolated offline Chromium dropdown DOM check passed** using inline assets (not a full app or native test).

- `python3 tests/check_updater.py` — updater/release-workflow contract checks passed.
- `tests/run-tests.sh` also covers **6 version comparison tests** (24 Java tests total).

**Android Studio/Gradle compilation, update signing, GitHub publish and an Android phone update test remain required**; the Android SDK is unavailable in this environment.
