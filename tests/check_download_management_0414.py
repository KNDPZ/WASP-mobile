#!/usr/bin/env python3
"""Regression checks for v0.4.20 downloaded music indicators and management."""
from pathlib import Path
import struct
r=Path(__file__).resolve().parents[1]
main=(r/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
store=(r/'app/src/main/java/online/playy/waspslate/OfflineMusicStore.java').read_text()
app=(r/'app/src/main/assets/web/app.js').read_text()
layout=(r/'app/build.gradle').read_text()
assert "versionName '0.4.26'" in layout and 'versionCode 31' in layout
assert "applicationId 'online.playy.waspslate'" in layout
# Device icon takes precedence, in BOTH origin-backed and offline catalogue views.
assert "Boolean(t?.offline_download)" in app
assert "downloadedKeys.has(String(t?.id))" in app
start=app.index('function sourceIcons(source)')
source=app[start:app.index('function artistSources(',start)]
assert source.index('if(source.device)')<source.index('if(source.local)')
assert 'else {' in source and 'deviceIcon' in source
assert "Available on this phone" in source
assert struct.unpack('>II',(r/'app/src/main/assets/web/micro-sd-card.png').read_bytes()[16:24])==(512,512)
assert struct.unpack('>II',(r/'app/src/main/res/drawable/up_and_down_arrows.png').read_bytes()[16:24])==(112,112)
# Native management renders a true 5th sort control using the supplied PNG.
assert 'downloadAscending=true' in main
assert 'R.drawable.up_and_down_arrows' in main
assert 'downloadAscending=!downloadAscending' in main
assert 'Comparator.comparingLong' in main and 'order.reversed()' in main
# Playlist sort reverses just the heading order and iterates stored song IDs.
assert 'orderedPlaylists.sort(downloadAscending?playlistNames:playlistNames.reversed())' in main
assert 'uids.optString(i,"")' in main
assert 'renderDownloadedSongRow(page,song)' in main
assert 'confirmDeletePlaylist(id,title)' in main
assert 'trashButton("playlist "+title)' in main
# Deletion preserves encrypted files referenced by another playlist.
assert 'deletePlaylistAndExclusiveTracks(String playlistId)' in store
assert 'candidates.removeAll(protectedSongs)' in store
assert 'new File(root,uid+".wasp").delete()' in store
assert 'new File(root,uid+".cover").delete()' in store
assert 'catalogue.put("playlists",remaining)' in store
assert 'saveIndex()' in store
print('PASS: micro-SD priority, playlist deletion with shared-file retention, reversible sorting and new assets')
