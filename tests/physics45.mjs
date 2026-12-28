import {Match,STEP} from '../server/match.js';
const engine=SkyfallLocal.online;
const times=[],frames=[],advance=engine.advance;
engine.advance=(...args)=>{
 const start=performance.now();
 advance(...args);
 times.push(performance.now()-start);
};
const m=new Match('234521'),peers=Array.from({length:8},()=>({reply(){},end(){}}));
let now=1e6,rid=0;
const send=(p,action,data={})=>m.receive(p,{action,protocol:41,code:m.code,key:p.key,round:1,rid:++rid,...data},now);
send(peers[0],'create',{mode:'teams',format:'4v4',rules:{fly:true,ammo:true,bombs:true}});
for(const p of peers.slice(1))send(p,'join');
send(peers[0],'start');
for(let i=1;i<=2100;i++){
 now+=STEP;
 for(const [j,p] of peers.entries())send(p,'sync',{riftTag:i,input:{seq:i,fire:true,aim:Math.cos(i/9+j)*3,move:Math.sin(i/14+j),jet:i%40<15}});
 const start=performance.now();m.tick(now);frames.push(performance.now()-start)
}
if(times.length!==2100)throw Error('Incomplete run');
for(const [name,set] of Object.entries({advance:times,tickWithoutNetwork:frames})){
 const sampled=set.slice(300).sort((a,b)=>a-b);
 console.log(name,'ms n=1800 median/p95/p99',...[.5,.95,.99].map(v=>sampled[Math.ceil(v*1800)-1].toFixed(3)))
}
