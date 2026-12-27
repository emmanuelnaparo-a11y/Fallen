package gg.fallen;
import java.util.*;

/** catálogo: 16 categorias, 10 itens cada (formato = i%5, cor = i; pets têm 10 formatos). Ids: categoria_letra */
final class Closet {
 /** id | nome | itens antigos da categoria | 5 formatos pt/en/es (pets: 10) */
 static final String[][] CATS={
  {"asa","Asas/Wings/Alas","","Morcego/Bat/Murciélago","Anjo/Angel/Ángel","Cristal/Crystal/Cristal","Lâmina/Blade/Cuchilla","Borboleta/Butterfly/Mariposa"},
  {"chapeu","Chapéus/Hats/Sombreros","tophat","Cartola/Top hat/Copa","Boné/Cap/Gorra","Bruxo/Wizard/Mago","Palha/Straw/Paja","Gorro/Beanie/Gorro"},
  {"coroa","Coroas/Crowns/Coronas","hat","Real/Royal/Real","Espinhos/Thorns/Espinas","Cristal/Crystal/Cristal","Louros/Laurel/Laurel","Tiara/Tiara/Tiara"},
  {"aureola","Auréolas/Halos/Aureolas","halo","Anel/Ring/Anillo","Dupla/Double/Doble","Estelar/Stars/Estelar","Solar/Sun/Solar","Cubos/Cubes/Cubos"},
  {"chifre","Chifres/Horns/Cuernos","horns","Demônio/Demon/Demonio","Carneiro/Ram/Carnero","Unicórnio/Unicorn/Unicornio","Cervo/Antler/Ciervo","Antena/Antenna/Antena"},
  {"mascara","Máscaras/Masks/Máscaras","mask","Ninja/Ninja/Ninja","Gás/Gas/Gas","Presas/Fangs/Colmillos","Listras/Stripes/Rayas","Caveira/Skull/Calavera"},
  {"oculos","Óculos/Glasses/Gafas","visor","Quadrado/Square/Cuadrado","Visor/Visor/Visor","Redondo/Round/Redondo","Tapa-olho/Eyepatch/Parche","Estrela/Star/Estrella"},
  {"bandana","Bandanas/Bandanas/Bandanas","","Testa/Headband/Frente","Pirata/Pirate/Pirata","Ninja/Ninja/Ninja","Laço/Bow/Lazo","Lenço/Kerchief/Pañuelo"},
  {"fone","Fones/Headphones/Auriculares","phones","Clássico/Classic/Clásico","Gatinho/Cat ear/Gatito","Gamer/Gamer/Gamer","Ponto/Earbud/Botón","Antena/Antenna/Antena"},
  {"luva","Luvas/Gloves/Guantes","gloves","Boxe/Boxing/Boxeo","Garra/Claw/Garra","Manopla/Gauntlet/Manopla","Pulseira/Wristband/Muñequera","Energia/Energy/Energía"},
  {"mochila","Mochilas/Backpacks/Mochilas","backpack","Escolar/School/Escolar","Jato/Jetpack/Jet","Baú/Chest/Cofre","Aljava/Quiver/Carcaj","Casco/Shell/Caparazón"},
  {"cachecol","Cachecóis/Scarves/Bufandas","scarf","Longo/Long/Larga","Duplo/Twin/Doble","Listrado/Striped/Rayada","Gola/Collar/Cuello","Gravata/Tie/Corbata"},
  {"colar","Colares/Necklaces/Collares","chain","Estrela/Star/Estrella","Gema/Gem/Gema","Medalha/Medal/Medalla","Contas/Beads/Cuentas","Cadeado/Lock/Candado"},
  {"arma","Nas costas/Back gear/Espalda","katana","Katana/Katana/Katana","Espadão/Greatsword/Mandoble","Cajado/Staff/Bastón","Machado/Axe/Hacha","Tridente/Trident/Tridente"},
  {"capa","Capas/Capes/Capas","cape","Lisa/Plain/Lisa","Listrada/Striped/Rayada","Xadrez/Checker/Cuadros","Degradê/Fade/Degradado","Estrelada/Starry/Estrellada"},
  {"pet","Pets/Pets/Mascotas","pet,ghost","Gato/Cat/Gato","Cão/Dog/Perro","Coelho/Bunny/Conejo","Pássaro/Bird/Pájaro","Slime/Slime/Slime","Dragão/Dragon/Dragón","Robô/Robot/Robot","Pinguim/Penguin/Pingüino","Sapo/Frog/Rana","Raposa/Fox/Zorro"}};
 static final String[] TONES={"Rubi/Ruby/Rubí","Safira/Sapphire/Zafiro","Esmeralda/Emerald/Esmeralda","Ouro/Gold/Oro","Ametista/Amethyst/Amatista","Gelo/Ice/Hielo","Rosa/Pink/Rosa","Brasa/Ember/Brasa","Neve/Snow/Nieve","Carvão/Coal/Carbón"};
 static final int[] COLORS={0xFFD7263D,0xFF2D6CDF,0xFF1FA55B,0xFFE8B33A,0xFF8A4FD8,0xFF7FD8F5,0xFFFF6FB0,0xFFFF7A1A,0xFFF2F2F7,0xFF33333D};
 static String word(String s){String[] a=s.split("/");return a[Fallen.lang==1?0:Fallen.lang==0?1:2];}
 /** {id, nome} de uma categoria */
 static List<String[]> items(String[] c){
  List<String[]> out=new ArrayList<>();
  if(c[0].equals("capa"))return out; // só a capa oficial (Wear "cape")
  if(c[0].equals("pet")){for(int i=0;i<PETS.length;i++)out.add(new String[]{"pet_"+(char)('a'+i),word(PETS[i])});return out;}
  for(int i=0;i<10;i++)out.add(new String[]{c[0]+"_"+(char)('a'+i),word(c[c[0].equals("pet")?3+i:3+i%5])+" "+word(TONES[i])});
  return out;
 }
 static String category(String id){
  for(String[] c:CATS)if(id.startsWith(c[0]+"_")||Arrays.asList(c[2].split(",")).contains(id))return c[0];
  return id;
 }
 /** um item por categoria; chapéu e coroa dividem a cabeça */
 static void toggle(Set<String> worn,String id){
  if(worn.remove(id))return;
  String k=category(id);
  worn.removeIf(x->{String o=category(x);return o.equals(k)||o.equals("chapeu")&&k.equals("coroa")||o.equals("coroa")&&k.equals("chapeu");});
  worn.add(id);
 }

 static void build(List<Shapes.Face> o,Collection<String> on,float t,Shapes.Box[] b,float moving,float petTurn){
  for(String id:on){
   int u=id.indexOf('_');if(u<0||u!=id.length()-2)continue;
   int i=id.charAt(u+1)-'a';if(i<0||i>=(id.startsWith("pet_")?PETS.length:10))continue;
   int s=i%5,c=COLORS[i%10],d=Shapes.shade(c,.55f),g=Shapes.GLOW|c&0xFFFFFF;
   Shapes.Box h=b[0],body=b[1];
   float back=on.contains("backpack")||id.startsWith("arma")&&has(on,"mochila_")?5.6f:has(on,"mochila_")?5.6f:2.6f;
   switch(id.substring(0,u)){
    case "asa"->{int from=o.size();wings(o,body,s,c,d,g,t,back);
     // aumenta largura e altura em volta do ponto onde a asa sai das costas
     float[] at=Wear.at(body,0,-2,back);
     for(int f=from;f<o.size();f++){float[][] q=o.get(f).p,n=new float[q.length][];
      for(int v=0;v<q.length;v++){float x=0,y=0;for(int m=0;m<3;m++){x+=(q[v][m]-at[m])*body.x[m];y+=(q[v][m]-at[m])*body.y[m];}
       n[v]=Shapes.add(Shapes.add(q[v],body.x,x*.5f),body.y,y*.6f);}
      o.set(f,new Shapes.Face(n,o.get(f).color));}}
    case "chapeu"->{switch(s){
     case 0->{p(o,h,0,-4.4f,0,5.6f,.3f,5.6f,d);p(o,h,0,-7.2f,0,3.6f,2.6f,3.6f,c);p(o,h,0,-5.3f,0,3.7f,.6f,3.7f,d);}
     case 1->{p(o,h,0,-5,0,4.4f,1,4.4f,c);p(o,h,0,-4.4f,-5.8f,3.6f,.25f,1.6f,d);p(o,h,0,-6.2f,0,.6f,.3f,.6f,d);}
     case 2->{p(o,h,0,-4.4f,0,6,.3f,6,d);for(int k=0;k<5;k++)p(o,h,0,-5.4f-k*1.5f,k*k*.18f,3.6f-k*.7f,.8f,3.6f-k*.7f,c);p(o,h,0,-5,-3.8f,.8f,.8f,.1f,g);}
     case 3->{p(o,h,0,-4.4f,0,7,.25f,7,c);p(o,h,0,-5.6f,0,3.8f,1,3.8f,c);p(o,h,0,-5,0,3.9f,.35f,3.9f,d);}
     default->{p(o,h,0,-5,0,4.45f,1.1f,4.45f,c);p(o,h,0,-4.2f,0,4.6f,.45f,4.6f,d);p(o,h,0,-6.9f,0,1,1,1,0xFFF2F2F7);}}}
    case "coroa"->{for(int k=0;k<32;k++){double a=k*Math.PI/16;p(o,h,(float)Math.cos(a)*3.9f,-4.45f,(float)Math.sin(a)*3.9f,.45f,.35f,.45f,k%8==4?g:s==3?d:c);}
     for(int k=0;k<12;k++){double a=k*Math.PI/6;float x=(float)Math.cos(a)*3.9f,z=(float)Math.sin(a)*3.9f;
     switch(s){
      case 0->{p(o,h,x,-4.8f,z,1,.7f,1,c);if(k%2==0)p(o,h,x,-6.2f,z,.45f,.8f,.45f,c);else p(o,h,x*1.25f,-4.8f,z*1.25f,.3f,.4f,.3f,0xFFFFFFFF);}
      case 1->{p(o,h,x,-4.6f,z,1,.4f,1,d);p(o,h,x,-5.4f-k%3*.5f,z,.3f,.6f+k%3*.5f,.3f,c);}
      case 2->{if(k%2==0)p(o,h,x,-6+(float)Math.sin(t*2+k)*.4f,z,.55f,1+k%4*.4f,.55f,g);}
      case 3->{p(o,h,x,-4.7f,z,1.1f,.45f,1.1f,k%2==0?c:d);p(o,h,x*1.12f,-5.3f,z*1.12f,.55f,.35f,.55f,c);}
      default->{if(z<1){p(o,h,x,-4.8f,z,1,.35f,1,c);if(x*x<5)p(o,h,x,-5.9f+x*x*.2f,z,.35f,.8f,.35f,g);}}}}}
    case "aureola"->{float y=-7.4f+(float)Math.sin(t*2)*.35f;int n=s==2||s==4?10:48;
     for(int k=0;k<n;k++){double a=k*Math.PI*2/n+t;float x=(float)Math.cos(a)*4.4f,z=(float)Math.sin(a)*4.4f;
      if(s==2)Shapes.spark(o,Wear.at(h,x,y,z),1.1f,g);else if(s==4)p(o,h,x,y+(float)Math.sin(t*3+k)*.5f,z,.55f,.55f,.55f,g);
      else{p(o,h,x,y,z,.45f,.3f,.45f,g);if(s==1)p(o,h,x*.65f,y-1,z*.65f,.4f,.25f,.4f,g);if(s==3&&k%3==0)p(o,h,x*1.4f,y,z*1.4f,.3f,.2f,.3f,g);}}}
    case "chifre"->{for(int side=-1;side<2;side+=2)for(int k=0;k<7;k++){
     switch(s){
      case 0->p(o,h,side*(3+k*.45f),-4.3f-k*.7f,-1,1.1f-k*.13f,.5f,1.1f-k*.13f,k>4?g:c);
      case 1->{double a=k*.75;p(o,h,side*(4.4f+k*.2f),-3+(float)-Math.cos(a)*2,(float)Math.sin(a)*2,1-k*.09f,1-k*.09f,1-k*.09f,k%2==0?c:d);}
      case 2->{if(side>0)p(o,h,0,-4.6f-k*.8f,-3,.9f-k*.11f,.45f,.9f-k*.11f,k%2==0?c:0xFFFFFFFF);}
      case 3->{p(o,h,side*(2.5f+k*.6f),-4.5f-k*.6f,0,.45f,.45f,.45f,c);if(k%2==1)p(o,h,side*(2.5f+k*.6f),-6-k*.6f,0,.3f,1,.3f,d);}
      default->p(o,h,side*(2+k*.25f),-4.5f-k*.7f,(float)Math.sin(t*4+k)*.2f,k==6?.8f:.2f,k==6?.8f:.4f,k==6?.8f:.2f,k==6?g:d);}}}
    case "mascara"->{p(o,h,0,s==3?.8f:2.2f,-4.3f,4.2f,s==3?.6f:1.8f,.2f,s==4?0xFFEDEAE0:s==0?c:d);
     for(int side=-1;side<2;side+=2){p(o,h,side*4.25f,1.6f,0,.2f,.35f,4.2f,d);
      if(s==1)p(o,h,side*2.6f,2.8f,-5,1.1f,1.1f,.6f,c);
      if(s==2)p(o,h,side*1.6f,2.4f,-4.6f,.35f,.9f,.1f,0xFFFFFFFF);
      if(s==3)p(o,h,side*2,-1.6f,-4.4f,1.6f,.3f,.15f,c);
      if(s==4){p(o,h,side*1.6f,1.2f,-4.55f,.8f,.7f,.1f,g);p(o,h,side*.9f,3,-4.55f,.25f,.8f,.1f,c);}}
     if(s==1)p(o,h,0,2,-4.8f,1.2f,1,.5f,c);}
    case "oculos"->{for(int side=-1;side<2;side+=2){p(o,h,side*4.25f,-.4f,-2,.15f,.3f,2.4f,d);
      if(s==0||s==2||s==4){p(o,h,side*2,-.3f,-4.4f,1.4f,s==0?1:.5f,.15f,c);if(s!=0)p(o,h,side*2,-.3f,-4.4f,s==4?.45f:1,s==4?1.6f:1.2f,.15f,c);p(o,h,side*2,-.3f,-4.6f,.55f,.45f,.05f,0xFF15151B);}}
     if(s==1){p(o,h,0,-.3f,-4.5f,4.2f,1,.2f,d);p(o,h,(float)Math.sin(t*3)*3,-.3f,-4.75f,.8f,.6f,.05f,g);}
     else if(s==3){p(o,h,2,-.3f,-4.45f,1.3f,1.2f,.15f,c);p(o,h,0,-1.6f,-4.4f,4.2f,.25f,.1f,d);}
     else p(o,h,0,-.6f,-4.4f,.7f,.2f,.1f,d);}
    case "bandana"->{if(s==4){p(o,body,0,-5.6f,-2.4f,3.6f,.7f,.2f,c);p(o,body,0,-4.4f,-2.5f,2,.6f,.2f,c);p(o,body,0,-3.4f,-2.5f,.8f,.5f,.2f,d);break;}
     float y=s==2?-1.8f:-2.8f;p(o,h,0,y,0,4.35f,s==2?.6f:.9f,4.35f,c);
     if(s==1){p(o,h,0,-4.4f,0,4.4f,.7f,4.4f,c);p(o,h,0,-2.8f,-4.45f,.7f,.6f,.1f,0xFFFFFFFF);}
     if(s==2)p(o,h,0,y,-4.45f,1.8f,.55f,.1f,0xFFB9BCC6);
     if(s==3)for(int side=-1;side<2;side+=2)p(o,h,side*1.4f+2,-4.6f,-3,1.1f,.8f,.5f,c);
     for(int k=0;k<6;k++){p(o,h,1+(float)Math.sin(t*4-k*.6f)*k*.12f,y+k*(.7f-moving*.3f),4.6f+k*(.35f+moving*.5f),.8f,.45f,.2f,k%2==0?c:d);}}
    case "fone"->{for(int k=-5;k<=5;k++)if(s!=3)p(o,h,k*.9f,-4-(float)Math.cos(k*.3f)*.9f,0,.55f,.35f,.8f,d);
     for(int side=-1;side<2;side+=2){p(o,h,side*4.6f,0,0,.5f,s==3?.6f:2,s==3?.6f:1.8f,c);
      if(s==1){p(o,h,side*2.8f,-5.9f,0,1,.6f,.5f,c);p(o,h,side*2.8f,-6.8f,0,.4f,.4f,.4f,g);}
      if(s==2){p(o,h,side*5.2f,0,0,.2f,1.2f,1.2f,g);if(side<0){p(o,h,-4.9f,2.2f,-2.4f,.2f,.2f,2.4f,d);p(o,h,-4,2.2f,-4.8f,.6f,.45f,.45f,c);}}
      if(s==3)p(o,h,side*4.5f,2,0,.15f,1.6f,.15f,0xFFF2F2F7);
      if(s==4){p(o,h,side*4.9f,-4,0,.2f,2.6f,.2f,d);p(o,h,side*4.9f,-6.8f,0,.45f,.45f,.45f,g);}}}
    case "luva"->{if(moving>=.1f)break;
     for(int a=2;a<4;a++){Shapes.Box m=b[a];int side=a==2?1:-1;
      switch(s){
       case 0->{p(o,m,0,3.2f,0,2.4f,.8f,2.4f,0xFFF2F2F7);p(o,m,0,6,-.2f,2.75f,2.1f,2.9f,c);p(o,m,side*2.9f,5.6f,-1.2f,.55f,1.3f,1.3f,c);}
       case 1->{p(o,m,0,4.8f,0,2.35f,1.6f,2.35f,d);for(int k=-1;k<2;k++)p(o,m,k*1.3f,7.6f,-1.6f,.3f,1.5f,.3f,c);}
       case 2->{p(o,m,0,3.6f,0,2.6f,2.2f,2.6f,c);p(o,m,0,2,0,2.8f,.4f,2.8f,d);p(o,m,0,6,0,2.3f,.6f,2.3f,d);p(o,m,0,3.6f,-2.75f,.7f,.7f,.15f,g);}
       case 3->{p(o,m,0,3.6f,0,2.3f,.6f,2.3f,c);p(o,m,0,3.6f,-2.45f,.5f,.4f,.15f,0xFFFFFFFF);}
       default->{p(o,m,0,5,0,2.3f,1.2f,2.3f,d);for(int k=0;k<6;k++){double q=t*4+k*1.05;p(o,m,(float)Math.cos(q)*3.2f,5+(float)Math.sin(t*3+k),(float)Math.sin(q)*3.2f,.35f,.35f,.35f,g);}}}}}
    case "mochila"->{switch(s){
     case 0->{p(o,body,0,-.6f,3.8f,3.2f,4.4f,1.5f,c);p(o,body,0,2,5.6f,2.3f,1.8f,.4f,d);}
     case 1->{for(int side=-1;side<2;side+=2){p(o,body,side*1.8f,-.6f,3.8f,1.3f,4,1.3f,c);p(o,body,side*1.8f,-5,3.8f,.8f,.6f,.8f,d);
       p(o,body,side*1.8f,4.6f+(float)Math.sin(t*14+side)*.4f,3.8f,.7f,1.1f,.7f,Shapes.GLOW|0xFF9A2E);}}
     case 2->{p(o,body,0,0,4.2f,3.6f,3,2,c);p(o,body,0,-3.4f,4.2f,3.7f,.6f,2.1f,d);p(o,body,0,-.8f,6.3f,.6f,.8f,.1f,0xFFE8B33A);}
     case 3->{p(o,body,0,0,3.6f,1.6f,4.6f,1.4f,c);for(int k=-1;k<2;k++){p(o,body,k*.9f,-6,3.6f,.12f,1.6f,.12f,0xFFB98A55);p(o,body,k*.9f,-7.6f,3.6f,.45f,.6f,.12f,0xFFF2F2F7);}}
     default->{p(o,body,0,0,3,3.8f,5,.8f,d);p(o,body,0,0,4.2f,3,4,.8f,c);p(o,body,0,0,5.2f,1.8f,2.4f,.5f,d);}}}
    case "cachecol"->{if(s==4){p(o,body,0,-5.4f,-2.4f,.9f,.6f,.2f,c);for(int k=0;k<6;k++)p(o,body,0,-4.2f+k*1.1f,-2.45f,.55f+k*.08f,.6f,.15f,k%2==0?c:d);break;}
     p(o,body,0,-5.8f,0,4.4f,s==3?1.3f:.9f,2.7f,c);if(s==3){p(o,body,0,-4.6f,0,4.5f,.25f,2.8f,d);break;}
     for(int side=s==1?-1:1;side<2;side+=2)for(int k=0;k<12;k++)p(o,body,side*2.4f+(float)Math.sin(t*4-k*.55f)*k*.09f,-5.4f+k*(.75f-moving*.4f),2.9f+k*(.2f+moving*.6f),1.2f,.45f,.2f,s==2&&k/2%2==0?0xFFF2F2F7:c);}
    case "colar"->{for(int k=-6;k<=6;k++)p(o,body,k*.5f,-1.6f-k*k*.11f,-2.5f,s==3?.42f:.25f,s==3?.42f:.25f,.15f,s==3?c:0xFFD9D9E2);
     switch(s){
      case 0->Shapes.spark(o,Wear.at(body,0,-.2f,-2.9f),1.5f,g);
      case 1->{p(o,body,0,-.3f,-2.75f,.8f,.8f,.2f,g);p(o,body,0,.7f,-2.7f,.4f,.4f,.15f,c);}
      case 2->{p(o,body,0,0,-2.7f,1.3f,1.3f,.15f,c);p(o,body,0,0,-2.9f,.6f,.6f,.1f,d);}
      case 4->{p(o,body,0,.2f,-2.75f,1,.8f,.25f,c);p(o,body,0,-.8f,-2.7f,.55f,.4f,.12f,0xFFD9D9E2);}
      default->{}}}
    case "arma"->{float z=back+(has(on,"capa_")||on.contains("cape")?2.6f:.2f);
     if(s<2)for(int k=-2;k<=2;k++)p(o,body,-6+17*.52f+k*.34f,6.5f-17*.6f+k*.3f,z-.1f,.3f,.3f,.45f,0xFFE8B33A);
     for(int k=0;k<24;k++){float x=-6+k*.52f,y=6.5f-k*.6f;boolean tip=k>18;
      switch(s){
       case 0->p(o,body,x,y,z,.45f,.45f,.4f,k<17?c:k==17?0xFFE8B33A:d);
       case 1->p(o,body,x,y,z,k<14?1:.4f,k<14?1:.4f,.3f,k<14?0xFFD9D9E2:k<16?c:d);
       case 2->p(o,body,x,y,z,tip?1.1f:.3f,tip?1.1f:.3f,.3f,tip?g:d);
       case 3->p(o,body,x,y,z,tip?1.7f:.35f,tip?1:.35f,.35f,tip?c:0xFF7A5232);
       default->{p(o,body,x,y,z,.35f,.35f,.35f,c);if(k==20)for(int side=-1;side<2;side++)p(o,body,x+side*1.3f+1,y+side*1.1f-1,z,.4f,1.3f,.3f,g);}}}}
    case "pet"->pet(o,i,t,petTurn);
    default->{}
   }
  }
 }
 static boolean has(Collection<String> on,String prefix){for(String x:on)if(x.startsWith(prefix))return true;return false;}
 private static void p(List<Shapes.Face> o,Shapes.Box b,float x,float y,float z,float hx,float hy,float hz,int c){
  Wear.block(o,b,x,y,z,hx,hy,hz,c);
 }
 private static void wings(List<Shapes.Face> o,Shapes.Box b,int s,int c,int d,int g,float t,float back){
  float flap=(float)Math.sin(t*3);
  for(int side=-1;side<2;side+=2)for(int j=0;j<15;j++){
   float k=j*8/14f,x=side*(1.5f+k*1.2f),z=back+.4f+k*(.3f+.18f*flap),arch=(float)Math.sin(k/8f*Math.PI);
   p(o,b,x,-4.1f-arch*(s==0?3:2)-(s==3?k*.3f:0),z-.2f,.4f,.18f,.18f,j==14?g:Shapes.shade(c,1.35f));
   switch(s){
    case 0->{p(o,b,x,-3-arch*3,z,.48f,.35f,.3f,d);p(o,b,x,-1.2f-arch*2,z,.4f,j%3==0?2.6f:1.6f,.12f,c);}
    case 1->{p(o,b,x,-3.5f-arch*2,z,.48f,.6f,.35f,c);p(o,b,x,-1+k*.15f-arch,z+.2f,.38f,2+k*.22f,.15f,0xFFF2F2F7);p(o,b,x,2+k*.3f-arch,z+.3f,.4f,1,.1f,c);}
    case 2->{if(j%2==0){p(o,b,x,-2-k*.5f,z,.5f,2.4f,.3f,g);p(o,b,x+side*.7f,1-k*.35f,z,.35f,1.4f,.25f,c);}}
    case 3->{p(o,b,x,-3-k*.45f,z,.48f,.3f,.3f,d);p(o,b,x,-.8f-k*.45f,z,.25f,2.2f-k*.12f,.15f,j%2==0?c:g);}
    default->{float up=(float)Math.sin(k/8f*Math.PI*.9f+.2f);p(o,b,x,-3-up,z,.42f,up*2.6f,.15f,c);p(o,b,x,2+up*.6f,z,.42f,up*1.7f,.15f,d);if(j==9)p(o,b,x,-3.6f,z-.25f,.6f,.6f,.1f,0xFFFFFFFF);}}
  }
 }
 static final String[] PETS={"Gato/Cat/Gato","Cachorro/Dog/Perro","Coelho/Bunny/Conejo","Pássaro/Bird/Pájaro","Slime/Slime/Slime","Dragão/Dragon/Dragón","Robô/Robot/Robot","Pinguim/Penguin/Pingüino","Sapo/Frog/Rana","Raposa/Fox/Zorro",
  "Dinossauro/Dinosaur/Dinosaurio","Tricerátops/Triceratops/Triceratops","Panda/Panda/Panda","Porquinho/Piggy/Cerdito","Axolote/Axolotl/Ajolote","Pato/Duck/Pato","Leão/Lion/León","Unicórnio/Unicorn/Unicornio","Tartaruga/Turtle/Tortuga","Abelha/Bee/Abeja"};
 /** corpo, detalhe */
 static final int[][] FUR={{0xE8913A,0xFFF0DC},{0xA86B3C,0x5C3A22},{0xF4F1F4,0xFF9BB5},{0x3FA7F0,0xFFC02E},{0x6FDC6A,0x3A9E45},{0x8A4FD8,0xFFC857},{0xB9C0CC,0x55E0FF},{0x252A38,0xF5F5F5},{0x55B848,0xD8F29A},{0xF06A22,0xFFF4E6},
  {0x3F9B5A,0xD6E58A},{0x5E8FA8,0xF2E3C2},{0xF5F5F5,0x222228},{0xFF9DB0,0xE0607F},{0xFFB3D1,0xE8457F},{0xFFD93B,0xFF8A1E},{0xE9B04A,0x9A4F1E},{0xFBF7FF,0xC77DFF},{0x6DBB57,0x8A5A32},{0xFFCB2B,0x26222A}};
 private static void pet(List<Shapes.Face> o,int s,float t,float turn){
  float[] m=Shapes.turn(Shapes.v(12,-3,3),0,turn,0);m[1]+=(float)Math.sin(t*2.6f+s)*1.1f;
  int c=0xFF000000|FUR[s][0],d=0xFF000000|FUR[s][1],white=0xFFFFFFFF,black=0xFF15151B;
  float wag=(float)Math.sin(t*7),step=(float)Math.sin(t*6)*.3f;
  boolean two=s==3||s==7||s==10||s==15,none=s==4||s==6||s==19;
  if(s==4){q(o,m,0,.6f,0,2.5f,2,2.3f,c);q(o,m,0,2.6f,0,2.9f,.35f,2.7f,d);}
  else{q(o,m,0,1.3f,.8f,two?1.5f:1.6f,two?1.7f:1.2f,two?1.3f:2,s==12?d:c);q(o,m,0,-1.3f,-1,1.8f,1.5f,1.4f,c);}
  if(!none)for(int x=-1;x<2;x+=2){
   int paw=s==3||s==7||s==15?FUR[s][1]|0xFF000000:s==12?d:Shapes.shade(c,.75f);
   if(two)q(o,m,x*.8f,3.3f+x*step,.4f,.55f,.5f,.8f,paw);
   else for(int z=-1;z<2;z+=2)q(o,m,x*1.1f,2.9f+x*z*step,.8f+z*1.3f,.45f,.6f,.45f,paw);}
  float ey=s==8?-3:-1.5f;
  for(int x=-1;x<2;x+=2){
   q(o,m,x*.8f,ey,-2.5f,.38f,.45f,.1f,s==6?d:black);q(o,m,x*.8f-.15f,ey-.2f,-2.66f,.13f,.15f,.04f,white);
   if(s!=6&&s!=19)q(o,m,x*1.35f,-.55f,-2.45f,.3f,.18f,.06f,0xFFFF8FA8);
   switch(s){
    case 0,9->{q(o,m,x*1.2f,-3.1f,-1,.55f,.5f,.35f,c);q(o,m,x*1.2f,-3.8f,-1,.28f,.25f,.3f,s==9?black:d);}
    case 1->q(o,m,x*2.1f,-1.2f+wag*x*.1f,-.9f,.35f,1.3f,.7f,d);
    case 2->{q(o,m,x*.8f,-4.2f,-.8f,.45f,1.5f,.3f,c);q(o,m,x*.8f,-4.1f,-1.14f,.2f,1.1f,.06f,d);}
    case 3,15,19->q(o,m,x*2.2f,.9f+(float)Math.sin(t*(s==19?20:9))*.5f,.9f,.9f,.2f,1,s==19?0xFFDDF4FF:s==3?Shapes.shade(c,.75f):c);
    case 5->{q(o,m,x*2.9f,-.2f+wag*.7f,1.2f,1.4f,.15f,1.1f,d);q(o,m,x*1,-3.3f,-.6f,.25f,.6f,.25f,d);}
    case 7->q(o,m,x*1.8f,1.2f+step,.6f,.3f,1.2f,.7f,c);
    case 8->q(o,m,x*.8f,-3,-1.7f,.7f,.7f,.7f,c);
    case 10->q(o,m,x*1.6f,.9f,-.7f,.3f,.3f,.7f,c);
    case 11->q(o,m,x*1.1f,-3.4f,-1.9f,.22f,.9f,.22f,d);
    case 12->{q(o,m,x*1.4f,-3,-.8f,.6f,.55f,.35f,d);q(o,m,x*.8f,-1.45f,-2.44f,.6f,.7f,.04f,d);}
    case 13,17->q(o,m,x*1.2f,-3.1f,-1,.5f,.5f,.3f,s==17?c:d);
    case 14->{for(int k=-1;k<2;k++)q(o,m,x*(2.3f+(k==0?.4f:0)),-1.6f+k*.9f,-.8f,.6f,.22f,.22f,d);}
    default->{}}
  }
  switch(s){
   case 0->{q(o,m,0,-.6f,-2.5f,.6f,.35f,.15f,d);q(o,m,wag*.5f,0,3.2f,.3f,1.5f,.3f,c);}
   case 1->{q(o,m,0,-.6f,-2.7f,.9f,.6f,.4f,0xFFE8CBA0);q(o,m,0,-1,-3.15f,.35f,.25f,.12f,black);q(o,m,0,.1f,-2.75f,.3f,.35f,.08f,0xFFFF6F8B);q(o,m,wag*.7f,.2f,3.2f,.3f,.9f,.3f,d);}
   case 2->q(o,m,0,1,3.1f,.7f,.7f,.5f,white);
   case 3,7,15->{q(o,m,0,-.7f,-2.8f,s==15?1:.55f,.3f,.55f,d);if(s==7)q(o,m,0,1.4f,-.55f,1,1.3f,.08f,d);}
   case 5,10->{for(int k=0;k<4;k++)q(o,m,wag*k*.2f,1.5f+k*.3f,3+k*.9f,.8f-k*.16f,.8f-k*.16f,.5f,c);
     q(o,m,0,-.6f,-2.8f,1.2f,.6f,.6f,c);q(o,m,0,1.5f,-.55f,1,1.2f,.1f,d);
     for(int k=0;k<3;k++)q(o,m,0,-.4f+k*.1f,1+k*.8f,.2f,.35f,.3f,d);}
   case 6->{q(o,m,0,-3.2f,-1,.15f,.5f,.15f,black);q(o,m,0,-3.9f,-1,.4f,.4f,.4f,d);q(o,m,0,1,-1.25f,.7f,.5f,.08f,d);}
   case 8->q(o,m,0,-.5f,-2.45f,1.2f,.12f,.05f,black);
   case 9,16->{q(o,m,0,-.6f,-2.6f,.9f,.5f,.3f,s==9?d:0xFFF6DCA8);q(o,m,0,-.95f,-2.95f,.3f,.2f,.1f,black);q(o,m,wag*.5f,.9f,3.6f,.6f,.6f,1,c);q(o,m,wag*.5f,.9f,4.9f,.5f,.5f,.4f,d);
     if(s==16){q(o,m,0,-1.3f,-.4f,2.5f,2.2f,.5f,d);}}
   case 11->{q(o,m,0,-2.2f,.3f,2.4f,1.8f,.3f,d);q(o,m,0,-1.4f,-2.7f,.2f,.5f,.3f,d);}
   case 13->{q(o,m,0,-.7f,-2.65f,.8f,.55f,.3f,d);q(o,m,wag*.3f,.8f,3,.2f,.2f,.3f,d);}
   case 17->{for(int k=0;k<4;k++)q(o,m,0,-3.1f-k*.6f,-1.6f,.35f-k*.07f,.35f,.35f-k*.07f,0xFFFFD45C);for(int k=0;k<5;k++)q(o,m,wag*k*.1f,-2.6f+k*.9f,.6f+k*.6f,.4f,.6f,.4f,k%2==0?d:0xFFFF9BD0);}
   case 18->{q(o,m,0,.3f,1.1f,2.3f,.9f,2.1f,d);q(o,m,0,-.8f,1.1f,1.6f,.4f,1.4f,Shapes.shade(d,1.2f));}
   case 19->{for(int k=0;k<2;k++)q(o,m,0,1.3f,.2f+k*1.3f,1.9f,1.5f,.35f,0xFF26222A);q(o,m,0,1.3f,3.1f,.25f,.25f,.4f,black);}
   default->{}
  }
 }
 private static void q(List<Shapes.Face> o,float[] m,float x,float y,float z,float hx,float hy,float hz,int c){Wear.block(o,new Shapes.Box(m,Shapes.X,Shapes.Y,Shapes.Z,Shapes.v(0,0,0)),x,y,z,hx,hy,hz,c);}
}
