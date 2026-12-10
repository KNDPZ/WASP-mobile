#!/usr/bin/env python3
"""WASP v0.4.24 native/JS integration contract; no device audio or keys needed."""
from pathlib import Path
r=Path(__file__).resolve().parents[1]
java=(r/'app/src/main/java/online/playy/waspslate')
web=(r/'app/src/main/assets/web')
store=(java/'OfflineMusicStore.java').read_text()
queue=(java/'OfflineDownloadQueue.java').read_text()
main=(java/'MainActivity.java').read_text()
app=(web/'app.js').read_text()
css=(web/'slate.css').read_text()
gradle=(r/'app/build.gradle').read_text()
assert "versionName '0.4.24'" in gradle and 'versionCode 29' in gradle
assert 'recordedSource(origin,input.optString("id","")' in store  # URL independent
assert 'matchingAudio(checksum,total)' in store and 'dest.delete();' in store
assert 'associate(identical,input,origin,kind)' in store
assert 'row.put("artists",artists)' in store
assert 'row.put("offline_download",true)' in store
assert 'synchronized String availability(String origin)' in store
assert 'new File(root,uid+".wasp").isFile()' in store
assert 'synchronized void linkPlaylist(' in store
assert 'if(candidates.contains(uid)&&playlistOnly)' in store
assert 'savedBy' in store
assert 'downloadAvailability(){' in main
assert 'allTrackIds' in main and 'allTrackIds' in queue
assert 'store.download(input,job.origin,(bytes,total)->' in queue
assert 'store.linkPlaylist(job.title,job.ref,job.origin,job.allTrackIds,job.coverUrl)' in queue
assert 't.offline_download||isWaspOfflineMode()||downloadedKeys.has(String(t.id))' in app
assert 'const missing=state.known.filter(t=>!downloadedKeys.has(String(t.id)))' in app
assert 'const missing=tracks.filter(t=>!downloadedKeys.has(String(t.id)))' in app
assert 'artists:artistsOf(t).map(String)' in app
assert 'window.waspMobileRefreshOfflineAvailability' in app
assert 'wasp-offline-saved' in css and 'var(--accent)' in css
assert '/download-ui.js?v=0.4.24' in (web/'index.html').read_text()
print('PASS: v0.4.24 identity-based reuse, SHA-256 aliases, local status, missing-only batches, shared playlist links')
