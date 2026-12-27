package gg.fallen;
import java.util.*;

/** acessórios dos emotes feitos de blocos, no espaço do modelo do jogador (pixels, y para baixo, frente em -z) */
final class Shapes {
 static final class Face{final float[][] p;final int color;Face(float[][] p,int c){this.p=p;color=c;}}
 /** caixa orientada: centro, três eixos unitários e meias medidas */
 static final class Box{final float[] c,x,y,z,h;Box(float[] c,float[] x,float[] y,float[] z,float[] h){this.c=c;this.x=x;this.y=y;this.z=z;this.h=h;}}

 static float[] v(float x,float y,float z){return new float[]{x,y,z};}
 static float[] add(float[] a,float[] b,float k){return v(a[0]+b[0]*k,a[1]+b[1]*k,a[2]+b[2]*k);}
 static float[] mix(float[] a,float[] b,float k){return v(a[0]+(b[0]-a[0])*k,a[1]+(b[1]-a[1])*k,a[2]+(b[2]-a[2])*k);}
 static float dot(float[] a,float[] b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
 static float[] cross(float[] a,float[] b){return v(a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]);}
 static float[] unit(float[] a){float l=(float)Math.sqrt(dot(a,a));return l<1e-4f?v(0,0,-1):v(a[0]/l,a[1]/l,a[2]/l);}
 static final float[] X={1,0,0},Y={0,1,0},Z={0,0,1};

 /** mesma ordem de giro do modelo do jogo: pitch, depois yaw, depois roll */
 static float[] turn(float[] a,float pitch,float yaw,float roll){
  float c=(float)Math.cos(pitch),s=(float)Math.sin(pitch),x=a[0],y=a[1]*c-a[2]*s,z=a[1]*s+a[2]*c;
  c=(float)Math.cos(yaw);s=(float)Math.sin(yaw);float x2=x*c+z*s,z2=-x*s+z*c;
  c=(float)Math.cos(roll);s=(float)Math.sin(roll);return v(x2*c-y*s,x2*s+y*c,z2);
 }
 /** peça do corpo: pivô, giro e o bloco em volta */
 static Box part(float px,float py,float pitch,float yaw,float roll,float cx,float cy,float hx,float hy,float hz){
  return new Box(add(v(px,py,0),turn(v(cx,cy,0),pitch,yaw,roll),1),turn(X,pitch,yaw,roll),turn(Y,pitch,yaw,roll),turn(Z,pitch,yaw,roll),v(hx,hy,hz));
 }
 /** cabeça, tronco, braço direito, braço esquerdo, pernas. p = pose do emote; NaN nas pernas = andando */
 static Box[] body(float[] p){
  boolean walk=Float.isNaN(p[9]);
  return new Box[]{part(0,0,p[0],p[1],p[2],0,-4,4,4,4),part(0,0,0,walk?0:p[13],walk?0:p[14],0,6,4,6,2),
   part(-5,2,p[3],p[4],p[5],-1,4,2,6,2),part(5,2,p[6],p[7],p[8],1,4,2,6,2),
   part(-1.9f,12,walk?0:p[9],0,walk?0:p[10],0,6,2,6,2),part(1.9f,12,walk?0:p[11],0,walk?0:p[12],0,6,2,6,2)};
 }
 static float[] hand(float[] p,boolean right){
  return right?add(v(-5,2,0),turn(v(-1,9.5f,0),p[3],p[4],p[5]),1):add(v(5,2,0),turn(v(1,9.5f,0),p[6],p[7],p[8]),1);
 }

 /** foto da bandeira já reduzida (FW x FH) */
 static final int FW=36,FH=24;
 static int[] picture=emblem();
 static final int CW=20,CH=40;
 static int[] capePic=capeEmblem();
 /** capa oficial: roxo profundo com a estrela do Fallen */
 static int[] capeEmblem(){
  int[] o=new int[CW*CH];
  for(int y=0;y<CH;y++)for(int x=0;x<CW;x++){
   double dx=x-9.5,dy=y-14,a=Math.atan2(dy,dx)+Math.PI/2,r=Math.hypot(dx,dy),star=3+4.5*Math.pow(Math.abs(Math.cos(a*2)),6);
   o[y*CW+x]=r<star*.55?0xFFFFFFFF:r<star?0xFFB57CFF:Math.abs(r-8.5)<.6?0xFFE0AE3C:shade(0xFF341A5E,1.15f-y*.015f);
  }
  return o;
 }
 /** bandeira padrão: vermelha, borda dourada e estrela roxa */
 static int[] emblem(){
  int[] o=new int[FW*FH];
  for(int y=0;y<FH;y++)for(int x=0;x<FW;x++){
   double dx=x-17.5,dy=y-11.5,a=Math.atan2(dy,dx)+Math.PI/2,r=Math.hypot(dx,dy),star=4.6+4.2*Math.pow(Math.abs(Math.cos(a*2.5)),5);
   int c=y<2||y>=FH-2?0xFF141418:0xFF9E1B28;
   if(y==2||y==FH-3||x==1||x==FW-2)c=0xFFE0AE3C;
   if(r<10.2&&r>9)c=0xFFE0AE3C;
   if(r<star)c=r<star-1.6?0xFF9B5CFF:0xFFF2E9FF;
   o[y*FW+x]=c;}
  return o;
 }
 /** cor viva (fogo, brasa, clarão): não leva sombra */
 static final int GLOW=0xFE000000;
 static int shade(int c,float k){return (c>>>24)<=1?c:c&0xFF000000|Math.min(255,(int)((c>>16&255)*k))<<16|Math.min(255,(int)((c>>8&255)*k))<<8|Math.min(255,(int)((c&255)*k));}
 static void quad(List<Face> out,int color,float[]... q){out.add(new Face(q,color));}
 /** face de um sólido: vira os cantos para fora e ilumina de cima, pela frente */
 static void face(List<Face> out,int color,float[] center,float[]... q){
  float[] mid=v(0,0,0);for(float[] a:q)mid=add(mid,a,1f/q.length);
  float[] n=cross(add(q[1],q[0],-1),add(q[2],q[0],-1));
  if(dot(n,add(mid,center,-1))<0){float[][] r=new float[q.length][];for(int i=0;i<q.length;i++)r[i]=q[q.length-1-i];q=r;n=v(-n[0],-n[1],-n[2]);}
  float light=(color>>>24)==0xFE?1:.72f+.45f*Math.max(0,dot(unit(n),LIGHT))+.08f*Math.abs(unit(n)[0]);
  int c=shade(color,light);
  // sombra puxa pro frio, luz pro quente
  if((color>>>24)==0xFF){float m=light<1?1.1f:.95f;c=c&0xFFFFFF00|Math.min(255,(int)((c&255)*m));}
  out.add(new Face(q,c));
 }
 static final float[] LIGHT=unit(v(-.35f,-.8f,-.5f));
 static void box(List<Face> out,Box b,int color){
  float[][] k=new float[8][];
  for(int i=0;i<8;i++)k[i]=add(add(add(b.c,b.x,(i&1)==0?-b.h[0]:b.h[0]),b.y,(i&2)==0?-b.h[1]:b.h[1]),b.z,(i&4)==0?-b.h[2]:b.h[2]);
  int[][] f={{0,4,6,2},{1,3,7,5},{0,1,5,4},{2,6,7,3},{0,2,3,1},{4,5,7,6}};
  for(int[] i:f)face(out,color,b.c,k[i[0]],k[i[1]],k[i[2]],k[i[3]]);
 }
 static void cube(List<Face> out,float[] c,float hx,float hy,float hz,int color){box(out,new Box(c,X,Y,Z,v(hx,hy,hz)),color);}
 /** cilindro (ou cone, se os raios forem diferentes) de a até b */
 static void tube(List<Face> out,float[] a,float[] b,float ra,float rb,int color){
  int n=10;float[] z=unit(add(b,a,-1)),x=unit(cross(Math.abs(z[1])>.95f?X:Y,z)),y=cross(z,x),mid=mix(a,b,.5f);
  float[][] lo=new float[n][],hi=new float[n][];
  for(int i=0;i<n;i++){float c=(float)Math.cos(i*Math.PI*2/n),s=(float)Math.sin(i*Math.PI*2/n);
   lo[i]=add(add(a,x,c*ra),y,s*ra);hi[i]=add(add(b,x,c*rb),y,s*rb);}
  for(int i=0;i<n;i++){int j=(i+1)%n;face(out,color,mid,lo[i],lo[j],hi[j],hi[i]);}
  face(out,color,mid,lo);face(out,color,mid,hi);
 }
 static void bar(List<Face> out,float[] a,float[] b,float r,int color){tube(out,a,b,r,r,color);}
 static void spark(List<Face> out,float[] c,float r,int color){
  box(out,new Box(c,X,Y,Z,v(r,r*.22f,r*.22f)),color);box(out,new Box(c,X,Y,Z,v(r*.22f,r,r*.22f)),color);
 }
 static void bill(List<Face> out,float[] c,float[] x,float[] z){
  float[] y=unit(cross(z,x));if(y[1]>0)y=v(-y[0],-y[1],-y[2]);
  box(out,new Box(c,x,y,z,v(3.4f,.12f,1.8f)),0xFF3F7D45);
  box(out,new Box(add(c,y,.2f),x,y,z,v(3,.08f,1.45f)),0xFFA9D6A0);
  box(out,new Box(add(c,y,.34f),x,y,z,v(1,.07f,1)),0xFF4E9256);
  for(int s=-1;s<2;s+=2)box(out,new Box(add(add(c,y,.34f),x,s*2.3f),x,y,z,v(.4f,.07f,.9f)),0xFF2F6236);
 }
 /** fedora redondo com vinco, fita, fivela e pena */
 static void hat(List<Face> out,Box head,int color,int band){
  float[] up=v(-head.y[0],-head.y[1],-head.y[2]),top=add(head.c,up,4.2f);
  tube(out,top,add(top,up,.6f),6.4f,6.2f,color);
  tube(out,add(top,up,.6f),add(top,up,1.9f),4.6f,4.5f,band);
  tube(out,add(top,up,1.9f),add(top,up,4.3f),4.45f,3.6f,color);
  box(out,new Box(add(top,up,4.45f),head.x,head.y,head.z,v(.7f,.2f,2.8f)),shade(color,.7f));
  float[] side=add(add(top,head.x,4.6f),up,1.3f);
  cube(out,side,.3f,.75f,.9f,0xFFF2C14E);
  bar(out,side,add(add(side,up,3.8f),head.z,2.2f),.35f,0xFFE5484D);
 }
 /** cor de cada quadradinho da roupa: lado (0 frente, 1 costas, 2 e 3 lados, 4 cima, 5 baixo), coluna, linha */
 interface Paint{int at(int side,int i,int j,int w,int h);}
 /** veste uma caixa com "textura" de 2 quadradinhos por pixel; vizinhos da mesma cor viram uma face só */
 static void skin(List<Face> out,Box b,float[] off,float hx,float hy,float hz,Paint paint){
  float[] c=add(add(add(b.c,b.x,off[0]),b.y,off[1]),b.z,off[2]);
  for(int side=0;side<6;side++){
   int w=Math.round((side==2||side==3?hz:hx)*4),h=Math.round((side>3?hz:hy)*4);
   for(int i=0;i<w;i++)for(int j=0;j<h;){
    int color=paint.at(side,i,j,w,h),e=j+1;while(e<h&&e-j<4&&paint.at(side,i,e,w,h)==color)e++;
    if(color!=0){float[][] q=new float[4][];
     for(int k=0;k<4;k++){float u=(i+(k==1||k==2?1:0))/(float)w*2-1,v=(k>1?e:j)/(float)h*2-1;
      float lx=side<2?u*hx:side==2?-hx:side==3?hx:u*hx,ly=side<4?v*hy:side==4?-hy:hy,lz=side==0?-hz:side==1?hz:side<4?u*hz:v*hz;
      q[k]=add(add(add(c,b.x,lx),b.y,ly),b.z,lz);}
     face(out,color,c,q);}
    j=e;}
  }
 }
 /** terno completo: paletó, colete, camisa, gravata, mangas, calça com vinco e sapatos */
 static void outfit(List<Face> out,Box[] b,float[] p,Style s){
  skin(out,b[1],v(0,0,0),4.35f,6.1f,2.35f,(side,i,j,w,h)->{
   int base=i%4==1?s.stripe:s.jacket;
   if(j>=h-2)return side==0&&i>=w/2-2&&i<w/2+2?0xFFF2C14E:0xFF121214; // cinto e fivela
   if(side!=0)return side==1&&i==w/2&&j>h*2/3?shade(s.jacket,.6f):base;
   float mid=Math.abs(i+.5f-w/2f),open=Math.max(0,4.6f-j*.3f);
   if(j<2&&mid<5)return s.shirt;
   if(mid<1.1f&&j>=2&&j<17)return j<4?shade(s.tie,1.3f):(j+i)%4==0?shade(s.tie,1.45f):s.tie;
   if(mid<open)return s.shirt;
   if(mid<open+2.2f&&j<15)return mid<open+.9f?shade(s.jacket,1.75f):shade(s.jacket,1.35f);
   if(j>=13&&mid<3.6f)return mid<1&&j%3==0&&j>=17?0xFFF2C14E:j==18&&i>w/2?0xFFF2C14E:s.vest; // colete, botões e corrente
   if(i>=w-5&&i<w-2&&j>=6&&j<9)return j==6?s.pocket:shade(s.jacket,.55f); // lenço
   if(j==h-6&&mid>4&&mid<7)return shade(s.jacket,.55f);
   return base;});
  for(int arm=2;arm<4;arm++){boolean right=arm==2;
   skin(out,b[arm],v(0,-1.35f,0),2.35f,4.75f,2.35f,(side,i,j,w,h)->{
    if(side==5)return 0;
    if(j>=h-2)return side==(right?2:3)&&i>=w/2-1&&i<=w/2?0xFFF2C14E:s.shirt; // punho e abotoadura
    if(j==h-3)return shade(s.jacket,.6f);
    return i%4==1?s.stripe:s.jacket;});}
  if(Float.isNaN(p[9]))return; // andando, as pernas são as do jogo
  for(int leg=4;leg<6;leg++){
   skin(out,b[leg],v(0,-.85f,0),2.25f,5.15f,2.25f,(side,i,j,w,h)->{
    if(side>3)return 0;
    if(side<2&&i==w/2)return shade(s.pants,1.55f);
    return j==h-1?shade(s.pants,.6f):s.pants;});
   skin(out,b[leg],v(0,5.2f,-.6f),2.45f,1.15f,3f,(side,i,j,w,h)->{
    if(side==5||side<4&&j==h-1)return 0xFF0B0B0C; // sola
    if(side==4)return i>1&&i<w-2&&j>=4&&j<8&&j%2==0?0xFFE8E4DA:j<3?s.toe:s.shoe; // cadarço e bico
    if(side==0)return j<2&&i>1&&i<5?0xFF8A8A92:s.toe;
    int front=side==2?i:w-1-i;return side>1&&front<4?s.toe:s.shoe;});
  }
 }
 static final class Style{final int jacket,stripe,vest,shirt,tie,pocket,pants,shoe,toe;
  Style(int... c){jacket=c[0];stripe=c[1];vest=c[2];shirt=c[3];tie=c[4];pocket=c[5];pants=c[6];shoe=c[7];toe=c[8];}}
 static final Style WHITE=new Style(0xFFF4F2EC,0xFFF4F2EC,0xFFE6E2D8,0xFFFFFFFF,0xFFC1121F,0xFFC1121F,0xFFEFECE4,0xFFF7F5F0,0xFFD8D3C8);
 static final Style BLACK=new Style(0xFF23232B,0xFF34343F,0xFF3B3B47,0xFFF4F1EA,0xFF9E1B28,0xFFB3232F,0xFF1E1E25,0xFF17171A,0xFF2E2E34),
  GREY=new Style(0xFF4A4E59,0xFF626877,0xFF2F323B,0xFFF4F1EA,0xFF20222A,0xFFF4F1EA,0xFF3E424C,0xFF4A2A17,0xFF6B3D20),
  DOM=new Style(0xFF5A1426,0xFF7C2A38,0xFFB8872E,0xFF18181C,0xFFE7B94C,0xFFE7B94C,0xFF431020,0xFF141416,0xFFF1E9D8);
 static void watch(List<Face> out,float[] p,boolean right){
  Box arm=body(p)[right?2:3];float[] c=add(arm.c,arm.y,2.4f);
  box(out,new Box(c,arm.x,arm.y,arm.z,v(2.45f,.5f,2.45f)),0xFFD9A62E);
  box(out,new Box(add(c,arm.z,-2.55f),arm.x,arm.y,arm.z,v(.9f,.9f,.2f)),0xFFF4F1EA);
 }
 /** bengala do Dom Fallen: apoiada no chão, depois girando na mão */
 static void cane(List<Face> o,float t,float[] r){
  float u=t%8,spin=Emotes.ramp(u,2.4f,2.8f)-Emotes.ramp(u,5,5.4f);
  float[] down=unit(add(v(-4,24,-7),r,-1)),wheel=v((float)Math.sin(t*9),(float)Math.cos(t*9),-.15f);
  float[] d=unit(mix(down,wheel,spin)),a=add(r,d,-1.5f-6*spin),e=add(a,d,13);
  bar(o,a,e,.45f,0xFF17171A);tube(o,add(e,d,-1.2f),e,.6f,.6f,0xFFD9A62E);
  tube(o,add(a,d,-.3f),add(a,d,.9f),.75f,.6f,0xFFD9A62E);tube(o,add(a,d,-2),add(a,d,-.3f),.35f,1.15f,0xFFF2C14E);
  cube(o,add(a,d,-2.4f),.55f,.55f,.55f,0xFF9B5CFF);
  if(spin>.9f)for(int i=0;i<3;i++){float k=(t*2+i/3f)%1;spark(o,add(e,v(k*2-1,-k*3,-1),1),(1-k)*1.2f,GLOW|0xFFF3B0);}
 }

 static List<Face> build(int emote,float t,float[] p){return build(emote,t,p,Shapes.picture);}
 static List<Face> build(int emote,float t,float[] p,int[] flagPic){
  List<Face> o=new ArrayList<>();Box[] b=body(p);float[] r=hand(p,true),l=hand(p,false);
  if(emote>=14&&emote<=20)outfit(o,b,p,emote==14?WHITE:emote==20?DOM:emote==16||emote==18?GREY:BLACK);
  switch(emote){
   case 14->{hat(o,b[0],0xFFF7F5F0,0xFFC1121F);watch(o,p,false);}
   case 15->{hat(o,b[0],0xFF2A2A33,0xFF8C1C27);watch(o,p,true);}
   case 16->{ // moeda com borda, estrela e brilho
    float u=t%2,fly=u<1.2f?(float)Math.sin(u/1.2f*Math.PI):0,spin=u<1.2f?u*16:.4f;
    float[] c=add(add(r,Y,-2-fly*16),Z,-.5f),n=v((float)Math.sin(spin),0,-(float)Math.cos(spin));
    tube(o,add(c,n,-.3f),add(c,n,.3f),2,2,0xFFD9A62E);tube(o,add(c,n,-.42f),add(c,n,.42f),1.55f,1.55f,0xFFF6CF62);
    for(int s=-1;s<2;s+=2)spark(o,add(c,n,s*.55f),.9f,0xFFB8860B);
    if(fly>.3f)for(int i=0;i<3;i++){float k=(t*2+i/3f)%1;spark(o,add(c,v((float)Math.sin(i*2.4f)*4,k*5+i-2,-.5f),1),(1-k)*1.1f,GLOW|0xFFF3B0);}
    }
   case 17->{ // maço com cinta, notas puxadas, chuva de notas e pilha no chão
    for(int i=0;i<5;i++)bill(o,add(add(l,Y,-.6f-i*.5f),Z,-1),X,Z);
    cube(o,add(add(l,Y,-1.8f),Z,-1),.8f,1.35f,1.95f,0xFFF0E6C8);cube(o,add(add(l,Y,-1.8f),Z,-1),.4f,1.45f,2,0xFFD9A62E);
    float u=(t*1.9f)%1;bill(o,add(mix(add(l,Y,-3.6f),add(r,Y,-.8f),u),Z,-1),X,unit(v(0,(float)Math.sin(u*3)*.4f,1)));
    for(int i=0;i<7;i++){float k=(t*.45f+i/7f)%1,w=(float)Math.sin(k*9+i);
     float[] c=v((i-3)*4.4f+w*2.5f,-4+k*k*27,-8-(i%3)*2.5f);bill(o,c,unit(v(1,w*.6f,.2f*w)),unit(v(0,-w*.6f,1)));}
    for(int i=0;i<9;i++){float a=i*2.4f;bill(o,v((float)Math.cos(a)*(5+i%3*2),23.6f-(i%3)*.4f,-7+(float)Math.sin(a)*3),unit(v((float)Math.cos(a),0,(float)Math.sin(a))),unit(v(-(float)Math.sin(a),0,(float)Math.cos(a))));}
    watch(o,p,true);}
   case 19->{ // charuto com anel, cinza, brasa e fumaça
    float u=t%5,m=Emotes.ramp(u,0,.8f)-Emotes.ramp(u,2,2.8f);
    float[] mouth=add(b[0].c,turn(v(-.8f,2,-4.1f),p[0],p[1],p[2]),1),out=turn(unit(v(-.35f,.12f,-1)),p[0],p[1],p[2]);
    float[] held=add(add(r,Y,-1.2f),Z,-1),a=mix(held,mouth,m),d=unit(mix(unit(v(-.2f,-.7f,-.7f)),out,m)),e=add(a,d,6.4f);
    tube(o,a,add(a,d,.8f),.45f,.65f,0xFF5A351A);tube(o,add(a,d,.8f),e,.65f,.72f,0xFF7A4A24);
    tube(o,add(a,d,1.7f),add(a,d,2.9f),.8f,.8f,0xFFB3232F);tube(o,add(a,d,2),add(a,d,2.6f),.86f,.86f,0xFFF2C14E);
    for(int i=0;i<2;i++)tube(o,add(a,d,3.6f+i*1.3f),add(a,d,3.85f+i*1.3f),.74f,.74f,0xFF5A351A);
    boolean drag=u>.8f&&u<2;
    tube(o,e,add(e,d,.35f),.7f,.7f,GLOW|(drag?0xFFA428:0xB5481E));tube(o,add(e,d,.35f),add(e,d,1.3f),.68f,.45f,0xFFB9B6B0);
    if(drag)spark(o,add(e,d,.5f),1.6f+(float)Math.sin(t*20)*.3f,0x60FF9A2E);
    float[] tip=add(e,d,1.4f);
    for(int i=0;i<5;i++){float k=(t*.5f+i*.2f)%1;cube(o,add(tip,v((float)Math.sin(k*8+i)*k*1.2f,-k*7,0),1),.22f+k*.4f,.22f+k*.4f,.2f,(int)((1-k)*110)<<24|0xC8C8D0);}
    if(u>2.6f&&u<4.9f)for(int i=0;i<9;i++){float k=(u-2.6f-i*.14f)/1.25f;if(k<0||k>1)continue;
     float[] c=add(mouth,v((float)Math.sin(i*2.1f+k*3)*2.6f*k,-k*10,-1-k*8),1);float s=.5f+k*1.5f;int col=(int)((1-k)*105)<<24|0xDCDCE4;
     tube(o,add(c,Z,-.3f),add(c,Z,.3f),s,s,col);cube(o,add(c,v(s*.6f,-s*.4f,0),1),s*.55f,s*.55f,.3f,col);}
    watch(o,p,true);
    hat(o,b[0],0xFF3B2F2A,0xFF171311);}
   case 20->{cane(o,t,r);hat(o,b[0],0xFF45101F,0xFFE7B94C);watch(o,p,false);}
   case 21->flag(o,t,r,l,flagPic);
   case 22->rifle(o,t,r);
   case 23->{float[] g=Emotes.guard(t);float m=g[0];
    float[] f=unit(mix(v(0,-.8f,.6f),v(0,0,-1),m));gun(o,t,add(r,v(0,-1.4f,0),1),f,v(0,f[2],-f[1]),v(-1,0,0),g[1],g[1]>0);
    o.addAll(Wear.build(java.util.List.of("visor","scarf"),t,p,0,0,Shapes.capePic));}
   case 18->{hat(o,b[0],0xFF3F434E,0xFF17181C);watch(o,p,true);}
   default->{}
  }
  return o;
 }

 /** bandeirão: foto do jogador, mastro com ponta, borlas e fogo ao fincar */
 static void flag(List<Face> o,float t,float[] r,float[] l,int[] pic){
  int[] picture=pic==null?Shapes.picture:pic;
  float u=t%7,plant=Emotes.ramp(u,3,3.5f)-Emotes.ramp(u,6.4f,7);
  float sway=(float)Math.sin(t*3.4f)*.75f;
  float[] up=unit(mix(v((float)Math.sin(sway),-(float)Math.cos(sway),-.25f),v(0,-1,0),plant));
  float[] low=mix(add(mix(r,l,.5f),up,-5),v(-9,24,-7),plant),top=add(low,up,36);
  bar(o,low,top,.55f,0xFF6B4A2B);
  for(float k:new float[]{0,.35f,35})tube(o,add(low,up,k*1),add(low,up,k+1),.8f,.8f,0xFFD9A62E);
  tube(o,top,add(top,up,1.2f),.5f,1.3f,0xFFF2C14E);tube(o,add(top,up,1.2f),add(top,up,5),1.3f,.05f,0xFFF6D979);
  float[] along=unit(cross(up,Z));float[][][] n=new float[FW+1][FH+1][];
  for(int i=0;i<=FW;i++){float ii=i/(float)FW,wave=(float)Math.sin(t*7-ii*7.5f)*ii*2.6f;
   for(int j=0;j<=FH;j++){float jj=j/(float)FH;
    n[i][j]=add(add(add(top,up,-.8f-jj*17-ii*ii*1.6f*(1-plant*.5f)),along,.5f+ii*25.5f),Z,wave+(float)Math.sin(t*5+jj*4)*ii*.4f);}}
  for(int i=0;i<FW;i++){float fold=1+.2f*(float)Math.cos(t*7-(i+.5f)/FW*7.5f);
   for(int j=0;j<FH;j++){
    int c=picture[j*FW+(FW-1-i)];float[][] q={n[i][j],n[i+1][j],n[i+1][j+1],n[i][j+1]};
    float[] nz=cross(add(q[1],q[0],-1),add(q[2],q[0],-1));
    if(nz[2]>0)q=new float[][]{q[3],q[2],q[1],q[0]};
    quad(o,shade(c,fold),q);quad(o,shade(c,fold*.65f),q[3],q[2],q[1],q[0]);
   }}
  // cordão e borlas
  float[] knot=add(top,up,-1),end=add(add(knot,along,-2.2f),up,-9-(float)Math.sin(t*4));
  bar(o,knot,end,.18f,0xFFF2C14E);tube(o,end,add(end,up,-2.6f),.45f,1,0xFFF2C14E);
  if(u>3.45f&&u<5.2f){float k=(u-3.45f)/1.75f;float[] base=v(-9,23.5f,-7);
   for(int i=0;i<24;i++){float a=i*.262f,d=2+(float)Math.sqrt(k)*15;cube(o,add(base,v((float)Math.cos(a)*d,0,(float)Math.sin(a)*d),1),.7f*(1-k),.3f,.7f*(1-k),GLOW|0xFF9A2E);}
   if(k<.7f)for(int i=0;i<7;i++){float a=i*.9f,h=(1-k/.7f)*(6+i%3*3+(float)Math.sin(t*25+i)*1.5f);float[] c=add(base,v((float)Math.cos(a)*2.6f,0,(float)Math.sin(a)*2.6f),1);
    tube(o,c,add(c,Y,-h),1.5f,.05f,0xE0FF6A14);tube(o,add(c,Z,-.3f),add(add(c,Z,-.3f),Y,-h*.55f),.8f,.05f,GLOW|0xFFE066);}
   for(int i=0;i<16;i++){float a=i*2.4f,h=k*(8+i%5*4);cube(o,add(base,v((float)Math.cos(a)*(2+k*9),-h,(float)Math.sin(a)*(2+k*9)),1),.4f*(1-k),.4f*(1-k),.3f,GLOW|(i%2==0?0xFF7A18:0xFFD23F));}
  }
 }

 /** o corpo está entre o olho e o ponto? (o desenho é por cima da tela, então esconde o que fica atrás) */
 /** fuzil próprio do Fallen: preto com núcleo roxo */
 static void rifle(List<Face> o,float t,float[] r){
  float[] s=Emotes.burst(t),f=turn(v(0,0,-1),0,s[2],0),side=turn(v(-1,0,0),0,s[2],0),up=v(0,-1,0);
  float[] g=add(add(r,up,1.4f),f,-s[1]*.8f);
  float u=t%6;
  gun(o,t,g,f,up,side,s[1],u>1&&u<4.7f);
 }
 static void gun(List<Face> o,float t,float[] g,float[] f,float[] up,float[] side,float fire,boolean shoot){
  box(o,new Box(add(g,f,1.5f),side,up,f,v(1,1.5f,4.5f)),0xFF1B1B22);
  bar(o,add(g,f,-3),add(add(g,f,-7.5f),up,-1),.8f,0xFF2C2C36);
  bar(o,add(g,f,6),add(g,f,13),.5f,0xFF3A3A46);
  tube(o,add(g,f,5.5f),add(g,f,9),1.05f,.95f,0xFF24242D);
  box(o,new Box(add(add(g,f,1.5f),up,.4f),side,up,f,v(1.1f,.3f,3.5f)),0xFF9B5CFF);
  bar(o,add(g,f,2.5f),add(add(g,f,3.8f),up,-4),.7f,0xFF6D35C9);
  bar(o,g,add(add(g,f,-1),up,-2.6f),.6f,0xFF15151A);
  if(fire>0){float[] tip=add(g,f,14.2f);spark(o,tip,2.8f,0xFFFFD166);spark(o,add(tip,f,1.5f),1.5f,0xFFFFFFFF);
   bar(o,add(tip,f,4),add(tip,f,11),.18f,0xFFC9A0FF);}
  box(o,new Box(add(add(g,f,2),up,1.8f),side,up,f,v(.35f,.25f,3.6f)),0xFF4A4A58);
  for(int i=0;i<4;i++)box(o,new Box(add(g,f,5.9f+i*.9f),side,up,f,v(1.2f,.18f,.18f)),0xFF9B5CFF);
  spark(o,add(add(g,side,1.2f),f,1),.55f,0xFFF2C14E);
  if(shoot)for(int i=0;i<4;i++){float a=(t*2.6f+i*.25f)%1;
   float[] c=add(add(add(g,side,1.5f+a*7),up,a*6-a*a*20),f,-a*2);
   bar(o,c,add(c,f,.9f),.3f,0xFFE7B94C);}
 }
 static boolean hidden(Box[] body,float[] eye,float[] point){
  float[] d=add(point,eye,-1);
  for(Box b:body){
   float[] o=add(eye,b.c,-1);float[][] axis={b.x,b.y,b.z};float near=0,far=.97f;
   for(int i=0;i<3&&near<=far;i++){
    float from=dot(o,axis[i]),step=dot(d,axis[i]),h=b.h[i]*.95f;
    if(Math.abs(step)<1e-6f){if(Math.abs(from)>h)near=2;continue;}
    float a=(-h-from)/step,c=(h-from)/step;near=Math.max(near,Math.min(a,c));far=Math.min(far,Math.max(a,c));}
   if(near<=far)return true;
  }
  return false;
 }
 /** faces viradas para o olho e não tapadas, da mais longe para a mais perto */
 static List<Face> visible(List<Face> all,Box[] body,float[] eye){
  List<Face> out=new ArrayList<>();Map<Face,Float> far=new IdentityHashMap<>();
  for(Face f:all){
   float[] mid=v(0,0,0);for(float[] q:f.p)mid=add(mid,q,1f/f.p.length);
   float[] n=cross(add(f.p[1],f.p[0],-1),add(f.p[2],f.p[0],-1)),to=add(eye,mid,-1);
   if(dot(n,to)<=0||hidden(body,eye,mid))continue;
   out.add(f);far.put(f,dot(to,to));
  }
  out.sort((a,b)->Float.compare(far.get(b),far.get(a)));
  return out;
 }
 /** preenche um polígono convexo com faixas horizontais */
 interface Span{void add(int x0,int x1,int y,int h);}
 static void fill(float[][] q,int step,int sw,int sh,Span out){
  float top=1e9f,bot=-1e9f;for(float[] a:q){top=Math.min(top,a[1]);bot=Math.max(bot,a[1]);}
  for(int y=Math.max(0,(int)Math.floor(top/step)*step);y<Math.min(sh,bot);y+=step){
   float m=y+step/2f,l=1e9f,r=-1e9f;
   for(int i=0;i<q.length;i++){float[] a=q[i],b=q[(i+1)%q.length];
    if((a[1]<=m)==(b[1]<=m))continue;float x=a[0]+(b[0]-a[0])*(m-a[1])/(b[1]-a[1]);l=Math.min(l,x);r=Math.max(r,x);}
   if(r>l&&r>0&&l<sw)out.add(Math.max(0,Math.round(l)),Math.min(sw,Math.max(Math.round(r),Math.round(l)+1)),y,step);
  }
 }
}
