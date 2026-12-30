// One Durable Object per 6 digit PIN. Seat zero simulates the game on the host phone.
export class NativeRelay {
 peers = new Map()
 fetch(request) {
  const host = new URL(request.url).searchParams.get('role')==='host'
  const native14=['14','18'].includes(new URL(request.url).searchParams.get('nova'))
  const slot = host ? 0 : [1,2,3,4,5,6,7].find(i=>i<this.cap&&!this.peers.has(i))
  if (host ? this.peers.size>0 : (!this.peers.has(0)||!slot||this.locked)) return new Response('Room unavailable',{status:409})
  if(host){this.locked=false;this.cap=native14?Math.max(2,Math.min(8,Math.floor(Number(new URL(request.url).searchParams.get('cap'))||8))):8}
  const [client,ws]=Object.values(new WebSocketPair())
  ws.binaryType='arraybuffer'
  ws.accept()
  this.peers.set(slot,ws)
  const drop=()=>{
   if(this.peers.get(slot)!==ws)return
   this.peers.delete(slot)
   if(host){
    for(const other of this.peers.values())try{other.close(1000,'Host left')}catch{}
    this.peers.clear()
   }else try{this.peers.get(0)?.send(new Uint8Array([2,slot]))}catch{}
  }
  let tokens=90,last=Date.now(),hello=false
  ws.addEventListener('close',drop)
  ws.addEventListener('error',drop)
  ws.addEventListener('message',({data})=>{
   if(this.peers.get(slot)!==ws)return
   const now=Date.now()
   tokens=Math.min(90,tokens+(now-last)*.06)-1
   last=now
   const b=data instanceof ArrayBuffer?new Uint8Array(data):null
   if(tokens<0||!b||b.length<2||b.length>(host?16384:64)||
     (host?b[0]!==5:(!hello?b[0]!==3||b.length!==(native14?10:5):b[0]!==4||b.length!==21))){
    drop();ws.close(1008,'Invalid frame');return
   }
   if(host){
    if(b[1]===1)this.locked=true
    for(const [id,peer] of this.peers)if(id&&!(peer.bufferedAmount>48000))try{peer.send(b)}catch{}
   }else{
    hello=true;b[1]=slot
    try{this.peers.get(0)?.send(b)}catch{drop()}
   }
  })
  ws.send(new Uint8Array([1,slot]))
  return new Response(null,{status:101,webSocket:client})
 }
}
