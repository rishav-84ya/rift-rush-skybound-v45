import assert from 'node:assert/strict'
import {EventEmitter} from 'node:events'
import {NativeRelay} from '../server/Relay.js'
class Socket extends EventEmitter{
 messages=[]
 accept(){}
 addEventListener(n,cb){this.on(n,cb)}
 send(b){this.messages.push([...b])}
 close(){this.emit('close')}
 push(data){this.emit('message',{data:Uint8Array.from(data).buffer})}
}
globalThis.WebSocketPair=class{constructor(){this.a={};this.b=new Socket()}}
globalThis.Response=class{constructor(_,opts){Object.assign(this,opts)}}
const r=new NativeRelay()
const open=role=>r.fetch({url:'https://example.org/v41/room/123456?nova=11&role='+role}).status
assert.equal(open('guest'),409)
assert.equal(open('host'),101)
assert.equal(open('host'),409)
for(let i=1;i<8;i++)assert.equal(open('guest'),101)
assert.equal(open('guest'),409)
const [h,g,j]=r.peers.values()
g.push([3,7,0,0,1])
assert.deepEqual(h.messages.at(-1),[3,1,0,0,1])
g.push([4,2,...Array(19).fill(0)])
assert.equal(h.messages.at(-1)[1],1)
h.push([5,1,111])
assert.deepEqual(j.messages.at(-1),[5,1,111])
j.push([5,0,0])
assert(!r.peers.has(2))
assert.deepEqual(h.messages.at(-1),[2,2])
assert.equal(open('guest'),409)
h.close()
assert.equal(r.peers.size,0)
assert.equal(open('host'),101)
console.log('PASS League seat identity, 8 seats, binary relay, late join lock, cleanup')
const custom=new NativeRelay()
const join14=role=>custom.fetch({url:'https://example.org/v41/room/987654?nova=18&role='+role}).status
assert.equal(join14('host&cap=3'),101)
assert.equal(join14('guest'),101)
assert.equal(join14('guest'),101)
assert.equal(join14('guest'),409)
custom.peers.get(1).push([3,7,2,51,50,0,0,0,12,3])
assert.deepEqual(custom.peers.get(0).messages.at(-1),[3,1,2,51,50,0,0,0,12,3])
console.log('PASS limited room and custom hero handshake')
