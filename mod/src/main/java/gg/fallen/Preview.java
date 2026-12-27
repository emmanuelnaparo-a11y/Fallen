package gg.fallen;
import java.util.*;

/** boneco 3D da prévia: skin da conta, pose de emote e cosméticos (só retângulos, igual em todas as versões) */
final class Preview {
 static final float[] IDLE={0,0,0, 0,0,.06f, 0,0,-.06f, 0,0,0,0,0,0};
 private static final class Quad{final float[] p=new float[8];final float z;final int color;Quad(float z,int c){this.z=z;color=c;}}
 /** onde fica cada peça na skin 64x64: u, v, largura, altura, fundo, u e v da segunda camada */
 private static final int[][] UV={{0,0,8,8,8,32,0},{16,16,8,12,4,16,32},{40,16,4,12,4,40,32},{32,48,4,12,4,48,48},{0,16,4,12,4,0,32},{16,48,4,12,4,0,48}};
 private static final int[] PLAIN={0xFFB98A6B,0xFF4B2A7B,0xFFB98A6B,0xFFB98A6B,0xFF25252E,0xFF25252E};

 static float[] pose(int emote,float t){return emote<0?IDLE:Arrays.copyOf(Emotes.frame(emote,t),15);}

 /** detail 1 = todos os pixels da skin; maior que 1 = miniatura mais leve. top e bot recortam na rolagem */
 static void draw(Fallen.Gfx g,int x,int y,int w,int h,float yaw,float[] pose,Collection<String> cos,int emote,float t,int detail,int top,int bot){
  int y0=Math.max(y,top),y1=Math.min(y+h,bot);if(y1<=y0)return;
  Fallen.loadSkin();
  var img=Fallen.skin;boolean old=img!=null&&img.getHeight()<64,slim=img!=null&&Fallen.slim;
  Shapes.Box[] body=Shapes.body(pose);
  // desenha direto nos pixels da tela: sem degraus nem frestas entre os quadradinhos
  // miniaturas em resolução menor: muito menos retângulos por quadro
  final int K=detail>1?1:Math.max(1,Math.round(ClickGui.px));
  View v=new View(yaw,Math.min(h/40f,w/22f)*K,(x+w/2f)*K,(y+h/40f*12+Math.max(0,h-Math.min(h/40f,w/22f)*40)/2)*K);
  List<Quad> out=new ArrayList<>();
  for(int i=0;i<6;i++){
   Shapes.Box b=body[i];int[] s=UV[i];int pw=s[2];
   if(slim&&(i==2||i==3)){pw=3;b=new Shapes.Box(Shapes.add(b.c,b.x,i==2?.5f:-.5f),b.x,b.y,b.z,Shapes.v(1.5f,6,2));}
   int u=s[0],vv=s[1];if(old&&i==3){u=40;vv=16;}if(old&&i==5){u=0;vv=16;}
   part(out,v,b,img,u,vv,pw,s[3],s[4],0,detail,PLAIN[i]);
   if(img!=null&&(!old||i==0))part(out,v,b,img,s[5],s[6],pw,s[3],s[4],i==0?.45f:.28f,detail,0);
  }
  List<Shapes.Face> extra=new ArrayList<>();
  if(emote>=0)extra.addAll(Shapes.build(emote,t,pose));
  if(!cos.isEmpty())extra.addAll(Wear.build(cos,t,pose,0,0));
  for(Shapes.Face f:extra){
   float[][] r=new float[f.p.length][];float z=0;
   for(int i=0;i<r.length;i++){r[i]=v.turn(f.p[i]);z+=r[i][2];}
   float nz=(r[1][0]-r[0][0])*(r[2][1]-r[0][1])-(r[1][1]-r[0][1])*(r[2][0]-r[0][0]);
   if(nz>=0)continue;
   Quad q=new Quad(z/r.length,f.color);
   if(r.length==4)for(int i=0;i<4;i++){q.p[i*2]=v.x(r[i]);q.p[i*2+1]=v.y(r[i]);}
   else{float[][] s=new float[r.length][];for(int i=0;i<r.length;i++)s[i]=new float[]{v.x(r[i]),v.y(r[i])};
    fill(K,s,f.color,x,y0,x+w,y1,out,q.z);continue;}
   out.add(q);
  }
  out.sort((a,b)->Float.compare(b.z,a.z));
  g.push(0,0,1f/K);
  for(Quad q:out)Shapes.fill(new float[][]{{q.p[0],q.p[1]},{q.p[2],q.p[3]},{q.p[4],q.p[5]},{q.p[6],q.p[7]}},K>=3?2:1,(x+w)*K,y1*K,
   (a,b,row,rh)->{int l=Math.max(a,x*K),up=Math.max(row,y0*K),down=Math.min(row+rh,y1*K);if(b>l&&down>up)g.rect(l,up,b-l,down-up,q.color);});
  g.pop();
 }
 /** tampas dos cilindros têm muitos lados: viram faixas antes de entrar na ordenação */
 private static void fill(int K,float[][] s,int color,int x0,int y0,int x1,int y1,List<Quad> out,float z){
  Shapes.fill(s,K>=3?2:1,x1*K,y1*K,(a,b,row,rh)->{Quad q=new Quad(z,color);
   float[] p={a,row,b,row,b,row+rh,a,row+rh};System.arraycopy(p,0,q.p,0,8);if(b>x0*K&&row+rh>y0*K)out.add(q);});
 }
 private static final class View{
  final float c,s,k,cx,cy;static final float CP=.9928f,SP=.1197f;
  View(float yaw,float k,float cx,float cy){c=(float)Math.cos(yaw);s=(float)Math.sin(yaw);this.k=k;this.cx=cx;this.cy=cy;}
  /** gira o boneco e inclina um pouco para ver de cima */
  float[] turn(float[] p){float x=p[0]*c+p[2]*s,z=-p[0]*s+p[2]*c;return new float[]{x,p[1]*CP-z*SP,z*CP+p[1]*SP};}
  float x(float[] r){return cx+r[0]*k;}
  float y(float[] r){return cy+r[1]*k;}
 }
 private static void part(List<Quad> out,View v,Shapes.Box b,java.awt.image.BufferedImage img,int u,int tv,int w,int h,int d,float grow,int detail,int plain){
  float hx=b.h[0]+grow,hy=b.h[1]+grow,hz=b.h[2]+grow;
  // cada lado: canto, direção das colunas, direção das linhas, normal, posição na skin e tamanho em pixels
  float[][] f={
   {-hx,-hy,-hz, 2*hx,0,0, 0,2*hy,0, 0,0,-1, u+d,tv+d,w,h},
   { hx,-hy, hz, -2*hx,0,0, 0,2*hy,0, 0,0,1, u+2*d+w,tv+d,w,h},
   {-hx,-hy, hz, 0,0,-2*hz, 0,2*hy,0, -1,0,0, u,tv+d,d,h},
   { hx,-hy,-hz, 0,0,2*hz, 0,2*hy,0, 1,0,0, u+d+w,tv+d,d,h},
   {-hx,-hy, hz, 2*hx,0,0, 0,0,-2*hz, 0,-1,0, u+d,tv,w,d},
   {-hx, hy, hz, 2*hx,0,0, 0,0,-2*hz, 0,1,0, u+d+w,tv,w,d}};
  for(float[] a:f){
   float[] n=v.turn(Shapes.add(Shapes.add(Shapes.add(Shapes.v(0,0,0),b.x,a[9]),b.y,a[10]),b.z,a[11]));
   if(n[2]>=-.02f)continue;
   float light=.68f+.32f*Math.max(0,-n[2])+.12f*Math.max(0,-n[1]);
   int tw=(int)a[14],th=(int)a[15],nx=detail<=1?tw:Math.max(1,tw/detail),ny=detail<=1?th:Math.max(1,th/detail);
   for(int j=0;j<ny;j++)for(int i=0;i<nx;i++){
    int color=plain;
    if(img!=null){int px=(int)a[12]+(i*tw+tw/2)/nx,py=(int)a[13]+(j*th+th/2)/ny;
     if(px>=img.getWidth()||py>=img.getHeight())continue;
     color=img.getRGB(px,py);if(color>>>24<128)continue;}
    else if(plain==0)continue;
    float[][] q=new float[4][];
    for(int k=0;k<4;k++){float cu=(i+(k==1||k==2?1:0))/(float)nx,cv=(j+(k>1?1:0))/(float)ny;
     float lx=a[0]+a[3]*cu+a[6]*cv,ly=a[1]+a[4]*cu+a[7]*cv,lz=a[2]+a[5]*cu+a[8]*cv;
     q[k]=v.turn(Shapes.add(Shapes.add(Shapes.add(b.c,b.x,lx),b.y,ly),b.z,lz));}
    Quad out1=new Quad((q[0][2]+q[1][2]+q[2][2]+q[3][2])/4,Shapes.shade(0xFF000000|color,light));
    for(int k=0;k<4;k++){out1.p[k*2]=v.x(q[k]);out1.p[k*2+1]=v.y(q[k]);}
    out.add(out1);
   }
  }
 }
}
