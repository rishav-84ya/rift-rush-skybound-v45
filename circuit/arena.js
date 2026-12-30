'use strict';
// Classic script in WebView, isolated module in the Worker. Units match the original art.
globalThis.RedCircuit=(()=>{
const W=1408,H=704,dt=1/60,clamp=(x,a,b)=>Math.max(a,Math.min(b,x));
function arena(name,weather,color,sky,half,full){
 const paths=full.slice();
 for(const pts of half){
  paths.push(pts);const mirror=[];
  for(let j=pts.length-2;j>=0;j-=2)mirror.push(W-pts[j],pts[j+1]);
  paths.push(mirror)
 }
 const rails=[],spawns=[];
 paths.forEach((p,i)=>{
  for(let j=2;j<p.length;j+=2){
   const x=p[j-2],y=p[j-1],u=p[j],v=p[j+1];
   rails.push({x,y,u,v,i});
   if(u-x>=72&&y>77&&Math.abs(v-y)<13)spawns.push([Math.round((x+u)/2),(y+v)/2]);
  }
 });
 return {name,weather,color,sky,paths,rails,spawns}
}
const maps=[
 arena('Glacier Run','snow','#a5edff','#587e9a',[
 [0,159,106,164,226,163,314,162,360,174,405,166,437,154],
 [465,103,560,97,626,97],[438,163,555,155,644,160],[41,270,192,269,252,275,297,289,350,278,410,300,450,315,509,314,549,305],
 [513,239,581,239],[18,396,175,397,216,407,288,409,348,381,383,380,426,392,519,419,565,419,615,448],
 [116,444,238,445],[119,551,234,553,263,535,292,505,354,505,377,519,415,507,455,502,506,501,557,508],
 [225,601,322,604,360,585,422,581,485,566],[350,654,438,652,467,646,487,650,521,662]
 ],[[651,64,760,64],[591,282,813,282],[587,366,822,366],[607,447,797,447],[645,550,763,550],[531,599,877,599],[505,662,901,662]]),
 arena('Cinder Gate','ash','#ff9762','#754046',[
 [0,201,93,198,179,200,311,198,377,207,419,210,470,198,520,199,547,193,659,202],
 [200,115,306,115,390,128,448,136,544,125,626,129],
 [105,308,209,308,254,318,293,355,463,355,504,340],
 [168,467,289,467,358,466,411,487,463,484,509,497,597,499],[484,414,542,414],
 [114,609,225,608,316,614,456,615,531,606,589,602]
 ],[[630,128,772,128],[517,341,889,341],[564,502,844,502],[566,604,842,604]]),
 arena('Ironworks','rain','#ffca62','#485561',[],[
 [0,209,396,209,451,211,822,211,874,210,1408,210],[222,124,331,124],[725,138,804,138],[916,132,973,132],[1145,151,1291,151],
 [26,320,130,320],[216,320,330,320],[419,321,566,321,629,311,708,319],[772,329,1000,329],[1125,328,1307,328,1348,333,1389,317],
 [200,426,342,426,404,423,620,423,703,389],[700,430,989,430],[1124,423,1280,423],[1343,470,1408,470],
 [0,531,327,531],[399,533,797,533],[875,532,1052,532],[1087,534,1370,534],[0,619,303,619,410,615,745,615,838,618,1408,618]
 ]),
 arena('Old Canopy','rain','#a8ee88','#5a8876',[
 [0,227,187,227,241,230,308,227,451,228,498,218,546,221,583,218],
 [427,98,509,98,561,106,647,114],[36,348,184,348],[306,346,441,346,502,342,627,346,666,323],
 [208,419,274,419],[113,443,244,443,310,428,368,429,409,439,528,439,596,443],
 [0,553,61,567,187,566,250,557,413,557,476,563,571,560],[155,667,262,667,312,677,458,676]
 ],[[643,114,706,117,781,113],[555,220,854,220],[657,323,754,323],[561,442,850,442],[558,560,839,560],[453,676,700,670,950,676]]),
 arena('Prism Hollow','dust','#9ce3ff','#3f597a',[],[
 [0,182,148,182,212,192,337,192,465,194,666,194,708,200,762,192,903,191,1050,198,1117,185,1291,181,1408,188],
 [39,307,218,307,319,311,466,311,534,313,596,317,665,313,742,313,800,305,915,305,1013,313,1082,312,1134,290,1209,303,1367,303],
 [114,397,246,408,311,407,424,412,528,405,659,405,725,403,840,402,936,413,980,404,1035,402,1190,400,1316,396],
 [45,515,238,515,302,527,393,527,433,533,487,521,599,521],[792,519,910,519,958,526,1034,532,1122,529,1208,521,1342,517],
 [0,631,136,636,273,635,353,630,476,638,556,638],[619,649,777,649],[822,638,1009,638,1097,642,1206,638,1408,636]
 ]),
 arena('Pulse Station','dust','#63f5fb','#264966',[
 [0,192,246,192,299,193,499,193,546,192],
 [126,105,281,105],[326,135,384,135],[442,114,528,114],
 [100,294,278,294,309,300,412,300],[483,294,598,294],
 [0,370,118,370,191,394,361,394,433,385,533,385,610,385],
 [182,485,335,485,399,471,454,471,517,460],[42,616,356,616,416,612,563,613,607,612]
 ],[[514,191,899,191],[603,383,803,383],[514,460,904,460],[575,615,823,615]]),
 arena('Salt Wreck','bubbles','#7ee9e8','#14526c',[],[
 [0,182,108,181,185,189,374,192,479,195,586,195],[789,190,912,189,1027,191,1188,192,1295,185,1408,190],
 [137,302,248,302,295,284,326,263,355,274,413,275,452,260,530,256],[901,235,997,250,1054,282,1126,297,1208,297,1292,291],
 [0,421,121,412,230,423,303,405],[397,376,469,398,553,434,630,440,713,423,797,398,896,355,947,331],[1018,407,1137,396,1254,415,1320,411],
 [89,537,187,537,251,557,332,557,391,570],[455,557,552,556],[577,572,655,535,703,521,818,525,912,529,969,544],
 [1016,546,1136,542,1227,547,1313,549],[0,655,142,662,227,673,368,665,446,686,523,684,584,666,692,666,769,661,861,670,982,666,1093,672,1226,660,1408,654]
 ]),
 arena('Neon Meridian','rain','#ff96ce','#51365c',[
 [0,195,126,195,182,180,263,180,303,213,381,213],[382,141,527,141,553,156,642,156],
 [0,307,106,306,170,321,251,321],[362,313,549,313],
 [133,434,307,434,354,455,431,455,475,444,547,444],
 [257,533,402,533,435,493,547,493,610,509],[0,606,152,605,213,621,399,621,455,615,571,615]
 ],[[583,200,828,200],[545,367,860,367],[588,502,826,502],[515,615,886,615]])
];
function yAt(r,x){return r.y+(r.v-r.y)*(x-r.x)/(r.u-r.x)}
// Samples come from the very same rail used for bullet tests and rendering.
function floorAt(map,x,lo,hi){
 let best=Infinity;
 for(const r of map.rails)if(x>=r.x&&x<=r.u){
  const y=yAt(r,x);
  if(y>=lo&&y<=hi&&y<best)best=y
 }
 return best
}

const guns=[
 ['Vandal','Rifle',22,30,.107,720,.018,1,1.28,21],
 ['Sidewinder','SMG',13,42,.065,626,.036,1,1.12,17],
 ['Deadeye','Sniper',103,5,.78,1160,.001,1,1.68,26],
 ['Bison','Shotgun',16,8,.61,540,.14,6,1.54,22],
 ['Peregrine','Pistol',41,12,.235,740,.013,1,.86,12],
 ['Volta','LMG',19,88,.099,672,.035,1,2.55,24],
 ['Mako','Carbine',30,24,.144,820,.016,1,1.25,21],
 ['Hornet','SMG',16,34,.071,585,.048,1,1.07,16],
 ['Talon','Marksman',65,10,.392,995,.005,1,1.4,25],
 ['Breaker','Scattergun',14,10,.39,560,.118,5,1.77,20],
 ['Sirocco','Rifle',25,32,.115,760,.024,1,1.48,22],
 ['Judge','Revolver',71,6,.46,790,.011,1,1.1,14]
].map(([name,type,dmg,cap,delay,speed,spread,count,load,len],id)=>({id,name,type,dmg,cap,delay,speed,spread,count,load,len,range:count>1?350:speed>900?1400:830}));
const finishes=['#ffac36','#61f6f6','#ff477c'];
// The Red Circuit is a five-stage tournament. Every bout has its own victory condition.
const chapters=['Open trials','The qualifiers','Quarterfinals','Semifinals','Championship'];
const series=[
 ['Cold entry',0,'hunt',2,1,95,5,'Your brother Kiran entered the Circuit and never came home. Win an entry pass to follow him.'],
 ['A stolen badge',2,'relay',2,1,95,5,'The dock clerk hid his badge in the relay logs. Stand inside each marked ring to copy them.'],
 ['The gatekeeper',1,'boss',1,1,100,4,'The keeper recognizes the badge. Defeat him before he burns the entry ledger.'],
 ['Green silence',3,'hold',36,2,55,4,'The ledger names a team called Ash. Keep their scouts busy while your contact gets out.'],
 ['Salt in the wire',6,'relay',3,2,100,4,'A wrecked relay still carries a voice. Capture three signals to unscramble it.'],
 ['Glass teeth',4,'hunt',5,2,100,4,'It is Kiran. He is alive in the upper bracket. Break the blockade in the mines.'],
 ['After dark',7,'duel',4,1,82,4,'The quarterfinal draw pits you against Vex. Reach four eliminations before Vex does.'],
 ['Black current',5,'relay',3,2,78,3,'Ash is rigging the draw from the station. Capture the terminals and expose the fixed matches.'],
 ['Thin ice',0,'boss',1,2,80,3,'The referee sends his enforcer. Drop the crowned fighter and leave the escort behind.'],
 ['Night shift',2,'hunt',7,3,105,4,'A blackout gives Kiran time to escape. Clear the factory gate before the lights return.'],
 ['Red tide',6,'hold',52,3,70,3,'Kiran boards a salvage ship. Draw the hunters away until the ship clears the harbor.'],
 ['Ash oath',1,'duel',5,1,84,3,'Vex returns with a heavy rifle. Win the rematch to take the last seat in the finals.'],
 ['Hostile ground',3,'relay',4,3,96,3,'The arena feed is live. Hold four uplinks to broadcast the ledger to every district.'],
 ['Zero hour',5,'hunt',9,3,108,3,'The crowd turns on Ash. Nine guards stand between you and the champion.'],
 ['Last light',7,'boss',1,3,100,2,'Defeat Marshal Ash under the neon crown. His circuit ends here. Bring Kiran home.']
].map(([title,map,mode,target,bots,seconds,lives,story],i)=>({title,map,mode,target,bots,seconds,lives,story,level:i+1,chapter:chapters[Math.floor(i/3)]}));
const objective=m=>({hunt:'Get '+m.target+' eliminations',relay:'Secure '+m.target+' beacons',hold:'Survive '+m.target+' seconds',duel:'Win the race to '+m.target,boss:'Defeat the champion',solo:'First to '+m.target,teams:'Team race to '+m.target})[m.mode];
function create(cfg={}){
 const level=series[cfg.level-1],map=clamp(cfg.map|0,0,7);
 const mode=cfg.teams?'teams':'solo',goal=[5,10,15].includes(cfg.target)?cfg.target:10;
 const rule=level||{level:0,map,mode,seconds:300,target:goal,lives:0,bots:clamp(cfg.bots|0,0,7)};
 return {map:rule.map,mode:rule.mode,target:rule.target,level:rule.level,time:rule.seconds,elapsed:0,stage:'lobby',players:[],shots:[],events:[],serial:0,clock:0,scores:[0,0],progress:0,capture:0,lives:rule.lives,botCount:rule.bots,win:null}
}
const valid=(v,f)=>Number.isInteger(v)&&guns[v]?v:f;
function add(g,c={},bot=false){
 if(g.players.length>=8||g.stage!=='lobby')throw Error('Room unavailable');
 const id=[0,1,2,3,4,5,6,7].find(i=>!g.players.some(p=>p.id===i)),boss=bot&&id===1&&g.mode==='boss';
 const a=valid(c.gun,0),b=valid(c.spare,1);
 const max=boss?230+g.level*23:bot?85+4*g.level:g.level?200:160;
 const p={id,bot,boss,side:g.level?(bot?1:0):g.mode==='teams'?id%2:id,name:(''+(c.name||'Rook')).trim().slice(0,14)||'Rook',max,skin:clamp(c.skin|0,0,2),kit:[a,b===a?(a+1)%guns.length:b],kills:0,deaths:0,x:0,y:0,seq:0,aim:0,cmd:0};
 g.players.push(p);return p
}
function event(g,k,x,y,v=0){g.events.push([++g.serial,k,Math.round(x),Math.round(y),v]);if(g.events.length>20)g.events.shift()}
function spawn(g,p,first){
 const m=maps[g.map];
 let best=-Infinity,spot;
 const rivals=g.players.filter(q=>q!==p&&q.side!==p.side&&q.hp>0);
 for(const s of m.spawns){
  const d=rivals.length?Math.min(...rivals.map(q=>Math.hypot(q.x-s[0],q.y-s[1]))):280;
  let rank=g.level?-Math.abs(d-(first?211:286))+Math.random()*80:Math.min(d,690)+Math.random()*125;
  if(!p.id&&first)rank=-Math.hypot(s[0]-535,s[1]-335);
  if(d<125||s[1]>650)rank-=300;
  if(g.players.some(q=>q!==p&&q.hp>0&&Math.hypot(q.x-s[0],q.y-s[1])<78))rank-=10000;
  if(rivals.length&&first&&g.level)rank-=Math.abs(s[1]-g.players[0].y)*1.9;
  if(rank>best){spot=s;best=rank}
 }
 Object.assign(p,{x:spot[0],y:spot[1],vx:0,vy:0,fuel:100,hp:p.max,dead:0,cool:0,slot:0,ammo:p.kit.map(i=>guns[i].cap),reload:0,jet:false,empty:false,dropHeld:false,age:0,action:"",ground:true,down:false,shield:first?.65:1.2,grenades:2,blast:0,think:0,aim:p.id?Math.PI:0,input:{},flash:0,hit:0,fall:0,walk:0});
}
function point(g){
 const spots=maps[g.map].spawns;
 const ideal=[[.53,.6],[.24,.4],[.77,.27],[.42,.78]][g.progress%4];
 const score=s=>Math.hypot(s[0]-W*ideal[0],s[1]-H*ideal[1]);
 g.beacon=spots.reduce((a,b)=>score(a)<score(b)?a:b);g.capture=0
}
function start(g){
 if(g.stage!=='lobby'||!g.players.length)throw Error('Waiting for players');
 for(let b=0;b<g.botCount&&g.players.length<8;b++){
  const boss=b===0&&g.mode==='boss';
  add(g,{name:boss?['Keeper','Havoc','Ash'][g.level===3?0:g.level===9?1:2]:g.mode==='duel'?'Vex':['Vex','Juno','Spike','Nox','Nyx','Slate','Lock'][b],skin:(b+2)%3,gun:boss?5:[4,0,1,3,10,8,7,6,11][(g.level+b)%9],spare:7},true)
 }
 if(g.mode==="teams")g.players.forEach((p,i)=>p.side=i%2);
 if(g.players.length<2)throw Error('Waiting for a friend');
 g.players.forEach(p=>spawn(g,p,true));g.stage='playing';if(g.mode==='relay')point(g)
}
function input(p,i={}){
 if(!p||!Number.isSafeInteger(i.seq)||i.seq<=p.seq)return;
 p.seq=i.seq;p.age=0;
 p.input={mx:clamp(+i.mx||0,-1,1),my:clamp(+i.my||0,-1,1),aim:clamp(+i.aim||0,-Math.PI,Math.PI),fire:!!i.fire};
 if(i.cmd>p.cmd&&Number.isSafeInteger(i.cmd)){p.cmd=i.cmd;p.action=['swap','reload','grenade'].includes(i.action)?i.action:''}
}
function move(p,i,m){
 const mx=i.mx||0,my=i.my||0,ice=m.weather==='snow',jet=my<-.34&&p.fuel>0&&!p.empty;
 p.jet=jet;p.fall=Math.max(0,p.fall-dt);
 p.vx+=(mx*163-p.vx)*(1-Math.exp(-dt*(p.ground&&ice?10:23)));
 const old=p.y;
 p.x=clamp(p.x+p.vx*dt,9,W-9);
 if(jet){
  p.vy+=(-227*Math.max(.5,-my)-p.vy)*.21;p.fuel=Math.max(0,p.fuel-25*dt);p.empty=!p.fuel
 }else{
  p.vy=Math.min(360,p.vy+(my>.56?1350:745)*dt);
  p.fuel=Math.min(100,p.fuel+dt*(p.ground?44:10));if(p.fuel>23)p.empty=false
 }
 if(my>.78&&p.ground&&!p.dropHeld&&p.y<606){p.fall=.18;p.vy=142}
 p.dropHeld=my>.78;
 const ny=Math.max(36,p.y+p.vy*dt);
 const f=jet||p.fall?Infinity:floorAt(m,p.x,old-(p.ground?4:.1),ny+(p.ground?4:0));
 p.ground=Number.isFinite(f);p.y=p.ground?f:ny;
 if(p.ground)p.vy=0;
 p.down=p.ground&&my>.28;p.walk+=Math.abs(p.vx)*dt;
}
function damage(g,p,q,n){
 if(!q.hp||q.shield>0||p.side===q.side)return;
 q.hp=Math.max(0,q.hp-n);q.hit=.11;
 if(q.hp)return;
 q.deaths++;p.kills++;q.dead=1.9;q.jet=false;event(g,'ko',q.x,q.y-19,p.id);
 if(g.level){
  if(!q.bot){g.lives--;if(!g.lives)end(g,1)}
  else if(q.boss)end(g,0);
  if(g.mode==='hunt'||g.mode==='duel'){g.progress=g.players[0].kills;if(p.kills>=g.target)end(g,p.side)}
 }else{
  const value=g.mode==='teams'?++g.scores[p.side]:p.kills;
  if(value>=g.target)end(g,p.side)
 }
}
function end(g,win){if(g.stage==='playing'){g.win=win;g.stage='done'}}
function bot(g,p){
 const targets=g.players.filter(q=>q.side!==p.side&&q.hp>0);
 if(!targets.length)return {};
 const d=q=>Math.hypot(p.x-q.x,p.y-q.y);
 const q=targets.reduce((a,b)=>d(a)<d(b)?a:b);
 const dx=q.x-p.x,dy=q.y-p.y,l=g.level||5,dir=Math.sign(dx),z=g.elapsed*2+p.id*4;
 p.think-=dt;
 if(p.think<=0){p.think=.29-.011*l;p.intent={mx:Math.abs(dx)>182?dir:Math.abs(dx)<68?-dir*.68:Math.sin(z)*.69,my:dy<-35?-.88:dy>42?1:Math.sin(z*1.75)>.96?-.7:0,aim:Math.atan2(dy+q.vy*.11,dx+q.vx*.12)+(Math.random()-.5)*(.35-l*.016),fire:d(q)<440&&Math.random()<.39+.029*l}}
 return p.intent||{}
}
function action(g,p,i){
 const w=guns[p.kit[p.slot]],cmd=p.action;p.action='';
 if(cmd==='swap'){p.slot=1-p.slot;p.reload=0;p.cool=.16;return}
 if(cmd==='reload'&&p.ammo[p.slot]<w.cap&&!p.reload)p.reload=w.load;
 const a=p.aim,dx=Math.cos(a),dy=Math.sin(a),y=p.y-(p.down?16:23),x=p.x+Math.sign(dx)*3;
 if(cmd==='grenade'&&p.grenades&&p.blast<=0){
  p.grenades--;p.blast=.75;g.shots.push({x,y,vx:dx*288,vy:dy*288-78,g:1,life:1.05,id:p.id})
 }
 if(!i.fire||p.cool>0||p.reload>0)return;
 if(p.ammo[p.slot]<=0){p.reload=w.load;return}
 p.ammo[p.slot]--;p.flash=.075;p.cool=w.delay*(p.bot?1.48-g.level*.021:1);p.shield=0;
 event(g,'fire',x+dx*(w.len-4),y+dy*(w.len-4),p.id);
 for(let j=0;j<w.count;j++){
  const ang=a+(Math.random()-.5)*2*w.spread;
  g.shots.push({x,y,vx:w.speed*Math.cos(ang),vy:w.speed*Math.sin(ang),life:w.range/w.speed,id:p.id,damage:Math.round(w.dmg*(p.bot?.49+.016*g.level:1)),skin:p.skin})
 }
}
function ordnance(g){
 const m=maps[g.map];
 for(const b of g.shots){
  const p=g.players.find(q=>q.id===b.id);if(!p){b.life=0;continue}
  b.life-=dt;
  if(b.g)b.vy+=dt*508;
  const old=b.y,x=b.x;b.x+=b.vx*dt;b.y+=b.vy*dt;
  if(b.x<0||b.x>W||b.y<0||b.y>H)b.life=0;
  if(b.g){
   const f=floorAt(m,b.x,old,b.y);
   if(Number.isFinite(f)){b.y=f-.4;b.vy*=-.51;b.vx*=.78}
   if(b.life<=0){event(g,'boom',b.x,b.y,p.id);for(const q of g.players)if(Math.hypot(b.x-q.x,b.y-q.y+15)<68)damage(g,p,q,117)}
   continue
  }
  // A segment intersects the actual inclined platform, including shallow shots.
  for(const r of m.rails){
   if(Math.max(x,b.x)<r.x||Math.min(x,b.x)>r.u)continue;
   const u=old-yAt(r,x),v=b.y-yAt(r,b.x);
   if(u*v>0||u===v)continue;
   const ix=x+(b.x-x)*u/(u-v);
   if(ix>=r.x&&ix<=r.u){b.life=0;event(g,'spark',ix,yAt(r,ix));break}
  }
  if(b.life<=0)continue;
  for(const q of g.players){
   if(q.side===p.side||q.hp<=0||q.shield>0)continue;
   const h=q.down?26:34,ex=b.x-x,ey=b.y-old;
   const t=clamp(((q.x-x)*ex+(q.y-h*.5-old)*ey)/(ex*ex+ey*ey||1),0,1);
   const X=x+t*ex,Y=old+t*ey;
   if(Math.abs(q.x-X)<=8.4&&q.y-Y>0&&q.y-Y<h){damage(g,p,q,Math.round(b.damage*(q.y-Y>h-8?1.55:1)));event(g,'spark',X,Y,q.id);b.life=0;break}
  }
 }
 g.shots=g.shots.filter(b=>b.life>0)
}
function tick(g){
 if(g.stage!=='playing')return;
 g.clock++;g.time-=dt;g.elapsed+=dt;
 for(const p of g.players){
  if(g.stage!=='playing')return;
  if(p.hp<=0){p.dead-=dt;if(p.dead<=0)spawn(g,p,false);continue}
  const i=p.bot?bot(g,p):(p.age+=dt,p.age>.34?{}:p.input||{});
  p.aim=Number.isFinite(i.aim)?i.aim:p.aim;
  for(const k of ['cool','shield','flash','hit','blast'])p[k]=Math.max(0,p[k]-dt);
  if(p.reload>0){p.reload=Math.max(0,p.reload-dt);if(!p.reload)p.ammo[p.slot]=guns[p.kit[p.slot]].cap}
  move(p,i,maps[g.map]);
  if(p.y>H+21){
   const rival=g.players.find(q=>q.side!==p.side);
   p.shield=0;if(rival)damage(g,rival,p,9999);else spawn(g,p,false);
   continue
  }
  action(g,p,i)
 }
 ordnance(g);
 if(g.mode==='relay'){
  const p=g.players[0],b=g.beacon;
  if(p.hp>0&&Math.hypot(p.x-b[0],p.y-b[1])<38)g.capture+=dt;
  else g.capture=Math.max(0,g.capture-dt*.28);
  if(g.capture>1.35){event(g,'pulse',...b);if(++g.progress>=g.target)end(g,0);else point(g)}
 }
 if(g.mode==='hold'&&(g.progress=Math.floor(g.elapsed))>=g.target)end(g,0);
 if(g.time<=0){
  if(g.level)end(g,1);
  else{
   const rank=g.mode==='teams'?g.scores:g.players.map(p=>p.kills),max=Math.max(...rank),a=rank.indexOf(max);
   end(g,rank.lastIndexOf(max)!==a?-1:g.mode==='teams'?a:g.players[a].side)
  }
 }
}
function snapshot(g){
 const players=g.players.map(p=>{
  const {id,name,side,skin,kit,kills,deaths,x,y,aim,jet,ground,down,hp,max,slot,ammo,grenades}=p;
  return {id,name,side,skin,kit,kills,deaths,fuel:p.fuel|0,x:+x.toFixed(1),y:+y.toFixed(1),aim:+aim.toFixed(3),jet,ground,down,hp,max,slot,ammo,grenades,walk:p.walk|0,dead:+(p.dead||0).toFixed(2),reload:+(p.reload||0).toFixed(2),flash:p.flash>0,shield:p.shield>0,hit:p.hit>0}
 });
 return {map:g.map,stage:g.stage,mode:g.mode,level:0,target:g.target,players,clock:g.clock,scores:g.scores,time:Math.ceil(g.time),win:g.win,events:g.events.slice(-9),shots:g.shots.map(b=>[b.x|0,b.y|0,b.vx|0,b.vy|0,b.g||0,b.skin])}
}
return {maps,guns,finishes,series,chapters,objective,create,add,start,tick,input,snapshot,move,floorAt,yAt,damage,dt,clamp,W,H}
})()
