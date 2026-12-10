#!/usr/bin/env python3
"""Guarantee published APK comes from WASP Slate, not a reference Android Studio project."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
gradle=(root/'app/build.gradle').read_text()
manifest=(root/'app/src/main/AndroidManifest.xml').read_text()
strings=(root/'app/src/main/res/values/strings.xml').read_text()
main=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
static=(root/'app/src/main/java/online/playy/waspslate/StaticWaspAssets.java').read_text()
slate=(root/'app/src/main/assets/web/slate.js').read_text()
index=(root/'app/src/main/assets/web/index.html').read_text()
release=(root/'.github/workflows/publish-signed-release.yml').read_text()
debug=(root/'.github/workflows/android-debug-apk.yml').read_text()
assert "applicationId 'online.playy.waspslate'" in gradle
assert "namespace 'online.playy.waspslate'" in gradle
# Validate the release version format without pinning this test to an old APK.
assert re.search(r"(?m)^\s*versionName\s+\'[0-9]+\.[0-9]+\.[0-9]+\'\s*$", gradle)
assert re.search(r"(?m)^\s*versionCode\s+[1-9][0-9]*\s*$", gradle)
assert '<string name="app_name">WASP</string>' in strings
assert 'MainActivity' in manifest
assert 'openOfflineSlate' in main and 'setup_deferred' in main
assert 'ServerRegistry' in main and 'ServerSessionClient' in main
assert 'Installed version: v' in main and 'Check for updates' in main
assert 'WASP  ·  ON-DEVICE PLAYER' in main
assert 'assets/web' not in static or 'context.getAssets().open("web"+path)' in static
assert 'OFFLINE_ORIGIN' in static and 'offlineApi' in static
assert 'WASP · Your servers' in slate
assert 'id="slateServerRoot"' in index and '/slate.js?v=0.4.20' in index
assert 'src="/slate-mobile.js?v=0.4.20"' in index
assert not (root/'app/src/main/java/online/playy/wasp').exists(), 'Android Studio reference package must not be inside Slate'
for w in (release,debug):
  assert 'online.playy.waspslate' in w
  assert 'assets/web/slate.js' in w
  assert 'assets/web/index.html' in w
assert "application-label:'WASP'" in release and "application-label:'WASP'" in debug
print('PASS: independent WASP Slate source, offline UI, native multi-server features and APK identity guards')
