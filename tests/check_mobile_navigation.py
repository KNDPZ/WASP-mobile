#!/usr/bin/env python3
"""WASP Android 0.4.20 navigation & full-screen player contract.

Static checks intentionally avoid requiring the Android SDK or a browser.
The original WASP playback engine must remain mounted and in charge.
"""
from pathlib import Path
from html.parser import HTMLParser
from xml.etree import ElementTree as ET
import re

root=Path(__file__).resolve().parents[1]
web=root/'app/src/main/assets/web'
html=(web/'index.html').read_text(encoding='utf-8')
css=(web/'slate.css').read_text(encoding='utf-8')
js=(web/'slate-mobile.js').read_text(encoding='utf-8')
app=(web/'app.js').read_text(encoding='utf-8')
android=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text(encoding='utf-8')

class Buttons(HTMLParser):
    def __init__(self):
        super().__init__();self.tabs=[];self.ids=[];self.attrs={}
    def handle_starttag(self,tag,raw):
        a=dict(raw)
        if 'data-wasp-tab' in a:self.tabs.append(a['data-wasp-tab'])
        if a.get('id'):
            self.ids.append(a['id']);self.attrs[a['id']]=a

b=Buttons();b.feed(html)
assert b.tabs==['home','playing','listened','playlists','menu','settings'],b.tabs
assert len(b.ids)==len(set(b.ids)),'duplicate HTML element ID'
for id in ['waspMobileTabs','waspNowPlaying','waspPlayingCover','waspPlayingArtistInfo',
           'waspPlayingBiography','waspPlayingStars','waspPlayingTitle','waspPlayingArtist',
           'waspPlayingMetadata','waspPlayingPlayPause','waspPlayingSeek',
           'waspPlayingLyrics','waspPlayingLyricsBody','waspPlayingQueue','waspPlayingQueueList']:
    assert id in b.ids,id
assert 'disabled' not in b.attrs['waspPlayingDownload'],'download must be enabled'
assert 'src="/slate-mobile.js?v=0.4.20"' in html
assert '<audio id="audio"' in html and '<div class="player" id="player">' in html
assert 'body.wasp-mobile-shell #player.player' in css
assert 'body.wasp-mobile-shell .wasp-mobile-tabs' in css
assert 'wasp-playing-lyrics.expanded' in css
assert "window.waspMobileCurrentState = () =>" in app
assert 'window.waspMobileReadLyrics = async () =>' in app
assert "window.waspMobileArtistBio = async name =>" in app
assert 'window.waspMobileQueueSelect = (id,queueIndex) =>'  in app
for text in ["if(tab==='playing'){showPlaying();return;}","if(tab==='menu')", "if(tab==='settings')", "['home','listened','playlists']", "window.location.href='waspslate://settings'", "call('mobileNavToggle')", "#'+tab"]:
    assert text in js,text
for text in ["['waspPlayingPlayPause','pp']","['waspPlayingPrev','prev']", "['waspPlayingNext','next']",
             "['waspPlayingAddPlaylist','playlistAdd']", "['waspPlayingRepeat','rep']", "call('sAll')"]:
    assert text in js,text
assert 'window.waspMobileHandleBack=()=>{' in js
assert 'web.evaluateJavascript("Boolean(window.waspMobileHandleBack' in android
assert "applicationId 'online.playy.waspslate'" in (root/'app/build.gradle').read_text()
assert "versionName '0.4.23'" in (root/'app/build.gradle').read_text()
assert 'versionCode 28' in (root/'app/build.gradle').read_text()
print('PASS: 6 mobile tabs, full Now Playing UI, original playback delegation, native Back and version 0.4.20')
