# WASP v0.4.26 local validation

- Existing source regression suite: v0.4.25 features retained; identity assertions updated for version 0.4.26 / versionCode 31.
- Standalone Java offline download queue test: compiles real queue + atomic journal and verifies a paused task can be restored from a checkpoint with same token, without auto-starting, and finished by Continue.
- Bundled `loading.gif` remains animated and transparent, and is served from WebView's app-assets interception with `image/gif` MIME.
- JavaScript syntax checks and new GIF/queue source assertions pass.
- Pending verification after GitHub push: signed Android APK compilation and physical-phone force-stop/relaunch during transfer; Android WebView GIF visual behavior on device.
- Previous v0.4.25 in-memory paused tasks cannot be restored across an APK upgrade; persistence starts once v0.4.26 is installed.

## v0.4.27

- Added `check_downloaded_artwork_0427.py` to both debug and signed-release workflows.
- Thumbnail uses already downloaded `.cover` files, capped decoding, and bounded in-memory cache.
- No audio/storage schema changes. Device screenshots and signed APK compile are pending.
