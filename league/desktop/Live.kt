package rush
import java.net.URI
import kotlin.system.exitProcess
fun main(){
 val proxy=System.getenv("HTTPS_PROXY")
 if(!proxy.isNullOrEmpty()){
  val uri=URI(proxy)
  System.setProperty("https.proxyHost",uri.host)
  System.setProperty("https.proxyPort",uri.port.toString())
 }
 val a=Game();val b=Game()
 fun await(msg:String,go:()->Boolean){
  val deadline=System.nanoTime()+16000000000
  while(System.nanoTime()<deadline){
   a.step(.016);b.step(.016)
   if(go()){println("PASS "+msg);return}
   if(a.notice.isNotEmpty()||b.notice.isNotEmpty())break
   Thread.sleep(16)
  }
  error("check failed "+msg+" "+a.notice+" "+b.notice)
 }
 try{
  a.map=4;a.connect(true);await("host joins public server"){!a.pending&&a.link!=null}
  b.hero=3;b.connect(false,a.link!!.code)
  await("two live clients"){b.state.people.size==2&&a.state.people.size==2&&b.state.map==4}
  a.enter();await("match start"){b.screen=="play"}
  b.pad.x=1.0;b.pad.fire=true;b.pad.tap(1)
  await("weapon, fire and movement"){a.state.people[1].vx>50&&b.state.people[1].slot==1&&b.state.people[1].ammo[1]<8}
  b.pad.x=0.0;b.pad.fire=false;b.pad.squat=true
  await("crouch sync"){b.state.people[1].squat&&a.state.people[1].squat}
  b.leave();await("match end"){a.screen=="result"}
 }catch(t:Throwable){println(t.message);a.leave();b.leave();exitProcess(1)}
 a.leave();b.leave();exitProcess(0)
}
