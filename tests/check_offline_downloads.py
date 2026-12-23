#!/usr/bin/env python3
"""WASP v0.4.20 contract checks: encrypted offline downloads and theme reuse.

Static check only; real Android/Keystore/WebView playback remains device-tested.
"""
from pathlib import Path
from html.parser import HTMLParser
root=Path(__file__).resolve().parents[1]
assets=root/'app/src/main/assets/web'
java=root/'app/src/main/java/online/playy/waspslate'
activity=(java/'MainActivity.java').read_text()
store=(java/'OfflineMusicStore.java').read_text()
app=(assets/'app.js').read_text()
css=(assets/'slate.css').read_text()
mobile=(assets/'slate-mobile.js').read_text()
index=(assets/'index.html').read_text()
local=(assets/'offline-library.js').read_text()
slate=(assets/'slate.js').read_text()
gradle=(root/'app/build.gradle').read_text()
assert "versionName '0.4.30'" in gradle and 'versionCode 35' in gradle
assert "applicationId 'online.playy.waspslate'" in gradle
assert 'WaspOffline' in activity and 'new OfflineMusicStore(this)' in activity
assert '@JavascriptInterface public void downloadTrack(String json)' in activity
assert '@JavascriptInterface public void downloadPlaylist(String json)' in activity
assert 'offlineMusic.intercept(requestUrl.toString(),request.getRequestHeaders())' in activity
assert 'openLocalDownloads' in activity and 'showDefaultServerDisclaimer' in activity
assert 'https://wasp.playy.online' in activity and 'works best when you connect your own server' in activity
assert 'offlineMusic.occupiedBytes()' in activity
assert 'AndroidKeyStore' in store
codec=(java/'OfflineGcmBlocks.java').read_text()
assert 'AES/GCM/NoPadding' in codec
assert 'getNoBackupFilesDir()' in store and 'SHA-256' in store
assert 'GCMParameterSpec' in codec and 'updateAAD' in codec
assert 'getRequestHeaders()' in activity and 'Content-Range' in store
assert 'sameOrigin' in store and 'setInstanceFollowRedirects(false)' in store
assert '.wasp' in store and 'new RandomAccessFile' in store
assert "window.waspMobileDownloadTrack=async t=>" in app
assert "window.waspMobileDownloadPlaylist=async p=>" in app
assert 'data-download-playlist' in app and 'waspMobileDownloadPlaylist' in app
assert "downloaded: \"Downloaded playlists\"" in app
assert "renderDownloadedPlaylists" in app and 'micro-sd-card.png' in app
assert 'micro-sd-card.png' in slate and "nativeAction(payload.offlineMode?'refresh':'local')" in slate
assert (assets/'micro-sd-card.png').is_file()
assert 'id="waspRepeatBadge"' in index
assert 'repeatBadge.textContent=count' in mobile
assert 'waspPlayingDownload' in mobile and 'window.waspMobileDownloadTrack' in mobile
assert '--wasp-mobile-accent:var(--accent)' in css
assert 'background:var(--panel)' in css
assert '#ff676e' not in css[css.index('/* v0.4.8 — WASP Android:'):], 'no hard-coded coral in mobile shell'
assert 'fetch(' not in local and 'XMLHttpRequest' not in local
assert 'WaspNativeMedia' in local and 'offlineAudio' in local
assert '#playlists/downloaded' in (assets/'offline-library.html').read_text()
assert 'go(\'#artist/\'' in local
print('PASS: encrypted audio, offline catalogue & playlists, local source, WASP theme, repeat count')
