package com.vyro.shared.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Returns null where GPU shaders are unavailable; the caller then uses the bitmap renderer. */
@Composable
internal expect fun rememberFlowShader(source: String): ((Float, Size, Color, Color) -> Brush)?

internal fun flowShaderSource(style: FlowStyle): String =
    when (style) {
        FlowStyle.NEON_CONTOURS -> NEON_CONTOURS_SHADER
        FlowStyle.ELECTRIC_LIQUID -> ELECTRIC_LIQUID_SHADER
        FlowStyle.SILK_SWIRL -> SILK_SWIRL_SHADER
        FlowStyle.FLOW_STRANDS -> FLOW_STRANDS_SHADER
        FlowStyle.CHROME_BLOBS -> CHROME_BLOBS_SHADER
    }

private const val NEON_CONTOURS_SHADER = """
uniform float2 res;
uniform float time;
uniform float3 accent;
uniform float3 second;
float hash(float2 p){ p=fract(p*float2(123.34,456.21)); p+=dot(p,p+45.32); return fract(p.x*p.y); }
float noise(float2 p){ float2 i=floor(p); float2 f=fract(p); f=f*f*(3.0-2.0*f);
 return mix(mix(hash(i),hash(i+float2(1,0)),f.x), mix(hash(i+float2(0,1)),hash(i+float2(1,1)),f.x), f.y); }
float fbm(float2 p){ return 0.57*noise(p)+0.29*noise(p*2.03+7.1)+0.14*noise(p*4.01+3.7); }
float3 glow(float3 base, float3 c, float a){ a=clamp(a,0.0,1.0);
 return a<0.7 ? mix(base,c,a/0.7) : mix(c,float3(1.0),(a-0.7)/0.3*0.75); }
float4 main(float2 xy){
 float2 p=xy/min(res.x,res.y); float t=time; float3 bg=accent*0.035;

 float2 q=p*2.6; q+=0.8*float2(noise(q+float2(t*0.09,0.0)), noise(q+float2(5.2,-t*0.08)));
 float f=noise(q*1.15+float2(-t*0.05,t*0.06));
 float d=f-0.53;
 float line=exp(-abs(d)*95.0);
 float halo=exp(-abs(d)*22.0)*0.28;
 float fill=step(0.0,d)*exp(-d*11.0)*0.62;
 float vis=smoothstep(0.18,0.62,noise(p*1.3+float2(t*0.07,3.0)));
 float3 c=mix(bg, mix(second,float3(0.72,0.76,0.88),0.45), fill*(0.35+0.65*vis));
 c+=accent*(line*0.95+halo)*(0.25+0.75*vis);
 return float4(clamp(c,0.0,1.0),1.0); }
"""

private const val ELECTRIC_LIQUID_SHADER = """
uniform float2 res;
uniform float time;
uniform float3 accent;
uniform float3 second;
float hash(float2 p){ p=fract(p*float2(123.34,456.21)); p+=dot(p,p+45.32); return fract(p.x*p.y); }
float noise(float2 p){ float2 i=floor(p); float2 f=fract(p); f=f*f*(3.0-2.0*f);
 return mix(mix(hash(i),hash(i+float2(1,0)),f.x), mix(hash(i+float2(0,1)),hash(i+float2(1,1)),f.x), f.y); }
float fbm(float2 p){ return 0.57*noise(p)+0.29*noise(p*2.03+7.1)+0.14*noise(p*4.01+3.7); }
float3 glow(float3 base, float3 c, float a){ a=clamp(a,0.0,1.0);
 return a<0.7 ? mix(base,c,a/0.7) : mix(c,float3(1.0),(a-0.7)/0.3*0.75); }
float4 main(float2 xy){
 float2 p=xy/min(res.x,res.y); float t=time; float3 bg=accent*0.035;

 float2 q=p*2.1;
 float2 a=float2(fbm(q+float2(0.0,t*0.16)), fbm(q+float2(5.2,1.3-t*0.14)));
 float2 b=float2(fbm(q+2.6*a+float2(1.7,9.2+t*0.12)), fbm(q+2.6*a+float2(8.3-t*0.13,2.8)));
 float f=fbm(q*0.9+3.4*b);
 float r=1.0-abs(sin(f*17.0));
 float m=smoothstep(0.38,0.72,fbm(q*1.2+2.0*b+4.0));
 float v=pow(r,6.0)*m*1.5+pow(r,2.0)*m*0.3+0.1*b.x*m+pow(r,14.0)*0.25;
 float3 c=glow(bg,accent,v);
 return float4(clamp(c,0.0,1.0),1.0); }
"""

private const val SILK_SWIRL_SHADER = """
uniform float2 res;
uniform float time;
uniform float3 accent;
uniform float3 second;
float hash(float2 p){ p=fract(p*float2(123.34,456.21)); p+=dot(p,p+45.32); return fract(p.x*p.y); }
float noise(float2 p){ float2 i=floor(p); float2 f=fract(p); f=f*f*(3.0-2.0*f);
 return mix(mix(hash(i),hash(i+float2(1,0)),f.x), mix(hash(i+float2(0,1)),hash(i+float2(1,1)),f.x), f.y); }
float fbm(float2 p){ return 0.57*noise(p)+0.29*noise(p*2.03+7.1)+0.14*noise(p*4.01+3.7); }
float3 glow(float3 base, float3 c, float a){ a=clamp(a,0.0,1.0);
 return a<0.7 ? mix(base,c,a/0.7) : mix(c,float3(1.0),(a-0.7)/0.3*0.75); }
float4 main(float2 xy){
 float2 p=xy/min(res.x,res.y); float t=time; float3 bg=accent*0.035;

 float2 q=p;
 for(int i=0;i<4;i++){ float k=float(i);
  float2 o=float2(0.5+0.65*sin(t*(0.07+k*0.023)+k*2.1), 0.9+0.9*cos(t*(0.06+k*0.019)+k*1.3));
  if(res.x>res.y) o=o.yx;
  float2 d=q-o; float an=(mod(k,2.0)<0.5?3.6:-3.6)*exp(-dot(d,d)*9.0);
  q=o+float2(d.x*cos(an)-d.y*sin(an), d.x*sin(an)+d.y*cos(an)); }
 q*=1.6;
 q+=0.75*float2(fbm(q+float2(t*0.05,0.0)), fbm(q+float2(3.1,-t*0.06)));
 float f=noise(q*float2(2.2,0.8))+0.35*noise(q*2.6+4.0);
 float r=1.0-abs(sin(f*9.0));
 float m=smoothstep(0.3,0.75,noise(q*1.4+float2(7.0,t*0.08)));
 float v=pow(r,14.0)*m*1.15+pow(r,3.0)*(0.08+0.3*m);
 float3 c=glow(mix(bg,second*0.22,m),accent,v);
 return float4(clamp(c,0.0,1.0),1.0); }
"""

private const val FLOW_STRANDS_SHADER = """
uniform float2 res;
uniform float time;
uniform float3 accent;
uniform float3 second;
float hash(float2 p){ p=fract(p*float2(123.34,456.21)); p+=dot(p,p+45.32); return fract(p.x*p.y); }
float noise(float2 p){ float2 i=floor(p); float2 f=fract(p); f=f*f*(3.0-2.0*f);
 return mix(mix(hash(i),hash(i+float2(1,0)),f.x), mix(hash(i+float2(0,1)),hash(i+float2(1,1)),f.x), f.y); }
float fbm(float2 p){ return 0.57*noise(p)+0.29*noise(p*2.03+7.1)+0.14*noise(p*4.01+3.7); }
float3 glow(float3 base, float3 c, float a){ a=clamp(a,0.0,1.0);
 return a<0.7 ? mix(base,c,a/0.7) : mix(c,float3(1.0),(a-0.7)/0.3*0.75); }
float4 main(float2 xy){
 float2 p=xy/min(res.x,res.y); float t=time; float3 bg=accent*0.035;

 float2 q=p;
 float w=noise(q*1.5+float2(0.0,t*0.11));
 float w2=noise(q*2.4+float2(4.0,-t*0.09));
 float across=q.x+0.55*sin(q.y*2.3+t*0.21+w*3.0)*w+0.25*w2;
 float along=q.y*1.6-t*0.22;
 float s1=noise(float2(across*70.0, along*1.4));
 float s2=noise(float2(across*31.0+9.0, along*0.9+2.0));
 float hair=pow(s1,3.0)*0.95+pow(s2,3.0)*0.6;
 float m=smoothstep(0.25,0.78,fbm(q*1.7+float2(w*1.5,-t*0.07)));
 float v=hair*(0.12+1.05*m)+0.22*m*m;
 float3 c=glow(bg, mix(second,accent,smoothstep(0.3,0.7,w)), v*0.82);
 return float4(clamp(c,0.0,1.0),1.0); }
"""

private const val CHROME_BLOBS_SHADER = """
uniform float2 res;
uniform float time;
uniform float3 accent;
uniform float3 second;
float hash(float2 p){ p=fract(p*float2(123.34,456.21)); p+=dot(p,p+45.32); return fract(p.x*p.y); }
float noise(float2 p){ float2 i=floor(p); float2 f=fract(p); f=f*f*(3.0-2.0*f);
 return mix(mix(hash(i),hash(i+float2(1,0)),f.x), mix(hash(i+float2(0,1)),hash(i+float2(1,1)),f.x), f.y); }
float fbm(float2 p){ return 0.57*noise(p)+0.29*noise(p*2.03+7.1)+0.14*noise(p*4.01+3.7); }
float3 glow(float3 base, float3 c, float a){ a=clamp(a,0.0,1.0);
 return a<0.7 ? mix(base,c,a/0.7) : mix(c,float3(1.0),(a-0.7)/0.3*0.75); }
float4 main(float2 xy){
 float2 p=xy/min(res.x,res.y); float t=time; float3 bg=accent*0.035;

 float2 s=res/min(res.x,res.y);
 float2 q=p+0.11*float2(fbm(p*5.0+float2(0.0,t*0.25))-0.5, fbm(p*5.0+float2(4.0,-t*0.22))-0.5);
 float f=0.0;
 for(int i=0;i<10;i++){ float k=float(i);
  float travel=mod(k*0.37+t*(0.028+mod(k,4.0)*0.009), 1.0);
  float2 o=float2(fract(k*0.618+0.1)*s.x+0.08*sin(t*0.2+k), s.y+0.5-travel*(s.y+1.0));
  float rad=0.082+mod(k,3.0)*0.036;
  float2 d=q-o; f+=rad*rad/(dot(d,d)+0.001); }
 float inside=smoothstep(0.93,1.0,f);
 float rim=exp(-abs(f-1.05)*11.0);
 float w=fbm(q*6.0+float2(t*0.18,-t*0.15));
 float band=0.5+0.5*sin(w*19.0+min(f,2.0)*1.4);
 float v=inside*(0.08+0.5*band*band+0.55*pow(band,9.0))+rim*0.75*smoothstep(0.9,1.0,f);
 float3 c=glow(bg,accent,v);
 c+=accent*0.16*smoothstep(0.35,0.93,f)*(1.0-inside);
 return float4(clamp(c,0.0,1.0),1.0); }
"""
