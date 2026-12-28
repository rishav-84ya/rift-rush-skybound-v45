"""Local, sequential, encrypted echo RTT. Excludes handshake and simulation."""
import asyncio,ssl,subprocess,tempfile,statistics,os,time
from pathlib import Path
import websockets
from aioquic.asyncio import connect,serve
from aioquic.quic.configuration import QuicConfiguration
from aioquic.asyncio.protocol import QuicConnectionProtocol
from aioquic.quic.events import DatagramFrameReceived
class Echo(QuicConnectionProtocol):
 def quic_event_received(self,event):
  if isinstance(event,DatagramFrameReceived):
   if hasattr(self,'queue'): self.queue.put_nowait(event.data)
   else: self._quic.send_datagram_frame(event.data);self.transmit()
  else:super().quic_event_received(event)
async def measure(name,send,receive):
 for size in [200,1000]:
  times=[]
  for i in range(320):
   data=os.urandom(size)
   start=time.perf_counter()
   await send(data)
   assert await asyncio.wait_for(receive(),2)==data
   if i>=20:times.append((time.perf_counter()-start)*1000)
  print(name,size,'bytes, n=300, median/p95 ms',round(statistics.median(times),3),round(sorted(times)[284],3))
async def ws_echo(ws):
 async for b in ws:await ws.send(b)
async def benchmark(cert,key):
 server=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER);server.load_cert_chain(cert,key)
 client=ssl.create_default_context(cafile=cert)
 async with websockets.serve(ws_echo,'127.0.0.1',0,ssl=server,compression=None) as w:
  async with websockets.connect(f'wss://127.0.0.1:{w.sockets[0].getsockname()[1]}',ssl=client,compression=None,proxy=None) as s:
   await measure('Binary WSS',s.send,s.recv)
 cfg=QuicConfiguration(is_client=False,max_datagram_frame_size=1200)
 cfg.load_cert_chain(cert,key)
 qs=await serve('127.0.0.1',0,configuration=cfg,create_protocol=Echo)
 try:
  cfg=QuicConfiguration(is_client=True,max_datagram_frame_size=1200,cafile=cert)
  async with connect('127.0.0.1',qs._transport.get_extra_info('sockname')[1],configuration=cfg,create_protocol=Echo) as q:
   q.queue=asyncio.Queue()
   async def send(data):q._quic.send_datagram_frame(data);q.transmit()
   await measure('QUIC datagram',send,q.queue.get)
 finally:qs.close()
with tempfile.TemporaryDirectory() as d:
 cert,key=[str(Path(d)/name) for name in ['cert.pem','key.pem']]
 subprocess.run(['openssl','req','-x509','-newkey','rsa:2048','-nodes','-subj','/CN=localhost','-addext','subjectAltName=IP:127.0.0.1','-days','1','-out',cert,'-keyout',key],check=True,stderr=subprocess.DEVNULL)
 asyncio.run(benchmark(cert,key))
