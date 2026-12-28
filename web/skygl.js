// Render the cached parallax landscape on its own plane. Leave foreground
// sprites, terrain occlusion and the HUD on their original canvas.
globalThis.SkyGL=(()=>{
 let layer,gl,textureSource,uv,failed=false;
 function init(front){
   layer=document.createElement('canvas');
   layer.setAttribute('aria-hidden','true');
   layer.style.cssText='position:absolute;inset:0;width:100%;height:100%;pointer-events:none';
   gl=layer.getContext('webgl2',{alpha:false,depth:false,antialias:false,failIfMajorPerformanceCaveat:true});
   if(!gl)throw Error('WebGL2 unavailable');
   const p=gl.createProgram();
   function shader(type,source){
     const sh=gl.createShader(type);
     gl.shaderSource(sh,'#version 300 es\n'+source);
     gl.compileShader(sh);
     if(!gl.getShaderParameter(sh,gl.COMPILE_STATUS))throw Error(gl.getShaderInfoLog(sh));
     gl.attachShader(p,sh);gl.deleteShader(sh);
   }
   shader(gl.VERTEX_SHADER,`out vec2 coord;
   uniform vec4 uv;
   void main(){
     vec2 pt=vec2(gl_VertexID==1?2.:0.,gl_VertexID==2?2.:0.);
     coord=uv.xy+pt*uv.zw;
     gl_Position=vec4(pt.x*2.-1.,1.-pt.y*2.,0.,1.);
   }`);
   shader(gl.FRAGMENT_SHADER,`precision highp float;
   uniform sampler2D landscape;
   in vec2 coord;
   out vec4 pixel;
   void main(){pixel=texture(landscape,coord);}`);
   gl.linkProgram(p);
   if(!gl.getProgramParameter(p,gl.LINK_STATUS))throw Error(gl.getProgramInfoLog(p));
   gl.useProgram(p);uv=gl.getUniformLocation(p,'uv');
   gl.bindTexture(gl.TEXTURE_2D,gl.createTexture());
   gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,gl.LINEAR);
   for(const a of [gl.TEXTURE_WRAP_S,gl.TEXTURE_WRAP_T])gl.texParameteri(gl.TEXTURE_2D,a,gl.CLAMP_TO_EDGE);
   layer.addEventListener('webglcontextlost',()=>{failed=true;layer.remove()});
   front.before(layer);
 }
 let texture,theme;
 function draw(front,arena,x,y,w,h,cw,ch){
   if(failed)return false;
   try{
     if(theme!==arena.theme){
       theme=arena.theme;texture=new Image();texture.src=SkyTextures[theme];
     }
     const image=texture;
     if(!image?.naturalWidth)return false;
     if(!gl)init(front);
     if(layer.width!==front.width||layer.height!==front.height){
       layer.width=front.width;layer.height=front.height;
     }
     gl.viewport(0,0,layer.width,layer.height);
     if(textureSource!==image){
       gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,gl.RGBA,gl.UNSIGNED_BYTE,image);
       if(gl.getError()!==gl.NO_ERROR)throw Error('Landscape upload failed');
       textureSource=image;
     }
     gl.uniform4f(uv,-x/w,-y/h,cw/w,ch/h);
     gl.drawArrays(gl.TRIANGLES,0,3);
     return true;
   }catch(err){console.warn('Landscape fallback',err.message);failed=true;layer?.remove();return false}
 }
 return {draw,mode:()=>failed?'canvas':gl?'webgl2':'idle'};
})();
