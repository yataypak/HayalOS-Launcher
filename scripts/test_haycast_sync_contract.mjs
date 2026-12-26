import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import vm from 'node:vm';
const read=p=>readFileSync(new URL('../'+p,import.meta.url),'utf8');
const worker=read('cloudflare/haycast-relay/src/index.ts');
const {HayCastRoom}=await import('data:text/javascript;base64,'+Buffer.from(worker).toString('base64'));
const db=new Map(), sockets=[];
const room=new HayCastRoom({storage:{get:async k=>db.get(k),put:async(k,v)=>db.set(k,v)},getWebSockets:tag=>tag==='tv'?sockets:[]},{});
const token='c'.repeat(64),hash=await room.hash(token);
const grant=scopes=>db.set('phone:'+hash,{scopes,expires:Date.now()+60000});
const get=path=>room.fetch(new Request('https://example.org'+path+'?token='+token));
test('offline relay is not presented as connected; approval survives disconnect',async()=>{
 grant(['remote']);const offline=await (await get('/pairing-status')).json();
 assert.equal(offline.approved,true);assert.equal(offline.connected,false);
 sockets.push({});try{const online=await (await get('/pairing-status')).json();assert.equal(online.connected,true)}finally{sockets.length=0}
});
test('only remote or player scope may request shared status',async()=>{
 for(const scope of ['screen','apps','media','content']){grant([scope]);assert.equal((await get('/status')).status,403,scope)}
 for(const scope of ['remote','player']){grant([scope]);assert.equal((await get('/status')).status,503,scope)}
});
const html=read('haycast-pwa/index.html'), kotlin=read('app/src/main/java/com/hayalos/launcher/HayTvPhoneRemote.kt'), launcher=read('app/src/main/java/com/hayalos/launcher/MainActivity.kt');
test('PWA theme follows actual TV theme without rewriting a manual choice',()=>{
 const match=html.match(/const tvRemoteStyles=Object\.freeze\([\s\S]*?\);\s*function effectiveRemoteStyle\([^\n]*\n/);
 assert.ok(match,'theme mapping and resolver missing');
 const context=vm.createContext({});vm.runInContext(match[0]+';this.resolve=effectiveRemoteStyle;',context);
 const resolve=context.resolve;
 assert.equal(resolve({style:'flat',followTvStyle:true},'skin-nova-command'),'nova-command');
 assert.equal(resolve({style:'flat',followTvStyle:true},'skin-ivory-lounge'),'ivory-lounge');
 assert.equal(resolve({style:'flat',followTvStyle:false},'skin-ivory-lounge'),'flat');
 assert.equal(resolve({style:'flat',followTvStyle:true},'skin-aurora-tv'),'mosaic-pro');
 assert.equal(resolve({style:'flat',followTvStyle:true},'skin-gold-vista'),'nova-command');
 assert.equal(resolve({style:'flat',followTvStyle:true},'skin-web-aurora-experience'),'mosaic-pro');
 assert.equal(resolve({style:'flat',followTvStyle:true},'skin-web-signature-studio'),'nova-command');
 assert.equal(resolve({style:'flat',followTvStyle:false},'skin-aurora-tv'),'flat');
 assert.equal(resolve({style:'glass',followTvStyle:true},'unknown'),'glass');
});
test('Android status redacts media for remote-only and updates a single player snapshot',()=>{
 assert.match(kotlin,/if \(canViewPlayer\)\s*\{/);
 assert.match(kotlin,/playerStatus = HayCastPlayerStatus\(/);
 assert.match(launcher,/HayTvPhoneRemote\.updateLauncherStatus\(page, theme\.id/);
});
test('remote app opens respect current child profile both at HTTP and dispatch',()=>{
 assert.match(kotlin,/AdvancedPrefs\.get\(it\)\.canLaunch\(packageName\)/);
 const handler=launcher.split('HayTvPhoneRemote.appLaunchRequests.collect { packageName ->')[1];
 assert.ok(handler);assert.match(handler.split('HayTvPhoneRemote.textRequests.collect')[0],/!advanced\.canLaunch\(packageName\)/);
});
test('volume keys follow the visible Player volume controller and status publishes actual volume',()=>{
 const branch=launcher.split('} else if (action == "vol_up" || action == "vol_down") {')[1]?.split('} else if (page == "haytv")')[0];
 assert.ok(branch);assert.match(branch,/if \(page == "haytv"\) enqueueHayCastPlayerAction\(action\)/);
 const player=read('app/src/main/java/com/hayalos/launcher/HayTvPlayer.kt');
 assert.match(player,/volumePercent = \(volume \* 100\)/);
 assert.match(kotlin,/\.put\("volumePercent", playback\.volumePercent\)/);
});
test('disabled player and missing consumer reject content instead of acknowledging dropped request',()=>{
 const play=kotlin.split('path == "/play" && session.method == Method.POST')[1]?.split('path == "/pairing-status"')[0];
 assert.ok(play);assert.match(play,/!HayalSections\.enabled\(context, "player"\)/);
 assert.match(play,/mutableContentRequests\.subscriptionCount\.value == 0/);
});
