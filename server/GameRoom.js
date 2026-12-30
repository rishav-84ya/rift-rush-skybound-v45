import {NativeRelay} from './Relay.js';
import {CupRoom} from '../circuit/Room.js';
import {ArcRoom} from '../arc/server/GameRoom.js';
import {StormRoom} from '../storm/server/GameRoom.js';
import {NovaRoom} from '../nova/server/GameRoom.js';
import "../web/binary.js";
import { DurableObject } from 'cloudflare:workers';
import { Match, STEP, encode } from './match.js';

// Standard WebSockets intentionally keep this instance active throughout play.
// Lobby housekeeping is slow. Empty rooms have no recurring timer.
export class GameRoom41 extends DurableObject {
  peers=new Set();
  bytes=0; intervals=0; late=0;
  fetch(request){
    if(['11','13','14','18'].includes(new URL(request.url).searchParams.get('nova'))){
      this.league??=new NativeRelay();
      return this.league.fetch(request);
    }
    if(new URL(request.url).searchParams.get('nova')==='10'){
      this.cup??=new CupRoom();
      return this.cup.fetch(request);
    }
    if(new URL(request.url).searchParams.get('nova')==='9'){
      this.arc??=new ArcRoom();
      return this.arc.fetch(request);
    }
    if(new URL(request.url).searchParams.get('nova')==='8'){
      this.storm??=new StormRoom();
      return this.storm.fetch(request);
    }
    if(new URL(request.url).searchParams.get('nova')==='5'){
      this.nova??=new NovaRoom();
      return this.nova.fetch(request);
    }
    if(this.peers.size>=20)return new Response('Room busy',{status:429});
    this.game??=new Match(new URL(request.url).pathname.split('/').pop());
    const [client,ws]=Object.values(new WebSocketPair());
    ws.binaryType='arraybuffer';ws.accept();
    const drop=()=>{
      if(this.peers.delete(peer))this.game.close(peer,Date.now());
    };
    const peer={
      since:Date.now(),budget:120,
      end:(code,msg)=>{drop();try{ws.close(code,msg)}catch{}},
      reply:(rid,v,small)=>{
        try{const payload=encode(rid,v,small,peer.binary);ws.send(payload);this.bytes+=payload.byteLength??payload.length}
        catch{peer.end(1011,'Delivery failed')}
      }
    };
    this.peers.add(peer);
    ws.addEventListener('close',drop);
    ws.addEventListener('error',drop);
    ws.addEventListener('message',e=>{
      const now=Date.now();
      if(now-peer.since>=1000){peer.since=now;peer.budget=120}
      if(--peer.budget<0||(e.data.byteLength??e.data.length)>4096)
        return peer.end(1008,'Input limit');
      try{
        const text=typeof e.data==='string';
        if(!text&&!peer.binary)return peer.end(1008,'Negotiate first');
        const d=text?JSON.parse(e.data):globalThis.Binary45.decode(e.data);
        if(d?.binary45===true)peer.binary=true;
        // When a timer is late, use the next socket event to service its
        // deadline first. Incoming controls must never rewind the room.
        if(this.timer&&this.active&&now>=this.deadline){
          clearTimeout(this.timer);this.timer=null;
          this.step(now);
          if(!this.peers.has(peer))return;
        }
        const answer=this.game.receive(peer,d,now);
        if(answer)peer.reply(Number.isSafeInteger(d?.rid)?d.rid:0,answer);
        if(answer?.ok&&d.action==='leave')peer.end(1000,'Left');
        else this.schedule();
      }catch(err){console.error(err.message);peer.end(1008,'Invalid request')}
    });
    setTimeout(()=>{if(!peer.key&&this.peers.has(peer))peer.end(1008,'Join timeout')},7000);
    return new Response(null,{status:101,webSocket:client});
  }
  schedule(){
    const active=this.game.world?.stage==='playing';
    if(this.timer&&active===this.active)return;
    clearTimeout(this.timer);this.timer=null;
    if(!this.game.world){this.deadline=0;return}
    const now=Date.now(),step=active?STEP:500;
    // Anchor to the last deadline, avoiding progressive drift or catch-up bursts.
    if(!this.deadline||this.active!==active||now-this.deadline>=step)this.deadline=now;
    this.active=active;
    this.deadline+=step;
    this.timer=setTimeout(()=>{
      this.timer=null;
      this.step(Date.now());
    },Math.max(1,Math.round(this.deadline-now)));
  }
  step(now){
    if(this.active){
      if(now-this.deadline>16)this.late++;
      if(++this.intervals===300){
        console.log(JSON.stringify({event:'match45',connections:this.peers.size,lateTicks:this.late,ticks:this.intervals,outBytes:this.bytes}));
        this.intervals=this.late=this.bytes=0;
      }
    }
    try{this.game.tick(now)}
    catch(err){
      console.error('V41 simulation stopped',err.message);
      for(const p of this.peers)p.end(1011,'Match interrupted');
      this.game=new Match(this.game.code);
    }
    this.schedule();
  }
}
