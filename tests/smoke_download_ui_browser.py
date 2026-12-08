#!/usr/bin/env python3
"""Optional local Chromium UI smoke check of Android WebView download progress visuals.
Requires Playwright and Chromium; this is not a substitute for device testing.
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
r=Path(__file__).resolve().parents[1]
with sync_playwright() as p:
    browser=p.chromium.launch(headless=True,executable_path='/usr/bin/chromium',args=['--no-sandbox','--disable-dev-shm-usage'])
    page=browser.new_page(viewport={'width':390,'height':844},device_scale_factor=1)
    page.set_content('''<!doctype html><style>:root{--accent:#cef378;--panel:#20211f;--line2:#444;--text:white;--bg:#111}
    body{background:#111;color:white}</style><body class="wasp-mobile-shell">
    <button id="waspPlayingDownload" aria-label="Download track to this phone" title="Save track">Download song</button>
    <button data-download-playlist="list-1" aria-label="Download playlist" title="Save playlist">Download playlist</button>
    <button data-download-artist="Singer" aria-label="Download artist" title="Save artist">Download artist</button>
    <script>
    window.waspMobileCurrentTrack=()=>({id:'song-1'});
    window.opened=0;window.results=[];
    window.WaspOffline={downloadStatus:()=>JSON.stringify({items:[],active:0}),showDownloads:()=>window.opened++,clearDownloadHistory:()=>{}};
    window.waspOfflineResult=(...args)=>window.results.push(args);
    </script></body>''')
    page.add_style_tag(path=str(r/'app/src/main/assets/web/slate.css'))
    page.add_script_tag(path=str(r/'app/src/main/assets/web/download-ui.js'))
    assert page.locator('.wasp-download-float').is_hidden()
    jobs=[{'token':'one','kind':'track','ref':'song-1','title':'Song One','currentTitle':'Song One','status':'downloading','done':0,'count':1,'percent':42,'failed':0},
          {'token':'two','kind':'playlist','ref':'list-1','title':'A playlist','currentTitle':'Next','status':'queued','done':0,'count':6,'percent':0,'failed':0},
          {'token':'three','kind':'artist','ref':'Singer','title':'Singer','currentTitle':'Some track','status':'queued','done':0,'count':40,'percent':0,'failed':0}]
    page.evaluate('(jobs)=>window.waspAndroidDownloadUpdate({items:jobs,active:3})',jobs)
    assert page.locator('.wasp-download-float').is_visible()
    assert 'Downloading · 3 jobs' in page.locator('.wasp-download-float-title').inner_text()
    assert page.locator('#waspPlayingDownload .wasp-download-ring').count()==1
    assert page.locator('button[data-download-playlist] .wasp-download-under').count()==1
    assert page.locator('button[data-download-artist] .wasp-download-ring').count()==1
    page.locator('.wasp-download-float-open').click()
    assert page.evaluate('window.opened')==1
    page.locator('.wasp-download-float-close').click()
    assert page.locator('.wasp-download-float').is_hidden()
    # A newly submitted job is allowed to show after dismissing the earlier ones.
    page.evaluate('(jobs)=>window.waspAndroidDownloadUpdate({items:[...jobs,{token:"four",kind:"track",ref:"s2",title:"New",status:"queued",done:0,count:1,percent:0,failed:0}],active:4})',jobs)
    assert page.locator('.wasp-download-float').is_visible()
    finished=[{**item,'status':'complete','done':item['count'],'percent':100} for item in jobs]
    page.evaluate('(jobs)=>window.waspAndroidDownloadUpdate({items:jobs,active:0})',finished)
    assert page.locator('.wasp-download-float').is_hidden()
    assert page.locator('#waspPlayingDownload .wasp-download-ring').count()==0
    assert page.locator('button[data-download-playlist] .wasp-download-under').count()==0
    assert page.locator('#waspPlayingDownload').get_attribute('aria-label')=='Download track to this phone'
    assert len(page.evaluate('window.results'))==3
    browser.close()
    print('PASS: Chromium UI — float, dismiss, re-show on new job, track/playlist/artist progress and cleanup')
