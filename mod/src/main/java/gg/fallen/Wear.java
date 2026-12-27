package gg.fallen;
import java.util.*;

/** cosméticos originais do Fallen em blocos (sem depender do jogo, como o Shapes) */
final class Wear {
 static final String[][] LIST={{"backpack","Mochila Fallen","Fallen backpack","Mochila Fallen"},{"gloves","Luvas de boxe","Boxing gloves","Guantes de boxeo"},
  {"pet","Pet Estrela","Star pet","Mascota Estrella"},{"hat","Coroa estelar","Star crown","Corona estelar"},{"cape","Capa Fallen","Fallen cape","Capa Fallen"},
  {"halo","Auréola do vazio","Void halo","Aureola del vacío"},{"visor","Visor Fallen","Fallen visor","Visor Fallen"},{"horns","Chifres abissais","Abyss horns","Cuernos abisales"},{"phones","Fones Fallen","Fallen headphones","Auriculares Fallen"},{"tophat","Cartola","Top hat","Sombrero de copa"},{"chain","Corrente estelar","Star chain","Cadena estelar"},{"scarf","Cachecol sombrio","Shadow scarf","Bufanda sombría"},{"katana","Katana nas costas","Back katana","Katana trasera"},{"mask","Máscara noturna","Night mask","Máscara nocturna"},{"ghost","Fantasminha","Little ghost","Fantasmita"}};

 /** pose parada; moving de 0 a 1 balança a capa. petTurn = atraso do giro do pet em radianos */
 static List<Shapes.Face> build(Collection<String> on,float t,float[] p,float moving,float petTurn){return build(on,t,p,moving,petTurn,Shapes.capePic);}
 static List<Shapes.Face> build(Collection<String> on,float t,float[] p,float moving,float petTurn,int[] capePic){
  List<Shapes.Face> o=new ArrayList<>();Shapes.Box[] b=Shapes.body(p);
  if(on.contains("backpack"))backpack(o,b[1]);
  if(on.contains("cape"))cape(o,t,moving,on.contains("backpack")?5.4f:2.5f,capePic);
  if(on.contains("hat")&&!on.contains("tophat"))crown(o,t,b[0]);
  if(on.contains("gloves")&&moving<.1f)for(int i=2;i<4;i++)glove(o,b[i],i==2?1:-1);
  if(on.contains("pet"))pet(o,t,petTurn);
  Shapes.Box h=b[0],body=b[1];int gold=0xFFF2C14E,black=0xFF17171D,purple=0xFF6D35C9,glow=Shapes.GLOW|0xB57CFF;
  if(on.contains("halo"))for(int i=0;i<32;i++){double a=i*Math.PI/16+t;block(o,h,(float)Math.cos(a)*4.4f,-7.6f+(float)Math.sin(t*2)*.35f,(float)Math.sin(a)*4.4f,.5f,.28f,.5f,i%8==0?Shapes.GLOW|0xFFFFFF:glow);}
  if(on.contains("visor")){block(o,h,0,-.3f,-4.45f,4.2f,1.05f,.25f,black);block(o,h,0,-.3f,-4.75f,3.7f,.55f,.08f,purple);
   block(o,h,(t*2.5f%6)-3,-.3f,-4.86f,.5f,.55f,.05f,Shapes.GLOW|0xF2E9FF);for(int s=-1;s<2;s+=2)block(o,h,s*4.3f,-.3f,-1.8f,.2f,.45f,2.6f,black);}
  if(on.contains("horns"))for(int s=-1;s<2;s+=2)for(int i=0;i<7;i++){float k=1.15f-i*.13f;block(o,h,s*(3+i*.55f-(i>4?(i-4)*.7f:0)),-4.3f-i*.75f,-1+i*.12f,k*.8f,.55f,k*.8f,i>4?glow:i%2==0?0xFF2A1520:0xFF4A2030);}
  if(on.contains("phones")){for(int i=-5;i<=5;i++)block(o,h,i*.9f,-4.6f-(float)Math.cos(i*.3f)*.9f+.6f,0,.55f,.35f,.8f,black);
   for(int s=-1;s<2;s+=2){block(o,h,s*4.6f,0,0,.5f,2,1.8f,black);block(o,h,s*5.2f,0,0,.2f,1.5f,1.3f,purple);block(o,h,s*5.45f,0,0,.08f,.6f+(float)Math.abs(Math.sin(t*6))*.5f,.35f,glow);}}
  if(on.contains("tophat")){Shapes.Box k=h;block(o,k,0,-4.4f,0,5.6f,.3f,5.6f,black);block(o,k,0,-7.4f,0,3.7f,2.8f,3.7f,0xFF202029);block(o,k,0,-5.5f,0,3.8f,.7f,3.8f,purple);block(o,k,0,-5.5f,-3.95f,.9f,.9f,.15f,gold);block(o,k,0,-10.3f,0,3.9f,.25f,3.9f,black);}
  if(on.contains("chain")){for(int i=-6;i<=6;i++)block(o,body,i*.5f,-1.6f-i*i*.11f,-2.5f,.3f,.3f,.15f,i%2==0?gold:0xFFB8872E);
   Shapes.spark(o,at(body,0,-.2f,-2.9f),1.4f,gold);block(o,body,0,-.2f,-2.75f,.45f,.45f,.12f,glow);}
  if(on.contains("scarf")){block(o,body,0,-5.8f,0,4.4f,.9f,2.7f,0xFF3B1466);block(o,body,0,-5.8f,-2.8f,4.3f,.25f,.1f,purple);
   for(int i=0;i<14;i++){float w=(float)Math.sin(t*4-i*.55f)*i*.09f;block(o,body,2.4f+w,-5.6f+i*(.75f-moving*.4f),2.9f+i*(.2f+moving*.6f),1.3f,.45f,.2f,i>11?gold:i%3==0?purple:0xFF3B1466);}}
  if(on.contains("katana"))for(int i=0;i<26;i++){float x=-6.5f+i*.52f,y=6.5f-i*.62f,z=on.contains("backpack")?6.6f:on.contains("cape")?5.2f:2.8f;
   int c=i<18?(i%6==0?gold:0xFF2A1547):i==18?gold:i%2==0?black:0xFFE8E2F5;block(o,body,x,y,z,i==18?.9f:.45f,i==18?.9f:.45f,.45f,c);}
  if(on.contains("mask")){block(o,h,0,2.2f,-4.3f,4.2f,1.8f,.2f,black);for(int i=-2;i<=2;i++)block(o,h,i*.9f,2.4f+(i%2==0?0:.5f),-4.55f,.25f,.6f,.06f,glow);
   for(int s=-1;s<2;s+=2)block(o,h,s*4.25f,1.6f,0,.2f,.4f,4.2f,black);}
  if(on.contains("ghost")){float[] c=Shapes.v(-12,-4+(float)Math.sin(t*3)*1.4f,1);int white=Shapes.GLOW|0xEDE7FF;
   Shapes.cube(o,c,2.3f,2,2,white);Shapes.cube(o,Shapes.add(c,Shapes.v(0,-2.4f,0),1),1.6f,.5f,1.5f,white);
   for(int i=-1;i<2;i++)Shapes.cube(o,Shapes.add(c,Shapes.v(i*1.6f,2.6f+(float)Math.sin(t*7+i*2)*.4f,0),1),.6f,.8f,1.6f,white);
   for(int s=-1;s<2;s+=2){Shapes.cube(o,Shapes.add(c,Shapes.v(s*.9f,-.4f,-2.1f),1),.4f,.6f,.12f,black);Shapes.cube(o,Shapes.add(c,Shapes.v(s*1.6f,.7f,-2.1f),1),.4f,.25f,.1f,0xFFFF8FB8);}}
  Closet.build(o,on,t,b,moving,petTurn);
  return o;
 }
 static float[] at(Shapes.Box b,float x,float y,float z){return Shapes.add(Shapes.add(Shapes.add(b.c,b.x,x),b.y,y),b.z,z);}
 /** peça dividida: degradê, brilho na borda de cima e textura leve; divisão também evita erro de ordem de desenho */
 static void block(List<Shapes.Face> o,Shapes.Box b,float x,float y,float z,float hx,float hy,float hz,int c){
  int nx=(int)Math.ceil(hx/1.1f),ny=Math.max(hy>.4f?3:1,(int)Math.ceil(hy/.8f)),nz=(int)Math.ceil(hz/1.1f);
  for(int i=0;i<nx;i++)for(int j=0;j<ny;j++)for(int k=0;k<nz;k++){
   float tone=ny<2?1:j==0?1.2f:1.08f-.3f*j/(ny-1);if((i+j+k)%2==1)tone*=.95f;
   Shapes.box(o,new Shapes.Box(at(b,x-hx+hx*(2*i+1)/nx,y-hy+hy*(2*j+1)/ny,z-hz+hz*(2*k+1)/nz),b.x,b.y,b.z,Shapes.v(hx/nx,hy/ny,hz/nz)),(c>>>24)==0xFF?Shapes.shade(c,tone):c);
  }
 }
 static void backpack(List<Shapes.Face> o,Shapes.Box body){
  int main=0xFF4B2A7B,dark=0xFF2C1849,gold=0xFFF2C14E,strap=0xFF1C1C22;
  block(o,body,0,-.6f,3.8f,3.4f,4.6f,1.6f,main);          // corpo
  block(o,body,0,-4.4f,4,3.55f,1.2f,1.75f,dark);          // tampa
  block(o,body,0,2,5.6f,2.5f,2,.45f,dark);                // bolso
  block(o,body,0,.5f,6.1f,2.3f,.18f,.1f,gold);            // zíper
  block(o,body,0,-3.4f,5.85f,.55f,.7f,.12f,gold);         // fivela
  Shapes.spark(o,at(body,0,2.6f,6.2f),1.3f,Shapes.GLOW|0xC79BFF);
  for(int s=-1;s<2;s+=2){
   block(o,body,s*3.9f,1.6f,3.8f,.6f,1.9f,1.1f,dark);      // bolsos laterais
   block(o,body,s*2.6f,-1.6f,-2.25f,.55f,4.3f,.18f,strap); // alças na frente
   block(o,body,s*2.6f,-6.2f,0,.55f,.18f,2.4f,strap);
   block(o,body,s*2.6f,1.2f,-2.45f,.75f,.45f,.12f,gold);
  }
 }
 static void glove(List<Shapes.Face> o,Shapes.Box arm,int inner){
  int red=0xFFC41F2D,dark=0xFF86121D,white=0xFFF4F1EA;
  block(o,arm,0,3.2f,0,2.4f,.9f,2.4f,white);              // punho
  block(o,arm,0,3.2f,-2.5f,.9f,.3f,.12f,dark);
  block(o,arm,0,6,-.2f,2.75f,2.1f,2.9f,red);              // luva
  block(o,arm,0,8.4f,-.2f,2.4f,.45f,2.5f,dark);
  block(o,arm,inner*2.9f,5.6f,-1.2f,.55f,1.3f,1.3f,red);  // polegar
  block(o,arm,0,5.2f,-3.15f,1.7f,.3f,.1f,white);
 }
 /** coroa com pontas e pedras roxas, flutuando um pouco acima da cabeça */
 static void crown(List<Shapes.Face> o,float t,Shapes.Box head){
  float lift=-4.7f-(float)Math.sin(t*2.4f)*.3f;
  for(int i=0;i<12;i++){double a=i*Math.PI/6;float x=(float)Math.cos(a)*3.9f,z=(float)Math.sin(a)*3.9f;
   block(o,head,x,lift,z,1,.7f,1,0xFFE0AE3C);
   if(i%2==0){block(o,head,x,lift-1.3f,z,.5f,.7f,.5f,0xFFF2C14E);block(o,head,x,lift-2.3f,z,.25f,.35f,.25f,0xFFFFE08A);}
   else block(o,head,x*1.27f,lift,z*1.27f,.35f,.4f,.35f,Shapes.GLOW|0x9B5CFF);
  }
 }
 /** capa oficial Fallen: a foto do jogador cobre o pano todo, com moldura dourada */
 static void cape(List<Shapes.Face> o,float t,float moving,float depth,int[] capePic){
  int w=Shapes.CW,h=Shapes.CH;int[] pic=capePic==null?Shapes.capePic:capePic;float[][][] n=new float[w+1][h+1][];
  for(int i=0;i<=w;i++)for(int j=0;j<=h;j++){float u=i/(float)w,v=j/(float)h;
   n[i][j]=Shapes.v((u-.5f)*(8.4f+v*2.4f),.2f+v*(18-moving*4),depth+v*(1.2f+moving*8)+(float)Math.sin(t*(2.2f+moving*6)-v*5+u*2)*v*(.35f+moving));}
  for(int i=0;i<w;i++)for(int j=0;j<h;j++){
   int c=i==0||i==w-1||j==h-1||j==0?0xFFE0AE3C:Shapes.shade(pic[j*w+i],1+.1f*(float)Math.sin(i*.9f+j*.12f));
   float[] a=n[i][j],b=n[i+1][j],d=n[i+1][j+1],e=n[i][j+1];
   Shapes.quad(o,c,a,b,d,e);Shapes.quad(o,Shapes.shade(c,.6f),e,d,b,a);}
 }
 /** pet original: um buraquinho negro com olhos, anel roxo e faíscas */
 static void pet(List<Shapes.Face> o,float t,float turn){
  float[] c=Shapes.turn(Shapes.v(12,-3,3),0,turn,0);c[1]+=(float)Math.sin(t*2.6f)*1.6f;
  Shapes.cube(o,c,2.2f,2.2f,2.2f,0xFF17101F);Shapes.cube(o,c,2.7f,1.5f,1.5f,0xFF221530);Shapes.cube(o,c,1.5f,2.7f,1.5f,0xFF221530);
  boolean blink=t%3.7f<.14f;
  for(int s=-1;s<2;s+=2){float[] eye=Shapes.add(c,Shapes.v(s*.95f,-.3f,-2.85f),1);
   Shapes.cube(o,eye,.5f,blink?.1f:.65f,.2f,Shapes.GLOW|0xFFFFFF);}
  for(int i=0;i<20;i++){double a=i*Math.PI/10+t*2.2;
   Shapes.cube(o,Shapes.add(c,Shapes.v((float)Math.cos(a)*4.4f,(float)Math.cos(a)*1.5f+.6f,(float)Math.sin(a)*4.4f),1),.55f,.3f,.55f,Shapes.GLOW|(i%4==0?0xF2E9FF:0x9B5CFF));}
  for(int i=0;i<4;i++){float k=(t*.8f+i*.25f)%1;Shapes.spark(o,Shapes.add(c,Shapes.v((float)Math.sin(i*2.3f)*3,3+k*6,(float)Math.cos(i*1.7f)*2),1),(1-k)*.9f,Shapes.GLOW|0xC79BFF);}
 }
}
