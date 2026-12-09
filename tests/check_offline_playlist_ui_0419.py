#!/usr/bin/env python3
"""WASP 0.4.20: offline form privacy and touch play controls regression."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
web=root/'app/src/main/assets/web'
css=(web/'style.css').read_text()
app=(web/'app.js').read_text()
html=(web/'index.html').read_text()
gradle=(root/'app/build.gradle').read_text()
assert "versionName '0.4.20'" in gradle and 'versionCode 25' in gradle
assert 'id="newPlaylistPublic"' in html and 'class="playlist-check"' in html
assert '#playlistDialog .playlist-check[hidden]' in css
assert 'html.wasp-offline-source #playlistDialog .playlist-check' in css
assert "visibilityRow.hidden=true" in app
assert "$('#newPlaylistPublic').checked=false" in app
assert "visibilityRow.hidden=false" in app or "$('#newPlaylistPublic').closest('.playlist-check').hidden=false" in app
assert '#offlineMyPlaylistCards .pltile .fab,' in css and '#list .my-playlists-grid .pltile .fab{opacity:1;' in css
assert '#list .my-playlists-grid .pltile .fab{opacity:1;' in css
assert '#offlineMyPlaylistCards .pltile .fabcell .fab,' in css and '#list .my-playlists-grid .pltile .fabcell .fab{pointer-events:auto}' in css
assert 'data-playpl="${esc(p.id)}"' in app
assert 'const personal=available.filter(p=>p.offline_owned)' in app
assert 'fromServer=available.filter(p=>!p.offline_owned)' in app
assert 'if(ids.length)startQueue(ids,ids[0]' in app
print('PASS: offline-only privacy checkbox hidden; personal Play visible/clickable in both views; server behavior preserved')
