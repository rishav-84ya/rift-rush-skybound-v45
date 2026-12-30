package rush
import kotlin.math.*
import kotlin.random.Random

class Game{
 var screen="home";var sw=1280.0;var sh=640.0;var clock=0.0;var state=Match(0);var id=0;var pad=Pad()
 val pref=intArrayOf(0,0,0,3,0,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,0)
 var map:Int get()=pref[0]
  set(v){pref[0]=v}
 var hero:Int get()=pref[1]
  set(v){pref[1]=v}
 var page=0;var drill=0;var minutes=5;var layout:Int get()=pref[20]
  set(v){pref[20]=v;save()}
 var slot=2;var notice="";var noteUntil=0.0
 var link:Link?=null;var pending=false;var host=false;var online=true
 var sync=0.0;var last=0.0;var acc=0.0;var paused=false
 var focusX=0.0;var focusY=0.0;var centered=false
 var sound:(Int)->Unit={};var save:()->Unit={};var ask:(Boolean)->Unit={}
 private val options=listOf("Mode","Goal","Rivals","Difficulty","Health","Move response","Fire threshold","Stick size","Camera","Effects","Sound","HUD size","Aim smoothing","Left handed","Frame rate","Haptics")
 private val values=listOf(listOf("Solo","Teams"),listOf("5","10","15"),(1..7).map{it.toString()},listOf("Easy","Pro","Expert"),listOf("120","160","200"),listOf("Soft","Quick","Fast"),listOf("9%","16%","30%"),listOf("S","M","L"),listOf("124%","100%","80%"),listOf("Light","Full"),listOf("Off","On"),listOf("Small","Medium","Large"),listOf("Off","Light","Smooth"),listOf("Yes","No"),listOf("30","60"),listOf("Off","On"))
 fun option(i:Int)=values[i-4][pref[i]]
 fun checkPrefs(){for(i in 4..19)pref[i]=pref[i].coerceIn(0,values[i-4].lastIndex)}
 fun info(msg:String){notice=msg;noteUntil=clock+4}
 fun nav(s:String){screen=s;reset();paused=false;save()}
 fun reset(){touches.clear();buttons.clear();pad.fire=false;pad.x=0.0;pad.y=0.0;ax=0.0;ay=0.0;mx=0.0;my=0.0}
 fun leave(msg:String=""){
  fromRound=false
  link?.close();link=null;pending=false;nav("home");if(msg.isNotEmpty())info(msg)
 }
 fun back(){
  if(screen=="play"){paused=!paused;reset()}
  else if(screen=="settings"&&fromRound){fromRound=false;nav("play");paused=true}
  else leave()
 }
 fun prepare(){
  state=Match(map,option(5).toInt(),pref[4]==1,pref[7],option(8).toInt());state.sound={s->sound(s)}
  state.add(Fighter(0,hero,pref[2],pref[3]));id=0
 }
 fun practice(){
  prepare()
  state.duration=minutes*60;state.mode=drill
  repeat(if(state.teams)max(3,pref[6]+1) else pref[6]+1){i->state.add(Fighter(i+1,(hero+i+1)%6,(i*5+1)%32,(i*5+4)%12,true))}
  enter()
 }
 fun enter(){
  sync=0.0
  centered=false;acc=0.0;pad=Pad(aim=if(id%2==0)0.0 else PI);targetAim=pad.aim
  nav("play")
 }
 fun connect(create:Boolean,pin:String=Random.nextInt(100000,1000000).toString(),ip:String=""){
  if(!pin.matches(Regex("[0-9]{6}"))){info("Enter six digits");return}
  prepare();host=create;pending=true;last=clock;sync=0.0
  link=Link(online,host,pin,ip).also{it.start()};nav("lobby")
 }
 fun network(l:Link,dt:Double){
  if(l.error.isNotEmpty()&&l.inbox.isEmpty()){leave(l.error);return}
  try{
   while(true){
    val b=l.inbox.poll()?:break
    val d=b.read()
    when(d.readUnsignedByte()){
     1->{id=d.index(8);pending=false
      if(!host)l.send(byteArrayOf(3,id.toByte(),hero.toByte(),pref[2].toByte(),pref[3].toByte()))
     }
     2->if(host){
      val seat=d.index(8);state.people.removeAll{it.id==seat};state.shots.removeAll{it.owner==seat}
      if(screen=="play"&&state.people.none{it.side!=state.people[0].side})state.win=state.people[0].side
     }
     3->if(host&&screen=="lobby"){
      val seat=d.index(8)
      if(seat>0&&state.people.none{it.id==seat})state.add(Fighter(seat,d.index(6),d.index(32),d.index(32)))
      state.people.forEachIndexed{i,p->if(state.teams)p.side=i%2}
     }
     4->if(host){
      val seat=d.index(8);val p=state.people.find{it.id==seat}
      if(p!=null&&seat!=0){p.pad=readPad(d);p.lastInput=clock}
     }
     5->if(!host){
      val live=d.readBoolean();val next=decode(d);last=clock
      if(next.people.none{it.id==id}){if(live){leave("Match already started");return};continue}
      if(live&&screen=="lobby")enter()
      for(q in next.people){
       val p=state.people.find{it.id==q.id}?:continue
       if(q.flash>0&&(p.flash<=0||q.ammo[q.slot]<p.ammo[q.slot]))sound(10+q.gunId)
      }
      state=next
     }
    }
   }
  }catch(_:Exception){leave("Invalid room data");return}
  if((pending||!host)&&clock-last>12){leave("Room timed out");return}
  if(pending)return
  sync-=dt
  val live=screen=="play"||fromRound
  if(sync<=0||state.win != -2){
   if(host)l.send(snapshot(state,live))else l.send(controls(id,pad))
   val period=if(live)1.0/30 else .24;sync=if(sync< -period)period else sync+period
  }
 }
 var dropTime=0.0;var fromRound=false
 fun step(dt:Double){
  clock+=dt
  if(clock<dropTime)pad.y=1.0 else if(pad.y==1.0&&my!=1.0)pad.y=my
  if(link!=null)network(link!!,dt)
  if(screen!="play"&&!fromRound)return
  if((paused||fromRound)&&link==null)return
  if(!paused&&!fromRound)pad.aim+=atan2(sin(targetAim-pad.aim),cos(targetAim-pad.aim))*(1-exp(-dt*listOf(800.0,65.0,24.0)[pref[16]]))
  if(pad.aim>PI)pad.aim-=2*PI else if(pad.aim< -PI)pad.aim+=2*PI
  if(link!=null&&!host){
   val dtVisual=min(dt,.04)
   for(p in state.people){
    if(p.id==id)p.aim=pad.aim
    if(clock-last<.055){p.x+=dtVisual*p.vx;p.y+=dtVisual*p.vy}
   }
   if(clock-last<.055)for(b in state.shots){b.x+=dtVisual*b.vx;b.y+=dtVisual*b.vy}
  }
  if(link==null||host){
   state.people[0].pad=pad
   for(q in state.people)if(!q.bot&&q.id!=0&&clock-q.lastInput>.45){q.pad.x=0.0;q.pad.y=0.0;q.pad.fire=false}
   acc+=min(.12,dt)
   while(acc>=STEP){state.tick();acc-=STEP}
  }
  if(state.win != -2){
   if(host)link?.send(snapshot(state,true))
   link?.close();link=null;fromRound=false;nav("result")
  }
 }
 class Key(val x:Double,val y:Double,val w:Double,val h:Double,val action:()->Unit)
 val buttons=mutableListOf<Key>();val touches=mutableMapOf<Int,Int>()
 var mx=0.0;var my=0.0;var ax=0.0;var ay=0.0;var targetAim=0.0
 val radius get()=70.0+12*pref[11]
 val left get()=if(pref[17]==1)radius+55 else sw-55-radius
 val right get()=sw-left
 val bottom get()=sh-radius-43-layout*39
 fun touch(finger:Int,x:Double,y:Double,phase:Int){
  if(phase==2){
   when(touches.remove(finger)){
    1->{mx=0.0;my=0.0;pad.x=0.0;pad.y=0.0}
    2->{ax=0.0;ay=0.0;pad.fire=false}
   };return
  }
  if(phase==0){
   val k=buttons.lastOrNull{x in it.x..it.x+it.w&&y in it.y..it.y+it.h}
   if(k!=null){sound(0);k.action();return}
   if(screen!="play"||paused)return
   val stick=if(abs(x-left)<abs(x-right))1 else 2
   if(hypot(x-if(stick==1)left else right,y-bottom)>radius*1.4||stick in touches.values)return
   touches[finger]=stick
  }
  val n=touches[finger]?:return
  val u=(x-if(n==1)left else right)/radius;val v=(y-bottom)/radius;val l=hypot(u,v)
  if(n==1){
   mx=u/max(1.0,l);my=v/max(1.0,l);pad.x=(mx*(1.05+pref[9]*.34)).coerceIn(-1.0,1.0);pad.y=my
   if(my<-.32)pad.squat=false
  }else{
   ax=u/max(1.0,l);ay=v/max(1.0,l)
   if(l>.05){targetAim=if(abs(u)<abs(v)*.10)sign(v)*PI/2 else atan2(v,u);if(!pad.fire||abs(u)<abs(v)*.10)pad.aim=targetAim}
   pad.fire=l>=listOf(.09,.16,.30)[pref[10]]*(if(pad.fire).7 else 1.0)
  }
 }
 fun hit(x:Number,y:Number,w:Number,h:Number,f:()->Unit){buttons.add(Key(x.toDouble(),y.toDouble(),w.toDouble(),h.toDouble(),f))}
 fun Art.key(x:Number,y:Number,w:Number,h:Number,s:String,selected:Boolean=false,size:Int=24,f:()->Unit){
  panel(x.toDouble(),y.toDouble(),w.toDouble(),h.toDouble(),if(selected)LIME else 0x223354,7.0)
  text(s,x.toDouble()+w.toDouble()*.5,y.toDouble()+h.toDouble()*.5+size*.34,size,if(selected)INK else PAPER,1,true)
  hit(x,y,w,h,f)
 }
 fun Art.change(i:Int,x:Double,y:Double,w:Double){
  rect(x,y,w,67,0x182744,9);text(options[i-4].uppercase(),x+15,y+41,21,0xdce6f6)
  text(option(i).uppercase(),x+w-59,y+42,23,LIME,1,true)
  text("+",x+w-14,y+42,24,PAPER,1)
  hit(x,y,w,67){pref[i]=(pref[i]+1)%values[i-4].size;save()}
 }
 fun Art.header(title:String){
  rect(0,0,sw,sh,INK);rect(0,0,sw,89,0x101f39)
  key(28,19,118,52,"BACK"){back()}
  text(title,169,62,45,PAPER,0,true)
  text("RIFTRUSH    /    V45",sw-35,57,24,LIME,2,true)
 }
 fun preview()=Fighter(0,hero,pref[2],pref[3]).also{
  it.aim=-.15+sin(clock*1.85)*.08
  it.slot=slot-2
 }
 fun Art.home(){
  liveSky(map,0.0,0.0,sw,sh,clock);rect(0,0,sw,sh,INK,0,86)
  val split=sw*.49
  poly(INK,0,0,split+75,0,split-83,sh,0,sh)
  poly(LIME,split+75,0,split+90,0,split-68,sh,split-83,sh)
  val hx=sw*.73
  for(i in 0..4)line(hx-174,483+i*9,hx+136,483+i*9,6,INK)
  save();at(hx,490.0);scale(8.45,8.45);hero(preview(),clock,true);restore()
  panel(hx-175,520.0,350.0,73.0,INK)
  text(heroes[hero].name.uppercase(),hx-148,568,39,PAPER,0,true)
  text(heroes[hero].skill,hx+142,565,23,LIME,2)
  
  val w=min(408.0,split-112)
  val x=54.0
  text("RISHAV CHAURASIYA    /    V45",x,59,23,LIME)
  text("RIFT",x-4,158,100,PAPER,0,true);text("RUSH",x+142,158,100,LIME,0,true)
  text("SIX ARENAS     //     JET LEAGUE",x,195,19,0x96a9c9)
  key(x,237,w,83,"MULTIPLAYER",true,39){nav("multiplayer")}
  key(x,332,w,78,"PRACTICE",false,35){nav("practice")}
  key(x,425,w*.48,65,"HEROES"){nav("heroes")}
  key(x+w*.51,425,w*.49,65,"ARMORY"){nav("armory")}
  key(x,505,w,56,"SETTINGS",false,23){nav("settings")}
  text("ANDROID     /     45.0.0013",x,609,17,0x91a7cb)
  key(sw-201,23,170,50,"ARENA  0"+(map+1)+"  >",false,20){map=(map+1)%6;save()}
 }

 fun Art.selectArena(practice:Boolean){
  header(if(practice)"PRACTICE" else "MULTIPLAYER")
  val w=sw*.58-38
  for(i in 0..5){
   val x=32+i%2*(w/2);val y=114.0+i/2*141;val a=w/2-13
   rect(x-3,y-3,a+6,132,if(i==map)LIME else 0x243454,4)
   liveSky(i,x,y,a,126.0,clock);rect(x,y+81,a,45,INK,0,209)
   text(zones[i].name.uppercase(),x+12,y+113,28,if(i==map)LIME else PAPER,0,true)
   if(i==map)panel(x+a-55,y,55.0,32.0,LIME)
   if(i==map)text("ON",x+a-28,y+23,20,INK,1,true)
   hit(x,y,a,126){map=i;save()}
  }
  text(zones[map].hint.uppercase(),34,581,24,LIME)
  val x=sw*.58+3;val a=sw-x-30
  if(practice){
   key(x,103,a*.65,55,listOf("KO RACE","TIMED SCORE","GUN LADDER","ONE LIFE")[drill],true,22){drill=(drill+1)%4}
   key(x+a*.66,103,a*.34,55,"$minutes MIN",false,21){minutes=when(minutes){5->10;10->1;1->3;else->5}}
   for(i in 4..8)if(i!=5||drill==0||drill==2)change(i,x,167.0+(i-4)*71,a)
   else text(if(drill==1)"Most KOs at the buzzer" else "Last side standing",x+14,280,23,ICE)
   key(x,527,a,78,"START TRAINING",true,30){practice()}
  }else{
   key(x,114,a*.49,62,"ONLINE",online){online=true}
   key(x+a*.5,114,a*.5,62,"HOTSPOT",!online){online=false}
   for((k,i) in listOf(4,5,8).withIndex())change(i,x,192.0+k*76,a)
   text(if(online)"Host with a PIN  /  2–8 players" else "Same Wi-Fi  /  Host IP + PIN",x,456,23,ICE)
   key(x,480,a,64,"CREATE ROOM",true,28){connect(true)}
   key(x,554,a,60,"JOIN ROOM",false,26){ask(!online)}
  }
 }
 fun Art.customize(){
  val suits=screen=="heroes";header(if(suits)"CHOOSE HERO" else "ARMORY")
  val side=sw*.51
  if(suits){
   for(i in 0..5){
    val x=30+(i%2)*(side-28)/2;val y=115.0+(i/2)*167;val w=(side-28)/2-10
    rect(x,y,w,153,if(i==hero)LIME else 0x192a49,9)
    save();at(x+70,y+129);scale(2.0,2.0);hero(Fighter(0,i,pref[2],pref[3]),clock,true);restore()
    text(heroes[i].name.uppercase(),x+w-14,y+78,28,if(i==hero)INK else PAPER,2,true)
    text(heroes[i].skill,x+w-14,y+106,18,if(i==hero)INK else ICE,2)
    hit(x,y,w,153){hero=i;save()}
   }
  }else{
   key(30,108,(side-45)*.5,52,"PRIMARY",slot==2){slot=2}
   key(side*.5+15,108,(side-45)*.5,52,"SPARE",slot==3){slot=3}
   for(i in page*12 until min(32,page*12+12)){
    val x=30+i%3*(side-28)/3;val y=177.0+(i%12/3)*112;val w=(side-28)/3-9
    rect(x,y,w,103,if(pref[slot]==i)LIME else 0x192a49,8)
    save();at(x+w*.5-26,y+38);scale(3.4,3.4);gun(i,ink(i));restore()
    text(guns[i].name.uppercase(),x+w*.5,y+90,22,if(pref[slot]==i)INK else PAPER,1,true)
    hit(x,y,w,103){val other=5-slot;if(pref[other]==i)pref[other]=pref[slot];pref[slot]=i;save()}
   }
  }
  val cx=(side+sw)/2
  rect(side+16,114,sw-side-42,406,0x11203b,12)
  save();at(cx-26,379.0);scale(4.95,4.95);hero(preview(),clock,true);restore()
  val g=guns[pref[slot]]
  text(if(suits)heroes[hero].name.uppercase() else g.name.uppercase(),cx,441,48,LIME,1,true)
  text(if(suits)listOf("Dash forward 155 units","Block hits for 2.65 seconds","Restore up to 82 HP","Boost fire rate for 4 seconds","Refill jets and gain brief armor","Reload and gain a grenade")[hero] else "${g.dmg} DMG    /    ${g.mag} ROUNDS    /    ${(60/g.delay).toInt()} RPM",cx,485,23,PAPER,1)
  if(!suits)key(side+16,536,190,70,"PAGE ${page+1} / 3"){page=(page+1)%3}
  key(side+16+(if(suits)0 else 200),536,sw-side-42-(if(suits)0 else 200),70,"EQUIP",true,30){nav("home")}
 }
 fun Art.lobby(){
  header(if(online)"ONLINE ROOM" else "HOTSPOT ROOM")
  val l=link?:return
  if(pending){text("CONNECTING...",sw*.5,320,43,LIME,1,true);return}
  val w=sw*.49-40
  sky(state.map,32.0,128.0,w,227.0)
  rect(32,293,w,62,INK,0,205);text(state.zone.name.uppercase(),48,338,36,PAPER,0,true)
  text("ROOM PIN",36,405,24,ICE)
  text(l.code,32,485,86,LIME,0,true)
  if(!online&&host)text("IP  "+l.localIP,36,535,22)
  text(if(state.teams)"TEAMS" else "SOLO",sw*.54,146,25,ICE)
  for((k,p) in state.people.withIndex()){
   val y=166+k*43
   rect(sw*.54,y,sw*.42,38,0x1c2d48)
   text((if(state.teams)if(p.side==0)"A   " else "B   " else "")+heroes[p.hero].name+"  #"+(p.id+1)+(if(p.id==id)"    YOU" else ""),sw*.54+15,y+28,23,if(p.id==id)LIME else PAPER)
  }
  val ready=state.people.size>=2
  key(sw*.54,536,sw*.42,72,if(!host)"WAITING FOR HOST" else if(ready)"START MATCH" else "INVITE FRIENDS",host&&ready,28){
   if(ready&&host){if(state.teams)state.people.forEachIndexed{i,p->p.side=i%2};enter();sync=0.0}
  }
 }
 fun Art.match(){
  val m=state;val me=m.people.find{it.id==id}?:return
  val k=listOf(1.78,1.44,1.15)[pref[12]]
  val w=min(W,sw/k);val h=sh/k
  val x=(me.x-w*.5+cos(me.aim)*w*.072).coerceIn(-265.0/k,W-w+265.0/k);val y=(me.y-h*.55).coerceIn(-142.0/k,H-h+132.0/k)
  if(!centered||hypot(focusX-x,focusY-y)>370){focusX=x;focusY=y;centered=true}
  focusX+=(x-focusX)*.26;focusY+=(y-focusY)*.26
  focusX=focusX.coerceIn(me.x-w+252/k,me.x-252/k);focusY=focusY.coerceIn(me.y-h+130/k,me.y-190/k)
  save();scale(k,k);arena(m,me,focusX,focusY,w,h,pref[13]==1);restore()
  if(paused||screen=="result"){
   val done=screen=="result"
   rect(0,0,sw,sh,INK,0,207)
   text(if(done)when(m.win){-1->"DRAW";me.side->"VICTORY";else->"DEFEAT"}else if(link!=null)"LIVE MATCH" else "PAUSED",sw*.5,111,63,LIME,1,true)
   for((i,p) in m.people.sortedByDescending{it.kills}.withIndex()){
    text((if(m.teams)if(p.side==me.side)"ALLY   " else "FOE   " else "")+heroes[p.hero].name.uppercase()+" #"+(p.id+1)+(if(p.id==id)"   YOU" else ""),sw*.5-224,174+i*41,26,if(p.id==id)LIME else PAPER)
    text("${p.kills} K    /    ${p.deaths} D",sw*.5+224,174+i*41,25,PAPER,2)
   }
   key(sw*.5-370,530,220,65,"EXIT"){leave()}
   if(!done)key(sw*.5-113,530,226,65,"SETTINGS"){fromRound=true;nav("settings")}
   key(sw*.5+150,530,220,65,if(done)"HOME" else "RESUME",true){if(done)leave()else back()}
   return
  }
  val size=.85+.15*pref[15]
  save();at(30.0,22.0);scale(size,size);rect(0,0,234,72,INK,9,224)
  text("HP",12,29,19,PAPER);text(me.hp.toString(),216,29,19,PAPER,2)
  rect(48,15,126,12,0x475468,3);rect(48,15,126.0*me.hp/m.health,12,LIME,3)
  text("JET",12,56,19);rect(48,43,165,10,0x475468,3);rect(48,43,165*me.fuel/100,10,ICE,3);restore()
  val time=max(0,ceil(m.duration-m.t).toInt())
  rect(sw*.5-128,16,256,57,INK,8,220)
  text("${time/60}:"+(time%60).toString().padStart(2,'0'),sw*.5-69,56,33,PAPER,1,true)
  text(if(m.teams)"A ${m.points[0]}  •  ${m.points[1]} B" else "${me.kills}  /  ${m.goal} KO",sw*.5+45,54,26,LIME,1)
  hit(sw*.5-128,16,256,57){back()}
  rect(sw-264,20,158,76,INK,6,207)
  for(b in m.decks)line(sw-257+b.x*.08,23+b.y*.083,sw-257+b.end*.08,23+b.y*.083,1.6,0x7992ad)
  for(p in state.people)if(p.hp>0)dot(sw-257+p.x*.08,23+p.y*.083,if(p==me)4 else 3,if(p==me)LIME else if(p.side==me.side)ICE else HOT)
  key(sw-93,21,63,63,"II",false,30){back()}
  if(me.hp<=0)text(if(m.mode==3)"ELIMINATED" else "RESPAWN   "+ceil(me.dead).toInt(),sw*.5,sh*.48,41,PAPER,1,true)
  for(i in 0..1){
   val a=if(i==0)left else right;val c=if(i==0)ICE else LIME
   dot(a,bottom,radius+2,PAPER,126);dot(a,bottom,radius,INK,171)
   val sx=a+radius*.72*(if(i==0)mx else ax);val sy=bottom+radius*.72*(if(i==0)my else ay)
   dot(sx,sy,32,c,195);dot(sx,sy,28,INK,214)
   line(sx-10,sy,sx+10,sy,3,PAPER);if(i==1)line(sx,sy-10,sx,sy+10,3,PAPER)
  }
  if(pad.fire){
   val tx=(me.x+3*me.dir-focusX+cos(pad.aim)*92)*k;val ty=(me.handY-focusY+sin(pad.aim)*92)*k
   dot(tx,ty,5,PAPER);dot(tx,ty,2,HOT)
  }
  val bw=min((sw-4*radius-180)/3,166.0*size)
  fun bar(i:Int,s:String,f:()->Unit){key(sw*.5+(i-1.5)*bw,sh-91,bw-4,68,s,i==1,21,f)}
  bar(0,"FRAG   ${me.frags}"){pad.tap(3)}
  bar(1,if(me.reload>0)"RELOADING" else me.gun.name.uppercase()+"   "+me.ammo[me.slot]){pad.tap(2)}
  bar(2,"SWAP   "+guns[if(me.slot==0)me.spare else me.first].name.uppercase()){pad.tap(1)}
  key(sw*.5-70,79,140,40,"SCORES",false,17){back()}
  key(right-56,bottom-radius-136,112,46,"EMOTE",false,18){pad.tap(5)}
  key(left-56,bottom-radius-136,112,46,"DROP",false,18){dropTime=clock+.25}
  val rack=m.near(me)
  if(rack>=0)key(sw*.5-125,sh-159,250,54,"TAKE "+guns[m.loot(rack)].name.uppercase(),true,22){pad.tap(6)}
  key(left-69,bottom-radius-82,138,58,if(pad.squat)"STAND" else "CROUCH",pad.squat,21){pad.squat=!pad.squat}
  key(right-69,bottom-radius-82,138,58,if(me.skill>0)"${ceil(me.skill).toInt()} SEC" else heroes[me.hero].skill,me.skill<=0,21){pad.tap(4)}
 }
 fun render(r:Art,w:Double,h:Double){
  sw=w;sh=h;buttons.clear()
  with(r){
   when(screen){
    "home"->home()
    "heroes","armory"->customize()
    "multiplayer","practice"->selectArena(screen=="practice")
    "settings"->{
     header("SETTINGS")
     val a=(w-84)/3
     for(i in 9..19)change(i,30+((i-9)%3)*(a+12),119.0+(i-9)/3*87,a)
     key(30+(a+12)*2,380,a,67,"RESET",false){layout=0;for(i in 9..19)pref[i]=1;save()}
     key(sw-315,481,282,58,"LAYOUT  "+listOf("LOW","MID","HIGH")[layout]){layout=(layout+1)%3}
     text("RISHAV CHAURASIYA    /    CREATOR",32,522,25,LIME)
     text("Tap to change  •  Hold up to fly  •  Pull down to drop  •  Tap weapon to reload",32,566,22)
    }
    "lobby"->lobby()
    "play","result"->match()
   }
   if(clock<noteUntil){rect(sw*.5-292,94,584,60,INK,10);text(notice,sw*.5,134,25,ICE,1)}
  }
 }
}
