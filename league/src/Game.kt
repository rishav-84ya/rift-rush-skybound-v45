package rush
import kotlin.math.*
import kotlin.random.Random

class Game{
 var screen="home";var sw=1280.0;var sh=640.0;var clock=0.0;var state=Match(0);var id=0;var pad=Pad()
 val pref=intArrayOf(0,0,0,3,0,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,0)+IntArray(220).apply{this[6]=3}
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
 private val options=listOf("Mode","Time","Rivals","Difficulty","Health","Move sensitivity","Fire threshold","Stick size","Camera","Effects","Sound","HUD size","Aim sensitivity","Left handed","Frame rate","Haptics")
 private val values=listOf(listOf("Solo","Teams"),listOf("5","10","15"),(1..7).map{it.toString()},listOf("Easy","Pro","Expert"),listOf("120","160","200"),listOf("Low","Medium","High"),listOf("9%","16%","30%"),listOf("S","M","L"),listOf("124%","100%","80%"),listOf("Light","Full"),listOf("Off","On"),listOf("Small","Medium","Large"),listOf("High","Medium","Low"),listOf("Yes","No"),listOf("30","60"),listOf("Off","On"))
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
 fun player()=Fighter(0,hero%6,pref[2],pref[3]).also{it.suit=style;it.evo=tier}
 fun practice(){
  id=0;state=Match(map,8,drill==1||drill==4,pref[7],option(8).toInt());state.sound={sound(it)}
  state.duration=minutes*60;state.mode=drill;state.add(player())
  repeat(if(drill==3)1 else pref[6]+1){i->
   val bot=Fighter(i+1,(hero+i+1)%6,(i*5+1)%52,(i*5+4)%52,true)
   bot.suit=costume((hero+i+1)%12);state.add(bot);if(drill==4){bot.side=1;bot.suit=(bot.suit and (1 shl 30)) or 2}
  }
  if(drill in 5..6){
   state.flags=2
   for(p in state.people){
    p.first=if(drill==5)41 else 42;p.spare=if(drill==5)2 else 43
    p.ammo[0]=guns[p.first].mag;p.ammo[1]=guns[p.spare].mag
   }
  }
  if(drill==7)state.flags=9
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
      if(!host)l.send(pack{writeByte(3);writeByte(id);writeByte(hero%6);writeByte(pref[2]);writeByte(pref[3]);writeInt(style);writeByte(tier)})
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
  if(!paused&&!fromRound)pad.aim+=atan2(sin(targetAim-pad.aim),cos(targetAim-pad.aim))*(1-exp(-dt*listOf(80.0,23.0,11.0)[pref[16]]))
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
    chosen=labels.indices.filter{it !in 12..14}.minBy{distance(it)};drag=finger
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
   mx=u/max(1.0,l);my=v/max(1.0,l);pad.x=(mx*(.65+pref[9]*.23)).coerceIn(-1.0,1.0);pad.y=my
   if(my<-.32)pad.squat=false
  }else{
   ax=u/max(1.0,l);ay=v/max(1.0,l)
   if(l>.05){targetAim=if(abs(u)<abs(v)*.10)sign(v)*PI/2 else atan2(v,u);if(!pad.fire||abs(u)<abs(v)*.10)pad.aim=targetAim}
   pad.fire=l>=listOf(.09,.16,.30)[pref[10]]*(if(pad.fire).7 else 1.0)
  }
 }
 fun hit(x:Number,y:Number,w:Number,h:Number,f:()->Unit){buttons.add(Key(x.toDouble(),y.toDouble(),w.toDouble(),h.toDouble(),f))}
 fun Art.key(x:Number,y:Number,w:Number,h:Number,s:String,selected:Boolean=false,size:Int=24,f:()->Unit){
  val u=x.toDouble();val v=y.toDouble();val a=w.toDouble();val b=h.toDouble()
  val face=if(selected)LIME else 0x123466
  rect(u+4,v,a-8,b,face);rect(u,v+4,a,b-8,face)
  rect(u+4,v,a-8,3,if(selected)PAPER else 0x2865aa)
  rect(u+4,v+b-5,a-8,5,if(selected)0x16875c else 0x061a38)
  if(selected)rect(x.toDouble()+10+(w.toDouble()-53)*(.5+.5*sin(clock*2+y.toDouble())),y.toDouble()+2,33,3,PAPER,1,208)
  text(s,x.toDouble()+w.toDouble()*.5,y.toDouble()+h.toDouble()*.5+size*.34,size,if(selected)INK else PAPER,1,true)
  hit(x,y,w,h,f)
 }
 fun Art.change(i:Int,x:Double,y:Double,w:Double){
  rect(x,y,w,67,0x182744,9);text(options[i-4].uppercase(),x+15,y+41,21,0xdce6f6)
  text(option(i).uppercase(),x+w-59,y+42,23,LIME,1,true)
  text("+",x+w-14,y+42,24,PAPER,1)
  hit(x,y,w,67){pref[i]=(pref[i]+1)%values[i-4].size;this@Game.save()}
 }
 fun Art.header(title:String)=shell(title)
 fun preview()=Fighter(0,hero%6,pref[2],pref[3]).also{
  it.suit=style;it.evo=tier;it.aim=-.15+sin(clock*1.85)*.08
  it.slot=slot-2
 }
 var pin="";var ip="";var ipEntry=false
 var cap=8;var teamA=2;var teamB=2;var flags=0;var gren=2
 val limit get()=if(pref[4]==1)teamA+teamB else cap
 fun styleIndex(i:Int)=if(i<6)21+i else 234+i-6
 fun costume(i:Int)=pref[styleIndex(i)] or if(i>=6)1 shl 30 else 0
 val style get()=costume(hero)
 val tier get()=pref[27]
 val modes=listOf("FREE FOR ALL","TEAM BATTLE","GUN LADDER","DUEL","ZOMBIE","SNIPERS","SHOTGUNS","JET ARENA")
 fun Art.shell(title:String){
  rect(0,0,sw,640,0x030a19)
  for(i in 0..14){val x=i*130-(clock*16)%130;line(x,0,x,640,1,0x0c1c3b)}
  rect(0,0,sw,91,0x0c2046)
  rect(30,24,8,42,LIME,3)
  text(title,57,64,43,PAPER,0,true)
  text("RIFT   /   45",sw-207,55,21,LIME,2)
  key(sw-175,18,140,54,"BACK"){back()}
 }
 fun Art.home(){
  val x=sw*.61
  liveSky(map,0.0,0.0,sw,640.0,clock)
  rect(0,0,sw,640,INK,0,96)
  rect(0,0,sw,86,INK,0,230)
  text("RIFTRUSH",32,63,56,PAPER,0,true);text("V45",265,59,35,LIME,0,true)
  text("PIXEL   /   4518",sw*.5,52,21,ICE,1)
  key(sw-195,15,160,55,"SETTINGS"){nav("settings")}
  val p=preview();val col=ink(p.gunId+3*tier);val cx=x*.43
  for(i in 0..2)rect(cx-152-i*15,497+i*7,304+i*30,5,col,0,245-i*70)
  for(i in 0..24){
   val u=(clock*66+i*77)%340
   rect(cx+sin(i*3.38+u*.002)*210,494-u,4,6,col,0,((340-u)*.64).toInt())
  }
  save();at(cx,496.0);scale(6.85,6.85);hero(p,clock,true);restore()
  rect(0,541,sw,99,INK,0,237)
  text(heroes[hero].name.uppercase(),32,603,40,PAPER,0,true)
  key(211,561,145,58,"ROSTER"){nav("heroes")}
  key(370,561,158,58,"EDIT HERO"){nav("studio")}
  key(x,561,sw-x-36,58,zones[map].name.uppercase()+"    /    NEXT ARENA"){map=(map+1)%8;this@Game.save()}
  val w=sw-x-36
  rect(x,113,w,112,LIME,8);text("MULTIPLAYER",x+24,184,45,INK,0,true)
  text(">>",x+w-45+sin(clock*4)*5,182,31,INK,2)
  hit(x,113,w,112){nav("multiplayer")}
  rect(x,237,w,84,INK,8,239);text("PRACTICE",x+24,292,36,PAPER,0,true)
  text("08 MODES",x+w-20,289,20,ICE,2)
  hit(x,237,w,84){nav("practice")}
  rect(x,333,w,182,INK,8,242)
  text("EVO ARMORY",x+22,372,27,col,0,true)
  text("52 GUNS",x+w-20,371,20,PAPER,2)
  save();at(x+w*.5-(p.gun.len-8)*2.7,431.0);scale(5.4,5.4);gun(p.gunId,col);evolve(p.gunId,tier,clock,col);restore()
  text(p.gun.name.uppercase(),x+22,496,22,PAPER)
  text(if(tier==0)"STANDARD" else themes[p.gunId%5]+"   /   EVO "+tier,x+w-20,496,22,col,2)
  hit(x,333,w,182){nav("armory")}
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
  key(x+295,91,172,52,"EMOTE"){pad.tap(5);bag=false;reset()}
  if(rack>=0&&state.flags and 2==0)key(x+290,455,255,78,"TAKE "+guns[state.loot(rack)].name){pad.tap(6);bag=false;reset()}
  key(x+557,455,250,78,"CLOSE",true){bag=false;reset()}
 }
 var pose=0
 fun Art.studio(){
  shell("PIXEL STUDIO")
  val h=hero;val w=sw*.45
  val model=preview()
  model.ground=true;model.squat=pose in 1..2
  if(pose==2||pose==3){model.vx=75.0;model.stride=clock*8}
  if(pose==4)model.flash=max(0.0,.085-clock%.25)
  liveSky(map,30.0,111.0,w,311.0,clock)
  rect(30,111,w,311,INK,0,96)
  save();at(26+w*.42,403.0);scale(5.4,5.4);hero(model,clock,true);restore()
  key(30,434,w,58,"POSE   /   "+listOf("IDLE","KNEEL","CROUCH WALK","RUN","FIRE")[pose]+"   >"){pose=(pose+1)%5}
  key(30,506,w,91,heroes[h].name.uppercase()+"     /     NEXT HERO",false,28){hero=(hero+1)%12}
  val names=listOf("JACKET","HAIR","SKIN","MUSTACHE","VISOR","CAPE","BOOTS","HAIR COLOR","EXPRESSION")
  val sizes=listOf(8,7,7,3,2,2,8,8,3)
  val x=w+60;val width=sw-x-31
  for(i in names.indices){
   val n=(style ushr (i*3)) and 7
   val y=107+i*48
   fun cycle(d:Int){
    val value=(n+d+sizes[i])%sizes[i]
    pref[styleIndex(h)]=(style and (7 shl (i*3)).inv()) or (value shl (i*3));this@Game.save()
   }
   rect(x,y,width,43,0x102640)
   text(names[i],x+14,y+30,24,PAPER)
   val label=if(i==8)listOf("AUTO","ANGRY","LAUGH")[n] else if(n==0)"DEFAULT" else "0$n"
   text(label,x+width-121,y+30,23,LIME,1)
   key(x+width-203,y,46,43,"<"){cycle(-1)}
   key(x+width-49,y,49,43,">"){cycle(1)}
   hit(x,y,width-204,43){cycle(1)}
  }
  key(x,551,width*.35,55,"RESET"){pref[styleIndex(h)]=0;this@Game.save()}
  key(x+width*.37,551,width*.63,55,"SAVE HERO",true){nav("home")}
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
   for(i in modes.indices)key(28,157+i*57,l-50,50,modes[i],drill==i,23){drill=i}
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
   text(if(drill==3)"DUEL   /   1 VS 1" else if(drill==4)"ZED    /    Dodge the red warning" else when(drill){5->"M24 + Shrike only";6->"M807 + S12 only";7->"Unlimited jets and ammo";else->"Most eliminations wins"},x,398,22,LIME)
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

 fun Art.armory(){
  shell("EVO ARMORY")
  val x=sw*.5
  val w=sw-x-33
  val i=pref[slot];val g=guns[i];val c=ink(i+3*tier)
  rect(x,108,w,412,0x091833,10)
  for(k in 0..3)key(x+10+k*(w-20)/4,121,(w-20)/4-6,51,if(k==0)"BASE" else "EVO $k",tier==k,21){pref[27]=k;this@Game.save()}
  key(x+14,185,144,40,if(pref[181+i]==1)"UNPIN" else "PIN TO TOP",false,18){
   pref[181+i]=1-pref[181+i];page=0;this@Game.save()
  }
  text(if(tier==0)"STANDARD" else themes[i%5],x+w-20,214,25,c,2,true)
  val z=min(8.6,(w-56)/(g.len+12))
  val shot=clock%2.6
  val kick=max(0.0,1-shot*7)
  save();at(x+w/2-(g.len-8)*z/2,313.0+sin(clock*2)*4);scale(z,z)
  gun(i,c,kick*2);save();at(-kick*2,0.0);evolve(i,tier,clock,c);restore()
  if(kick>0){rect(g.len-2, -2,6*kick,4,c);rect(g.len,-1,4*kick,2,PAPER)}
  restore()
  text(g.name.uppercase()+"    /    "+gunClass(i),x+18,434,33,PAPER,0,true)
  text("${g.dmg} DMG     /     ${g.mag} RDS     /     ${(60/g.delay).toInt()} RPM",x+19,478,22,c)
  key(x,535,172,74,"PAGE ${page+1} / 5"){page=(page+1)%5}
  key(x+184,535,w-184,74,"EQUIP",true,29){nav("home")}
  val a=x-48
  for(k in 0..1)key(28+k*a/2,108,a/2-6,52,if(k==0)"PRIMARY" else "SPARE",slot==2+k){slot=2+k}
  val items=guns.indices.sortedByDescending{pref[181+it]}
  for(k in page*12 until min(52,page*12+12)){
   val n=items[k];val u=28+k%3*a/3;val y=174.0+k%12/3*111
   val b=a/3-7;val color=ink(n+tier*3)
   rect(u,y,b,103,if(i==n)0x155470 else 0x102244,6)
   if(i==n)rect(u,y,b,4,LIME)
   if(pref[181+n]==1)rect(u+6,y+7,7,7,HOT)
   val size=min(3.25,(b-18)/(guns[n].len+10))
   save();at(u+b/2-(guns[n].len-8)*size/2,y+41);scale(size,size)
   gun(n,color);evolve(n,tier,clock,color);restore()
   text(guns[n].name.uppercase(),u+b/2,y+80,23,if(i==n)LIME else PAPER,1,true)
   text(gunClass(n),u+b/2,y+98,16,ICE,1)
   hit(u,y,b,103){val other=5-slot;if(pref[other]==n)pref[other]=pref[slot];pref[slot]=n;this@Game.save()}
  }
 }
 fun Art.customize(){
  if(screen=="armory"){armory();return}
  header("ROSTER")
  val side=sw*.55
  for(i in heroes.indices){
   val w=(side-32)/3-7;val x=24+(i%3)*(w+7);val y=107+i/3*129
   rect(x,y,w,121,if(i==hero)0x175563 else 0x11253e)
   if(i==hero)rect(x,y,w,4,LIME)
   save();at(x+w*.43,y+91.0);scale(1.55,1.55);hero(Fighter(0,i%6,pref[2],pref[3]).also{it.suit=costume(i);it.evo=tier},clock,true);restore()
   text(heroes[i].name.uppercase()+" / "+actions[i],x+w/2,y+114,22,if(i==hero)LIME else PAPER,1,true)
   hit(x,y,w,121){hero=i;this@Game.save()}
  }
  val cx=(side+sw)/2
  rect(side+16,114,sw-side-42,406,0x11203b,12)
  save();at(cx-26,327.0);scale(3.95,3.95);hero(preview(),clock,true);restore()
  text(heroes[hero].name.uppercase(),cx,364,36,PAPER,1,true)
  text("ALWAYS   /   "+perks[hero],cx,403,24,ICE,1)
  text(actions[hero]+"    /    12 SEC RECHARGE",cx,450,25,LIME,1,true)
  text(activeInfo[hero],cx,486,23,PAPER,1)
  key(side+16,536,(sw-side-50)/2,70,"EDIT"){nav("studio")}
  key(side+24+(sw-side-50)/2,536,(sw-side-50)/2,70,"EQUIP",true,30){nav("home")}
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
   text((if(state.teams)if(p.side==0)"A   " else "B   " else "")+heroes[p.look].name+"  #"+(p.id+1)+(if(p.id==id)"    YOU" else ""),sw*.54+15,y+28,23,if(p.id==id)LIME else PAPER)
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
    text((if(m.teams)if(p.side==me.side)"ALLY   " else "FOE   " else "")+heroes[p.look].name.uppercase()+" #"+(p.id+1)+(if(p.id==id)"   YOU" else ""),sw*.5-224,174+i*41,26,if(p.id==id)LIME else PAPER)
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
   if(i in 12..14)continue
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
    0,1->text(if(i==0)"MOVE" else "FIRE",0,6,16,INK,1)
    2->{text("HP  ${me.hp}     JET  ${me.fuel.toInt()}",0,-6,19,fg,1)
     rect(-87,4,174.0*me.hp/m.health,7,LIME,2,a);rect(-87,16,174*me.fuel/100,6,ICE,2,a)}
    3->text("${time/60}:"+ (time%60).toString().padStart(2,'0')+"     "+if(m.teams)"A ${m.points[0]}   B ${m.points[1]}" else "${me.kills} KO",0,9,26,LIME,1,true)
    4->{for(b in m.decks)line(-72+b.x*.08,-34+b.y*.083,-72+b.end*.08,-34+b.y*.083,1.5,0x7391b2)
     for(p in m.people)if(p.hp>0&&(!p.cloaked||p.side==me.side))dot(-72+p.x*.08,-34+p.y*.083,4,if(p.side==me.side)LIME else HOT)}
    8,9->{
     val n=if(i==8)me.gunId else if(me.slot==0)me.spare else me.first
     val tint=if(i==8)LIME else ICE
     rect(-w/2,-h/2,w,3,tint)
     text(if(i==8)if(me.reload>0)"LOADING" else "RELOAD" else "SWITCH",0,-6,20,tint,1,true)
     text(guns[n].name.uppercase()+"   "+me.ammo[if(i==8)me.slot else 1-me.slot],0,19,23,PAPER,1,true)
    }
    11->{rect(-w/2,22,w*(1-me.skill/12),4,LIME)
     text(actions[me.look],0,-3,21,LIME,1,true)
     text(if(me.cloaked)"HIDDEN" else if(me.skill>0)"${ceil(me.skill).toInt()} SEC" else "USE",0,16,17,PAPER,1)}
    else->text(when(i){
     6->"TAKE "+guns[m.loot(rack)].name.uppercase()
     7->"FRAG  "+me.frags
     8->if(me.reload>0)"LOADING" else me.gun.name.uppercase()+"  "+me.ammo[me.slot]
     9->"SWAP   "+guns[if(me.slot==0)me.spare else me.first].name.uppercase()
     10->if(pad.squat)"STAND" else "KNEEL"
     11->if(me.skill>0)"${ceil(me.skill).toInt()} SEC" else heroes[me.hero].skill
     15->"GUNS"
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
     when(i){0->chosen=if(chosen==11)15 else (chosen+1)%labels.size;1->pref[j+2]=max(-4,pref[j+2]-1);2->pref[j+2]=min(6,pref[j+2]+1);3->pref[j+3]=(pref[j+3]+1)%5;4->pref[140+chosen]=1-pref[140+chosen];5->pref[j+4]=1-pref[j+4];6->{pref.fill(0,40,120);pref.fill(0,140,156)};7->{editing=false;paused=true;this@Game.save()}}
    }
   }
  }else{
   if(me.cloaked)text("HIDDEN  "+ceil(me.skill-7).toInt(),sw*.5,121,25,ICE,1)
   if(me.hp<=0)text("RESPAWN   "+ceil(me.dead).toInt(),sw*.5,sh*.48,41,PAPER,1,true)
   if(pad.fire)dot((me.x+me.dir*3-focusX+cos(pad.aim)*92)*k,(me.handY-focusY+sin(pad.aim)*92)*k,5,LIME)
  }
 }
 var editing=false;var chosen=0;var drag=-1;var bag=false
 val labels=listOf("MOVE","AIM","STATUS","SCORE","MAP","II","PICKUP","FRAG","RELOAD","SWAP","CROUCH","POWER","EMOTE","DROP","SCORES","BAG")
 fun width(i:Int)=when(i){0,1->radius*2;2,3->208.0;4->164.0;5->63.0;6,8,9->190.0;else->116.0}
 fun height(i:Int)=when(i){0,1->radius*2;4->80.0;else->58.0}
 fun zoom(i:Int)=(1+pref[42+i*5]*.1)*(if(i>1).85+.15*pref[15] else 1.0)
 fun place(i:Int):Pair<Double,Double>{
  val j=40+i*5;val z=zoom(i)
  val x=when(i){0,10,13,15->left;1,6,7,11->right;12->right+if(right>sw/2)-183 else 183;2->147.0;4->sw-206;5->sw-60;8->sw/2-112;9->sw/2+112;else->sw/2}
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
