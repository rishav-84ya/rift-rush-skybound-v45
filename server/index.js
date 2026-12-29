import {createServer as httpServer} from 'node:http';
import {createServer as httpsServer} from 'node:https';
import {readFileSync} from 'node:fs';
import {WebSocketServer,WebSocket} from 'ws';
import '../web/binary.js';
import {Match,STEP,encode} from './match.js';

const host=process.env.HOST||'127.0.0.1', port=Number(process.env.PORT||8741);
const maxRooms=Number(process.env.MAX_ROOMS||64), maxPeers=Number(process.env.MAX_PEERS||256);
if(!Number.isInteger(port)||port<1||port>65535||![maxRooms,maxPeers].every(n=>Number.isInteger(n)&&n>0))throw Error('Invalid server limits');
const rooms=new Map();
const health={build:45,binary:true,modes:['solo','teams'],maxPlayers:8,defaultHP:250,protocol:41,targetHz:30,physicsHz:120};
const request=(req,res)=>{
  if(req.method==='GET'&&req.url==='/v41/health'){
    res.writeHead(200,{'Content-Type':'application/json','Cache-Control':'no-store'});
    return res.end(JSON.stringify(health));
  }
  res.writeHead(/^\/v41\/room\/\d{6}$/.test(req.url)?426:404);res.end();
};
const tls=process.env.TLS_CERT&&process.env.TLS_KEY;
if(Boolean(process.env.TLS_CERT)!==Boolean(process.env.TLS_KEY))throw Error('Set both TLS_CERT and TLS_KEY');
const server=tls?httpsServer({cert:readFileSync(process.env.TLS_CERT),key:readFileSync(process.env.TLS_KEY)},request):httpServer(request);
const wss=new WebSocketServer({noServer:true,maxPayload:4096,perMessageDeflate:false});
server.on('upgrade',(req,socket,head)=>{
  const pin=/^\/v41\/room\/(\d{6})$/.exec(req.url)?.[1];
  const room=rooms.get(pin);
  if(!pin||wss.clients.size>=maxPeers||(!room&&rooms.size>=maxRooms)||room?.peers.size>=20){
    socket.end('HTTP/1.1 503 Service Unavailable\r\nConnection: close\r\n\r\n');return;
  }
  wss.handleUpgrade(req,socket,head,ws=>wss.emit('connection',ws,pin));
});
wss.on('connection',(ws,pin)=>{
  ws._socket?.setNoDelay(true);
  let room=rooms.get(pin);
  if(!room){room={game:new Match(pin),peers:new Set()};rooms.set(pin,room)}
  let since=Date.now(),budget=120;
  const drop=()=>{clearTimeout(joinTimer);if(room.peers.delete(peer))room.game.close(peer,Date.now());};
  const peer={
    end(code=1000,msg='Closed'){drop();if(ws.readyState===WebSocket.OPEN)ws.close(code,msg);},
    reply(rid,v,small){
      try{
        if(ws.readyState!==WebSocket.OPEN||ws.bufferedAmount>262144)return peer.end(1013,'Slow connection');
        ws.send(encode(rid,v,small,peer.binary));
      }catch{peer.end(1011,'Delivery failed')}
    }
  };
  room.peers.add(peer);
  const joinTimer=setTimeout(()=>{if(!peer.key)peer.end(1008,'Join timeout')},7000);
  ws.on('close',drop);ws.on('error',drop);
  ws.on('message',(data,binary)=>{
    const now=Date.now();
    if(now-since>=1000){since=now;budget=120}
    if(--budget<0)return peer.end(1008,'Input limit');
    try{
      if(binary&&!peer.binary)return peer.end(1008,'Negotiate first');
      const d=binary?globalThis.Binary45.decode(data):JSON.parse(data.toString());
      if(d?.binary45===true)peer.binary=true;
      const answer=room.game.receive(peer,d,now);
      if(answer)peer.reply(Number.isSafeInteger(d?.rid)?d.rid:0,answer);
      if(answer?.ok&&d.action==='leave')peer.end(1000,'Left');
    }catch{peer.end(1008,'Invalid request')}
  });
});
let deadline=performance.now()+STEP;
let timer;
function tick(){
  const now=Date.now();
  for(const [pin,room] of rooms){
    try{if(room.game.world)room.game.tick(now)}
    catch{for(const p of room.peers)p.end(1011,'Match interrupted');rooms.delete(pin);continue}
    if(!room.game.world&&!room.peers.size)rooms.delete(pin);
  }
  const current=performance.now();
  deadline=Math.max(deadline+STEP,current+1);
  timer=setTimeout(tick,Math.max(1,deadline-current));
}
server.listen(port,host,()=>{console.log('Rift V45 listening on '+(tls?'https':'http')+'://'+host+':'+port);tick()});
function shutdown(){clearTimeout(timer);for(const ws of wss.clients)ws.terminate();wss.close();server.close();}
process.on('SIGTERM',shutdown);process.on('SIGINT',shutdown);
