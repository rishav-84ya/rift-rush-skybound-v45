# Run from V45 with Python 3 and cryptography. For local tests only.
# The generated key is ephemeral. A release needs a persistent private signing key.
from cryptography.hazmat.primitives.asymmetric import rsa,padding
from cryptography.hazmat.primitives import hashes,serialization as ser
from cryptography.hazmat.primitives.serialization import pkcs7 as pk
from cryptography import x509
from cryptography.x509.oid import NameOID
import datetime,zipfile as z,glob,base64,hashlib,struct,io,os
from pathlib import Path
H=hashes.SHA256()
k=rsa.generate_private_key(public_exponent=65537,key_size=2048)
name=x509.Name([x509.NameAttribute(NameOID.COMMON_NAME,'Riftline Test 45')])
dt=datetime.datetime(2025,1,1)
cert=x509.CertificateBuilder().subject_name(name).issuer_name(name).public_key(k.public_key()).serial_number(41).not_valid_before(dt).not_valid_after(dt+datetime.timedelta(days=9000)).sign(k,H)
der=ser.Encoding.DER
sha=lambda b:hashlib.sha256(b).digest()
dig=lambda b:base64.b64encode(sha(b))
out=io.BytesIO()
with z.ZipFile('android-shell.zip') as old,z.ZipFile(out,'w') as new:
 mf=b'Manifest-Version: 1.0\r\n\r\n'
 sf=b''
 assets=sorted(Path('web').glob('*'))
 for i in old.infolist()+[z.ZipInfo('assets/'+x.name) for x in assets if x.is_file()]:
  n=i.filename
  if n.startswith('META-INF/'):continue
  if n.startswith('assets/'):
   b=Path('web',n[7:]).read_bytes()
   i.compress_type=z.ZIP_DEFLATED if n.endswith(('.js','.css','.txt','.html','.webmanifest')) else z.ZIP_STORED
  else:b=old.read(n)
  if n=='res/drawable-nodpi-v4/icon.png':b=Path('web/icon-512.png').read_bytes()
  if n=='AndroidManifest.xml':
   # Binary XML versionCode typed integer in the supplied V37 shell.
   assert struct.unpack_from('<IIIHBBI',b,1668)==(31,8,0xffffffff,8,0,16,3600)
   b=b[:1684]+struct.pack('<I',4500)+b[1688:]
   for a,c in [('app.riftfix.test37','app.rift.skybound2'),('Riftline V37 Tester','Rift Rush: Skybound'),('37.0 Test','45.0.0001')]:
    assert a.encode('utf-16le') in b
    b=b.replace(a.encode('utf-16le'),c.encode('utf-16le'))
  m=b'Name: '+n.encode()+b'\r\nSHA-256-Digest: '
  section=m+dig(b)+b'\r\n\r\n'
  mf+=section;sf+=m+dig(section)+b'\r\n\r\n'
  i.extra=b''
  if not i.compress_type:
   pad=(-(out.tell()+30+len(n)))%4
   if pad:i.extra=struct.pack('<HH',0xd935,pad)+bytes(pad)
  new.writestr(i,b)
 sf=b'Signature-Version: 1.0\r\nSHA-256-Digest-Manifest: '+dig(mf)+b'\r\nX-Android-APK-Signed: 2\r\n\r\n'+sf
 sig=pk.PKCS7SignatureBuilder().set_data(sf).add_signer(cert,k,H).sign(der,[pk.PKCS7Options.DetachedSignature,pk.PKCS7Options.Binary,pk.PKCS7Options.NoAttributes])
 for n,b in [('MANIFEST.MF',mf),('TEST.SF',sf),('TEST.RSA',sig)]:new.writestr('META-INF/'+n,b,8)
p=lambda n:struct.pack('<I',n)
q=lambda n:struct.pack('<Q',n)
lp=lambda b:p(len(b))+b
a=out.getvalue()
end=a[-22:];idx=int.from_bytes(end[16:20],'little')
def digest(*parts):
 chunks=[sha(b'\xa5'+lp(x[i:i+1048576])) for x in parts for i in range(0,len(x),1048576)]
 return sha(b'\x5a'+p(len(chunks))+b''.join(chunks))
alg=p(0x103)
data=lp(lp(alg+lp(digest(a[:idx],a[idx:-22],end))))+lp(lp(cert.public_bytes(der)))+lp(b'')
signature=k.sign(data,padding.PKCS1v15(),H)
signer=lp(data)+lp(lp(alg+lp(signature)))+lp(k.public_key().public_bytes(der,ser.PublicFormat.SubjectPublicKeyInfo))
pair=p(0x7109871a)+lp(lp(signer))
sz=q(len(pair)+32)
block=sz+q(len(pair))+pair+sz+b'APK Sig Block 42'
file='Rift-Rush-Skybound-v45.apk'
Path(file).write_bytes(a[:idx]+block+a[idx:-22]+end[:16]+p(idx+len(block))+end[20:])
with z.ZipFile(file) as f:
 assert f.testzip()==None
 for i in f.infolist():
  if not i.compress_type:assert (i.header_offset+30+len(i.filename)+len(i.extra))%4==0
b=Path(file).read_bytes()
assert digest(b[:idx],b[idx+len(block):-22],b[-22:-6]+p(idx)+b[-2:])==data[16:48]
cert.public_key().verify(signature,data,padding.PKCS1v15(),H)
print('verified',len(b))
