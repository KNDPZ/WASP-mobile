#!/usr/bin/env python3
"""v0.4.19: mobile Up Next must show history, current, future, without reordering."""
from pathlib import Path
p=Path(__file__).resolve().parents[1]
w=p/'app/src/main/assets/web'
app=(w/'app.js').read_text(encoding='utf8')
mobile=(w/'slate-mobile.js').read_text(encoding='utf8')
css=(w/'slate.css').read_text(encoding='utf8')
html=(w/'index.html').read_text(encoding='utf8')
gradle=(p/'app/build.gradle').read_text()
assert 'window.waspMobileQueueSnapshot = () => ({' in app
assert 'items:queue.map((id,index)=>' in app, 'full queue must be returned, not a rotating 30-track slice'
assert 'currentIndex:qi' in app
assert 'window.waspMobileQueueSelect = (id,queueIndex) =>' in app
assert 'play(t.id,{queueIndex:index})' in app
assert 'play(id,{queueIndex:nextIndex})' in app, 'next/previous must advance by queue slot'
assert 'Number.isInteger(opts.queueIndex)&&queue[opts.queueIndex]===id' in app
assert 'window.waspMobileQueueSnapshot?.()' in mobile, 'Up Next must read the complete playback queue'
assert 'const items=Array.isArray(snapshot?.items)?snapshot.items' in mobile
assert "row.dataset.queueIndex=String(i)" in mobile
assert "window.waspMobileQueueSelect?.(item.id,i)" in mobile
assert "row.classList.toggle('is-current',current)" in mobile
assert "row.classList.toggle('is-played',played)" in mobile
assert "row.classList.toggle('is-upcoming',!current&&!played)" in mobile
assert "row.setAttribute('aria-current','true')" in mobile
assert 'updateQueue(state(),{focusCurrent:true})' in mobile
assert "queueList.scrollTop=Math.max(0,current.offsetTop" in mobile
assert '.wasp-playing-queue-row.is-current' in css
assert '.wasp-playing-queue-row.is-played' in css
assert '.wasp-playing-queue-list{max-height:55vh' in css
assert 'class="wasp-playing-queue-list"' in html
assert "versionName '0.4.19'" in gradle and 'versionCode 24' in gradle
print('PASS: Android Up Next full queue, prior/current/upcoming status, stable position, duplicate-safe queue selection')
