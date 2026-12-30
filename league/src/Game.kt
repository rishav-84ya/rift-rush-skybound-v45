package rush
import kotlin.math.*
import kotlin.random.Random

class Game{
 var screen="home";var sw=1280.0;var sh=640.0;var clock=0.0;var state=Match(0);var id=0;var pad=Pad()
 val pref=intArrayOf(0,0,0,3,0,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,0)+IntArray(220)
 var map:Int get()=pref[0]
  set(v){pref[0]=v}
 var hero:Int get()=pref[1]
  set(v){pref[1]=v}
 var page=0;var drill=0;var minutes=5;var layout:Int get()=pref[20]
  set(v){pref[20]=v;this@Game.save()}
 var slot=2;var notice="";var noteUntil=0.0
 var link:Link?=null;var pending=false;var host=false;var online=true
 var sync=0.0;var last=0.0;var acc=0.0;var paused=false
 var focusX=0.0;var focusY=0.0;var centered=false
 var sound:(Int)->Unit={};var save:()->Unit={}
 private val options=listOf("Mode","Time","Rivals","Difficulty","Health","Move response","Fire threshold","Stick size","Camera","Effects","Sound","HUD size","Aim smoothing","Left handed","Frame rate","Haptics")
 private val values=listOf(listOf("Solo","Teams"),listOf("5","10","15"),(1..7).map{it.toString()},listOf("Easy","Pro","Expert"),listOf("120","160","200"),listOf("Soft","Quick","Fast"),listOf("9%","16%","30%"),listOf("S","M","L"),listOf("124%","100%","80%"),listOf("Light","Full"),listOf("Off","On"),listOf("Small","Medium","Large"),listOf("Off","Light","Smooth"),listOf("Yes","No"),listOf("30","60"),listOf("Off","On"))
 fun option(i:Int)=values[i-4][pref[i]]
 fun checkPrefs(){for(i in 4..19)pref[i]=pref[i].coerceIn(0,values[i-4].lastIndex)}
 fun info(msg:String){notice=msg;noteUntil=clock+4}
 var opened=-1.0
 fun nav(s:String){opened=clock;editing=false;bag=false;screen=s;reset();paused=false;this@Game.save()}
 fun reset(){touches.clear();buttons.clear();pad.fire=false;pad.x=0.0;pad.y=0.0;ax=0.0;ay=0.0;mx=0.0;my=0.0}
 fun leave(msg:String=""){
  fromRound=false
  link?.close();link=null;pending=false;nav("home");if(msg.isNotEmpty())info(msg)
 }
 fun back(){
  if(bag){bag=false;reset();return}
  if(editing){editing=false;save();reset();return}
  if(screen=="rules"||screen=="join"){nav("multiplayer");return}
  if(screen=="play"){paused=!paused;reset()}
  else if(screen=="settings"&&fromRound){fromRound=false;nav("play");paused=true}
  else leave()
 }
 fun prepare(){
  state=Match(map,limit,pref[4]==1,pref[7],option(8).toInt());state.flags=flags;state.duration=minutes*60;state.nades=gren;state.sound={sound(it)}
  state.add(player());id=0
 }
 fun player()=Fighter(0,hero,pref[2],pref[3]).also{it.suit=style;it.evo=tier}
 fun practice(){
  id=0;state=Match(map,8,drill==1||drill==4,pref[7],option(8).toInt());state.sound={sound(it)}
  state.duration=minutes*60;state.mode=drill;state.add(player())
  repeat(if(drill==3)1 else pref[6]+1){i->
   val bot=Fighter(i+1,(hero+i+1)%6,(i*5+1)%52,(i*5+4)%52,true)
   state.add(bot);if(drill==4){bot.side=1;bot.suit=2}
  }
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
  link=Link(online,host,pin,ip,limit).also{it.start()};nav("lobby")
 }
 fun network(l:Link,dt:Double){
  if(l.error.isNotEmpty()&&l.inbox.isEmpty()){leave(l.error);return}
  try{
   while(true){
    val b=l.inbox.poll()?:break
    val d=b.read()
    when(d.readUnsignedByte()){
     1->{id=d.index(8);pending=false
      if(!host)l.send(pack{writeByte(3);writeByte(id);writeByte(hero);writeByte(pref[2]);writeByte(pref[3]);writeInt(style);writeByte(tier)})
     }
     2->if(host){
      val seat=d.index(8);state.people.removeAll{it.id==seat};state.shots.removeAll{it.owner==seat}
      if(screen=="play"&&state.people.none{it.side!=state.people[0].side})state.win=state.people[0].side
     }
     3->if(host&&screen=="lobby"){
      val seat=d.index(8)
      if(seat>0&&state.people.none{it.id==seat}){
       val p=Fighter(seat,d.index(6),d.index(52),d.index(52));p.suit=d.readInt();p.evo=d.index(4)
       val a=state.people.count{it.side==0};val b=state.people.size-a
       state.add(p);if(state.teams)p.side=if(b>=teamB||a<teamA&&a<=b)0 else 1
      }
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
  if((paused||bag||fromRound)&&link==null)return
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
  fun distance(i:Int)=place(i).let{hypot(x-it.first,y-it.second)}
  if(editing){
   if(phase==0){
    val key=buttons.lastOrNull{x in it.x..it.x+it.w&&y in it.y..it.y+it.h}
    if(key!=null){key.action();return}
    chosen=labels.indices.minBy{distance(it)};drag=finger
   }else if(drag==finger){
    if(phase==2)drag=-1 else{
     pref[40+chosen*5]=(x/sw*1000).toInt().coerceIn(1,999)
     pref[41+chosen*5]=(y/sh*1000).toInt().coerceIn(1,999)
    }
   };return
  }
  if(phase==2){
   when(touches.remove(finger)){
    1->{mx=0.0;my=0.0;pad.x=0.0;pad.y=0.0}
    2->{ax=0.0;ay=0.0;pad.fire=false}
   };return
  }
  if(phase==0){
   val k=buttons.lastOrNull{x in it.x..it.x+it.w&&y in it.y..it.y+it.h}
   if(k!=null){sound(0);k.action();return}
   if(screen!="play"||paused||bag)return
   val stick=if(distance(0)<distance(1))1 else 2
   if(pref[44+5*(stick-1)]==1||distance(stick-1)>radius*zoom(stick-1)*1.4||stick in touches.values)return
   touches[finger]=stick
  }
  val n=touches[finger]?:return
  val pos=place(n-1);val r=radius*zoom(n-1);val u=(x-pos.first)/r;val v=(y-pos.second)/r;val l=hypot(u,v)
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
 // Cosmetic-only button treatment: soft edge highlights, animated accent and no extra input work.
 fun Art.key(x:Number,y:Number,w:Number,h:Number,s:String,selected:Boolean=false,size:Int=24,f:()->Unit){
  val u=x.toDouble();val v=y.toDouble();val ww=w.toDouble();val hh=h.toDouble()
  val pulse=.5+.5*sin(clock*2.4+u*.008+v*.004)
  rect(u,v+4,ww,hh,INK,14,160)
  rect(u,v,ww,hh,if(selected)0x8bffcf else 0x193645,14)
  rect(u+2,v+2,ww-4,hh-5,if(selected)LIME else 0x10242f,12)
  rect(u+10,v+5,3,hh-11,if(selected)PAPER else ICE,2,if(selected)210 else 95)
  rect(u+10,v+3,ww-20,1,if(selected)PAPER else ICE,1,if(selected)145 else 55)
  if(selected)rect(u+12+(ww-64)*pulse,v+2,40,3,PAPER,2,180)
  text(s,u+ww*.5,v+hh*.5+size*.34,size,if(selected)INK else PAPER,1,true)
  hit(x,y,w,h,f)
 }
 fun Art.change(i:Int,x:Double,y:Double,w:Double){
  rect(x,y+3,w,67,INK,11,145)
  rect(x,y,w,67,0x173040,11)
  rect(x+2,y+2,w-4,1,ICE,1,74)
  rect(x+7,y+11,3,45,0x5ee9ef,2,170)
  text(options[i-4].uppercase(),x+15,y+41,21,0xdce6f6)
  text(option(i).uppercase(),x+w-59,y+42,23,LIME,1,true)
  text("+",x+w-14,y+42,24,PAPER,1)
  hit(x,y,w,67){pref[i]=(pref[i]+1)%values[i-4].size;this@Game.save()}
 }
 fun Art.header(title:String)=shell(title)
 fun preview()=Fighter(0,hero,pref[2],pref[3]).also{
  it.suit=style;it.evo=tier;it.aim=-.15+sin(clock*1.85)*.08
  it.slot=slot-2
 }
 var pin="";var ip="";var ipEntry=false
 var cap=8;var teamA=2;var teamB=2;var flags=0;var gren=2
 val limit get()=if(pref[4]==1)teamA+teamB else cap
 val style get()=pref[21+hero]
 val tier get()=pref[27]
 val modes=listOf("FREE FOR ALL","TEAM BATTLE","GUN LADDER","DUEL","ZOMBIE")
 fun Art.shell(title:String){
  rect(0,0,sw,640,0x07151a)
  // Slow drifting neon grid is menu-only; it never runs over combat.
  for(i in 0..13){val x=i*108.0-(clock*9)%108;line(x,91,x+45,640,1,0x173443)}
  for(i in 0..6){val y=108+i*91.0;line(0,y,sw,y,1,0x142c38)}
  val orbX=sw*.73+sin(clock*.38)*65
  val orbY=365+cos(clock*.52)*54
  for(i in 5 downTo 1)dot(orbX,orbY,i*43,if(i%2==0)ICE else 0x6c62dd,if(i==1)17 else 7)
  rect(0,0,sw,91,0x0e2631)
  rect(0,88,sw,2,ICE,1,118)
  rect(30,24,8,42,LIME,3)
  rect(42,24,2,42,ICE,1,142)
  text(title,57,64,43,PAPER,0,true)
  text("RIFT   /   45",sw-207,55,21,LIME,2)
  key(sw-175,18,140,54,"BACK"){back()}
 }
 fun Art.home(){
  val x=sw*.62
  liveSky(map,0.0,0.0,x,640.0,clock)
  rect(0,0,x,640,INK,0,77)
  rect(x,0,sw-x,640,0x081b20)
  for(i in 0..11){val yy=(i*73+clock*9)%640;line(x+8,yy,sw-8,yy-23,1,0x205967)}
  rect(x,0,2,640,ICE,1,120)
  rect(0,0,x,90,INK,0,210)
  text("RIFTRUSH",35,65,58,PAPER,0,true);text("V45",273,61,32,LIME,0,true)
  text("RISHAV CHAURASIYA",x-28,53,19,PAPER,2)
  val cx=x*.47
  for(i in 0..59){val a=i*PI/30+clock*.5;dot(cx+cos(a)*177,499+sin(a)*21,2+sin(a),LIME,190)}
  save();at(cx,499.0);scale(7.3,7.3);hero(preview(),clock,true);restore()
  rect(0,548,x,92,INK,0,231)
  text(heroes[hero].name.uppercase(),32,605,38,PAPER,0,true)
  key(x-369,567,155,54,"ROSTER"){nav("heroes")}
  key(x-202,567,176,54,"EDIT SUIT"){nav("studio")}
  val l=x+30;val w=sw-l-30
  text("DEPLOY",l,73,51,PAPER,0,true)
  key(sw-170,29,140,53,"SETTINGS",false,20){nav("settings")}
  rect(l,116,w,135,INK,19,153)
  rect(l,112,w,135,LIME,19)
  rect(l+4,116,5,127,PAPER,3,115)
  rect(l+20,120,w-40,2,PAPER,1,85)
  text("01     /     ONLINE + LAN",l+24,152,21,INK)
  text("MULTIPLAYER",l+22,211,46,INK,0,true)
  text(">>",l+w-38+sin(clock*4)*6,205,34,INK,2)
  hit(l,112,w,135){nav("multiplayer")}
  rect(l,264,w,111,INK,19,145)
  rect(l,261,w,111,0x194345,19)
  rect(l+3,264,4,105,ICE,2,175)
  rect(l+17,268,w-34,1,ICE,1,83)
  text("02     /     OFFLINE",l+24,296,19,ICE)
  text("PRACTICE",l+22,345,39,PAPER,0,true)
  hit(l,261,w,111){nav("practice")}
  rect(l,393,w,126,INK,16,155)
  rect(l,390,w,126,0x112f35,16)
  rect(l+3,393,4,120,0xc889ff,2,175)
  rect(l+17,396,w-34,1,0xc889ff,1,90)
  text("WEAPON INVENTORY",l+21,429,25,LIME,0,true)
  for(i in 0..1){val n=pref[i+2];text(guns[n].name.uppercase(),l+22,465+i*27,20,PAPER)
   save();at(l+w-117,459.0+i*28);scale(2.0,2.0);gun(n,ink(n+tier*3));restore()}
  hit(l,390,w,126){nav("armory")}
  key(l,550,w,62,zones[map].name.uppercase()+"    /    NEXT ARENA"){map=(map+1)%8;this@Game.save()}
 }
 fun Art.inventory(p:Fighter){
  rect(0,0,sw,sh,INK,0,196)
  val x=sw/2-420
  rect(x,69,840,506,0x0c2128,24)
  text("INVENTORY",x+32,132,42,PAPER,0,true)
  text("FRAGS   "+p.frags,x+793,126,24,LIME,2)
  for(i in 0..1){
   val u=x+29+i*395
   val n=if(i==0)p.first else p.spare
   val g=guns[n];val active=p.slot==i
   rect(u,166,383,259,if(active)0x225054 else INK,14)
   if(i==1&&state.flags and 4!=0){text("SLOT LOCKED",u+192,300,27,ICE,1);continue}
   text(if(active)"EQUIPPED" else "TAP TO SWITCH",u+23,205,20,LIME)
   save();at(u+120,266.0);scale(4.5,4.5);gun(n,ink(n+p.evo*3));evolve(n,p.evo,clock,ink(n+p.evo*3));restore()
   text(g.name.uppercase(),u+23,344,36,PAPER,0,true)
   text("${p.ammo[i]} / ${g.mag}     •     ${g.dmg} DMG     •     EVO ${p.evo}",u+23,389,22,ICE)
   hit(u,166,383,259){if(!active)pad.tap(1);bag=false;reset()}
  }
  key(x+30,455,246,78,"RELOAD"){pad.tap(2);bag=false;reset()}
  val rack=state.near(p)
  if(rack>=0&&state.flags and 2==0)key(x+290,455,255,78,"TAKE "+guns[state.loot(rack)].name){pad.tap(6);bag=false;reset()}
  key(x+557,455,250,78,"CLOSE",true){bag=false;reset()}
 }
 fun Art.studio(){
  shell("HERO LAB")
  val h=hero
  save();at(sw*.24-20,495.0);scale(6.9,6.9);hero(preview(),clock,true);restore()
  key(38,535,sw*.39,65,heroes[h].name.uppercase()+"   >"){hero=(hero+1)%6}
  val names=listOf("ARMOR","HELMET","PLATING","CHIN GUARD","VISOR","CAPE","BOOTS")
  val sizes=listOf(8,7,4,3,2,2,8)
  for(i in names.indices){
   val n=(style shr (i*3)) and 7
   key(sw*.5,112+i*61,sw*.47,52,names[i]+"     /     "+if(n==0)"ORIGINAL" else "0$n",false,22){
    pref[21+h]=(style and (7 shl (i*3)).inv()) or (((n+1)%sizes[i]) shl (i*3));this@Game.save()
   }
  }
  key(sw*.5,549,sw*.47,62,"SAVE HERO",true){nav("home")}
 }
 fun Art.join(){
  shell(if(online)"JOIN ONLINE" else "JOIN HOTSPOT")
  val x=sw*.5-275
  text(if(ipEntry)"HOST IPv4 ADDRESS" else "SIX DIGIT ROOM PIN",sw*.5,131,25,ICE,1)
  if(ipEntry)text(ip,sw*.5,209,52,LIME,1,true)else for(i in 0..5){
   rect(x+i*93,153,82,74,0x203452,9);text(pin.getOrNull(i)?.toString()?:"–",x+i*93+41,207,48,LIME,1)
  }
  val keys="123456789.0<"
  for(i in keys.indices){
   val k=keys[i];if(k=='.'&&!ipEntry)continue
   key(x+i%3*185,248+i/3*68,176,59,k.toString(),false,29){
    if(ipEntry)ip=if(k=='<')ip.dropLast(1) else (ip+k).take(15)
    else pin=if(k=='<')pin.dropLast(1) else (pin+k).take(6)
   }
  }
  if(!online)key(26,260,205,60,if(ipEntry)"EDIT PIN" else "HOST IP"){ipEntry=!ipEntry}
  key(x,535,546,71,if(!online&&!ipEntry&&ip.isEmpty())"NEXT" else "JOIN ROOM",true){
   if(pin.length!=6){ipEntry=false;info("Enter six digits")}
   else if(!online&&ip.isEmpty())ipEntry=true
   else if(!online&&(ip.split('.').size!=4||ip.split('.').any{(it.toIntOrNull()?:-1) !in 0..255}))info("Check the host address")
   else connect(false,pin,ip)
  }
 }
 fun Art.selectArena(practice:Boolean){
  shell(if(practice)"PRACTICE" else "MULTIPLAYER")
  val l=sw*.232;val w=sw*.42;val x=l+w+22;val a=sw-x-31
  text(if(practice)"SELECT MODE" else "CONNECTION",31,143,22,ICE)
  if(practice){
   for(i in modes.indices)key(28,165+i*86,l-50,72,modes[i],drill==i,23){drill=i}
  }else{
   key(28,165,l-50,76,"ONLINE",online){online=true}
   key(28,252,l-50,76,"HOTSPOT",!online){online=false}
   text("HAVE A PIN?",31,450,23,ICE)
   key(28,474,l-50,125,"JOIN ROOM",true,28){pin="";ip="";ipEntry=false;nav("join")}
  }
  liveSky(map,l,122.0,w,357.0,clock)
  rect(l,378,w,101,INK,0,214)
  text(zones[map].name.uppercase(),l+21,420,36,PAPER,0,true)
  text(zones[map].hint,l+21,456,22,ICE)
  hit(l,122,w,357){map=(map+1)%8;this@Game.save()}
  for(i in 0..7)key(l+i*w/8,498,w/8-4,54,"0"+(i+1),map==i,21){map=i;this@Game.save()}
  text("ARENA    /    0${map+1}   OF   08",l,597,22,LIME)
  if(practice){
   if(drill==3)key(x,123,a,67,"ONE RIVAL",true){} else change(6,x,123.0,a)
   change(7,x,204.0,a);change(8,x,285.0,a)
   text(if(drill==3)"DUEL   /   1 VS 1" else if(drill==4)"ZED    /    Dodge the red warning" else "Most eliminations wins",x,398,22,LIME)
  }else{
   key(x,123,a,71,if(pref[4]==1)"TEAM VS TEAM" else "FREE FOR ALL",false,26){pref[4]=1-pref[4]}
   key(x,210,a,71,"ROOM RULES    >",false,26){nav("rules")}
   text(if(pref[4]==1)"$teamA VS $teamB" else "$cap PLAYERS",x,338,32,LIME,0,true)
   text(option(8)+" HP     /     $gren GRENADES",x,383,22,PAPER)
  }
  for((i,n) in listOf(3,5,10).withIndex())key(x+i*a/3,433,a/3-5,66,"$n MIN",minutes==n,21){minutes=n}
  key(x,519,a,80,if(practice)"START PRACTICE" else "HOST ROOM",true,28){if(practice)practice()else connect(true)}
 }
 fun Art.rules(){
  shell("ROOM RULES")
  val w=(sw-85)/2
  for(i in 0..1)key(35+i*(w+15),111,w,58,if(i==0)"FREE FOR ALL" else "TEAM VS TEAM",pref[4]==i){pref[4]=i}
  if(pref[4]==1){
   key(35,191,w,62,"A    /    $teamA SLOTS"){teamA=teamA%4+1}
   key(50+w,191,w,62,"B    /    $teamB SLOTS"){teamB=teamB%4+1}
  }else key(35,191,sw-70,62,"LIMIT    $cap PLAYERS"){cap=if(cap==8)2 else cap+1}
  change(8,35.0,268.0,w)
  key(w+50,268,w,66,"GRENADES   $gren"){gren=(gren+1)%5}
  for(i in 0..3){
   val on=flags and (1 shl i)!=0
   key(35+(i%2)*(w+15),350+i/2*78,w,65,listOf("INFINITE FLIGHT","LOADOUT ONLY","ONE GUN SLOT","UNLIMITED AMMO")[i]+if(on)"    ON" else "    OFF",on){flags=flags xor (1 shl i)}
  }
  key(35,536,sw-70,67,"APPLY RULES",true){nav("multiplayer")}
 }

 fun Art.customize(){
  val suits=screen=="heroes";header(if(suits)"ROSTER" else "WEAPON INVENTORY")
  val side=sw*.51
  if(suits){
   for(i in 0..5){
    val x=30+(i%2)*(side-28)/2;val y=115.0+(i/2)*167;val w=(side-28)/2-10
    rect(x,y,w,153,if(i==hero)LIME else 0x16333a,9)
    save();at(x+70,y+129);scale(2.0,2.0);hero(Fighter(0,i,pref[2],pref[3]).also{it.suit=pref[21+i]},clock,true);restore()
    text(heroes[i].name.uppercase(),x+w-14,y+78,28,if(i==hero)INK else PAPER,2,true)
    text(heroes[i].skill,x+w-14,y+106,18,if(i==hero)INK else ICE,2)
    hit(x,y,w,153){hero=i;this@Game.save()}
   }
  }else{
   key(30,108,(side-45)*.5,52,"PRIMARY",slot==2){slot=2}
   key(side*.5+15,108,(side-45)*.5,52,"SPARE",slot==3){slot=3}
   val items=guns.indices.sortedByDescending{pref[181+it]}
   for(k in page*12 until min(52,page*12+12)){
    val i=items[k]
    val x=30+k%3*(side-28)/3;val y=177.0+(k%12/3)*112;val w=(side-28)/3-9
    rect(x,y,w,103,if(pref[slot]==i)LIME else 0x16333a,8)
    if(pref[181+i]==1)text("PIN",x+8,y+20,15,ICE)
    save();at(x+w*.5-26,y+38);scale(3.4,3.4);gun(i,ink(i+tier*3));evolve(i,tier,clock,ink(i+tier*3));restore()
    text(guns[i].name.uppercase(),x+w*.5,y+90,22,if(pref[slot]==i)INK else PAPER,1,true)
    hit(x,y,w,103){val other=5-slot;if(pref[other]==i)pref[other]=pref[slot];pref[slot]=i;this@Game.save()}
   }
  }
  val cx=(side+sw)/2
  rect(side+16,114,sw-side-42,406,0x11203b,12)
  val size=if(suits)4.85 else 4.0;save();at(cx-26,398.0);scale(size,size);hero(preview(),clock,true);restore()
  if(!suits)key(side+30,119,sw-side-70,48,if(tier==0)"STANDARD   >" else "EVO $tier   /   "+themes[pref[slot]%5]+"   >"){pref[27]=(tier+1)%4;this@Game.save()}
  val g=guns[pref[slot]]
  text(if(suits)heroes[hero].name.uppercase() else g.name.uppercase(),cx,449,42,LIME,1,true)
  text(if(suits)listOf("Dash forward 155 units","Block hits for 2.65 seconds","Restore up to 82 HP","Boost fire rate for 4 seconds","Refill jets and gain brief armor","Reload and gain a grenade")[hero] else "${g.dmg} DMG    /    ${g.mag} ROUNDS    /    ${(60/g.delay).toInt()} RPM",cx,485,23,PAPER,1)
  if(!suits)key(side+27,179,151,44,if(pref[181+pref[slot]]==1)"UNPIN" else "PIN TO TOP",false,18){
   val j=181+pref[slot];pref[j]=1-pref[j];page=0;this@Game.save()
  }
  if(!suits)key(side+16,536,190,70,"PAGE ${page+1} / 5"){page=(page+1)%5}
  key(side+16+(if(suits)0 else 200),536,sw-side-42-(if(suits)0 else 200),70,"EQUIP",true,30){nav("home")}
 }
 fun Art.lobby(){
  header(if(online)"ONLINE ROOM" else "HOTSPOT ROOM")
  val l=link?:return
  if(pending){text("CONNECTING...",sw*.5,320,43,LIME,1,true);return}
  val w=sw*.49-40
  liveSky(state.map,32.0,128.0,w,227.0,clock)
  rect(32,293,w,62,INK,0,205);text(state.zone.name.uppercase(),48,338,36,PAPER,0,true)
  text("ROOM PIN",36,405,24,ICE)
  text(l.code,32,485,86,LIME,0,true)
  if(!online&&host)text("IP  "+l.localIP,36,535,22)
  text(if(state.teams)"TEAMS" else "SOLO",sw*.54,146,25,ICE)
  for((k,p) in state.people.withIndex()){
   val y=166+k*43
   rect(sw*.54,y,sw*.42,38,0x1c2d48)
   text((if(state.teams)if(p.side==0)"A   " else "B   " else "")+heroes[p.hero].name+"  #"+(p.id+1)+(if(p.id==id)"    YOU" else ""),sw*.54+15,y+28,23,if(p.id==id)LIME else PAPER)
   if(host&&state.teams)hit(sw*.54,y,sw*.42,38){
    val others=state.people.filter{it.side!=p.side}
    if(others.size>=(if(p.side==0)teamB else teamA))others.first().side=p.side
    p.side=1-p.side
   }
  }
  text("${state.duration/60} MIN    ${state.people.size}/${state.limit}"+if(host&&state.teams)"    TAP TO SWITCH TEAM" else "",35,590,20,LIME)
  val ready=state.people.size>=2&&(!state.teams||state.people.map{it.side}.distinct().size==2)
  key(sw*.54,536,sw*.42,72,if(!host)"WAITING FOR HOST" else if(ready)"START MATCH" else "INVITE FRIENDS",host&&ready,28){
   if(ready&&host){enter();sync=0.0}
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
  if(bag&&screen=="play"){inventory(me);return}
  if(paused&&!editing||screen=="result"){
   val done=screen=="result"
   rect(0,0,sw,sh,INK,0,207)
   text(if(done)when(m.win){-1->"DRAW";me.side->"VICTORY";else->"DEFEAT"}else if(link!=null)"LIVE MATCH" else "PAUSED",sw*.5,111,63,LIME,1,true)
   for((i,p) in m.people.sortedByDescending{it.kills}.withIndex()){
    text((if(m.teams)if(p.side==me.side)"ALLY   " else "FOE   " else "")+heroes[p.hero].name.uppercase()+" #"+(p.id+1)+(if(p.id==id)"   YOU" else ""),sw*.5-224,174+i*41,26,if(p.id==id)LIME else PAPER)
    text("${p.kills} K    /    ${p.deaths} D",sw*.5+224,174+i*41,25,PAPER,2)
   }
   if(!done){
    key(20,174,202,60,"EDIT CONTROLS"){editing=true;reset()}
    if(link==null||host)key(20,253,202,60,"+ 1 MINUTE"){m.duration+=60}
   }
   key(sw*.5-370,530,220,65,"EXIT"){leave()}
   if(!done)key(sw*.5-113,530,226,65,"SETTINGS"){fromRound=true;nav("settings")}
   key(sw*.5+150,530,220,65,if(done)"HOME" else "RESUME",true){if(done)leave()else back()}
   return
  }
  val time=max(0,ceil(m.duration-m.t).toInt())
  val edit=editing
  val rack=m.near(me)
  for(i in labels.indices){
   val j=40+i*5;val pos=place(i);val x=pos.first;val y=pos.second
   val z=zoom(i);val a=255-50*pref[j+3]
   if(!edit&&(pref[j+4]==1||i==6&&(rack<0||m.flags and 2!=0)||i==9&&m.flags and 4!=0))continue
   val col=if(edit&&i==chosen)LIME else if(pref[140+i]==1)0 else INK
   val fg=if(col==LIME)INK else PAPER
   val w=width(i);val h=height(i)
   save();at(x,y);scale(z,z)
   if(i in 0..1){
    dot(0,0,radius,col,a*3/4)
    dot((if(i==0)mx else ax)*radius*.69,(if(i==0)my else ay)*radius*.69,29,if(i==0)ICE else LIME,a)
   }else rect(-w/2,-h/2,w,h,col,9,a)
   if(edit)text(labels[i],0,7,19,fg,1,true)
   else when(i){
    0,1->text(if(i==0)"MOVE" else "AIM",0,6,16,INK,1)
    2->{text("HP  ${me.hp}     JET  ${me.fuel.toInt()}",0,-6,19,fg,1)
     rect(-87,4,174.0*me.hp/m.health,7,LIME,2,a);rect(-87,16,174*me.fuel/100,6,ICE,2,a)}
    3->text("${time/60}:"+ (time%60).toString().padStart(2,'0')+"     "+if(m.teams)"A ${m.points[0]}   B ${m.points[1]}" else "${me.kills} KO",0,9,26,LIME,1,true)
    4->{for(b in m.decks)line(-72+b.x*.08,-34+b.y*.083,-72+b.end*.08,-34+b.y*.083,1.5,0x7391b2)
     for(p in m.people)if(p.hp>0)dot(-72+p.x*.08,-34+p.y*.083,4,if(p==me)LIME else if(p.side==me.side)ICE else HOT)}
    else->text(when(i){
     6->"TAKE "+guns[m.loot(rack)].name.uppercase()
     7->"FRAG  "+me.frags
     8->if(me.reload>0)"LOADING" else me.gun.name.uppercase()+"  "+me.ammo[me.slot]
     9->"SWAP   "+guns[if(me.slot==0)me.spare else me.first].name.uppercase()
     10->if(pad.squat)"STAND" else "CROUCH"
     11->if(me.skill>0)"${ceil(me.skill).toInt()} SEC" else heroes[me.hero].skill
     else->labels[i]},0,7,20,fg,1,true)
   }
   restore()
   if(!edit&&i>=3&&i!=4)hit(x-w*z/2,y-h*z/2,w*z,h*z){
    when(i){3,5,14->back();6->pad.tap(6);7->pad.tap(3);8->pad.tap(2);9->pad.tap(1);10->pad.squat=!pad.squat;11->pad.tap(4);12->pad.tap(5);13->dropTime=clock+.25;15->{bag=true;reset()}}
   }
  }
  if(edit){
   val top=if(place(chosen).second>320)4 else 566
   val j=40+chosen*5
   for((i,s) in listOf(labels[chosen]+" >", "SIZE -","SIZE +","ALPHA","BLACK",if(pref[j+4]==1)"SHOW" else "HIDE","RESET","DONE").withIndex()){
    key(i*sw/8,top,sw/8-3,68,s,i==7,18){
     when(i){0->chosen=(chosen+1)%labels.size;1->pref[j+2]=max(-4,pref[j+2]-1);2->pref[j+2]=min(6,pref[j+2]+1);3->pref[j+3]=(pref[j+3]+1)%5;4->pref[140+chosen]=1-pref[140+chosen];5->pref[j+4]=1-pref[j+4];6->{pref.fill(0,40,120);pref.fill(0,140,156)};7->{editing=false;paused=true;this@Game.save()}}
    }
   }
  }else{
   if(me.hp<=0)text("RESPAWN   "+ceil(me.dead).toInt(),sw*.5,sh*.48,41,PAPER,1,true)
   if(pad.fire)dot((me.x+me.dir*3-focusX+cos(pad.aim)*92)*k,(me.handY-focusY+sin(pad.aim)*92)*k,5,LIME)
  }
 }
 var editing=false;var chosen=0;var drag=-1;var bag=false
 val labels=listOf("MOVE","AIM","STATUS","SCORE","MAP","II","PICKUP","FRAG","RELOAD","SWAP","CROUCH","POWER","EMOTE","DROP","SCORES","BAG")
 fun width(i:Int)=when(i){0,1->radius*2;2,3->208.0;4->164.0;5->63.0;6,8,9->185.0;else->116.0}
 fun height(i:Int)=when(i){0,1->radius*2;4->80.0;else->58.0}
 fun zoom(i:Int)=(1+pref[42+i*5]*.1)*(if(i>1).85+.15*pref[15] else 1.0)
 fun place(i:Int):Pair<Double,Double>{
  val j=40+i*5;val z=zoom(i)
  val x=when(i){0,10,13,15->left;1,6,7,11->right;12->right+if(right>sw/2)-183 else 183;2->147.0;4->sw-206;5->sw-60;8->sw/2-108;9->sw/2+108;else->sw/2}
  val base=bottom-45
  val y=when(i){0,1->base;2,3,4,5->56.0;6,10->base-radius-44;7,15->595.0;8,9->584.0;11,13->base-radius-114;12->max(144.0,base-radius-184);else->130.0}
  val a=if(pref[j]==0)x else sw*pref[j]/1000
  val b=if(pref[j+1]==0)y else sh*pref[j+1]/1000
  return a.coerceIn(width(i)*z/2,sw-width(i)*z/2) to b.coerceIn(height(i)*z/2,sh-height(i)*z/2)
 }

 fun render(r:Art,w:Double,h:Double){
  sw=w;sh=h;buttons.clear()
  with(r){
   val slide=if(screen=="play"||screen=="result")0.0 else (1-(clock-opened)/.28).coerceIn(0.0,1.0)
   if(slide>0){rect(0,0,sw,sh,INK);save();at(65*slide*slide*slide,0.0)}
   when(screen){
    "home"->home()
    "join"->join()
    "studio"->studio()
    "rules"->rules()
    "heroes","armory"->customize()
    "multiplayer","practice"->selectArena(screen=="practice")
    "settings"->{
     header("SETTINGS")
     val a=(w-84)/3
     for(i in 9..19)change(i,30+((i-9)%3)*(a+12),119.0+(i-9)/3*87,a)
     key(30+(a+12)*2,380,a,67,"RESET",false){layout=0;for(i in 9..19)pref[i]=1;this@Game.save()}
     key(sw-315,481,282,58,"LAYOUT  "+listOf("LOW","MID","HIGH")[layout]){layout=(layout+1)%3}
     text("RISHAV CHAURASIYA    /    CREATOR",32,522,25,LIME)
     text("Tap to change  •  Hold up to fly  •  Pull down to drop  •  Tap weapon to reload",32,566,22)
    }
    "lobby"->lobby()
    "play","result"->match()
   }
   if(slide>0){restore();rect(0,0,5,sh,LIME,0,(slide*240).toInt())}
   if(clock<noteUntil){rect(sw*.5-292,94,584,60,INK,10);text(notice,sw*.5,134,25,ICE,1)}
  }
 }
}
