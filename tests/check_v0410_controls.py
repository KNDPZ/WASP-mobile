#!/usr/bin/env python3
"""v0.4.11 regression: floating actions, existing Up Next view, themed radio, and vinyl state."""
from pathlib import Path
from html.parser import HTMLParser
p=Path(__file__).resolve().parents[1]
w=p/'app/src/main/assets/web'
h=(w/'index.html').read_text(encoding='utf-8')
j=(w/'slate-mobile.js').read_text(encoding='utf-8')
c=(w/'slate.css').read_text(encoding='utf-8')

class IDCollector(HTMLParser):
    def __init__(self): super().__init__();self.ids={};self.id_list=[]
    def handle_starttag(self,tag,attrs):
        a=dict(attrs)
        if a.get('id'):self.id_list.append(a['id']);self.ids[a['id']]=(tag,a)
x=IDCollector();x.feed(h)
assert len(x.id_list)==len(set(x.id_list)), 'HTML contains duplicate IDs'
assert 'waspFloatDownload' not in x.ids, 'floating download button must be removed'
assert 'waspFloatDownload' not in j, 'no floating download handler must remain'
assert 'waspPlayingDownload' in x.ids, 'keep download control in full Playing screen'
for id in ['waspFloatUpNext','waspFloatAdd','waspFloatClose','waspPlayingUpNext','waspPlayingQueue',
           'waspPlayingVinyl','waspPlayingTabIcon','waspFloatRadio','waspPlayingRadio']:
    assert id in x.ids, id
assert 'wasp-floating-head-actions' in h and 'place-items:center' in c
assert 'grid-template-columns:repeat(7,minmax(0,1fr))' in c
assert "$('waspFloatUpNext').addEventListener('click',()=>{showPlaying();openQueue();});" in j
assert "queueBox.hidden=false;" in j and 'updateQueue(state(),{focusCurrent:true})' in j
assert "if(vinyl)vinyl.hidden=!playing;" in j and "staticIcon.setAttribute('hidden','')" in j and "staticIcon.removeAttribute('hidden')" in j
assert "const playing=!!audio.src&&!audio.paused&&!audio.ended" in j
assert '/vinyl.gif' in h and '/radio.webp' in c
assert (w/'radio.webp').stat().st_size>1000 and (w/'vinyl.gif').stat().st_size>10000
gif=(w/'vinyl.gif').read_bytes()
assert gif.startswith((b'GIF87a',b'GIF89a')) and gif.count(b'\x21\xf9\x04')>=2, 'supplied vinyl must be an animated GIF'
assert "applicationId 'online.playy.waspslate'" in (p/'app/build.gradle').read_text()
assert "versionName '0.4.11'" in (p/'app/build.gradle').read_text()
assert 'versionCode 16' in (p/'app/build.gradle').read_text()
print('PASS: centered floating actions, full-screen Up Next handoff, supplied themed radio, active-playback vinyl, version 0.4.11')
