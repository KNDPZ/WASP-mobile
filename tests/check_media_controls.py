#!/usr/bin/env python3
"""Source contract for WASP native media controls and update APK cleanup."""
from pathlib import Path
from xml.etree import ElementTree as ET

root=Path(__file__).resolve().parents[1]
java=root/'app/src/main/java/online/playy/waspslate'
service=(java/'MediaPlaybackService.java').read_text()
activity=(java/'MainActivity.java').read_text()
updater=(java/'AppUpdater.java').read_text()
receiver=(java/'UpdateCleanupReceiver.java').read_text()
web=(root/'app/src/main/assets/web/app.js').read_text()
manifest=(root/'app/src/main/AndroidManifest.xml').read_text()
readme=(root/'README.md').read_text()
ns={'a':'http://schemas.android.com/apk/res/android'}
xml=ET.fromstring(manifest)
assert xml.find("./application/service[@a:name='.MediaPlaybackService']",ns) is not None
assert xml.find("./application/receiver[@a:name='.UpdateCleanupReceiver']",ns) is not None
for perm in ['FOREGROUND_SERVICE','FOREGROUND_SERVICE_MEDIA_PLAYBACK','POST_NOTIFICATIONS']:
    assert 'android.permission.'+perm in manifest
assert 'android:foregroundServiceType="mediaPlayback"' in manifest
assert 'android.media.session.MediaSession' in service
assert 'new Notification.MediaStyle()' in service
assert 'startForeground(MEDIA_ID' in service
assert 'PlaybackState.ACTION_SEEK_TO' in service
for action in ('"previous"','"play"','"pause"','"next"','"lyrics"','"queue"'):
    assert action in service
assert 'new Notification.BigTextStyle()' in service
assert 'public_media_previews' in activity and 'POST_NOTIFICATIONS' in activity
assert '@JavascriptInterface public void update(String json)' in activity
assert 'MediaPlaybackService.submit(MainActivity.this,state)' in activity
assert 'window.waspNativeCommand' in activity
assert 'reportAndroidMedia' in web
assert 'WaspNativeMedia.update' in web and 'WaspNativeMedia?.details' in web
assert 'nativeQueuePreview' in web and 'nativeLyricsPreview' in web
assert 'audio.addEventListener' in web
assert 'APP' not in service or 'app' in service
assert 'ACTION_MY_PACKAGE_REPLACED' in receiver
assert 'cleanupInstalledApks' in updater and 'pending_version' in updater
assert 'VersionOrder.compare(installedVersion,pending)>=0' in updater
assert 'releases/latest/download/WASP-Mobile-Slate.apk' in readme
assert 'WASP' in readme
print('PASS: native Android media notification, lock-screen previews, and post-install APK cleanup')
