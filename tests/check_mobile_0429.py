"""v0.4.29: one-push release preserves online and offline mobile features."""
from pathlib import Path
p=Path(__file__).resolve().parents[1]
root=p/'app/src/main/assets/web'
g=(p/'app/build.gradle').read_text()
java=(p/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
index=(root/'index.html').read_text()
slate=(root/'slate.js').read_text()
mobile=(root/'wasp-mobile-0429.js').read_text()
css=(root/'wasp-mobile-0429.css').read_text()
release=(p/'.github/workflows/publish-signed-release.yml').read_text()
assert "versionCode 35" in g and "versionName '0.4.30'" in g
assert 'WASP Mobile v0.4.29' in index
assert '/wasp-mobile-0429.js?v=0.4.29' in index and '/wasp-mobile-0429.css?v=0.4.29' in index
assert "nativeAction(s.id===payload.active?'refresh':'switch/'" in slate
assert "nativeAction(payload.offlineMode?'refresh':'local')" in slate
assert 'if("refresh".equals(action))' in java and 'web.reload()' in java
assert 'installNativePullDown(scroll)' in java and 'openMenuAfterPull()' in java
assert 'installDownloadedJumpButtons(scroll)' in java and 'scroll.smoothScrollTo(0,0)' in java
assert 'new String[]{"Songs","Albums","Artists","Size","Playlists"}' in java
assert "'albums'.equals(downloadSort)" in java or '"albums".equals(downloadSort)' in java
assert '@JavascriptInterface public String artistTrend(String artist)' in java
assert '@JavascriptInterface public void rememberArtistTrend(String artist,String json)' in java
assert 'usingOfflineSlate||usingLocalDownloads' in java
assert "offline()&&home()&&settings.enabled" in mobile or "!offline()&&home()&&settings.enabled" in mobile
assert 'marqueePaint' in mobile and 'mount.after(marquee)' in mobile
assert "fetch('/api/site'" in mobile and 'WASP_MARQUEE_V1895' in mobile
assert 'Math.min(200,Number(settings.speed)||55)' in mobile
assert 'data.days' in mobile and "fetch('/api/telemetry?artist='" in mobile
assert "window.WaspOffline?.rememberArtistTrend" in mobile
assert "window.WaspOffline?.artistTrend" in mobile
assert '12' in mobile and 'Recent Listening Trend' in mobile
assert "document.addEventListener('touchstart'" in mobile and 'mobileNavToggle' in mobile
assert 'wasp-mobile-jump' in mobile and 'wasp-mobile-jump[hidden]' in css
assert 'RELEASE_NOTES.md' in release and 'WASP-Mobile-Slate.apk' in release
print('PASS: WASP Mobile v0.4.29 consolidated online/offline features, version, and release wiring')
