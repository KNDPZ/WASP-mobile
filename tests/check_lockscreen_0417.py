#!/usr/bin/env python3
"""v0.4.20: lock-screen panels navigate safely and cached art works natively."""
from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess
root=Path(__file__).resolve().parents[1]
java=root/'app/src/main/java/online/playy/waspslate'
web=root/'app/src/main/assets/web'
activity=(java/'MainActivity.java').read_text()
service=(java/'MediaPlaybackService.java').read_text()
store=(java/'OfflineMusicStore.java').read_text()
app=(web/'app.js').read_text()
mobile=(web/'slate-mobile.js').read_text()
workflow=(root/'.github/workflows/publish-signed-release.yml').read_text()
assert '"origin"' not in service or 'origin=safe(s.optString("origin"' in service
assert 'artwork,origin:location.origin' in app
assert 'window.waspMobileOpenMediaPreview?.(' in app
assert 'window.waspMobileOpenMediaPreview=(kind)=>' in mobile
assert "if(kind==='queue')" in mobile and 'openQueue();' in mobile
assert 'if(lyricsBox.hidden)lyricsToggle.click()' in mobile
assert 'window.waspCloseLegacyPanels' in app and mobile.count('window.waspCloseLegacyPanels')>=2
assert "window.addEventListener('hashchange',()=>{" in app
assert 'window.waspNativeCommand' in activity and '"open-"+mode' in activity
assert 'new OfflineMusicStore(this).cachedArtworkFile(localId)' in service
assert 'if(localOrigin&&localId==null)return;' in service
assert 'File cachedArtworkFile(String id)' in store
assert 'METADATA_KEY_ALBUM_ART' in service and 'METADATA_KEY_ART' in service
assert "      - 'tests/**'" in workflow
assert 'DEPLOY_POWERSHELL.md' not in (root/'tests/check_settings_footer_0416.py').read_text()
assert "versionName '0.4.22'" in (root/'app/build.gradle').read_text()
assert 'versionCode 27' in (root/'app/build.gradle').read_text()
with TemporaryDirectory() as d:
    package=str(java/'LocalMediaArtwork.java')
    test=str(root/'tests/LocalMediaArtworkTest.java')
    subprocess.run(['javac','-encoding','UTF-8','-d',d,package,test],check=True)
    subprocess.run(['java','-cp',d,'online.playy.waspslate.LocalMediaArtworkTest'],check=True)
print('PASS: v0.4.20 notification routing, offline artwork, and CI consistency')
