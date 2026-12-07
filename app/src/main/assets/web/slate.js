/* WASP: UI-only bridge to native Settings and server selection.
 * No passwords, API tokens or credentials move through this script.
 */
(()=>{
  'use strict';
  const root=document.getElementById('slateServerRoot');
  const btn=document.getElementById('slateServerButton');
  const drop=document.getElementById('slateServerDropdown');
  if(!root||!btn||!drop)return;
  // The Android app serves this origin straight from the APK when the user
  // chooses Set up later. No default server and no online web resources.
  if(location.origin==='https://appassets.androidplatform.net'){
    const banner=document.createElement('section');
    banner.className='slate-empty-banner';
    banner.setAttribute('aria-label','Offline WASP');
    const title=document.createElement('strong');title.textContent='Your music player is ready';
    const info=document.createElement('p');
    info.textContent='WASP is installed on your device. Add a server whenever you want music, playlists or account access.';
    const action=document.createElement('button');action.type='button';action.textContent='+ Add a WASP server';
    action.addEventListener('click',()=>{window.location.href='waspslate://servers';});
    banner.append(title,info,action);
    const mount=document.querySelector('.main > .stick');
    if(mount)mount.insertAdjacentElement('afterend',banner);
    // Prevent POSTs and cross-origin fetches even when the offline UI contains
    // controls for features that only make sense with a server.
    const serverFetch=window.fetch.bind(window);
    window.fetch=(input,options)=>{
      let target;
      try{target=new URL(typeof input==='string'?input:input.url,location.href);}catch(e){return Promise.reject(e);}
      const method=String(options?.method||(typeof input==='object'?input.method:'GET')||'GET').toUpperCase();
      if(target.origin!==location.origin)return Promise.reject(new Error('Connect a server to access online content.'));
      if(method!=='GET'&&method!=='HEAD')return Promise.resolve(new Response(
        JSON.stringify({error:'Connect a WASP server to use this feature.'}),
        {status:503,headers:{'content-type':'application/json'}}));
      return serverFetch(input,options);
    };
    // A long-lived EventSource is pointless when there is no registered server.
    window.EventSource=class OfflineEventSource {
      close(){} addEventListener(){} removeEventListener(){}
    };
  }
  function close(){drop.hidden=true;btn.setAttribute('aria-expanded','false');}
  function nativeAction(value){window.location.href='waspslate://'+value;}
  btn.addEventListener('click',e=>{e.stopPropagation();drop.hidden=!drop.hidden;btn.setAttribute('aria-expanded',String(!drop.hidden));});
  document.addEventListener('click',e=>{if(!root.contains(e.target))close();},true);
  document.addEventListener('keydown',e=>{if(e.key==='Escape')close();});
  document.addEventListener('click',e=>{
    const link=e.target.closest('#nav a[href="#settings"]');
    if(link){e.preventDefault();e.stopImmediatePropagation();close();nativeAction('settings');}
  },true);
  function cell(cls,text){const e=document.createElement('span');e.className=cls;e.textContent=text;return e;}
  window.waspSlateUpdate=function(payload){
    if(!payload || !Array.isArray(payload.servers))return;
    drop.replaceChildren();
    const slateTitle=document.createElement('div');
    slateTitle.className='slate-server-heading';
    slateTitle.textContent='WASP · Your servers';
    drop.appendChild(slateTitle);
    for(const s of payload.servers){
      const entry=document.createElement('button');entry.type='button';entry.className='slate-server-entry';entry.setAttribute('role','menuitem');entry.setAttribute('aria-current',String(s.id===payload.active));
      const title=document.createElement('strong');title.textContent=(s.label||s.host)+(s.kind?' · '+s.kind:'');entry.appendChild(title);
      const subtitle=cell('slate-url',s.host);entry.appendChild(subtitle);
      if(s.username){const a=cell('slate-active',s.username+(s.role?' · '+s.role:''));entry.appendChild(a);}
      if(s.id===payload.active){entry.appendChild(cell('slate-active','● Selected server'));}
      entry.addEventListener('click',()=>{close();if(s.id!==payload.active)nativeAction('switch/'+encodeURIComponent(s.id));});
      drop.appendChild(entry);
    }
    const local=document.createElement('button');local.type='button';local.className='slate-server-action';
    local.innerHTML='<img src="/micro-sd-card.png" width="18" height="18" alt="" style="vertical-align:middle;margin-right:8px">Use downloaded music (offline)';
    local.addEventListener('click',()=>{close();nativeAction('local');});drop.appendChild(local);
    const settings=document.createElement('button');settings.type='button';settings.className='slate-server-action';settings.textContent='Manage servers & accounts';settings.addEventListener('click',()=>{close();nativeAction('settings');});drop.appendChild(settings);
    btn.firstChild.textContent='Server ';
  };
})();
