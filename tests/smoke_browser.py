#!/usr/bin/env python3
"""Offline Chromium DOM smoke for Slate UI overlay, not an Android/emulator test.

Uses inline bundled HTML/CSS and a representative nav tile because sandboxed Chromium
cannot navigate to even a local HTTP origin. Does not claim full WASP API compatibility.
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
ROOT=Path(__file__).resolve().parents[1]/'app/src/main/assets/web'
html='''<!doctype html><meta name="viewport" content="width=device-width,initial-scale=1">
<div class="top"><nav id="nav"><a class="nav-item" href="#settings">Settings</a></nav>
<div class="slate-server" id="slateServerRoot"><button type="button" id="slateServerButton">Server ▾</button>
<div class="slate-server-dropdown" id="slateServerDropdown" hidden></div></div></div>'''
with sync_playwright() as p:
 browser=p.chromium.launch(headless=True,executable_path='/usr/bin/chromium',args=['--no-sandbox'])
 page=browser.new_page(viewport={'width':393,'height':852},device_scale_factor=1)
 page.set_content(html)
 page.add_style_tag(content=(ROOT/'slate.css').read_text())
 page.add_script_tag(content=(ROOT/'slate.js').read_text())
 assert page.locator('#slateServerButton').is_visible()
 page.evaluate('window.waspSlateUpdate({active:"b",servers:[{id:"b",label:"Main music",host:"main.example",kind:"Main",role:"user",username:"test"},{id:"c",label:"Backup",host:"backup.example",kind:"Fallback",username:"",role:""}]})')
 page.locator('#slateServerButton').click()
 assert page.get_by_text('Main music',exact=False).is_visible()
 assert page.locator('.slate-server-entry strong').nth(1).is_visible()
 assert page.locator('.slate-server-entry').count()==3
 assert page.locator('.slate-local-entry').count()==1
 page.locator('#slateServerButton').click()
 assert not page.get_by_text('Main music',exact=False).is_visible()
 print('PASS: bundled server dropdown opens, renders 2 servers plus Offline mode, and closes in Chromium DOM harness.')
 browser.close()
