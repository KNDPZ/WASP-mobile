#!/usr/bin/env python3
"""WASP v0.4.18: user-managed playlists must be local, no credentials/network.

Source and interface checks do not replace a real Android WebView/Keystore test.
"""
from pathlib import Path
p=Path(__file__).resolve().parents[1]
java=p/'app/src/main/java/online/playy/waspslate'
web=p/'app/src/main/assets/web'
store=(java/'OfflineMusicStore.java').read_text()
activity=(java/'MainActivity.java').read_text()
app=(web/'app.js').read_text()
slate=(web/'slate.js').read_text()
html=(web/'index.html').read_text()
gradle=(p/'app/build.gradle').read_text()
assert "versionName '0.4.18'" in gradle and 'versionCode 23' in gradle
assert 'userPlaylists' in store and 'synchronized String localUserPlaylists()' in store
assert 'synchronized String changeLocalPlaylist(JSONObject input)' in store
assert 'if(j.optJSONArray("userPlaylists")==null)' in store  # old catalogues migrate
assert 'offline_owned' in store and 'result.put(publicLocalPlaylist(pl))' in store
assert 'private boolean validLocalSong(String uid)' in store
assert 'new File(root,uid+".wasp").isFile()' in store
for action in ('create','rename','add','remove','move','delete'):
    assert '"%s".equals(action)'%action in store
assert 'candidates.removeAll(protectedSongs)' in store
assert 'for(int i=0;i<localPlaylistArray().length();i++)' in store  # preserve when downloaded playlist deleted
assert 'playlist.put("songs",remaining);' in store  # removing downloaded song also prunes local playlists
assert '@JavascriptInterface public String localPlaylists()' in activity
assert '@JavascriptInterface public String editLocalPlaylist(String payload)' in activity
assert 'if(!usingLocalDownloads)return' in activity  # never grant mutations to remote site
assert 'if(payload==null||payload.length()>100000)' in activity
assert 'if(isWaspOfflineMode() && a===\'user\')' in app
assert 'if(isWaspOfflineMode() && a===\'userplaylist\')' in app
assert 'renderMyOfflinePlaylists' in app and 'renderMyOfflinePlaylist' in app
assert 'window.WaspOffline.editLocalPlaylist' in app
assert 'window.WaspOffline.localPlaylists' in app
assert "if(isWaspOfflineMode()){" in app[app.index('async function openPlaylistAdd'):app.index('async function addToPlaylist')]
assert "if(isWaspOfflineMode()){\n    const name=$('#newPlaylistName')" in app
assert "$('#newPlaylistPublic').closest('.playlist-check').hidden=true" in app
assert 'No offline playlists yet. Play a downloaded song, tap + Add to playlist' in app
assert 'My offline playlists' in app and 'Downloaded playlists' in app
assert 'personal=available.filter(p=>p.offline_owned)' in app
assert 'fromServer=available.filter(p=>!p.offline_owned)' in app
assert "|| isWaspOfflineMode()" in app  # menu appears without authentication
assert 'server-only-playlists-link' in html and 'html.wasp-offline-source .server-only-playlists-link' in (web/'style.css').read_text()
assert "Online server accounts and libraries cannot be changed in Offline mode" in slate  # remote APIs remain protected
assert 'newOfflineAccount' not in app
print('PASS: on-device playlist CRUD, no offline login, no server writes, migration, shared-track protection and UI wiring')
