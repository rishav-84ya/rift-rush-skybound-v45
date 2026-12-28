# Offline APK structural and cryptographic checks for this particular test build.
from pathlib import Path
from zipfile import ZipFile
from base64 import b64encode
from hashlib import sha256
from struct import pack,unpack_from
from subprocess import run
from tempfile import TemporaryDirectory
from cryptography import x509
from cryptography.hazmat.primitives.asymmetric import padding
from cryptography.hazmat.primitives.hashes import SHA256
from cryptography.hazmat.primitives.serialization import Encoding,PublicFormat
def size(b,i): return unpack_from('<I',b,i)[0]
def wide(b,i): return unpack_from('<Q',b,i)[0]
def part(b,i=0):
 n=size(b,i)
 assert n+i+4<=len(b)
 return b[i+4:i+4+n],i+4+n
def only(b):
 a,i=part(b)
 assert i==len(b)
 return a
def h(b):return sha256(b).digest()
apk=Path('Rift-Rush-Skybound-v45.apk')
data=apk.read_bytes()
with ZipFile(apk) as z:
 assert not z.testzip()
 assert len(set(z.namelist()))==len(z.namelist())
 for f in Path('web').iterdir():
  if f.is_file():assert z.read('assets/'+f.name)==f.read_bytes()
 for o in z.infolist():
  if o.compress_type==0:
   at=o.header_offset+30+sum(unpack_from('<HH',data,o.header_offset+26))
   assert at%4==0
 mf=z.read('META-INF/MANIFEST.MF')
 sf=z.read('META-INF/TEST.SF')
 assert b64encode(h(mf)) in sf
 with TemporaryDirectory() as temp:
  content=Path(temp)/'signature.sf'
  content.write_bytes(sf)
  run(['openssl','smime','-verify','-inform','DER','-noverify','-content',str(content)],input=z.read('META-INF/TEST.RSA'),check=True,capture_output=True)
 for o in z.namelist():
  if o.startswith('META-INF/'):continue
  section=b'Name: '+o.encode()+b'\r\nSHA-256-Digest: '+b64encode(h(z.read(o)))+b'\r\n\r\n'
  assert section in mf and b64encode(h(section)) in sf
 assert size(z.read('AndroidManifest.xml'),1684)==4500
 assert '45.0.0001'.encode('utf-16le') in z.read('AndroidManifest.xml')
 assert 'app.rift.skybound2'.encode('utf-16le') in z.read('AndroidManifest.xml')
 assert 'Rift Rush: Skybound'.encode('utf-16le') in z.read('AndroidManifest.xml')
 assert z.read('res/drawable-nodpi-v4/icon.png')==Path('web/icon-512.png').read_bytes()
assert data[-22:-18]==b'PK\x05\x06'
cd=size(data,len(data)-6)
assert data[cd-16:cd]==b'APK Sig Block 42'
start=cd-wide(data,cd-24)-8
assert wide(data,start)==wide(data,cd-24)
assert wide(data,start+8)==cd-start-40
assert size(data,start+16)==0x7109871a
signer=only(only(data[start+20:cd-24]))
signed,i=part(signer)
sigs,i=part(signer,i)
public,i=part(signer,i)
assert i==len(signer)
digests,i=part(signed)
certs,i=part(signed,i)
assert only(signed[i:])==b''
cert=x509.load_der_x509_certificate(only(certs))
key=cert.public_key()
assert key.public_bytes(Encoding.DER,PublicFormat.SubjectPublicKeyInfo)==public
signature=only(sigs)
assert size(signature,0)==size(only(digests),0)==0x103
key.verify(only(signature[4:]),signed,padding.PKCS1v15(),SHA256())
chunks=[]
for section in [data[:start],data[cd:-22],data[-22:-6]+pack('<I',start)+data[-2:]]:
 for i in range(0,len(section),1024**2):
  chunk=section[i:i+1024**2]
  chunks.append(h(b'\xa5'+pack('<I',len(chunk))+chunk))
assert h(b'\x5a'+pack('<I',len(chunks))+b''.join(chunks))==only(only(digests)[4:])
print('PASS assets, archive, alignment, manifest, v1 and v2 signatures')
print('SHA-256',sha256(data).hexdigest())
