import SwiftUI
#if canImport(UIKit)
import UIKit
#endif
#if canImport(WebKit)
import WebKit
#endif

/// Animated WebGL1 "Mesh Drift" Blobs Shader Canvas (21st.dev Shader Builder)
/// Colours (low -> high): #121D21, #00BFFF, #44DB33, #47575C
/// Pure continuous fluid animation with ZERO text overlay during AI generation.
public struct MeshDriftShaderView: View {
    public init() {}

    public var body: some View {
        #if canImport(UIKit) && canImport(WebKit)
        MeshDriftWebViewRepresentable()
        #else
        LinearGradient(
            colors: [
                Color(red: 0x12 / 255, green: 0x1D / 255, blue: 0x21 / 255),
                Color(red: 0x00 / 255, green: 0xBF / 255, blue: 0xFF / 255),
                Color(red: 0x44 / 255, green: 0xDB / 255, blue: 0x33 / 255)
            ],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
        #endif
    }
}

#if canImport(UIKit) && canImport(WebKit)
private struct MeshDriftWebViewRepresentable: UIViewRepresentable {
    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.isOpaque = false
        webView.backgroundColor = UIColor(red: 0x12 / 255.0, green: 0x1D / 255.0, blue: 0x21 / 255.0, alpha: 1.0)
        webView.scrollView.isScrollEnabled = false
        webView.isUserInteractionEnabled = true
        webView.loadHTMLString(Self.shaderHTML, baseURL: URL(string: "https://shader.local"))
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    private static let shaderHTML: String = """
    <!DOCTYPE html>
    <html>
    <head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <style>
      html, body { margin:0; padding:0; width:100%; height:100%; overflow:hidden; background:#121D21; }
      canvas { width:100%; height:100%; display:block; touch-action:none; }
    </style>
    </head>
    <body>
    <canvas id="glcanvas"></canvas>
    <script>
    (function() {
      const canvas = document.getElementById('glcanvas');
      const gl = canvas.getContext('webgl', { alpha:true, depth:false, stencil:false, antialias:false, powerPreference:'high-performance' });
      if (!gl) return;
      const vsSrc = `attribute vec2 a_pos; void main() { gl_Position = vec4(a_pos, 0.0, 1.0); }`;
      const fsSrc = `
      #ifdef GL_FRAGMENT_PRECISION_HIGH
      precision highp float;
      #else
      precision mediump float;
      #endif
      uniform vec3 u_colors[8];
      uniform vec4 u_scene;
      uniform vec4 u_shape;
      uniform vec4 u_surface;
      uniform vec4 u_finish;
      uniform vec4 u_transform;
      uniform vec4 u_space;
      uniform vec4 u_cursor;
      #define u_resolution u_scene.xy
      #define u_time u_scene.z
      #define u_colorCount u_scene.w
      #define u_scale u_shape.x
      #define u_intensity u_shape.y
      #define u_warp u_shape.w
      #define u_detail u_surface.x
      #define u_contrast u_surface.y
      #define u_brightness u_surface.z
      #define u_saturation u_surface.w
      #define u_vignette u_finish.y
      #define u_blur u_finish.z
      #define u_grain u_finish.w
      #ifdef GL_FRAGMENT_PRECISION_HIGH
      #define u_seed u_transform.x
      #else
      #define u_seed mod(u_transform.x, 31.0)
      #endif
      #define u_rotate u_transform.y
      #define u_drift u_transform.z
      #define u_offset u_space.xy
      #define u_mouse u_space.zw
      #define u_cursorPresence u_cursor.x
      #define u_cursorStrength u_cursor.z
      #define u_cursorRadius u_cursor.w
      float hash21(vec2 p){ p=fract(p*vec2(234.34,435.345)); p+=dot(p,p+34.23); return fract(p.x*p.y); }
      float grainHash(vec2 p){ vec3 p3=fract(vec3(p.xyx)*0.1031); p3+=dot(p3,p3.yzx+33.33); return fract((p3.x+p3.y)*p3.z); }
      float noise(vec2 p){ vec2 i=floor(p); vec2 f=fract(p); vec2 u=f*f*(3.0-2.0*f);
        return mix(mix(hash21(i),hash21(i+vec2(1.,0.)),u.x),mix(hash21(i+vec2(0.,1.)),hash21(i+vec2(1.,1.)),u.x),u.y); }
      float fbm(vec2 p){ float v=0.; float a=0.5; for(int i=0;i<5;i++){ v+=a*noise(p); p=p*2.03+vec2(17.0,9.2); a*=0.5; } return v; }
      vec3 shade(vec2 uv, vec2 p, float t){
        vec3 acc=u_colors[0]*0.15; float total=0.15;
        for(int i=0;i<8;i++){ if(float(i)>=u_colorCount) break; float fi=float(i);
          vec2 c=vec2(sin(t*(0.21+fi*0.071)+fi*2.4+u_seed),cos(t*(0.17+fi*0.093)+fi*1.7))*(0.45+u_intensity*0.35);
          float w=exp(-dot(p-c,p-c)*6.0); acc+=u_colors[i]*w; total+=w; }
        return acc/total;
      }
      void main(){
        vec2 uv=gl_FragCoord.xy/u_resolution.xy;
        vec2 screenUv=uv;
        vec2 p=(gl_FragCoord.xy-0.5*u_resolution.xy)/min(u_resolution.x,u_resolution.y);
        if(u_cursorPresence>0.001){
          vec2 cursor=(0.5*u_mouse*u_resolution.xy)/min(u_resolution.x,u_resolution.y);
          vec2 d=p-cursor; float dist=length(d);
          float cm=u_cursorPresence*(1.0-smoothstep(0.0,u_cursorRadius,dist));
          float ang=cm*u_cursorStrength*2.2; float cc=cos(ang), cs=sin(ang);
          p=cursor+mat2(cc,-cs,cs,cc)*d;
        }
        p*=u_scale;
        float cr=cos(u_rotate), sr=sin(u_rotate); p=mat2(cr,-sr,sr,cr)*p;
        p+=u_offset+u_drift*vec2(sin(u_time*0.31),cos(u_time*0.23));
        p+=u_warp*(vec2(fbm(p*u_detail+u_seed),fbm(p*u_detail+vec2(5.2,1.3)))-0.5);
        float e=u_blur; float pe=e*u_scale;
        vec3 col=shade(uv,p,u_time)*0.36+shade(uv,p+vec2(pe,0.),u_time)*0.16+shade(uv,p-vec2(pe,0.),u_time)*0.16+shade(uv,p+vec2(0.,pe),u_time)*0.16+shade(uv,p-vec2(0.,pe),u_time)*0.16;
        col=(col-0.5)*u_contrast+0.5;
        float vd=length(screenUv-0.5)*1.41421356;
        col*=1.0-u_vignette*smoothstep(0.35,1.0,vd);
        col+=(grainHash(gl_FragCoord.xy+vec2(u_seed*17.0,u_seed*31.0))-0.5)*u_grain;
        gl_FragColor=vec4(clamp(col,0.0,1.0),1.0);
      }`;
      function compile(type, src){ const s=gl.createShader(type); gl.shaderSource(s,src); gl.compileShader(s); return s; }
      const prog=gl.createProgram();
      gl.attachShader(prog,compile(gl.VERTEX_SHADER,vsSrc));
      gl.attachShader(prog,compile(gl.FRAGMENT_SHADER,fsSrc));
      gl.linkProgram(prog); gl.useProgram(prog);
      const buf=gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER,buf);
      gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,3,-1,-1,3]),gl.STATIC_DRAW);
      const loc=gl.getAttribLocation(prog,'a_pos'); gl.enableVertexAttribArray(loc); gl.vertexAttribPointer(loc,2,gl.FLOAT,false,0,0);
      const uColors=gl.getUniformLocation(prog,'u_colors[0]');
      const uScene=gl.getUniformLocation(prog,'u_scene');
      const uShape=gl.getUniformLocation(prog,'u_shape');
      const uSurface=gl.getUniformLocation(prog,'u_surface');
      const uFinish=gl.getUniformLocation(prog,'u_finish');
      const uTransform=gl.getUniformLocation(prog,'u_transform');
      const uSpace=gl.getUniformLocation(prog,'u_space');
      const uCursor=gl.getUniformLocation(prog,'u_cursor');
      const colors=new Float32Array([0.071,0.114,0.129, 0.0,0.749,1.0, 0.267,0.859,0.2, 0.278,0.341,0.361, 0,0,0, 0,0,0, 0,0,0, 0,0,0]);
      let mx=0,my=0,pres=0,targetPres=0;
      canvas.addEventListener('pointermove',e=>{ const r=canvas.getBoundingClientRect(); mx=((e.clientX-r.left)/r.width)*2-1; my=-(((e.clientY-r.top)/r.height)*2-1); targetPres=1; });
      canvas.addEventListener('pointerup',()=>{ targetPres=0; });
      let start=performance.now(), raf=0;
      function resize(){ const dpr=Math.min(window.devicePixelRatio||1,2); canvas.width=Math.round(canvas.clientWidth*dpr); canvas.height=Math.round(canvas.clientHeight*dpr); gl.viewport(0,0,canvas.width,canvas.height); }
      resize(); window.addEventListener('resize',resize);
      function frame(now){
        if(document.hidden){ raf=0; return; }
        pres+=(targetPres-pres)*0.12;
        const sec=(now-start)/1000;
        gl.uniform3fv(uColors,colors);
        gl.uniform4f(uScene,canvas.width,canvas.height,sec*-1.37,4.0);
        gl.uniform4f(uShape,1.30,0.56,0.67,0.19);
        gl.uniform4f(uSurface,2.02,1.17,0.0,1.0);
        gl.uniform4f(uFinish,0.0,0.15,0.007,0.10);
        gl.uniform4f(uTransform,5069.0,2.72,0.15,0.0);
        gl.uniform4f(uSpace,0.09,0.15,mx,my);
        gl.uniform4f(uCursor,pres,2.0,0.73,0.36);
        gl.drawArrays(gl.TRIANGLES,0,3);
        raf=requestAnimationFrame(frame);
      }
      document.addEventListener('visibilitychange',()=>{ if(!document.hidden && !raf) raf=requestAnimationFrame(frame); });
      raf=requestAnimationFrame(frame);
    })();
    </script>
    </body>
    </html>
    """
}
#endif
