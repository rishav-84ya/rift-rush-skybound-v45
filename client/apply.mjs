import {readFileSync,writeFileSync,copyFileSync} from 'node:fs';
import {resolve} from 'node:path';
const dir=resolve(process.argv[2]||'');
if(!process.argv[2])throw Error('Usage: node client/apply.mjs /path/to/full-v45-source');
const edits=[
 ['online.js',s=>s.replace('Test server · Change address','Multiplayer server · Change address').replace('Use the same preview on both phones','Enter the same server URL on both phones').replace('Cloudflare preview URL','Multiplayer server URL').replaceAll("'https://'+CloudMatch.host()",'CloudMatch.host()').replace('Use a Riftline workers.dev preview URL.','Enter a valid HTTPS server URL.').replace("+room.code;\n try{await navigator.clipboard","+room.code+(LocalMatch.mode()==='online'?' · Server: '+CloudMatch.host():'');\n try{await navigator.clipboard")],
 ['direct.js',s=>s.replace(/const iceServers=wan\?\[\{urls:[^}]+\}\]:\[\];/,'const iceServers=[];')],
 ['index.html',s=>s.replace('a Cloudflare test server','the configured multiplayer server').replace('Connections may generate operational logs at Cloudflare.','The server operator may keep operational logs.').replace('The V45 Worker logs aggregate timing and traffic counts.','The server handles match traffic in memory.')]
];
const output=edits.map(([f,edit])=>{const path=resolve(dir,'web',f),before=readFileSync(path,'utf8'),after=edit(before);if(before===after)throw Error('Unexpected or already patched file: '+f);return [path,after]});
for(const [path,after] of output)writeFileSync(path,after);
copyFileSync(new URL('../web/cloud.js',import.meta.url),resolve(dir,'web/cloud.js'));
console.log('Client transport patched. Rebuild your APK from the full source.');
