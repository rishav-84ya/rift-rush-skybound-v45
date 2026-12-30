import {runtime} from '../runtime.js';
(function(){
'use strict';
// Arcade values expressed in simulation units.
// The trigger is the origin. Dimensions are shared with the two hand rig.
const families=[
 // name, class, mag, damage, cadence, reload, speed, range, cone, shots, zoom, barrel, scale, receiver, standard finish
 ['P226','Sidearm',18,23,.207,.79,960,980,.025,1,2,27,.56,18,'#d09d71'],
 ['AKM','Rifle',32,18,.115,1.27,1120,1520,.047,1,4,56,.41,34,'#799896'],
 ['MP5','SMG',36,12,.077,.97,940,990,.071,1,3,36,.47,26,'#af8c95'],
 ['M24','Sniper',6,91,.91,1.61,1910,2300,.003,1,6,75,.364,32,'#a8ac72'],
 ['M870','Pump',7,14,.672,1.43,798,595,.175,8,2,54,.42,22,'#bf7646'],
 ['MP4','Carbine',25,17,.099,1.04,1190,1370,.041,1,4,47,.445,29,'#7394bd'],
 ['MG4','Support',64,15,.098,2.01,1030,1450,.076,1,4,61,.39,34,'#bab5a5'],
 ['MK47','Marksman',16,42,.334,1.26,1420,1910,.013,1,5,67,.385,34,'#869564'],
 ['AUG','Bullpup',30,21,.138,1.2,1150,1540,.034,1,4,44,.44,31,'#b28b5c'],
 ['R8','Revolver',8,48,.35,1.1,1220,1180,.027,1,3,34,.505,15,'#878998'],
 ['M79','Launcher',3,93,.976,1.85,834,1780,.012,1,5,49,.435,35,'#95746b'],
 ['G18','Machine pistol',24,10,.061,.91,890,890,.092,1,2,31,.48,22,'#9db2b9']
];
const names=['Ember','Seabird','Prism','Volt','Orchid','Nova','Lotus','Wisp','Inferno','Glacier','Saffron','Echo','Pyre','Jade','Aster','Vapor','Rose','Halo','Solar','Surge','Blaze','Specter','Frost','Dawn','Cinder','Lumen','Tidal','Comet','Thorn','Mirage','Siren','Aurora','Storm','Plasma','Acid','Ion'];
const palette=['#ff4541','#17d6ab','#a777ff','#fbea2a','#db2aff','#3cd1ff','#ff78b5','#a9ff72','#ff780e','#83f8ff','#ffbd24','#6279ff','#ff255f','#00bc6b','#ed9dff','#5ca8ff','#ffaae0','#d3fb29','#ff9e45','#18f4e2','#e0321a','#8141ff','#b9ddff','#ffe98a','#ff886f','#53fd68','#148ce5','#ff36ba','#bcdb54','#ab87df','#db195b','#a6ffda','#5170cf','#ce4b94','#80d600','#27b7bd'];
const traits=['Mend 3 HP/s','Tighter spread','Rapid fire','Headshot boost','Siphon health','Fast reload','Regain ammo','Double fuel regen','Airborne damage','Last stand','Blast guard','Jet thrust'];
const cores=['15% armor','18% sprint','35% jet savings'];
const weapons=[];
for(const [id,[name,kind,mag,damage,delay,reload,velocity,reach,spread,pellets,zoom,end,scale,body,paint]] of families.entries()){
 const rig={scale,muzzle:end*scale,fore:[0,9].includes(id)?2.3:Math.min(11,end*scale*.52),end,body};
 weapons.push({id,name,kind,mag,damage,delay,reload,velocity,life:reach/velocity,spread,pellets,zoom,rig,model:id===10?'cannon':'bolt',paint,evo:0})
}
for(let base=0;base<12;base++)for(let j=0;j<3;j++){
 const b=weapons[base],i=base*3+j,tint=palette[i],speed=b.velocity*[1.06,1.16,1.26][j];
 weapons.push({...b,id:12+i,base,evo:j+1,tint,paint:tint,name:b.name+' '+names[i],variant:names[i],
  powerName:traits[base]+' + '+cores[j],damage:Math.round(b.damage*(1.06+.035*j)),
  velocity:speed,life:b.life*b.velocity/speed*(1.07+.04*j),reload:b.reload*(base===5?.58:.96),
  delay:b.delay*(base===2?.82:1),spread:b.spread*(base===1?.43:.96)})
}

weapons.push({id:48,name:'Orbit Cutter',variant:'Orbit Cutter',kind:'Ricochet',powerName:'5s ricochet • Lethal to all',model:'cutter',paint:'#ff5e16',tint:'#ff5e16',mag:1,delay:1.1,reload:5.15,velocity:1220,life:5,spread:0,pellets:1,zoom:4,damage:1000,evo:0,rig:{scale:.45,muzzle:23,fore:10,end:51,body:36}});
for(let base=0;base<12;base++)for(let j=0;j<2;j++){
 const b=weapons[12+base*3+j+1],tint=['#ffd34d','#4dfff3'][j];
 weapons.push({...b,id:49+base*2+j,evo:4+j,tint,paint:tint,name:weapons[base].name+' '+['Royal','Mythic'][j],variant:['Royal','Mythic'][j],damage:Math.round(b.damage*(1.03+.03*j))})
}

for(let base=0;base<12;base++)for(let j=0;j<2;j++){
 const b=weapons[12+base*3+j+1],tint=['#b05cff','#ff3d6e'][j],tag=['Shadow','Titan'][j];
 weapons.push({...b,id:73+base*2+j,evo:6+j,tint,paint:tint,name:weapons[base].name+' '+tag,variant:tag,mag:Math.round(b.mag*(1.15+.15*j))})
}

const maps=[];
const equipment={
 spark:{name:'EVO Spark',count:2,color:'#43e7ff',timer:.76,radius:148,speed:980,damage:140},
 nova:{name:'EVO Nova',count:2,color:'#ff4baf',timer:1.16,radius:213,speed:810,damage:175},
 echo:{name:'EVO Echo',count:2,color:'#b98cff',timer:1,radius:152,speed:850,damage:155},
 smoke:{name:'Toxic smoke',count:2,color:'#aaff61',timer:1,radius:96,damage:120},
 cluster:{name:'Cluster',count:2,color:'#ff8855',timer:1.15,radius:90,damage:80},
 grenade:{name:'Grenade',count:3,color:'#83e3af',timer:1.04,radius:165,damage:85},
 bomb:{name:'Bomb',count:2,color:'#ffaf70',timer:.65,radius:145,damage:58},
 timed:{name:'Time bomb',count:2,color:'#ffd66c',timer:4,radius:165,damage:65},
 mine:{name:'Land mine',count:3,color:'#eaa9fa',timer:.8,radius:95,damage:48}
};
const avatars={
 people:['Knox','Duke','Kenji','Wolf','Ravi','Ash','Mei','Nia','Kara','Tara','Skye','Jade','Viper','Nyra','Orion','Maya','Zara','Atlas','Rebel','Iris','Nova','Saber','Ghost','Asha'],
 colors:['#54e6b6','#ffb35d','#90a9ff','#ef7bb8','#e5e77b','#89dafa','#ff7979','#d0c2ff','#88e887','#de865c','#b22538','#1e528c','#3f6249','#fff3df','#323644','#9b55dc','#fe5337','#32b6b3','#967555','#eeac1e'],
 skins:['#e3a36f','#ffd8b1','#ffe7d2','#c18059','#985d42','#69382b','#472b22','#f2c895','#a47357','#d68c70','#a1c773','#8ebad8'],
 dyes:['#231e29','#594137','#ba6036','#facc4f','#f4ebd2','#c42945','#f37bb2','#45e3b3','#3282d6','#9155cb','#9ab2bd','#33424c'],
 hairs:['Sweep','Cropped','Spike','Ponytail','Mohawk','Bob','Twin tails','Faux hawk','Waves','Braid','Buzz','Crew'],
 bags:['Recon','Twin jets','Medic','Assault','Rocket','Signal','Rescue','Scout','Arctic','Wing','Carbon','Solar'],
 faces:['Focus','Grin','War paint','Scar','Freckles','Stripes','Comms','Camo','Shade','Ember'],
 helmets:['Headband','Beret','Cap','Night ops','Bare','Steel','Biker','Horns','Hazmat','Pilot','Spartan','Skull','Visor','Ranger'],
 suits:['Ranger','Heavy','Alpine','Urban','Stripe','Racer','Medic','Flight','Sport','Ninja','Jacket','Hazmat','Biker','Scout']
};
const powers=['Dragon Fury','Frozen Domain','Shadow Walk','Immortal Shield','Lightning Storm','Soul Harvest','Toxic Field','Sky Dominance','Dimension Shift','Mega Blast','Rebirth','Deadly Precision'];
avatars.people.push('Dragon','Glacier','Phantom','Titan','Thunder','Reaper','Venom','Falcon','Nexus','Destroyer','Phoenix','Hunter');
avatars.people=avatars.people.map((_,i)=>['Blaze','Specter','Titan','Vortex','Javelin','Onyx'][i%6]+' '+(1+Math.floor(i/6)))
avatars.helmets=avatars.helmets.map((_,i)=>['Scout','Optic','Relay'][i%3]+' '+(1+Math.floor(i/3)))
avatars.powers=avatars.people.map((_,i)=>powers[i%12]);
const squads = {
 sizes(f){return ['1v1','2v2','3v3','4v4'].includes(f)?f.split('v').map(Number):[2,2]},
 total(f){return f.split('v').reduce((a,n)=>a+Number(n),0)},
 letter(i){return 'ABCDEFGHIJ'[i]||String(i+1)},
 bands(input){
  const bands=[];
  for(let i=0;i<2;i++){
   const n=input?.[i];
   bands.push(Number.isInteger(n)&&avatars.colors[n]&&!bands.includes(n)?n:[2,6,0,1,3,4,5,7,8,9].find(c=>!bands.includes(c)))
  }
  return bands
 }
};
// Append-only IDs keep the original locker and saved presets stable.
// All numbers below are arcade balance values in game units.
const additions=[
 // name, class, silhouette, effect family, capacity, dmg, cooldown, reload, speed, reach, cone, pellets, barrel, scale, finish
 ['AK-47','Rifle','ak',1,30,24,.129,1.49,1180,1540,.051,1,61,.405,'#db8845'],
 ['M4A1','Carbine','m4',5,50,16,.096,1.38,1270,1470,.029,1,55,.426,'#6dbea7'],
 ['MP40','SMG','mp',2,32,15,.088,1,980,1020,.054,1,41,.47,'#afbaca'],
 ['Uzi','Machine pistol','uzi',11,32,10,.060,.94,922,806,.098,1,31,.50,'#e3bf67'],
 ['M249','Machine gun','belt',6,100,14,.085,2.35,1110,1570,.065,1,66,.381,'#99b457'],
 ['Minigun','Rotary','rotor',6,300,8,.050,3.4,1120,1260,.089,1,67,.394,'#ed624a'],
 ['AWM','Sniper','long',3,5,96,.98,1.82,2020,2580,.001,1,78,.364,'#81a584'],
 ['S12','Shotgun','scatter',4,9,11,.48,1.56,884,572,.191,8,50,.443,'#e5b285'],
 ['Fart Gun','Gas puff','puff',10,12,29,.38,1.6,589,436,.034,1,38,.49,'#b2e544']
];
for(const [name,kind,shape,sound,mag,damage,delay,reload,velocity,reach,spread,pellets,end,scale,paint] of additions){
 const id=weapons.length;
 const rig={scale,muzzle:end*scale,fore:Math.min(11,end*scale*.53),end,body:Math.round(end*.55)};
 const base={id,name,kind,shape,sound,mag,damage,delay,reload,velocity,life:reach/velocity,spread,pellets,zoom:sound===3?6:4,rig,model:shape==='puff'?'puff':'bolt',paint,evo:0};
 weapons.push(base);
 for(let n=1;n<=3;n++){
   const variant=['','Aegis','Flux','Comet'][n],tint=['','#ffbc42','#3eeaff','#d57bff'][n];
   const speed=velocity*(n===3?1.17:1);
   weapons.push({...base,id:weapons.length,base:id,evo:n,tint,paint:tint,name:name+' '+variant,variant,
    powerName:cores[n-1]+' + '+['','fast reload','tight spread','fast shot'][n],
    damage:Math.round(damage*1.06),velocity:speed,life:reach/speed,spread:n===2?spread*.71:spread,reload:n===1?reload*.8:reload})
 }
}
// Keep legacy numeric IDs stable in saves, sprite tables and projectile packets.
// Only these families may spawn, be equipped or appear in any menu.
const novaSpecs=[
 ['Pulsewing','AR',38,17,.103,1220,.022,1,57,'#62faff',1],
 ['Firefly','SMG',54,9,.052,925,.066,1,33,'#ff8845',2],
 ['Ion Lance','Sniper',7,81,.79,1860,.003,1,74,'#cf9aff',3],
 ['Tempest','Shotgun',11,13,.52,956,.16,7,47,'#8fff8a',4],
 ['Raijin','AR',34,21,.117,1410,.025,1,54,'#ff6434',1],
 ['Mistral','SMG',45,12,.068,1050,.052,1,37,'#35ebce',2],
 ['Longbow','Sniper',6,88,.94,1910,.002,1,77,'#ffbc64',3],
 ['Ragnarok','Heavy',90,15,.094,1160,.057,1,66,'#e76858',6]
];
const novaBases=novaSpecs.map(([name,kind,mag,damage,delay,velocity,spread,pellets,end,paint,sound],k)=>{
 const id=weapons.length,scale=20/end;
 for(let evo=0;evo<=3;evo++){
  const tint=[paint,'#ffba48','#42edff','#fa85ff'][evo];
  weapons.push({id:id+evo,base:id,nova:k+1,model:'bolt',sound,kind,mag,damage:damage+(evo===1?2:0),delay,reload:evo===2?.82:1.35,velocity,life:1,spread:spread*(evo===3?.5:1),pellets,zoom:kind==='Sniper'?6:4,rig:{end,scale,muzzle:end*scale,fore:10,body:Math.round(.55*end)},paint:tint,tint,evo,name,variant:['Core','Ember','Glacier','Prism'][evo],powerName:['Balanced','Impact','Rapid reload','Precision'][evo]})
 }
 return id
});
const classes={AR:[97,101,1,5,7,8],SMG:[2,105,109],Sniper:[121,3],Shotgun:[4,125],Heavy:[6,113,117,10],Pistol:[0,9,11]};
novaSpecs.forEach((v,k)=>classes[v[1]].push(novaBases[k]));
const arsenal=Object.entries(classes).flatMap(([group,bases])=>bases.map(base=>({
 group,base,ids:weapons.filter(w=>(w.base??w.id)===base).map(w=>w.id)
})));
const activeIds=new Set(arsenal.flatMap(f=>f.ids));
const baseOf=id=>weapons[id]?.base??id;
// Compact symmetric assault arenas. The index remains stable for lobby packets.
// Surface spans measured on each supplied plate, in original image coordinates.
// The visual, collisions, spawns, radar and server use this one transform.
const zones9=[
 ['High Citadel','Keep','lift',[[440,18,464],[622,88,98],[482,273,380],[496,340,64],[646,338,50],[784,340,64],[612,411,118],[538,485,268],[594,598,154],[509,622,325],[386,716,574]],[[35,268,272],[125,159,123],[47,360,158],[49,473,138],[222,389,151],[270,489,138],[125,623,111],[201,668,128],[326,576,119],[496,477,46]]],
 ['Ochre Pass','Frontier','sand',[[573,157,262],[596,282,215],[594,367,220],[595,447,218],[637,550,131],[508,600,387],[532,663,342]],[[0,162,316],[319,168,121],[474,104,95],[515,240,68],[45,275,139],[241,282,112],[353,311,202],[26,397,106],[120,444,152],[119,557,154],[222,609,116],[351,661,150],[372,439,140],[400,508,107],[553,155,78]]],
 ['Blue Rift','Frontier','ice',[[599,157,210],[596,284,218],[595,369,219],[609,448,191],[637,550,130],[526,598,356],[534,662,340],[650,62,112]],[[0,164,316],[320,161,121],[477,94,86],[515,235,70],[45,270,139],[239,282,110],[356,309,205],[25,399,110],[118,442,160],[117,555,149],[226,607,112],[347,658,153],[369,438,144],[402,507,104],[560,154,83]]],
 ['Ember Keep','Keep','surge',[[648,128,110],[531,342,351],[592,500,219],[548,602,303]],[[0,199,453],[454,197,76],[105,306,143],[347,353,109],[238,466,147],[481,414,64],[118,611,219],[341,611,183],[527,202,116],[208,115,101],[402,127,125]]],
 ['Dry Dock','Industry','gust',[[0,211,405],[462,211,343],[884,211,524],[23,320,102],[225,320,100],[464,320,127],[660,319,142],[879,328,127],[1126,324,164],[204,423,145],[416,423,201],[748,424,251],[1123,424,118],[26,533,301],[413,537,172],[618,537,175],[882,536,165],[1088,536,272],[0,618,303],[359,618,365],[762,618,645],[211,124,113],[711,124,236],[1205,152,75]],[]],
 ['Canopy','Keep','mud',[[574,112,258],[656,221,99],[647,324,112],[619,444,183],[575,562,246],[414,674,577]],[[0,226,239],[243,226,69],[316,225,240],[35,348,149],[211,420,64],[309,346,127],[503,346,115],[112,442,102],[291,441,260],[0,568,192],[222,555,226],[487,556,100],[154,668,239],[394,102,84]]],
 ['Prism Mine','Frontier','lift',[[0,193,670],[722,192,686],[47,310,376],[496,313,160],[746,315,177],[1020,317,331],[109,405,343],[524,408,347],[950,405,363],[43,523,341],[462,519,140],[786,520,118],[1026,530,341],[0,642,573],[612,650,143],[823,639,584],[620,197,147]],[]],
 ['Pulse Core','Industry','lift',[[534,192,344],[485,294,108],[824,294,111],[613,386,179],[521,463,370],[655,615,104]],[[0,192,251],[289,192,213],[104,296,156],[304,296,183],[165,393,203],[486,386,123],[185,486,231],[49,615,368],[469,616,122],[137,104,148],[390,120,142]]],
 ['Shipgrave','Frontier','gust',[[0,195,386],[469,194,129],[797,192,182],[1031,191,377],[144,304,173],[350,304,179],[885,308,198],[1100,308,203],[0,430,278],[447,437,188],[773,415,163],[1012,411,240],[74,557,280],[451,553,127],[703,563,194],[982,553,246],[0,665,420],[454,678,410],[926,667,480],[573,190,246]],[]],
 ['Nightline','Industry','surge',[[0,191,276],[376,143,273],[759,143,273],[1135,191,273],[646,193,116],[0,314,256],[364,313,182],[875,313,180],[1172,314,236],[548,370,298],[136,431,178],[393,448,137],[595,497,226],[878,447,144],[1102,442,152],[263,534,145],[1034,534,118],[0,611,170],[294,610,828],[1242,612,166],[482,617,442]],[]]
];
function arena(i,big){
 const [name,region,challenge,spans,pairs]=zones9[i],srcW=i?1408:1344,srcH=i?704:756;
 const k=big?1.75:1.5,top=126,width=srcW*k,height=srcH*k+top;
 const platforms=[],spots=[],zones=[],pads=[];
 function add(x,y,w,h=13){platforms.push([Math.round(k*x),Math.round(k*y+top),Math.round(w*k),Math.round(h*k),i])}
 for(const span of spans)add(...span);
 for(const [x,y,w] of pairs){add(x,y,w);add(srcW-x-w,y,w)}
 add(0,srcH-8,srcW,8);
 // Short walls provide lateral cover but leave vertical escape routes.
 const cover=[[[439,145,18,125],[883,145,18,125],[288,227,20,42],[1036,227,20,42]],[[114,276,17,120],[1268,276,17,120],[553,240,22,70],[833,240,22,70]],[[62,275,13,122],[1333,275,13,122],[387,309,20,65],[1001,309,20,65]],[[227,310,18,159],[1163,310,18,159]],[[220,219,13,101],[994,334,14,91],[457,427,12,110],[1122,433,14,103]],[[304,238,20,108],[1084,238,20,108],[432,351,16,90],[960,351,16,90]],[[126,405,16,119],[1274,408,15,119]],[[260,203,28,93],[1120,203,28,93],[173,408,18,78],[1217,408,18,78]],[[339,288,15,57],[1071,287,15,57]],[[253,200,21,115],[1134,200,21,115],[380,324,17,121],[1010,324,16,121]]];
 for(const a of cover[i])add(...a);
 const main=platforms.slice(0,spans.length).filter(([x,y,w])=>w>93&&y>height*.32).sort((a,b)=>Math.abs(width/2-a[0]-a[2]/2)-Math.abs(width/2-b[0]-b[2]/2))[0]||platforms[0];
 const [x,y,w]=main;
 if(challenge==='surge')zones.push([x+w/2-34,y-73,68,73,challenge,0]);
 else if(challenge==='lift'||challenge==='gust')zones.push([x+w/2-43,y-120,86,120,challenge,1]);
 else for(const [l,t,b] of platforms)if(b>115&&t<height-40)zones.push([l,t-9,b,9,challenge,0]);
 for(const [l,t,b,h] of platforms){
  if(b<65||t>height-30)continue;
  const n=Math.max(1,Math.floor(b/125));
  for(let j=0;j<n;j++){
   const u=Math.round(l+b*(j+.5)/n);
   if(platforms.some(([L,T,B,H])=>u+23>L&&u-23<L+B&&t>T&&t-79<T+H))continue;
   if(zones.some(([L,T,B,H,K])=>K==='surge'&&u>L-19&&u<L+B+19&&t>T&&t<=T+H+2))continue;
   spots.push([u,t-23])
  }
 }
 Object.assign(platforms,{width,height,zones,pads})
 return {name,region,country:'Sector '+String(i+1).padStart(2,'0'),challenge,theme:i,big,width,height,top,difficulty:big?'Team':'Solo',platforms,spots,zones,biome:'rift',detail:name,botLevel:2,gates:[],walls:platforms,posts:[],tunnels:[],rooms:[],teamSpawns:[],structures:[],shafts:[],rocks:[],features:[],decor:[]}
}
for(let i=0;i<zones9.length;i++)maps.push({...arena(i,false),tdm:arena(i,true)})
const legacy=maps;

// Keep the established slot and EVO identifiers for network compatibility.
const models=['Kestrel','Axion','Lancer','Meridian','Keel','Sable','Viper','Mako','Sparrow','Northstar','Osprey','Breach','Hammer','Rook','Atlas','Cyclone','Mortar','Wasp','Comet','Flint']
for(const [idx,family] of arsenal.entries())for(const id of family.ids){
 const w=weapons[id];const oldIndex=arsenal.slice(0,idx).filter(a=>!weapons[a.base].nova).length;w.name=(w.nova?w.name:models[oldIndex])+(w.evo?' '+['','I','II','III'][w.evo]:'')
 w.limit={AR:900,SMG:640,Sniper:1400,Shotgun:465,Heavy:875,Pistol:565}[family.group]
 w.life=Math.max(w.life,(w.limit+60)/w.velocity)
 const length={AR:31,SMG:27,Sniper:36,Shotgun:29,Heavy:33,Pistol:16}[family.group]
 w.rig={...w.rig,scale:length/(w.rig.end+(family.group==='Pistol'?7:24))}
 w.rig.muzzle=w.rig.scale*w.rig.end
 w.group=family.group;w.frame=w.nova?20+w.nova:oldIndex
}

runtime.SkyfallConfig={legacy,classes,activeIds,baseOf,arsenal,squads,weapons,maps,avatars,equipment};
})();
