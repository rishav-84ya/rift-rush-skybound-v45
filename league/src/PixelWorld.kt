package rush
import kotlin.math.*
import kotlin.random.Random

// One immutable 384 x 192 tile per environment. Coordinates use the same
// origin in the Android and JVM renderers.
fun landscape(i:Int):IntArray{
 val pixels=IntArray(384*192)
 val random=Random(518+i)
 val sky=intArrayOf(0x2168a5,0x331437,0x13434d,0x160d41,0x345594,0x593049,0x06283f,0x130f39)[i]
 val horizon=intArrayOf(0xffddb2,0xff8238,0xd3e994,0xff7399,0xe4ffff,0xffbe67,0x2ed1bc,0xa788ff)[i]
 val accent=zones[i].tint
 fun fill(x:Int,y:Int,w:Int,h:Int,c:Int){
  val l=max(0,x);val r=min(384,x+w)
  if(l>=r)return
  for(v in max(0,y) until min(192,y+h))pixels.fill(c or -16777216,384*v+l,384*v+r)
 }
 fun orb(x:Int,y:Int,r:Int,c:Int){
  for(j in -r..r){val k=sqrt((r*r-j*j).toDouble()).roundToInt();fill(x-k,y+j,2*k+1,1,c)}
 }
 for(y in 0..191)fill(0,y,384,1,mix(sky,horizon,min(1.0,(y/4)*4/131.0)))
 if(i in listOf(3,4,6,7))repeat(152){fill(random.nextInt(384),random.nextInt(105),1,1,PAPER)}
 val sx=if(i==0)215 else 266
 for(r in 40 downTo 22 step 3)orb(sx,54,r,mix(horizon,0xfffddb,(40-r)/22.0))
 if(i==7){orb(sx,54,20,0x221b4f);fill(194,54,142,1,0xffacfe)}
 if(i!=6)repeat(18){
  val x=random.nextInt(384);val y=random.nextInt(14,101)
  val c=mix(sky,horizon,min(1.0,y/130.0+.23))
  repeat(6){val b=random.nextInt(1,9);fill(x+random.nextInt(-28,22),y-b,random.nextInt(9,35),b,c)}
  fill(x-14,y,44,1,mix(c,PAPER,.33))
 }
 for(layer in 0..2){
  val c=mix(horizon,sky,.45+layer*.23)
  val dark=mix(c,INK,.25+layer*.15)
  for(x in 0..383){
   val y=(90+layer*17+18*sin(.034*x+i+layer*2)+8*sin(.091*x+layer)+2*sin(.34*x)).toInt()
   fill(x,y,1,192,c)
   if(i==4)fill(x,y,1,4+random.nextInt(6),PAPER)
   if(i==2&&x%6==0)orb(x,y-4,random.nextInt(5,14),dark)
  }
  if(i==3||i==5||i==7)for(x in 0..383 step 19){
   val y=random.nextInt(42,102)+layer*27
   fill(x,y,17,152,dark);fill(x,y,3,117,c);fill(x+4,y-4,9,4,dark)
   fill(x+9,y-16,1,16,dark);fill(x+9,y-16,1,1,HOT)
   for(k in 0..2)for(j in 1..12)if(random.nextBoolean())fill(x+4+k*4,y+j*5,2,2,if(k==0)accent else c)
   if(i==3)fill(x+15,y+4,2,22,if(x%2==0)ICE else HOT)
  }
 }
 if(i==0||i==6||i==1){
  val sea=if(i==1)0xb62f34 else if(i==6)0x09506a else 0x2589b5
  for(y in 127..191){
   fill(0,y,384,1,mix(sea,INK,(y-127)/93.0))
   repeat(14){val x=random.nextInt(384);fill(x,y,random.nextInt(2,15),1,if(abs(x-sx)<27)horizon else mix(sea,PAPER,.27))}
  }
 }
 for(x in listOf(24,117,315,368)){
  val y=70+random.nextInt(52)
  when(i){
   0->{for(j in 0..17)fill(x-17+j,y+j*2,35-2*j,2,0x294765)
    fill(x-17,y,35,4,0x56ae77);fill(x-2,y-21,4,21,0x344357);orb(x,y-24,10,0x25716a);orb(x-6,y-26,6,0x58a66c)}
   1->{for(j in 0..46)fill(x-7-j,y+j,14+j*2,2,0x542037)
    for(j in 0..31)fill(x+j/2,y+j,4,2,if(j%3==0)brim else HOT)}
   2->{fill(x-5,y-35,11,145,0x15373b);for(j in 0..8)orb(x+random.nextInt(-21,22),y-43+random.nextInt(15),13,if(j%2==0)0x21725b else 0x255748)
    for(j in 0..5)fill(x+j*5-15,y-34,1,random.nextInt(24,66),0x143e3c)}
   4->{fill(x,y,3,84,0x293d67);for(j in 0..5)for(k in 0..10)fill(x-k,y+j*7+k,2*k+1,1,if(k<4)PAPER else 0x235577)}
   5->{fill(x,y-19,8,135,0x492a3c);for(k in 0..4)fill(x-1,y-15+7*k,10,3,0xa74d35)}
   6->{for(k in 0..8){val h=random.nextInt(20,90);fill(x+k*3,192-h,2,h,0x0b3947);orb(x+k*3,192-h,2,accent)}}
   else->{fill(x,y-12,5,120,0x151530);fill(x+1,y-10,1,70,accent)}
  }
 }
 return pixels
}
private const val brim=0xffc448
