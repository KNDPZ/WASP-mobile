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
  if(location.origin==='https://appassets.androidplatform.net' && !new URL(location.href).searchParams.has('offline')){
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
  // Offline mode uses exactly the installed WASP interface and its native
  // catalogue adapter. Its data source is local; never fall through to a server.
  if(location.origin==='https://appassets.androidplatform.net' && new URL(location.href).searchParams.has('offline')){
    document.documentElement.classList.add('wasp-offline-source');
    const oldFetch=window.fetch.bind(window);
    window.fetch=(input,options)=>{
      let target;try{target=new URL(typeof input==='string'?input:input.url,location.href)}catch(e){return Promise.reject(e)}
      const method=String(options?.method||(typeof input==='object'?input.method:'GET')||'GET').toUpperCase();
      if(target.origin!==location.origin)return Promise.reject(new Error('Offline mode cannot access network servers.'));
      if(method!=='GET'&&method!=='HEAD')return Promise.resolve(new Response(
        JSON.stringify({error:'Online server accounts and libraries cannot be changed in Offline mode. You can create and edit My offline playlists on this phone.'}),
        {status:503,headers:{'content-type':'application/json'}}));
      return oldFetch(input,options);
    };
    // Also prevent legacy XHR, WebSockets and EventSource connections: only
    // app-bundled same-origin GETs and native encrypted-audio reads are allowed.
    const NativeXHR=window.XMLHttpRequest;
    window.XMLHttpRequest=class OfflineXMLHttpRequest extends NativeXHR {
      open(method,url,...rest){
        let target;try{target=new URL(url,location.href);}catch{throw new Error('Invalid offline resource');}
        if(target.origin!==location.origin||!['GET','HEAD'].includes(String(method).toUpperCase()))
          throw new Error('Offline mode blocks network requests.');
        return super.open(method,url,...rest);
      }
    };
    window.WebSocket=class OfflineWebSocket {constructor(){throw new Error('Offline mode blocks network sockets.');}};
    window.EventSource=class OfflineEventSource {close(){} addEventListener(){} removeEventListener(){}};
  }
  // Existing web dialogs remain for desktop previews, but Android credentials
  // are entered only through native Account Management (per-server cookies).
  document.addEventListener('click',event=>{
    const action=event.target.closest('#signinRequiredLogin,#signinRequiredRegister,#settingsSignIn,#gear');
    if(!action||!window.matchMedia('(max-width:760px)').matches)return;
    if(action.id==='gear'&&window.waspSlateAccountActive?.())return;
    event.preventDefault();event.stopImmediatePropagation();
    document.getElementById('signinRequiredDlg')?.close?.();
    window.location.href='waspslate://accounts';
  },true);
  window.addEventListener('message',event=>{
    if(event.data?.type!=='wasp:mobile-accounts')return;
    const featured=document.querySelector('iframe.spframe');
    if(!featured || event.source!==featured.contentWindow)return;
    window.location.href='waspslate://accounts';
  });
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
      entry.addEventListener('click',()=>{close();nativeAction(s.id===payload.active?'refresh':'switch/'+encodeURIComponent(s.id));});
      drop.appendChild(entry);
    }
    const local=document.createElement('button');local.type='button';
    // Use the same selectable entry/card style in online and Offline mode.
    local.className='slate-server-entry slate-local-entry';
    local.setAttribute('role','menuitem');local.setAttribute('aria-current',String(Boolean(payload.offlineMode)));
    const title=document.createElement('strong');
    const icon=document.createElement('img');icon.src='/micro-sd-card.png';icon.alt='';icon.width=18;icon.height=18;icon.className='slate-offline-icon';
    title.append(icon,document.createTextNode('Offline mode'));local.append(title);
    local.append(cell('slate-url','Downloaded music · Stored on this phone'));
    if(payload.offlineMode)local.append(cell('slate-active','● Selected source'));
    local.addEventListener('click',()=>{close();nativeAction(payload.offlineMode?'refresh':'local');});drop.appendChild(local);
    const settings=document.createElement('button');settings.type='button';settings.className='slate-server-action';settings.textContent='Manage servers & accounts';settings.addEventListener('click',()=>{close();nativeAction('settings');});drop.appendChild(settings);
    btn.firstChild.textContent=payload.offlineMode?'Offline ':'Server ';
  };
})();
