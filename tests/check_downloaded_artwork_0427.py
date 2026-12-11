#!/usr/bin/env python3
"""Downloaded songs track/playlist-art display uses local cached artwork only."""
from pathlib import Path
import re
root=Path(__file__).resolve().parents[1]
main=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
store=(root/'app/src/main/java/online/playy/waspslate/OfflineMusicStore.java').read_text()
gradle=(root/'app/build.gradle').read_text()
assert "versionName '0.4.27'" in gradle and 'versionCode 32' in gradle
assert 'ImageView artwork=downloadedArtwork(uid,item.optString' in main
assert 'playlistHeading.addView(playlistArt,artLayout);' in main
assert 'String playlistArtId=id;' in main
assert 'offlineMusic.cachedArtworkFile(candidate)' in main
assert 'downloadedArtwork(playlistArtId,title)' in main
assert 'offlineMusic.cachedArtworkFile(uid)' in main
assert 'artworkWorker=Executors.newFixedThreadPool(2)' in main
assert 'artworkCache=new LruCache<String,Bitmap>(5*1024*1024)' in main
assert 'BitmapFactory.Options options' in main
assert 'options.inSampleSize=sample;' in main
assert 'ui.post(()->{' in main
assert 'String group="artists".equals(downloadSort)' in main
assert 'renderDownloadedSongRow(page,song)' in main
assert 'File cover=new File(root,id+".cover");' in store
assert 'downloadArt(coverUrl,origin,id)' in store
# MainActivity artwork helpers intentionally never issue HttpURLConnection or remote calls.
artwork=main[main.index('private ImageView downloadedArtwork('):main.index('    /** WASP-themed native red trash icon',main.index('private ImageView downloadedArtwork('))]
assert 'HttpURLConnection' not in artwork and 'new URL(' not in artwork and 'new Intent(' not in artwork
assert 'artworkCache.evictAll()' in main
print('PASS: v0.4.27 offline-only track and playlist cover thumbnails, bounded async decoding and artist grouping')
