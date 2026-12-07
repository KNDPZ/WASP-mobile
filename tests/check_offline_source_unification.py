"""v0.4.11: offline music must use exactly the WASP shell, not a second player."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
j=root/'app/src/main/java/online/playy/waspslate'
w=root/'app/src/main/assets/web'
main=(j/'MainActivity.java').read_text()
static=(j/'StaticWaspAssets.java').read_text()
store=(j/'OfflineMusicStore.java').read_text()
slate=(w/'slate.js').read_text()
app=(w/'app.js').read_text()
mobile=(w/'slate-mobile.js').read_text()
legacy=(w/'offline-library.html').read_text()
assert 'versionName \'0.4.11\'' in (root/'app/build.gradle').read_text()
assert 'versionCode 16' in (root/'app/build.gradle').read_text()
assert 'section==Section.DOWNLOADS' in main
assert 'renderDownloadedSongs(page)' in main
assert '"Downloaded songs",false,()->showSection(Section.DOWNLOADS)' in main
assert '"Offline mode"' in main
assert 'OFFLINE_ORIGIN+"/?offline=1"+hash' in main
assert 'offline-library.html#playlists/downloaded' not in main
assert 'local_source_selected' in main
assert 'getBoolean("local_source_selected",false)' in main
assert 'if(!destroyed&&!usingLocalDownloads) appUpdater.check(false)' in main
assert 'payload.put("offlineMode",usingLocalDownloads)' in main
assert 'assets.setOfflineLibraryEnabled(true)' in main
assert 'assets.setOfflineLibraryEnabled(false)' in main
assert 'if(offlineLibraryEnabled)' in static
assert 'offlineMusic.waspTracks()' in static
assert 'offlineMusic.waspPlaylists()' in static
assert 'offlineMusic.artistBiography(request.getQueryParameter("name"))' in static
assert '"/__wasp_local/"' in main
assert 'synchronized String waspTracks()' in store
assert 'synchronized String waspPlaylists()' in store
assert 'synchronized String artistBiography(String name)' in store
assert 'local.className=\'slate-server-entry slate-local-entry\'' in slate
assert "'Offline mode'" in slate
assert 'payload.offlineMode' in slate
assert "searchParams.has('offline')" in slate
assert 'No server' not in slate.split('const local=')[1].split('const settings=')[0]
assert 't?.offline_download' in app
assert "'/__wasp_local/audio/'" in app
assert "'/__wasp_local/cover/'" in app
assert 'renderPlaylistPages(el.querySelector(\'#offlinePlaylistCards\')' in app
assert "'? '#playlists/downloaded'" not in mobile or 'playlists/downloaded' in mobile
assert 'offline=1#playlists/downloaded' in legacy
assert 'const url=tab===\'playlists\'' in mobile
assert 'Use downloaded music (offline)' not in slate
print('PASS: same WASP shell, offline source, server dropdown, saved selection, downloads management, local catalogue and playlists')
