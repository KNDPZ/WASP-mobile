#!/usr/bin/env python3
"""WASP 0.4.20 contract: album click queues release, one-instance mobile floating controls."""
from pathlib import Path
from html.parser import HTMLParser
p=Path(__file__).resolve().parents[1]
web=p/'app/src/main/assets/web'
app=(web/'app.js').read_text()
mobile=(web/'slate-mobile.js').read_text()
html=(web/'index.html').read_text()
css=(web/'slate.css').read_text()
style=(web/'style.css').read_text()
activity=(p/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text()
assert "versionName '0.4.20'" in (p/'app/build.gradle').read_text()
assert 'versionCode 25' in (p/'app/build.gradle').read_text()
assert 'id="waspFloatingPlayer"' in html and 'id="waspFloatClose"' in html
assert 'id="waspFloatRadio"' in html and 'id="waspPlayingRadio"' in html
assert 'id="trackRadio"' in html
assert 'floatingDismissed=true' in mobile and 'if(wasPlayingScreen)floatingDismissed=false' in mobile
assert 'floating.hidden=!show' in mobile and 'const show=eligible()&&!nowOpen()' in mobile
assert 'window.waspMobileTrackRadio=()=>startTrackRadio(cur())' in app
assert 'seedCount:1,first:track' in app and 'startQueue(ordered,track.id' in app
assert 'data-artist-release' in app and 'insertAlbumDetailBelowRow(tile,panel)' in app
assert 'data-release-expanded-index' in app and 'data-album-expand' in app
assert 'const albumPanel=r.closest(' in app and 'startQueue(albumIds,chosen' in app
assert '.album-grid-detail,.artist-release-inline{grid-column:1/-1' in style
assert 'background:var(--panel)' in css and 'background:var(--accent)' in css
assert '--wasp-mobile-nav-h:58px' in css
assert 'https://s1.playy.online' in activity and 'https://wasp.playy.online' in activity
assert 'works best when you connect your own server' in activity
# All controls must have stable unique IDs for safe JS event delegation.
class IDs(HTMLParser):
 def __init__(self): super().__init__();self.ids=[]
 def handle_starttag(self,tag,attrs):
  a=dict(attrs)
  if a.get('id'):self.ids.append(a['id'])
parser=IDs();parser.feed(html)
assert len(parser.ids)==len(set(parser.ids)), 'Duplicate HTML ids'
print('PASS: v0.4.20 floating player, radio, inline album row and exact album track playback, test presets')
