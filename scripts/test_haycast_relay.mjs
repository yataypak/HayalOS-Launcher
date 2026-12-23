import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
const source = readFileSync(new URL('../cloudflare/haycast-relay/src/index.ts',import.meta.url),'utf8');
const { HayCastRoom } = await import('data:text/javascript;base64,'+Buffer.from(source).toString('base64'));
const db = new Map();
const room = new HayCastRoom({
  storage:{get:async key=>db.get(key),put:async(k,v)=>db.set(k,v),getAlarm:async()=>0},
  getWebSockets:()=>[]
},{});
const token='a'.repeat(64), hash=await room.hash(token);
const grant=scopes=>db.set('phone:'+hash,{scopes, expires:Date.now()+60000});
const request=(path, method)=>room.fetch(new Request('https://example.org'+path+'?token='+token,{method}));
for(const [path,method,scope] of [
  ['/capture/start','POST','screen'],['/capture/stop','POST','screen'],
  ['/capture/status','GET','screen'],['/transfer/delete','POST','media'],
  ['/tap','POST','remote'],['/swipe','POST','remote']
]){
  grant([]);
  assert.equal((await request(path,method)).status,403,path);
  grant([scope]);
  // A permitted call reaches the offline TV check.
  assert.equal((await request(path,method)).status,503,path);
}
grant(['remote']);
assert.equal((await request('/signal-ticket','POST')).status,403);
grant(['screen']);
const ticket=await(await request('/signal-ticket','POST')).json();
assert.match(ticket.ticket,/^[0-9a-f]{64}$/);
assert.equal(ticket.expiresIn,30);
assert.equal(db.get('signalTicket:'+await room.hash(ticket.ticket)).phoneHash,hash);
const messages=[];
const tv={send:msg=>messages.push(JSON.parse(msg)),deserializeAttachment:()=>({role:'tv'})};
const phone={send:msg=>messages.push(JSON.parse(msg)),deserializeAttachment:()=>({role:'phone',phoneHash:hash})};
room.state.getWebSockets=tag=>tag==='tv'?[tv]:tag==='phone:'+hash?[phone]:[];
for (const [from,kind] of [[phone,'offer'],[tv,'answer'],[tv,'offer'],[phone,'answer'],[phone,'ice']]){
  messages.length=0;
  await room.webSocketMessage(from,JSON.stringify({type:'webrtc_signal',phoneHash:hash,kind,signal:{type:kind}}));
  assert.equal(messages[0].phoneHash,hash);
  assert.equal(messages[0].kind,kind);
}
console.log('HayCast relay scopes, ticket and two-way signaling passed.');
