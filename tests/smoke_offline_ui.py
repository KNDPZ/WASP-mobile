#!/usr/bin/env python3
"""Isolated Chromium DOM test of the offline-only Slate bridge.

This is NOT an Android WebView test. It forces the offline-only branch in the
fixture because Chromium in this sandbox blocks navigation to appassets domain.
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
assets=Path(__file__).resolve().parents[1]/'app/src/main/assets/web'
source=(assets/'slate.js').read_text().replace("location.origin==='https://appassets.androidplatform.net'",'true')
# about:blank has no usable base URL; substitute the actual Android local origin
# in this isolated harness. Production JavaScript is left unchanged.
source=source.replace('input.url,location.href)', "input.url,'https://appassets.androidplatform.net/')")
source=source.replace('target.origin!==location.origin',"target.origin!=='https://appassets.androidplatform.net'")
html='''<!doctype html><html><head><meta charset="utf-8"></head><body>
<div class="main"><div class="stick"></div><div id="list"></div></div>
<div class="slate-server" id="slateServerRoot">
<button type="button" id="slateServerButton">Server ▾</button>
<div class="slate-server-dropdown" id="slateServerDropdown" hidden></div>
</div><nav id="nav"><a href="#settings">Settings</a></nav></body></html>'''
with sync_playwright() as p:
    browser=p.chromium.launch(headless=True,executable_path='/usr/bin/chromium',args=['--no-sandbox'])
    page=browser.new_page(viewport={'width':393,'height':852})
    page.set_content(html)
    page.add_style_tag(content=(assets/'slate.css').read_text())
    page.add_script_tag(content=source)
    assert page.locator('.slate-empty-banner').is_visible()
    assert page.get_by_text('Your music player is ready').is_visible()
    assert page.get_by_role('button',name='+ Add a WASP server').is_visible()
    assert page.evaluate("fetch('https://unregistered.example/data').then(()=>false).catch(()=>true)")
    assert page.evaluate("fetch('/api/request',{method:'POST'}).then(r=>r.status)")==503
    page.evaluate('window.waspSlateUpdate({active:"",servers:[],offline:true})')
    page.locator('#slateServerButton').click()
    assert page.get_by_role('button',name='Manage servers & accounts').is_visible()
    print('PASS: offline empty state, server settings shortcut, and blocked network writes/cross-origin fetches.')
    browser.close()
