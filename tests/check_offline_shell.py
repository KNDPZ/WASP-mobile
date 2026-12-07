#!/usr/bin/env python3
"""Offline asset and wiring regression checks, independent of Android SDK."""
from pathlib import Path
import re
root=Path(__file__).resolve().parents[1]
public=root/'app/src/main/assets/web'
index=(public/'index.html').read_text(encoding='utf8')
app=(public/'app.js').read_text(encoding='utf8')
slate=(public/'slate.js').read_text(encoding='utf8')
java=(root/'app/src/main/java/online/playy/waspslate/MainActivity.java').read_text(encoding='utf8')
static=(root/'app/src/main/java/online/playy/waspslate/StaticWaspAssets.java').read_text(encoding='utf8')
checks={
 'real WASP player is bundled':'id="player"' in index and 'id="audio"' in index,
 'bundled original app version':'v18.8.0c' in index and 'v18.8.0c' in app,
 'mobile menu includes settings tile':'settings: "Mobile settings"' in app and 'k !== "user"' in app,
 'mobile server button replaces login':'id="slateServerButton"' in index and '#accountMenu {display:none !important;}' in (public/'slate.css').read_text(),
 'multiple servers in dropdown':'window.waspSlateUpdate' in slate and 'payload.servers' in slate,
 'native settings navigation':"nativeAction('settings')" in slate,
 'native account login':'ServerSessionClient.login(server.url,user,secret)' in java,
 'native logout':'ServerSessionClient.logout(s.url)' in java,
 'offline settings available':'renderWelcome(page)' in java and 'showSection(Section.SERVERS)' in java,
 'server-origin resource interception':'shouldInterceptRequest' in java and 'assets.intercept' in java,
 'dynamic API never intercepted':'paths.contains(path)' in static and 'GET' in static,
 'server source not included':not (root/'src').exists() and not (root/'wrangler.jsonc').exists(),
 'project ID distinct':"applicationId 'online.playy.waspslate'" in (root/'app/build.gradle').read_text(),
 'No forced default server':'serverOrigin="https://s1.playy.online"' not in java,
}
for src in [index,app]:
    for name in re.findall(r'''(?:src|href)=["'](/(?:[^"']+\.(?:css|js|mjs|png|webp|gif|jpg)))(?:\?[^"']*)?["']''',src):
        if name.startswith(('/api/','/art/')):continue
        if not (public/name.lstrip('/')).is_file():
            checks[f'found static referenced asset {name}']=False
for k,v in checks.items():print(('PASS' if v else 'FAIL')+'  '+k)
if not all(checks.values()):raise SystemExit(1)
print(f'PASS  {len(list(public.rglob("*")))} bundled asset paths checked')
