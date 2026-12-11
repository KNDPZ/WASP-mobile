#!/usr/bin/env python3
"""Static release contract for one-at-a-time, default-collapsed downloaded playlists."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
main=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
gradle=(root/'app/build.gradle').read_text()
assert "versionName '0.4.28'" in gradle and 'versionCode 33' in gradle
start=main.index('if("playlists".equals(downloadSort)){')
end=main.index('    /** A local-only thumbnail;',start)
ui=main[start:end]
assert 'expandedDownloadedPlaylistRows=null;' in main
assert 'playlistTracks.setVisibility(View.GONE);' in ui
assert 'playlistHeading.setOnClickListener(v->{' in ui
assert 'if(expandedDownloadedPlaylistRows==playlistTracks)' in ui
assert 'expandedDownloadedPlaylistRows.setVisibility(View.GONE);' in ui
assert 'expandedDownloadedPlaylistRows=playlistTracks;' in ui
assert 'expandedDownloadedPlaylistHeading=playlistHeading;' in ui
assert 'expandedDownloadedPlaylistHeading.getTag()' in ui
assert 'playlistTracks.setVisibility(View.VISIBLE);' in ui
assert 'if(!rowsBuilt[0]){' in ui # lazy song/artwork creation
assert 'renderDownloadedSongRow(playlistTracks,song);' in ui
assert 'if(byUid.containsKey(uid))included.add(uid);' in ui # hidden playlist songs are not counted as ungrouped
assert 'deletePlaylist.setOnClickListener(v->confirmDeletePlaylist(id,title));' in ui
assert 'playlistHeading.setBackground(' not in ui
assert 'playlistHeading.setOnClickListener' in ui and 'playlistHeading.setContentDescription(' in ui
print('PASS: 0.4.28 playlists are compact by default, single-expanded, artwork-safe, and keep delete independent')
