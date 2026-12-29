import assert from 'node:assert/strict';
import {spawn} from 'node:child_process';
import {createServer} from 'node:net';
import {once} from 'node:events';
import {readFileSync} from 'node:fs';
import {runInNewContext} from 'node:vm';
const probe=createServer();probe.listen(0,'127.0.0.1');await once(probe,'listening');const port=probe.address().port;await new Promise(ok=>probe.close(ok));
const url='http://127.0.0.1:'+port;
const server=spawn(process.execPath,['server/index.js'],{env:{...process.env,HOST:'127.0.0.1',PORT:String(port),TLS_CERT:'',TLS_KEY:''},stdio:['ignore','pipe','inherit']});
const sockets=[];
try{
  await Promise.race([once(server.stdout,'data'),new Promise((_,reject)=>setTimeout(()=>reject(Error('Startup timeout')),5000).unref())]);
  assert.equal((await (await fetch(url+'/v41/health')).json()).protocol,41);
  const source=['config','binary','wire','cloud'].map(f=>readFileSync('web/'+f+'.js','utf8')).join('\n');
  function client(){
    const data=new Map();
    const ctx={TextEncoder,TextDecoder,performance,crypto,atob,btoa,URL,setTimeout,clearTimeout,localStorage:{getItem:k=>data.get(k)||null,setItem:(k,v)=>data.set(k,v)},WebSocket:class extends WebSocket{constructor(address){super(address);sockets.push(this)} }};
    const c=runInNewContext(source+';const codec=RiftCodec();({configure:CloudMatch.configure,host:CloudMatch.host,binary:CloudMatch.binary,request:(a,d)=>CloudMatch.request(a,{...d,lootVer:codec.revision()},codec.receive)})',ctx);
    assert.equal(c.host(),'');assert(!c.configure('http://example.com'));assert(c.configure(url));assert.equal(c.host(),url);
    return c;
  }
  const a=client(),b=client(),c=client(),d=client();
  const one=await a.request('create',{name:'Delhi',mode:'solo'});
  const two=await c.request('create',{name:'Nepal',mode:'solo'});
  assert.notEqual(one.code,two.code);
  const g=await b.request('join',{code:one.code,name:'Friend'});
  const h=await d.request('join',{code:two.code,name:'Other'});
  const args=(r,fields={})=>({code:r.code,key:r.key,round:1,...fields});
  assert(a.binary()&&b.binary()&&c.binary()&&d.binary());
  const started=await a.request('start',args(one));
  assert.equal(started.host,false);
  await c.request('start',args(two));
  await new Promise(ok=>setTimeout(ok,2700));
  for(let i=1;i<=12;i++){
    const [x,y]=await Promise.all([a.request('sync',args(one,{riftTag:i,input:{seq:i,move:1,fire:true}})),b.request('sync',args({...g,code:one.code},{riftTag:i,input:{seq:i,move:-1}})),c.request('sync',args(two,{riftTag:i,input:{seq:i}})),d.request('sync',args({...h,code:two.code},{riftTag:i,input:{seq:i}}))]);
    assert.equal(x.state.players.length,2);assert.equal(y.state.players.length,2);
    assert(!x.state.players.some(p=>p.name==='Nepal'||p.name==='Other'));
  }
  await Promise.all([a.request('leave',args(one)),b.request('leave',args({...g,code:one.code})),c.request('leave',args(two)),d.request('leave',args({...h,code:two.code}))]);
  console.log('PASS standalone HTTP health, configurable endpoint, four real WebSocket clients, binary negotiation, two isolated rooms, match start, synchronized inputs and leave');
}finally{
  for(const socket of sockets)socket.close();
  server.kill('SIGTERM');await once(server,'exit');
}
