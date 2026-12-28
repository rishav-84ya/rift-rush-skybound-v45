import {Encoder,Decoder} from '@msgpack/msgpack';
const encoder=new Encoder({ignoreUndefined:true,maxDepth:40});
const decoder=new Decoder({maxMapLength:128,maxArrayLength:8192,maxStrLength:65536,maxBinLength:65536,maxExtLength:0});
globalThis.Binary45={
 encode:value=>encoder.encode(value),
 decode:data=>decoder.decode(new Uint8Array(data))
};
