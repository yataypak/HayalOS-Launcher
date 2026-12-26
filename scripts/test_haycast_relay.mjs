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
  ['/capture/status','GET','screen'],['/transfer/delete','POST','media'],['/transfer/read','GET','media'],['/transfer/status','GET','media'],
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

// Self-disconnect is durable even with the TV offline; it cannot revoke a different device.
const otherToken='b'.repeat(64),otherHash=await room.hash(otherToken);
db.set('phone:'+otherHash,{scopes:['remote'],expires:Date.now()+60000});
grant(['screen']);
messages.length=0;
let phoneClosed=false;
phone.close=()=>{phoneClosed=true};
let revokeResult=await request('/disconnect','POST');
assert.equal(revokeResult.status,200);
assert.equal((await revokeResult.json()).revoked,true);
assert.equal(db.get('phone:'+hash).revoked,true);
assert.equal(phoneClosed,true);
assert.deepEqual(messages,[{type:'device_revoked',deviceId:hash}]);
assert.equal(db.get('phone:'+otherHash).revoked,undefined);
assert.equal((await request('/disconnect','POST')).status,403);
room.state.getWebSockets=()=>[];
grant(['remote']);
assert.equal((await request('/disconnect','POST')).status,200);
assert.equal(db.get('phone:'+hash).revoked,true);

// Simulate the service worker CacheStorage/fetch boundary without a browser.
// Only the known shell may be stored; authentication query strings and API responses never are.
const vm=await import('node:vm');
const swSource=readFileSync(new URL('../haycast-pwa/sw.js',import.meta.url),'utf8');
const scope='https://example.org/haycast/', handlers={}, stores=new Map();
let networkOnline=true;
const normalizeKey=request=>typeof request==='string'?request:request.url||request.href;
const caches={
 async open(key){
  if(!stores.has(key))stores.set(key,new Map());
  const store=stores.get(key);
  return {
   async addAll(reqs){for(const req of reqs)store.set(normalizeKey(req),new Response('shell '+normalizeKey(req)));},
   async put(key,response){store.set(normalizeKey(key),response);},
   async match(key){return store.get(normalizeKey(key));},
  };
 },
 async keys(){return [...stores.keys()];},
 async delete(key){return stores.delete(key);}
};
const workerSelf={registration:{scope},location:{origin:new URL(scope).origin},clients:{claim:async()=>{}},skipWaiting:async()=>true,addEventListener(name,fn){handlers[name]=fn}};
vm.runInNewContext(swSource,{self:workerSelf,caches,Request,Response,URL,fetch:async request=>{if(!networkOnline)throw Error('offline');return new Response('network '+request.url);}});
async function lifecycle(name){let task;handlers[name]({waitUntil(value){task=value;}});await task;}
await lifecycle('install');
stores.set('haycast-shell:'+scope+':v72',new Map());
stores.set('haycast-shell:'+scope+':v73',new Map());
stores.set('haycast-shell:'+scope+':v74',new Map());
stores.set('haycast-shell:'+scope+':v76',new Map());
stores.set('haycast-shell:'+scope+':v77',new Map());
stores.set('haycast-shell:'+scope+':v78',new Map());
stores.set('haycast-shell:'+scope+':v79',new Map());
stores.set('unrelated-cache',new Map());
await lifecycle('activate');
assert.equal(stores.has('haycast-shell:'+scope+':v72'),false);
assert.equal(stores.has('haycast-shell:'+scope+':v73'),false);
assert.equal(stores.has('haycast-shell:'+scope+':v74'),false);
assert.equal(stores.has('haycast-shell:'+scope+':v76'),false);
assert.equal(stores.has('haycast-shell:'+scope+':v77'),false);
assert.equal(stores.has('haycast-shell:'+scope+':v78'),false);
assert.equal(stores.has('haycast-shell:'+scope+':v79'),false);
assert.equal(stores.has('haycast-shell:'+scope+':v80'),true);
assert.equal(stores.has('unrelated-cache'),true);
function runFetch(path,{method='GET',mode='cors'}={}){let promise;handlers.fetch({request:{url:new URL(path,scope).href,method,mode},respondWith(value){promise=value;}});return promise;}
assert.equal(runFetch('index.html?token=secret'),undefined);
assert.equal(runFetch('../status?token=secret'),undefined);
assert.equal(runFetch('../command',{method:'POST'}),undefined);
networkOnline=false;
assert.match(await(await runFetch('index.html',{mode:'navigate'})).text(),/^shell/);
assert.match(await(await runFetch('icon.svg')).text(),/^shell/);
console.log('HayCast self-disconnect isolation and service worker offline/update/cache checks passed.');

// Exercise the actual layout reordering function with a minimal DOM contract.
// Browser CI separately tests pixel overflow and the real HTTP command for each style.
const pwaHtml=readFileSync(new URL('../haycast-pwa/index.html',import.meta.url),'utf8');
const arrangement=pwaHtml.slice(pwaHtml.indexOf('const remoteGroupOrder='),pwaHtml.indexOf('function applyPrefs()'));
const defaultGroups=['.session','.v8system','.v8main','.v8split','.v8input','.v8media','#haybookRemote','.v8tools','.remote-feedback'];
const expectedOrders={
 'nova-command':['.session','.v8system','.v8main','.v8split','.v8media','.v8input','.v8tools','#haybookRemote','.remote-feedback'],
 'mosaic-pro':['.session','.v8main','.v8media','.v8split','.v8input','.v8system','#haybookRemote','.v8tools','.remote-feedback'],
 'ivory-lounge':['.session','.v8system','.v8main','.v8media','.v8split','.v8input','#haybookRemote','.v8tools','.remote-feedback']
};
const groupNodes=defaultGroups.map(selector=>({selector}));
const split=groupNodes[3],numbers={selector:'.v8numbers'},apps={selector:'.v8apps'};
split.children=[numbers,apps];
split.querySelector=selector=>split.children.find(node=>node.selector===selector);
Object.defineProperty(split,'firstElementChild',{get:()=>split.children[0]});
split.prepend=node=>{split.children=[node,...split.children.filter(child=>child!==node)];};
const shell={children:[...groupNodes],dataset:{}, querySelector:selector=>groupNodes.find(node=>node.selector===selector.replace(':scope > ','')),
 append(node){this.children=this.children.filter(child=>child!==node);this.children.push(node);},contains(node){return this.children.includes(node);}};
const names={'nova-command':'Nova Command','mosaic-pro':'Mosaic Pro','ivory-lounge':'Ivory Lounge'},brand={textContent:''};
const layoutContext=vm.createContext({document:{querySelector:()=>shell,activeElement:null},isApprovedStyle:style=>style in names,approvedStyles:names,$:()=>brand});
vm.runInContext(arrangement,layoutContext);
for(const [style,expected] of Object.entries(expectedOrders)){
 vm.runInContext('reorderRemoteGroups(document.querySelector(),'+JSON.stringify(['flat','glass','3d'].includes(style)?'classic':style)+')',layoutContext);
 assert.deepEqual(shell.children.map(node=>node.selector),expected);
 assert.equal(shell.dataset.premiumLayout,style);
 assert.equal(split.firstElementChild,style==='mosaic-pro'?apps:numbers);
 assert.equal(new Set(shell.children).size,9);
}
for(const style of ['orbit','mosaic','frost','flat','glass','3d']){
 vm.runInContext('reorderRemoteGroups(document.querySelector(),'+JSON.stringify(['flat','glass','3d'].includes(style)?'classic':style)+')',layoutContext);
 assert.equal(new Set(shell.children).size,9);
}
assert.deepEqual(shell.children.map(node=>node.selector),defaultGroups);
assert.equal(split.firstElementChild,numbers);
assert.equal(shell.dataset.premiumLayout,undefined);
console.log('HayCast nine main group orders preserve the original nodes; browser checks the relocated controls.');

// Execute the actual PWA download code with a mock TV; check bytes, progress,
// cancellation and that a revoked scope cannot begin a request.
const transferSource=pwaHtml.slice(pwaHtml.indexOf('let downloadAbort=null'),pwaHtml.indexOf('let mirrorTimer=null'));
const transmitted=new Uint8Array(300000).map((_,i)=>i%251),writes=[],reports=[],progress={value:0};
let calls=0,aborted=false,closed=false,fail=false;
const transferContext=vm.createContext({
 approved:true,grantedScopes:new Set(['media']),base:'https://example.org/v1/tv/',token:'mock',
 window:{showSaveFilePicker:async()=>({createWritable:async()=>({write:async data=>writes.push(new Uint8Array(data)),close:async()=>{closed=true},abort:async()=>{aborted=true}})})},
 $:id=>id==='fileProgress'?progress:null,status:message=>reports.push(message),AbortController,URL,Blob,Number,Uint8Array,
 api:async path=>{calls++;const offset=Number(new URL(path,'https://example.org').searchParams.get('offset'));const bytes=transmitted.slice(offset,offset+256*1024);return {ok:true,arrayBuffer:async()=>fail?new ArrayBuffer(1):bytes.buffer}},
 transferId:'',transferCancelRequested:false
});
vm.runInContext(transferSource,transferContext);
await vm.runInContext("downloadTransfer({id:'file-a',name:'sample.pdf',bytes:300000})",transferContext);
assert.equal(calls,2);assert.equal(progress.value,100);assert.equal(closed,true);
assert.deepEqual(Buffer.concat(writes.map(x=>Buffer.from(x))),Buffer.from(transmitted));
vm.runInContext("grantedScopes.clear()",transferContext);
await vm.runInContext("downloadTransfer({id:'file-a',name:'sample.pdf',bytes:300000})",transferContext);
assert.equal(calls,2);
vm.runInContext("grantedScopes.add('media')",transferContext);
fail=true;
await vm.runInContext("downloadTransfer({id:'file-a',name:'sample.pdf',bytes:300000})",transferContext);
assert.equal(aborted,true);assert.match(reports.at(-1),/Eksik/);
console.log('HayCast PWA bounded file download bytes, progress, scope and failed-chunk abort passed.');
