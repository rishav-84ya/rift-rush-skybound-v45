// Bake small copies of existing arena sheets. file: WebViews can draw from
// packaged PNGs, but WebGL cannot upload cross-origin canvas pixels.
const {chromium}=require('playwright'),fs=require('fs');
(async()=>{
 const browser=await chromium.launch({executablePath:process.env.CHROMIUM,args:['--no-sandbox']});
 try{
 const p=await browser.newPage(),textures=[];
 for(let sheet=1;sheet<=2;sheet++){
 const png=fs.readFileSync('web/geo'+sheet+'.png').toString('base64');
 textures.push(...await p.evaluate(async data=>{
   const im=new Image();im.src='data:image/png;base64,'+data;await im.decode();
   const c=document.createElement('canvas');c.width=320;c.height=160;
   const ctx=c.getContext('2d'),a=im.width/2,b=im.height/4;
   return Array.from({length:8},(_,n)=>{
     ctx.drawImage(im,n%2*a+4,(n>>1)*b+4,a-8,b-8,0,0,320,160);
     return c.toDataURL('image/webp',.9);
   });
 },png))
 }
 fs.writeFileSync('web/landscapes.js','globalThis.SkyTextures='+JSON.stringify(textures)+';\n')
 }finally{await browser.close()}
})()
