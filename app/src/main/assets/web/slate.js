/* WASP Slate: UI-only bridge to native Settings and server selection.
 * No passwords, API tokens or credentials move through this script.
 */
(()=>{
  'use strict';
  const root=document.getElementById('slateServerRoot');
  const btn=document.getElementById('slateServerButton');
  const drop=document.getElementById('slateServerDropdown');
  if(!root||!btn||!drop)return;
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
    for(const s of payload.servers){
      const entry=document.createElement('button');entry.type='button';entry.className='slate-server-entry';entry.setAttribute('role','menuitem');entry.setAttribute('aria-current',String(s.id===payload.active));
      const title=document.createElement('strong');title.textContent=(s.label||s.host)+(s.kind?' · '+s.kind:'');entry.appendChild(title);
      const subtitle=cell('slate-url',s.host);entry.appendChild(subtitle);
      if(s.username){const a=cell('slate-active',s.username+(s.role?' · '+s.role:''));entry.appendChild(a);}
      if(s.id===payload.active){entry.appendChild(cell('slate-active','● Selected server'));}
      entry.addEventListener('click',()=>{close();if(s.id!==payload.active)nativeAction('switch/'+encodeURIComponent(s.id));});
      drop.appendChild(entry);
    }
    const settings=document.createElement('button');settings.type='button';settings.className='slate-server-action';settings.textContent='Manage servers & accounts';settings.addEventListener('click',()=>{close();nativeAction('settings');});drop.appendChild(settings);
    btn.firstChild.textContent='Server ';
  };
})();
