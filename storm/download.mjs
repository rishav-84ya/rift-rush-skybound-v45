import {readFileSync} from 'node:fs'
import {createHash} from 'node:crypto'
import assert from 'node:assert/strict'
const raw=readFileSync('worker.js','utf8')
const site=Function('const GameRoom41={};'+raw.slice(raw.indexOf('// Landing')).replace('export default','return'))()
const bytes=readFileSync('dist45/RIFTRUSH-V45.apk')
assert.equal(createHash('sha256').update(bytes).digest('hex'),'76dfdb4475e0caaa8e43e6c5b3972b49197a8f074b0724d5e4df6ee111944265')
const env={ASSETS:{fetch:r=>{assert.equal(new URL(r.url||r).pathname,'/RIFTRUSH-V45.apk');return new Response(bytes)}}}
const page=await (await site.fetch(new Request('https://example.org/'),env)).text()
assert.equal(page.match(/href="\/download" download="RIFTRUSH-V45.apk"/g).length,3)
for(const method of ['GET','HEAD']){
 const r=await site.fetch(new Request('https://example.org/download',{method}),env)
 assert.equal(r.status,200)
 assert(!r.headers.has('location'))
 assert.equal(r.headers.get('content-disposition'),'attachment; filename="RIFTRUSH-V45.apk"')
 assert.equal(r.headers.get('content-type'),'application/vnd.android.package-archive')
 assert.deepEqual(Buffer.from(await r.arrayBuffer()),method==='GET'?bytes:Buffer.alloc(0))
}
console.log('PASS APK digest, three same-site download links, attachment headers and bytes')

