#!/usr/bin/env python3
"""Exercise real app.js collection selection with a simulated Android bridge.
No music network calls and no browser required, just Node's built-in vm.
"""
from pathlib import Path
from tempfile import TemporaryDirectory
from subprocess import run
root=Path(__file__).resolve().parents[1]
app=(root/'app/src/main/assets/web/app.js').read_text()
head=app[app.index('const deviceDownloadedState=()=>{'):app.index('const deviceIcon=')]
flows=app[app.index('window.waspMobileDownloadTrack=async t=>{'):app.index('function renderDownloadedPlaylists(el){')]
runner='''
const vm=require('vm');
const assert=require('node:assert/strict');
let nativeIndex={trackIds:['a','b'],playlists:[]};
const calls={metadata:[],playlist:[],artist:[],track:[],popups:[]};
const tracks={
 a:{id:'a',title:'A',artist:'Band A',artists:['Band A','Guest']},
 b:{id:'b',title:'B',artist:'Band A'},
 c:{id:'c',title:'C',artist:'Band A'}
};
const sandbox={
 window:{WaspOffline:{
  downloadAvailability:()=>JSON.stringify(nativeIndex),
  downloadPlaylist:x=>calls.playlist.push(JSON.parse(x)),
  downloadArtist:x=>calls.artist.push(JSON.parse(x)),
  downloadTrack:x=>calls.track.push(JSON.parse(x))
 }},
 document:{querySelectorAll:()=>[],getElementById:()=>null},
 location:{origin:'https://wasp.example',search:''},
 URL,Node:{TEXT_NODE:3},Map,Set,Date,String,Math,Array,
 isWaspOfflineMode:()=>false,
 byId:tracks,arr:a=>Array.isArray(a)?a:[],
 peerTrackLookup:new Map(),
 getArtistIndex:()=>({tracksByNormalized:new Map([['band a',Object.values(tracks)]])}),
 artistIdentity:s=>String(s).toLowerCase(),
 artistsOf:t=>t.artists||[t.artist],
 canonicalArtistKey:s=>String(s).toLowerCase(),
 primaryArtist:t=>t.artists?.[0]||t.artist,
 playlistCoverUrl:()=>'',
 downloadedMetadata:async t=>{calls.metadata.push(t.id);return {id:t.id,url:'https://wasp.example/audio/'+t.id,artists:t.artists||[t.artist]};},
 popup:(...args)=>calls.popups.push(args)
};
sandbox.window.waspMobileArtistBio=async()=>null;
vm.createContext(sandbox);
vm.runInContext(SOURCE_HEAD+'\\n'+SOURCE_FLOWS+'\\nthis.TEST={playlistLocalStatus,artistLocalStatus,refresh:window.waspMobileRefreshOfflineAvailability};',sandbox);
(async()=>{
 const pl={id:'pl1',name:'Shared songs',tracks:['a','b']};
 assert.equal(sandbox.TEST.playlistLocalStatus(pl).saved,2);
 assert.equal(sandbox.TEST.playlistLocalStatus(pl).complete,false,'Playlist must be linked even if songs already exist');
 await sandbox.window.waspMobileDownloadPlaylist(pl);
 assert.equal(calls.playlist.length,1);
 assert.equal(calls.playlist[0].tracks.length,0,'Should not re-download existing songs');
 assert.deepEqual(Array.from(calls.playlist[0].allTrackIds),['a','b']);
 assert.equal(calls.metadata.length,0,'Existing songs must not request metadata or biography');
 const partiallyDownloaded={id:'pl2',name:'Partial',tracks:['b','c']};
 await sandbox.window.waspMobileDownloadPlaylist(partiallyDownloaded);
 assert.equal(calls.playlist[1].tracks.length,1);
 assert.equal(calls.playlist[1].tracks[0].id,'c');
 assert.deepEqual(Array.from(calls.playlist[1].allTrackIds),['b','c']);
 assert.deepEqual(calls.metadata,['c']);
 await sandbox.window.waspMobileDownloadArtist('Band A');
 assert.equal(calls.artist.length,1);
 assert.deepEqual(calls.artist[0].tracks.map(t=>t.id),['c'],'Only missing artist song should be queued');
 assert.deepEqual(calls.artist[0].tracks[0].artists,['Band A']);
 await sandbox.window.waspMobileDownloadTrack(tracks.a);
 assert.equal(calls.track.length,0,'Existing track must not be downloaded twice');
 nativeIndex={trackIds:['a','b','c'],playlists:[{ref:'pl1',name:'Shared songs',trackIds:['a','b']}]};
 sandbox.TEST.refresh();
 assert.equal(sandbox.TEST.playlistLocalStatus(pl).complete,true,'Fully downloaded + linked playlist should disable');
 assert.equal(sandbox.TEST.artistLocalStatus('Band A').complete,true);
 await sandbox.window.waspMobileDownloadArtist('Band A');
 assert.equal(calls.artist.length,1,'Complete artist should never enqueue a new batch');
 console.log('PASS: JS native-bridge download flow skips existing tracks, links playlists with 0 network songs and handles partial artist/catalogue');
})().catch(e=>{console.error(e);process.exit(1)});
'''
js=runner.replace('SOURCE_HEAD',repr(head).replace('\\n','\\n')).replace('SOURCE_FLOWS',repr(flows).replace('\\n','\\n'))
# Python repr uses quotes compatible JS for texts; \\x escapes work
with TemporaryDirectory() as d:
 p=Path(d)/'test.cjs';p.write_text(js)
 result=run(['node',str(p)],capture_output=True,text=True)
 if result.returncode:
  print(result.stdout,result.stderr)
  raise SystemExit(result.returncode)
 print(result.stdout.strip())
