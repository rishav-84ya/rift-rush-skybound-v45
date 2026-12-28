import assert from 'node:assert/strict';
import '../web/binary.js';
import {encode} from '../server/match.js';
const sample={ok:true,profile:{name:'हिमाल 🎮',x:13.4,flag:false},items:[-3,null,2**40]};
assert.deepEqual(Binary45.decode(encode(79,sample,false,true)),[79,sample]);
assert.throws(()=>Binary45.decode(Uint8Array.of(0xdd,255,255,255,255)));
assert.throws(()=>Binary45.decode(Uint8Array.of(0x81)));
assert.equal(encode(1,sample),'1\n'+JSON.stringify(sample));
console.log('PASS binary Unicode, precision, length limits, truncation, text fallback');
