#!/usr/bin/env python3
"""v0.4.20: duplicate jobs, canceled styling, cached playlist covers, offline icons, safe Back."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
web=root/'app/src/main/assets/web'
java=root/'app/src/main/java/online/playy/waspslate'
gradle=(root/'app/build.gradle').read_text()
queue=(java/'OfflineDownloadQueue.java').read_text()
store=(java/'OfflineMusicStore.java').read_text()
main=(java/'MainActivity.java').read_text()
app=(web/'app.js').read_text()
style=(web/'style.css').read_text()
assert "versionName '0.4.24'" in gradle and 'versionCode 29' in gradle
# The dedup check and job insertion must be atomic; ignore canceled/history jobs.
assert 'synchronized(this){' in queue and 'for(Job current:jobs.values())' in queue
assert 'current.finished()||current.canceled' in queue
assert 'return current.token;' in queue
assert 'if(job.canceled)return;' in queue
assert 'if("queued".equals(job.status))job.status="canceled"' in queue
assert 'Color.rgb(78,18,24)' in main
# Same-origin image is saved by playlist UUID and mapped via the local asset bridge.
assert 'addPlaylist(job.title,job.ref,savedIds,job.origin,job.coverUrl)' in queue
assert 'downloadArt(coverUrl,origin,id)' in store
assert 'row.put("cover_url",BASE+"cover/"+playlistId)' in store
assert '"cover".equals(parts[0])&&hasPlaylistId(uid)' in store
assert 'new File(root,playlistId+".cover").delete()' in store
assert 'coverUrl,allTrackIds:state.allIds,tracks:selected' in app
# Album art fallback and visible play FAB in downloaded-playlists grid.
assert '#offlinePlaylistCards .pltile .fab,' in style and '#list .my-playlists-grid .pltile .fab{opacity:1' in style
assert 'p=>playlistTile(p,plural(arr(p.tracks).length' in app
# Use SD-card for ALL source badges when Offline mode is active.
assert "new URLSearchParams(location.search).get('offline')==='1'" in app
assert 'if(isWaspOfflineMode())source={...source,device:true};' in app
assert 'if(isWaspOfflineMode())return {local:false,peer:false,device:true};' in app
# WebView history cannot jump back to previously used server origins.
assert 'copyBackForwardList()' in main
assert 'ServerAddress.isAllowedNavigation(activeOrigin,previousUrl)' in main
assert 'web.loadUrl(activeOrigin+suffix);return;' in main
assert 'String currentRoute=Uri.parse(currentUrl).getFragment()' in main
print('PASS: native dedup/cancel, dark-red history, offline playlist art/play, SD source badges, safe Android Back')
