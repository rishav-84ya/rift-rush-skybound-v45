package rush
import kotlin.math.*
fun mix(a:Int,b:Int,t:Double):Int{
 fun ch(n:Int)=(((a shr n and 255)*(1-t)+(b shr n and 255)*t).toInt() shl n)
 return ch(0)+ch(8)+ch(16)
}
abstract class Art{
 abstract fun save()
 abstract fun restore()
 abstract fun at(x:Double,y:Double)
 abstract fun scale(x:Double,y:Double)
 abstract fun rotate(r:Double)
 abstract fun rect(x:Number,y:Number,w:Number,h:Number,c:Int,r:Number=0,alpha:Int=255)
 abstract fun dot(x:Number,y:Number,r:Number,c:Int,alpha:Int=255)
 abstract fun line(x:Number,y:Number,u:Number,v:Number,w:Number,c:Int)
 abstract fun poly(c:Int,vararg p:Number)
 abstract fun text(s:String,x:Number,y:Number,size:Number,c:Int=PAPER,align:Int=0,bold:Boolean=false)
 abstract fun clip(x:Double,y:Double,w:Double,h:Double)
 abstract fun sky(i:Int,x:Double,y:Double,w:Double,h:Double)
 fun pixelDot(x:Double,y:Double,r:Double,c:Int,a:Int){
  if(r<=3){rect(x-r,y-r,2*r,2*r,c,0,a);return}
  val step=r/4
  for(i in -4..3){val w=round(sqrt(16-(i+.5)*(i+.5)))*step;rect(x-w,y+i*step,2*w,step,c,0,a)}
 }
 fun panel(x:Double,y:Double,w:Double,h:Double,c:Int,k:Double=10.0){
  poly(c,x+k,y,x+w,y,x+w-k,y+h,x,y+h)
 }
 fun gun(id:Int,c:Int,k:Double=0.0){
  val g=guns[id];val n=g.len
  val short=n<22;val heavy=g.mag>=60
  val steel=mix(c,0x556486,.72)
  save();at(-k,0.0)
  if(!short){
   rect(-8,-3,10,5,INK);rect(-9,-3,3,7,INK);rect(-8,-2,7,2,steel);rect(-8,1,2,2,c)
  }
  rect(-2,1,5,7,INK);rect(-1,2,2,4,steel)
  rect(2,-2,n-2,4,INK);rect(8,-1,n-9,1,PAPER)
  val rail=n*(if(short).91 else .68)
  rect(-3,-4,rail+4,7,INK);rect(-2,-3,rail+2,3,steel);rect(0,-4,rail-3,1,PAPER)
  rect(0,0,rail,2,mix(c,INK,.52));rect(1,-2,6,2,c)
  when{
   id==48->{rect(7,-6,24,12,INK);rect(9,-5,20,9,steel);rect(11,-4,15,2,c)}
   heavy->{rect(6,2,10,7,INK);rect(7,3,8,5,steel);for(j in 0..3)rect(7+j*2,3,1,4,brass)
    for(j in -1..1)rect(rail,j*3-1,n-rail,2,INK)}
   g.pellets>1->{rect(10,1,n-12,2,INK);rect(11,1,9,3,c);rect(12,1,7,1,PAPER)}
   g.speed>=1100->{rect(3,-8,13,4,INK);rect(6,-6,5,3,INK);rect(4,-7,8,1,steel);rect(14,-8,2,3,c)}
   !short->{rect(7,2,5,4,INK);rect(8,5,5,3,INK);rect(9,7,5,2,INK);rect(9,4,2,3,c)}
   else->{rect(0,-6,3,2,INK);rect(n-5,-5,2,2,INK)}
  }
  if(id in 32..37){
   if(id==37){rect(-6,2,7,5,INK);rect(-5,3,4,3,steel)}
   if(id==32||id==34){rect(-8,-2,8,3,0xb96e35);rect(12,-3,8,2,0xdf9345)}
   if(id==33||id==36){rect(1,-7,9,2,INK);rect(1,-5,2,2,steel);rect(8,-5,2,2,steel)}
  }
  if(id==46){for(j in -1..1)rect(rail-1,j*3-1,n-rail,1,PAPER);rect(n-7,-5,3,10,steel)}
  rect(2,-2,3,1,PAPER);rect(3,3,4,1,steel)
  for(j in 0..id%3+1)rect(rail-2-j*2,-3,1,3,INK)
  rect(n-4,-2,4,5,INK);rect(n-3,-1,2,3,c)
  restore()
 }
 fun evolve(id:Int,e:Int,t:Double,c:Int){
  if(e==0)return
  val len=guns[id].len;val w=len*.67
  val a=t*(5.1+id*.067+e*.6);val beat=sin(a)
  val hot=mix(c,PAPER,.6+.37*beat)
  rect(1,-2,w,2,c)
  rect(1+(a*3)%w,-3,2,4,PAPER)
  val x=len-8
  when(id%5){
   0->{ // Articulated dragon jaw
    val jaw=1+floor((beat+1)*1.55)
    for(i in 0..e+1){
     val u=x-i*3;val h=1+round((1+sin(a-i*.8))*e*.68)
     rect(u-2,-4-h,2,h,c);rect(u-3,-5-h,2,2,hot);rect(u-2,-4,2,1,INK)
    }
    rect(x-4,-5,10,5,c);rect(x,-4,3,2,INK);rect(x+1,-4,2,1,PAPER)
    rect(x+3,0,1,2,PAPER);rect(x+5,0,1,2,PAPER)
    rect(x-2,2,3,jaw+1,c);rect(x,1+jaw,7,2,hot)
   }
   1->for(i in 0..3+e){val h=(a*2+i*2.82)%11
    rect(3+i*2+sin(h),-2-h,2,3,if(h>7)c else hot,0,(255-17*h).toInt())}
   2->for(i in 0..e+1){val u=3+i*4;val v=round(beat+i%2)
    rect(u,-5+v,2,4,c);rect(u+1,-1+v,2,3,hot);rect(u+2,2+v,1,2,c)}
   3->for(s in intArrayOf(-1,1))for(i in 0..e+2){
    rect(x-2+i*1.6,s*(2+i*i*.23+beat),2,2,if(i==e+2)PAPER else c)}
   else->for(i in 0..e+2){val d=(i*3+a*2)%10
    rect(i*3+2,1+d,2,2,hot,0,255-(d*20).toInt());rect(i*3+2,1,1,d,c,0,116)}
  }
  if(e==3)for(i in 0..5){val u=(a*2+i*4.3)%24
   rect(len-u-3,4*sin(a+i)-u*.36,1.3,1.3,hot,0,(250-u*8).toInt())}
 }
 fun hero(p:Fighter,t:Double,focus:Boolean=false,team:Int=0){
  val id=p.hero;val g=p.gunId;val e=p.evo
  val a=ink(g+e*3);val z=p.infected
  val h=heroes[p.look];val suit=if(p.part(0)==0)h.suit else inks[p.part(0)]
  val c=if(team!=0)team else if(z)0x84da52 else mix(suit,a,e*.104)
  val deep=mix(c,INK,.62);val lit=mix(c,PAPER,.43)
  val q=t*(5.1+g*.067+e*.6)
  val glow=mix(a,PAPER,.43+.38*sin(q))
  val skin=if(z)0x86ad67 else tones[if(p.part(2)>0)p.part(2)-1 else id]
  val hair=if(p.part(1)==0)(if(p.look>=6)(id+3)%6 else id) else (p.part(1)-1)%6
  val dark=if(p.part(7)>0)inks[p.part(7)] else roots[hair];val tip=if(e==3)mix(dark,glow,.59) else mix(dark,PAPER,.32)
  val walk=if(p.ground&&abs(p.vx)>4)sin(p.stride) else 0.0
  val bob=if(p.squat)abs(walk)*.8 else if(walk!=0.0)round(abs(walk)*2) else sin(t*3)*.52
  val neck=(if(p.squat)-19 else -33)+bob
  val belt=if(p.squat)-9.0 else -19+bob
  save();at(p.x,p.y);scale(p.dir.toDouble(),1.0)
  if(team!=0){
   for(r in 1..3)rect(-8-r,neck-r,16+r*2,belt-neck+r*2+5,team,0,48)
   rect(-8,neck,16,belt-neck+2,team)
  }
  if(p.ground)rect(-11,-1,24,2,INK,0,124)
  if(p.part(5)==1||hair==3)for(i in 0..5)rect(-8-i*2,neck+2+i*2,5,10-i+sin(t*5+i),if(i%2==0)c else deep)
  for(s in intArrayOf(-1,1)){
   val foot=if(p.squat)round(if(s<0)-12-4*walk else 8+4*walk) else if(p.jet)s*6.0-3 else round(s*(4+walk*9))
   val fy=if(p.squat)if(walk==0.0)0.0 else -round(max(0.0,s*cos(p.stride))*2) else if(p.jet)-6+s*3.0 else if(walk!=0.0)-round(max(0.0,s*cos(p.stride))*6) else 0.0
   val knee=if(p.squat)if(s<0)-3.0-walk*2 else 8.0+walk*2 else round((foot+s*3)/2+2)
   val ky=if(p.squat)if(s<0)-2.0 else -10.0 else round((belt+fy)*.5)-1
   val boot=if(team!=0)a else if(p.part(6)>0)inks[p.part(6)] else if(s==1)c else deep
   for(j in 0..5){
    val f=j/5.0
    val u=round(s*3+(knee-s*3)*f);val v=round(belt+(ky-belt)*f)
    rect(u-3,v-2,7,5,INK);rect(u-2,v-1,5,3,if(s==1)0x384468 else 0x212949)
    val r=round(knee+(foot-knee)*f);val y=round(ky+(fy-3-ky)*f)
    rect(r-3,y-1,6,4,INK);rect(r-2,y,4,2,boot)
   }
   rect(knee-2,ky-1,5,3,deep);rect(knee,ky-1,3,1,lit)
   rect(foot-3,fy-4,8,4,INK);rect(foot+4,fy-3,3,3,INK)
   rect(foot-2,fy-3,6,2,boot);rect(foot+3,fy-2,3,1,glow)
   if(p.jet){rect(foot-2,fy,4,8+sin(q*5+s)*4,a);rect(foot-1,fy,2,5,PAPER)}
  }
  rect(-7,neck,14,belt-neck+3,INK);rect(-6,neck+1,12,belt-neck-1,deep)
  rect(-3,neck+1,9,belt-neck-3,if(p.wound>0&&team==0)HOT else c)
  rect(-2,belt-1,5,3,brass);rect(0,belt,2,1,INK)
  for(i in 0..6){
   val y=neck+round(sin(q*.83-i*.71)*i*.56)-i*.4
   rect(-8-i*3,y,4,4,a);rect(-8-i*3,y,4,1,glow)
   if(e>0)when(g%5){
    0->{val r=round(1+e*(1+sin(q-i*.8)));rect(-8-i*3,y-r,2,r,a);rect(-9-i*3,y-r,2,1,glow)}
    1->rect(-9-i*3,y-2-(q*2+i*2.82)%11,2,2,glow,0,189)
    2->rect(-8-i*3,y+round(sin(q)),1.5,4,INK)
    3->if(i>=3)for(s in -1..1 step 2)rect(-8-i*3,y+2+s*(i-3+sin(q)),3,2,glow)
    4->rect(-8-i*3,y+3+(i*3+q*2)%10,1.6,2.3,glow,0,207)
   }
  }
  save();at(0.0,neck)
  if(p.squat)scale(.86,.78)
  val frame=faces[hair]
  for((j,row) in frame.withIndex()){
   var i=0
   while(i<row.length){
    val start=i;val ch=row[i++];while(i<row.length&&row[i]==ch)i++
    if(ch!='.')rect(start-9,j-17,i-start,1.05,when(ch){'h'->dark;'t'->tip;'s'->skin;'b'->mix(skin,INK,.32);'c'->c;'a'->glow;else->INK})
   }
  }
  when(hair){
   0->{rect(-7,-10,2,6,INK);rect(-8,-8,4,4,suit);rect(-7,-7,2,2,glow)}
   1->{rect(-9,-11,16,2,deep);rect(-8,-11,13,1,a);rect(-8,-8,4,5,INK);rect(-7,-7,2,3,brass)}
   2->{rect(-10,-11,3,11,deep);rect(-9,-12,2,9,c);rect(-7,-13,2,3,lit)}
   3->{rect(-10,-15,3,9,dark);rect(-12,-12,3,9+round(sin(q)*2),dark);rect(-12,-11,2,6,tip)}
   4->{rect(-8,-8,4,3,a);rect(-10,-11,2,5,suit);rect(-12,-13,2,4,glow)}
   5->{rect(-11,-9,4,2,a);rect(-13,-8,3,2,a);rect(-4,-8,2,4,deep)}
  }
  if(p.look>=6)when(id){
   0->{rect(-8,-17,3,8,c);rect(-10,-18,3,4,glow);rect(4,-17,3,5,c)}
   1->{rect(-7,-16,15,6,suit);rect(-6,-14,16,2,PAPER);rect(-9,-11,7,6,INK);rect(-8,-10,5,4,glow)}
   2->{rect(-6,-16,12,4,c);rect(-2,-20,2,5,deep);rect(-5,-20,4,2,LIME);rect(0,-19,4,2,LIME)}
   3->{rect(-9,-14,5,9,ICE);rect(-12,-16,3,6,lit);rect(-8,-10,3,3,INK)}
   4->{rect(-9,-12,4,10,PAPER);rect(-7,-16,13,5,PAPER);rect(-5,-14,9,2,ICE)}
   5->{rect(-10,-14,20,4,c);rect(-6,-18,10,5,deep);rect(-5,-18,8,1,glow)}
  }
  val angry=p.hit>0||p.flash>0||p.part(8)==1
  val laugh=p.mood>0||p.part(8)==2
  val blink=(t+p.id*.411)%3.1<.13||laugh
  for(x in intArrayOf(0,6)){
   rect(x,-8,3,1,INK)
   if(!blink){rect(x,-7,3,3,PAPER);rect(x+1,-7,2,3,INK);rect(x+1,-7,1,1,if(e>0)glow else PAPER)}
  }
  if(angry){rect(-1,-9,2,1,INK);rect(2,-8,1,2,INK);rect(6,-8,1,2,INK);rect(8,-9,2,1,INK)}
  if(p.part(4)>0){rect(-1,-8,11,4,INK);rect(0,-7,9,2,glow)}
  rect(3,-3,4,1,INK)
  if(laugh){rect(2,-4,6,if(sin(t*19)>0)4 else 3,INK);rect(3,-4,4,1,PAPER);rect(4,-2,2,1,HOT)}
  else if(angry){rect(2,-2,1,1,INK);rect(6,-2,1,1,INK)}
  else if(focus&&sin(t)>0){rect(4,-2,2,1,PAPER);rect(4,-1,2,1,INK)}
  if(hair==2){rect(-3,-4,12,5,deep);rect(0,-3,7,1,a)}
  if(p.part(3)>0)rect(1,-4,7,1,if(p.part(3)==1)dark else PAPER)
  if(p.wound>0)rect(-1,-4,2,2,HOT)
  rect(-6,0,13,3,a);rect(-5,0,10,1,glow)
  restore()
  val angle=atan2(sin(p.aim),abs(cos(p.aim)))+sin(p.lift*7.14)*.75+if(p.reload>0).58*abs(sin(p.reload*2.72)) else 0.0
  val pivot=p.handY-p.y
  val reach=min(13.0,p.gun.len*.47)
  line(2,neck+4,3+reach*cos(angle),pivot+reach*sin(angle),5,deep)
  save();at(3.0,pivot);rotate(angle)
  gun(g,a,p.kick);save();at(-p.kick,0.0);evolve(g,e,t,a);restore()
  rect(reach-2,1,5,4,INK);rect(reach-1,1,3,2,skin)
  if(p.flash>0){val x=p.gun.len-p.kick;rect(x,-2,9,4,a);rect(x+2,-5,3,10,glow);rect(x,-1,14,2,PAPER)}
  restore()
  val px=3-3*sin(angle);val py=pivot+3*cos(angle)
  rect(-9,neck+2,7,7,INK);rect(-8,neck+3,5,5,if(team!=0)team else suit);rect(-8,neck+3,4,2,glow)
  line(-6,neck+7,px,py,6,INK);line(-6,neck+7,px,py,3,deep)
  rect(px-2,py-2,5,5,INK);rect(px-1,py-1,3,3,skin)
  restore()
 }
 fun deck(z:Zone,b:Platform,t:Double){
  val x=b.x;val y=b.y;val e=b.end;val w=e-x;val c=z.tint
  rect(x,y,w,15,INK);rect(x+3,y+4,w-6,9,z.base)
  var j=0
  while(x+24*j+24<=e){
   val u=x+24*j;val d=4+(j*37+z.key*11)%12
   rect(u+2,y+10,21,d+6,INK);rect(u+4,y+9,17,d+4,z.base)
   rect(u+3,y+6,9,3,mix(z.base,PAPER,.29))
   rect(u+14,y+10,6,d,mix(z.base,INK,.42))
   when(z.key){
    0,2->{rect(u+2,y+3,15,3,0x61b853);rect(u+7,y+4,5,d/2,0x338d56)
     if(z.key==2){val r=round(sin(t*2+j)*2);rect(u+9,y+16,2,d+19,0x208452);rect(u+7+r,y+d+28,7,5,LIME)}}
    1,4->{rect(u+8,y+12,6,d+9,c);rect(u+10,y+19,2,d+8,if(z.key==4)PAPER else HOT)}
    else->{rect(u+7,y+10,9,5,INK);rect(u+8,y+11,7,2,if(sin(j+t*3)>0)c else 0x376183)}
   }
   j++
  }
  rect(x,y,w,4,c);rect(x,y,w,1,PAPER)
 }
 fun liveSky(i:Int,x:Double,y:Double,w:Double,h:Double,t:Double){
  save();clip(x,y,w,h)
  sky(i,x-w*.03+w*.019*sin(t*.39),y-h*.02,w*1.06,h*1.04)
  at(x,y);scale(w/768,h/341)

  when(i){
   0,6->for(j in 0..99){
    val u=(j*128.3+26*t)%768;val v=219+j*43%121+sin(j+t*3)*2
    rect(u,v,7+6*sin(t+j),1.4,PAPER,1,154)
   }
   2->for(u in listOf(165,244,386,539,655)){
    for(j in 0..31)rect(u+j*7%16,119+(t*116+j*31)%159,2,13,0xbcffff,1,105)
   }
   1->for(j in 0..69){val u=j*115%765;val v=300-j%6*9
    poly(if(j%2==0)0xff6722 else 0xffb229,u,v,u+4,v-16-14*sin(t*8+j),u+11,v)}
   7->for(j in 1..11){val v=170+sin(t*2+j)*45;dot(j*66,v,8+6*sin(t*3+j),0xbb81ff,138);rect(j*66,v,2,341-v,ICE,1,82)}
   3,4->for(j in 0..75)dot(j*181%767,(j*51+t*48)%340,1.7,PAPER,160)
   else->for(j in 0..44)rect((j*163+t*94)%768,52+j*17%285,22,2,0xffec97,1,105)
  }
  restore()
 }
 fun backdrop(map:Int,w:Double,h:Double,t:Double,x:Double=0.0,y:Double=0.0,detail:Boolean=true){
  if(detail)liveSky(map,-w*.16*x,-h*.12*y,w*1.16,h*1.12,t) else sky(map,0.0,0.0,w,h)
  rect(0,0,w,h,INK,0,65)
  if(detail)for(i in 1..52){
   val a=(i*193+t*(if(map==1)24 else 13))%w
   val b=(i*491+t*when(map){1-> -48;3->302;else->36}+h*100000)%h
   if(map==3)line(a,b,a-3,b+15,.8,0x81a0d4)
   else dot(a,b,if(i%5==0)2.3 else 1.4,if(map==4||map==0)PAPER else zones[map].tint,155)
  }
 }
 fun arena(m:Match,me:Fighter,cx:Double,cy:Double,w:Double,h:Double,detail:Boolean){
  val z=m.zone;val t=m.t
  backdrop(m.map,w,h,t,(cx/W).coerceIn(0.0,1.0),(cy/H).coerceIn(0.0,1.0),detail)
  save();at(-cx,-cy)
  if(detail){
   when(m.map){
    0->for(j in 0..3){
     val x=200+j*483.0;val y=230.0+j%2*230
     line(x,y,x,y+119,6,0x8196a6)
     save();at(x,y);rotate(t*1.6+j)
     repeat(3){rotate(PI*2/3);poly(0xbdceda,-2,0,5,-18,0,-70,-4,-62)}
     dot(0,0,6,INK);restore()
    }
    1,2->for(j in 0..6){
     val x=60+j*276.0;val y=90+j*321%477
     val tint=if(m.map==1)0xff7818 else 0x77eae1
     rect(x,y,32,285,tint,12,84)
     for(i in 0..8){val r=(i*53+t*178)%235
      rect(x+4+(i*13)%21,y+r,3,28,tint,2,165)}
    }
    3->for(i in 0..13){
     val x=(t*65+i*273)%1900-50;val y=130+i*423%560+23*sin(t+i)
     line(x-47,y+2,x,y+2,2,0x945acb);rect(x-14,y-4,28,9,0x332353,3);dot(x+8,y,3,ICE)
    }
    4->for(i in 0..95)dot((i*79+t*75)%W,(i*61+t*57)%H,2,PAPER,140)
    5->for(i in 0..5){
     save();at(119+i*315.0,227.0+387*(i%2));rotate(t*(if(i%2==0).38 else -.4))
     repeat(14){rotate(PI/7);rect(-8,-102,16,22,0x794537)}
     dot(0,0,91,0x794537);dot(0,0,77,0xb46839)
     repeat(6){rotate(PI/3);line(0,0,0,79,11,0x794537)}
     dot(0,0,19,0x54232c);restore()
    }
   }
  }
  rect(-310,808,2420,400,z.base);rect(-310,832,2420,376,INK,0,155)
  for(edge in listOf(0.0,W)){
   rect(if(edge==0.0)-300.0 else W,-220,300,1300,INK,0,148)
   line(edge,0,edge,808,4,z.tint)
   for(i in 0..15)rect(edge-4,i*52,8,13,PAPER)
  }
  for(b in m.decks)if(b.end>=cx&&b.x<=cx+w&&b.y>=cy-60&&b.y<=cy+h)deck(z,b,t)
  for(i in m.rails){val r=m.decks[i];text("<  > ",r.mid,r.y+16,14,PAPER,1)}
  z.pads.forEachIndexed{j,a->if(m.heal[j]<=0){
   val x=a.mid;val y=a.y-24+sin(t*4)*3
   rect(x-13,y-12,26,24,INK,5);rect(x-11,y-10,22,20,0x18b583,4)
   rect(x-7,y-2,14,4,PAPER);rect(x-2,y-7,4,14,PAPER)
  }}
  z.traps.forEachIndexed{j,a->
   val phase=m.phase(j);val x=m.trapX(a,j);val y=m.trapY(a,j)
   rect(a.mid-32,a.y-5,64,6,INK)
   for(i in -2..2)rect(a.mid+i*11-4,a.y-4,8,4,if(phase<2.5)z.tint else HOT)
   if(m.map==5){
    save();at(x,y);rotate(7*t)
    repeat(10){rotate(PI/5);poly(PAPER,-6,-16,2,-24,7,-14)}
    dot(0,0,17,INK);dot(0,0,12,HOT);dot(0,0,6,INK);restore()
   }else if(phase>=3.6){
    if(m.map==4){poly(INK,x-18,y-23,x+17,y-23,x,y+18);poly(ICE,x-15,y-21,x+14,y-21,x,y+12)}
    else for(k in -2..2){
     val u=x+k*11;val v=y-29-13*sin(t*21+k*2)
     when(m.map){
      0->{line(u,v,u,y+6,3,ICE);line(u,v,u-4,v+6,2,PAPER)}
      1->{poly(HOT,u-10,y+10,u+2,v,u+10,y+10);poly(0xffd543,u-6,y+10,u+3,v+11,u+6,y+10)}
      2->dot(u,v+17,10,LIME,194)
      else->{line(u,y+11,u-6,v+13,4,ICE);line(u-6,v+13,u,v,3,PAPER)}
     }
    }
   }else if(phase>2.5){dot(x,a.y-23,13,HOT);text("!",x,a.y-16,21,PAPER,1)}
  }
  m.racks.forEachIndexed{j,r->
   val n=m.loot(j)
   save();at(r.mid,r.y-13+sin(t*4+j)*3);scale(.77,.77)
   dot(6,0,21,INK,142);gun(n,ink(n+me.evo*3));evolve(n,me.evo,t,ink(n+me.evo*3));restore()
   line(r.mid-14,r.y-3,r.mid+20,r.y-3,2,ink(n+me.evo*3))
  }
  for(p in m.people)if(p.hp>0&&(!p.cloaked||p.side==me.side)){
   val c=if(p.side==me.side)0x38ff81 else 0xff394a
   val y=p.y-p.height-18
   if(p.shield>0)dot(p.x,p.y-22,34,ICE,58)
   hero(p,t,false,c)
   if(p.cloaked)text("CLOAK",p.x,p.y+16,16,ICE,1,true)
   if(p.infected&&p.warning>0){
    text("!",p.x+29,y,28,HOT,1,true)
    for(j in 1..6)dot(p.x+j*13*cos(p.aim),p.handY+j*13*sin(p.aim),1.7,HOT)
   }
   if(m.teams){rect(p.x-10,p.handY-4,6,8,c,2);rect(p.x-21,y-32,42,15,INK,2)
    text(if(p==me)"YOU" else if(p.side==me.side)"ALLY" else "FOE",p.x,y-20,14,c,1)}
   if(p.mood>0){
    val u=p.x+33;val v=y-26+sin(t*7)*3
    dot(u,v,15,INK);dot(u,v,13,0xffdb40)
    dot(u-4,v-4,2,INK);dot(u+4,v-4,2,INK);poly(INK,u-8,v+1,u+8,v+1,u+3,v+8,u-3,v+8)
   }
   rect(p.x-21,y,42,6,INK,2);rect(p.x-20,y+1,40.0*p.hp/m.health,4,c,1)
   if(p==me)poly(c,p.x-6,y-12,p.x+6,y-12,p.x,y-4)
   else {rect(p.x-37,y-16,74,15,INK,2,196);text((if(p.infected)"ZED" else heroes[p.look].name.uppercase())+" "+(p.id+1),p.x,y-4,13,PAPER,1)}
  }
  for(b in m.shots)if(b.frag){dot(b.x,b.y,7,INK);dot(b.x,b.y,4,HOT)}
  else {for(j in 1..5)rect(b.x-b.vx*j*.005-1,b.y-b.vy*j*.005-1,4,3,ink(b.hue),0,255-j*35);rect(b.x-2,b.y-2,4,4,PAPER)}
  for(b in m.bursts){
   if(b.n>=4){val r=b.age*155;for(i in 0..11){
    val angle=i*PI/6+b.age*b.n;val z=sin(angle)*r
    val k=200/(240+z)
    dot(b.x+cos(angle)*r*k,b.y-b.age*142+sin(angle*b.n)*r*.48,6*k,inks[b.n])
   }}
   val r=b.age*(if(b.n==1)205 else 95)
   if(b.n==1)dot(b.x,b.y,r,0xff7434,140)
   for(i in 1..10)dot(b.x+r*sin(i*6.91),b.y+r*cos(i*6.91),max(.3,5-b.age*11),if(b.n==3)ICE else if(i%2==0)PAPER else 0xffb42e)
  }
  restore()
 }
}

private const val brass=0xffac53
private val roots=intArrayOf(0x52367a,0x1c5d72,0x594336,0xbe3558,0xc1d9ff,0xb44826)
private val tones=intArrayOf(0xffbc81,0xb57146,0x98553b,0xffcca0,0xe29a68,0xffae79)
val themes=listOf("DRAGON","EMBER","TIGER","OX","CRIMSON")
private val faces=listOf(
 listOf("...##....##...##...","...#t####tt###h#...","..##httthhhhht##...",".#htthhhhhhhhhtth#.","..#hhhhhhtthhhhh#..","###hhhhtthhhhhht##.","..#hhhhhhh#hhhhh#..",".#hhhhhh#ss#hh#ss#.","..#hhh#bsssssssss#."),
 listOf(".......######......",".....##tttttt##....","....#hhhhhhhhhh#...","...#htttthhhhhh#...","..#hhhhhhtttttth#..","..#ccccccccccccc#..",".##aaaaaaaaaaaaaa##","..#hhhbbbbbbbbbb##.","..#hhhsssssssssss#."),
 listOf(".........###.......",".......##hth##.....",".....##hhhtthh##...","....#hhhhtthhhhh#..","...#hhttthhhhhhhh#.","..#hthhh######hhh#.","..#thh##bbbbbb##h#.",".#hhh#hbssssssssh#.",".#hh#hbssssssssss#."),
 listOf("..####...#####.....",".#ttth###ttthh##...","#thhhhhhhhtthhhh#..","#hh###hhtthhhhhhh#.","#h#.#hhtthhhhtthh#.","#h#.#hhhhhhhtthhh#.","#h##hhhhttthhh#hh#.","#h##hhhhhhhh#bs#h#.","#h##hhhhh#bssssss#."),
 listOf(".....##......##....","...##tt##..##ht#...","..#thhhht##hht#....",".#hhtthhhhtthhh##..","..#hhttthttthhhh#..","...#hhhtttthhht##..","..#hhhhhhhtthh#h#..",".#hhhhhh#hh#bbssh#.","..#hhh#sb#bssssss#."),
 listOf("........####.......","......##ttth#......",".....#htthhhh##....","....#hhhhhhtthh#...","....#hhtthhhhhhh#..","...#hhhtthhhhtth#..","..##hhhhhhhhhhhhh#.","..#cccccccccccccc#.","..#aaaaaaaaaaaaaa#.")
).map{it+listOf("..#hhh#bsssssssss#.","..#haa#bsssssssss#.","..#haa#bsssssssss#.","...#hh#bsssssssss#.","....##bbsssssssss#.",".....##bbsssssss#..","......##bbbbbbb#...","........#######....")}
