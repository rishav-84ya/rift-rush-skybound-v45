package rush
import java.io.*
import java.net.*
import java.util.concurrent.*
import kotlin.concurrent.thread
import okhttp3.*
import okio.ByteString

typealias Bytes=ByteArray
fun pack(block:DataOutputStream.()->Unit):Bytes{
 val o=ByteArrayOutputStream()
 DataOutputStream(o).apply(block)
 return o.toByteArray()
}
fun Bytes.read()=DataInputStream(ByteArrayInputStream(this))
fun DataOutputStream.num(d:Double)=writeFloat(d.toFloat())
fun DataInputStream.num()=readFloat().toDouble().also{require(it.isFinite()&&it in -30000.0..30000.0)}
fun DataInputStream.index(max:Int)=readUnsignedByte().also{require(it<max)}
fun snapshot(m:Match,playing:Boolean)=pack{
 writeByte(5);writeBoolean(playing);writeByte(m.map);writeByte(m.limit);writeInt(m.duration);writeByte(m.flags);writeByte(m.nades);writeBoolean(m.teams);writeShort(m.health);num(m.t);writeByte(m.win)
 for(i in m.points)writeShort(i)
 for(v in m.heal)num(v)
 writeByte(m.people.size)
 for(p in m.people){
  writeByte(p.id);writeByte(p.hero);writeByte(p.first);writeByte(p.spare);writeByte(p.side);writeInt(p.suit);writeByte(p.evo);num(p.wound)
  num(p.x);num(p.y);num(p.vx);num(p.vy);num(p.aim);num(p.stride);num(p.mood);num(p.lift);writeShort(p.hp);num(p.fuel)
  writeBoolean(p.ground);writeBoolean(p.jet);writeBoolean(p.squat);num(p.flash);num(p.dead);num(p.shield);num(p.hit)
  writeByte(p.slot);writeByte(p.ammo[0]);writeByte(p.ammo[1]);writeByte(p.frags);num(p.skill);num(p.reload);writeShort(p.kills);writeShort(p.deaths)
 }
 writeShort(m.shots.size)
 for(b in m.shots){writeByte(b.owner);num(b.x);num(b.y);num(b.vx);num(b.vy);writeBoolean(b.frag);writeByte(b.hue)}
 writeByte(m.bursts.size)
 for(b in m.bursts){num(b.x);num(b.y);writeByte(b.n);num(b.age)}
}
fun decode(d:DataInputStream):Match=with(d){
 val map=index(8);val cap=index(9);val time=readInt();val flags=index(16);val nades=index(5);val teams=readBoolean();val health=readUnsignedShort()
 require(health in 50..500)
 val m=Match(map,cap,teams,1,health);m.duration=time;m.flags=flags;m.nades=nades;m.t=num();m.slide(false);m.win=readByte().toInt()
 for(i in m.points.indices)m.points[i]=readUnsignedShort()
 for(i in m.heal.indices)m.heal[i]=num()
 repeat(index(9)){
  val p=Fighter(index(8),index(6),index(guns.size),index(guns.size));m.people.add(p);p.side=index(8);p.suit=readInt();p.evo=index(4);p.wound=num()
  p.x=num();p.y=num();p.vx=num();p.vy=num();p.aim=num();p.stride=num();p.mood=num();p.lift=num();p.hp=readUnsignedShort();p.fuel=num()
  p.ground=readBoolean();p.jet=readBoolean();p.squat=readBoolean();p.flash=num();p.dead=num();p.shield=num();p.hit=num()
  p.slot=index(2);p.ammo[0]=index(256);p.ammo[1]=index(256);p.frags=index(5);p.skill=num();p.reload=num();p.kills=readUnsignedShort();p.deaths=readUnsignedShort()
 }
 val count=readUnsignedShort();require(count<=450)
 repeat(count){m.shots.add(Shot(index(8),num(),num(),num(),num(),0.0,0,readBoolean(),index(64)))}
 repeat(index(25)){m.bursts.add(Burst(num(),num(),index(7),num()))}
 m
}
fun controls(id:Int,p:Pad)=pack{
 writeByte(4);writeByte(id);num(p.x);num(p.y);num(p.aim);writeBoolean(p.fire);writeBoolean(p.squat);writeByte(p.cmd);writeInt(p.seq)
}
fun readPad(d:DataInputStream)=with(d){Pad(num().coerceIn(-1.0,1.0),num().coerceIn(-1.0,1.0),num().coerceIn(-3.15,3.15),readBoolean(),readBoolean(),index(7),readInt())}
private val pool by lazy{OkHttpClient.Builder().pingInterval(5,TimeUnit.SECONDS).connectTimeout(10,TimeUnit.SECONDS).build()}
const val PORT=45818
class Link(val online:Boolean,val host:Boolean,val code:String,val address:String="",val cap:Int=8){
 val inbox=ArrayBlockingQueue<Bytes>(128)
 @Volatile var error=""
 @Volatile var closed=false
 @Volatile var server:ServerSocket?=null
 @Volatile var ws:WebSocket?=null
 private val connections=ConcurrentHashMap<Int,Socket>()
 private val buffers=ConcurrentHashMap<Int,ArrayBlockingQueue<Bytes>>()
 var localIP=""
 fun post(b:Bytes){if(!closed&&!inbox.offer(b)){inbox.poll();inbox.offer(b)}}
 fun fail(s:String){if(!closed)error=s}
 fun start(){
  require(code.matches(Regex("[0-9]{6}")))
  thread(isDaemon=true){
   try{
    if(online){
     val url="wss://rift-rush-skybound-v45.officialtips527.workers.dev/v41/room/"+code+"?nova=18&role="+if(host)"host&cap=$cap" else "guest"
     val conn=pool.newWebSocket(Request.Builder().url(url).build(),object:WebSocketListener(){
      override fun onMessage(webSocket:WebSocket,bytes:ByteString){if(bytes.size() in 1..16384)post(bytes.toByteArray())}
      override fun onFailure(webSocket:WebSocket,t:Throwable,response:Response?){fail(if(response?.code()==409)"Room full or unavailable" else "Connection failed. Check internet and PIN.")}
      override fun onClosing(webSocket:WebSocket,code:Int,reason:String){webSocket.close(1000,null);fail("Room closed")}
     });ws=conn;if(closed)conn.cancel()
    }else if(host)listen() else{
     require(address.matches(Regex("[0-9.]{7,15}"))&&InetAddress.getByName(address).let{it.isSiteLocalAddress||it.isLoopbackAddress})
     val s=Socket()
     try{s.connect(InetSocketAddress(address,PORT),5500);s.soTimeout=7000
      DataOutputStream(s.getOutputStream()).writeInt(code.toInt())
      val id=s.getInputStream().read();require(id in 1..7);bind(s,id);post(byteArrayOf(1,id.toByte()))
     }catch(e:Exception){s.close();throw e}
    }
   }catch(e:Exception){fail(if(online)"Internet unavailable" else if(host)"Cannot open hotspot room" else "Check local host IP and PIN")}
  }
 }
 fun listen(){
  val srv=ServerSocket();srv.reuseAddress=true;srv.bind(InetSocketAddress(PORT));server=srv
  if(closed){srv.close();return}
  localIP=try{NetworkInterface.getNetworkInterfaces().toList().flatMap{it.inetAddresses.toList()}.filter{it is Inet4Address&&it.isSiteLocalAddress}.mapNotNull{it.hostAddress}.distinct().joinToString(" / ")}catch(_:Exception){""}
  post(byteArrayOf(1,0))
  while(!closed){
   val s=srv.accept()
   try{
    s.soTimeout=2500
    val id=(1 until cap).firstOrNull{!connections.containsKey(it)}
    if(id==null||DataInputStream(s.getInputStream()).readInt()!=code.toInt()){s.close();continue}
    s.getOutputStream().write(id);bind(s,id)
   }catch(_:Exception){s.close()}
  }
 }
 fun bind(s:Socket,id:Int){
  if(closed){s.close();return}
  s.tcpNoDelay=true;s.soTimeout=14000;val q=ArrayBlockingQueue<Bytes>(4);buffers[id]=q;connections[id]=s
  thread(isDaemon=true){
   try{val out=DataOutputStream(s.getOutputStream())
    while(!closed&&!s.isClosed){val b=q.poll(1,TimeUnit.SECONDS)?:continue;out.writeShort(b.size);out.write(b)}
   }catch(_:Exception){runCatching{s.close()}}
  }
  thread(isDaemon=true){
   try{
    val input=DataInputStream(BufferedInputStream(s.getInputStream()))
    while(!closed){
     val len=input.readUnsignedShort();require(len in 2..if(host)64 else 16384)
     val b=Bytes(len);input.readFully(b)
     if(host){require(b[0].toInt() in 3..4);b[1]=id.toByte()}else require(b[0].toInt()==5)
     post(b)
    }
   }catch(_:Exception){}finally{
    buffers.remove(id);post(byteArrayOf(2,id.toByte()));connections.remove(id);runCatching{s.close()};if(!host)fail("Host disconnected")
   }
  }
 }
 fun send(b:Bytes){
  if(online){ws?.let{if(it.queueSize()<48000)it.send(ByteString.of(*b))}}
  else for(q in buffers.values)if(!q.offer(b)){q.poll();q.offer(b)}
 }
 fun close(){
  closed=true;ws?.close(1000,"Exit");runCatching{server?.close()}
  for(s in connections.values)runCatching{s.close()}
 }
}
