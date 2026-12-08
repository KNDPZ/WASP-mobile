#!/usr/bin/env python3
"""Optional local Chromium check: lock-screen previews must not trap browsing.

No WASP API or Android MediaSession: this exercises the actual bundled mobile
panel/UI implementation with representative playback state.
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
import re
src=Path(__file__).resolve().parents[1]/'app/src/main/assets/web'
html=(src/'index.html').read_text()
html=re.sub(r'<script[^>]*src=[^>]*></script>', '', html)
html=re.sub(r'<link[^>]*rel="stylesheet"[^>]*>', '', html)
with sync_playwright() as p:
    browser=p.chromium.launch(headless=True,executable_path='/usr/bin/chromium',args=['--no-sandbox','--disable-dev-shm-usage'])
    page=browser.new_page(viewport={'width':393,'height':851},device_scale_factor=1)
    page.set_content(html)
    page.add_style_tag(content=(src/'slate.css').read_text())
    page.evaluate('''() => {
      window.waspMobileCurrentState=()=>({id:'id-1',title:'A song',artist:'An artist',mainArtist:'An artist',cover:'',year:2026,genre:'Punk',album:'An album',queue:[]});
      window.waspMobileQueueSnapshot=()=>({items:[{id:'id-1',title:'A song',artist:'An artist',cover:''},{id:'id-2',title:'Next song',artist:'An artist',cover:''}],currentIndex:0});
      window.waspMobileReadLyrics=async()=>({plain:'One example line\\nSecond example line'});
      window.waspCloseLegacyPanels=()=>{window.closedLegacy=(window.closedLegacy||0)+1;return true;};
    }''')
    page.add_script_tag(content=(src/'slate-mobile.js').read_text())
    assert page.evaluate("window.waspMobileOpenMediaPreview('lyrics')") is True
    assert page.locator('#waspNowPlaying').is_visible()
    assert page.locator('#waspPlayingLyricsBody').is_visible()
    page.locator('[data-wasp-tab="home"]').click()
    assert page.locator('#waspNowPlaying').is_hidden()
    assert page.locator('#waspPlayingLyricsBody').is_hidden()
    assert page.locator('#waspPlayingLyrics').get_attribute('class').find('expanded')==-1
    assert page.evaluate('window.closedLegacy')>=1
    assert page.evaluate("window.waspMobileOpenMediaPreview('queue')") is True
    assert page.locator('#waspPlayingQueue').is_visible()
    assert page.locator('.wasp-playing-queue-row').count()==2
    page.locator('[data-wasp-tab="playlists"]').click()
    assert page.locator('#waspNowPlaying').is_hidden()
    assert page.locator('#waspPlayingQueue').is_hidden()
    assert page.evaluate('location.hash')=='#playlists'
    assert page.evaluate('window.waspMobileHandleBack()') is True
    browser.close()
print('PASS: Chromium mobile notification Lyrics/Up Next opens in Playing and both exit when browsing')
