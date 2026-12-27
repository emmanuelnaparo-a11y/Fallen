package gg.fallen;
import static gg.fallen.Fallen.*;
import static gg.fallen.ClickGui.*;
import java.util.*;

/** guarda-roupa em abas: prévia 3D à esquerda, miniaturas à direita (sem asas) */
final class Wardrobe {
 static final String[] TABS={"Espadas 3D|3D Swords|Espadas 3D","Capas|Capes|Capas","Cosméticos|Cosmetics|Cosméticos","Pets|Pets|Mascotas","Emotes|Emotes|Gestos","Céus|Skies|Cielos","Visuais|Outfits|Atuendos","Andar|Walk|Caminar"};
 /** emote esperando um lugar na roda; -1 = nenhum */
 static int picking=-1;static String cat2="asa";private static String hoverArm;
 static final String[] TAB_ART={"cat3","wardrobe","pet_estrela","jogadores_online","cat8","color_saturation","armadura","auto_andar"};
 private static long swapped;private static int dir=1;
 static final String[][] PACKS={{"Pack Sombrio","visor","scarf","mask","katana","ghost"},{"Pack Realeza","hat","cape","chain","pet"},{"Pack Abissal","horns","halo","cape","ghost"}};
 static int tab=0;private static float tabAt=0;static float yaw=.45f;private static boolean turning;private static int lastX;
 private static final int PW=112;

 static void draw(Fallen.Gfx g,int x0,int top,int bot,int area,float dt,long time,boolean only){
  int y=top;
  if(!only){
   int n=TABS.length;float tk=ClickGui.snap(.7f);int[] at=new int[n],tw=new int[n];int sum=0;
   for(int i=0;i<n;i++){tw[i]=Math.round(width(loc(TABS[i]))*tk)+19;sum+=tw[i];}
   // se não couber com folga, as abas perdem o desenho
   boolean icons=sum+(n-1)*3<=area;if(!icons){sum=0;for(int i=0;i<n;i++){tw[i]-=10;sum+=tw[i];}}
   int gap=Math.max(1,Math.min(5,(area-sum)/(n-1))),x=x0;
   for(int i=0;i<n;i++){at[i]=x;x+=tw[i]+gap;}
   for(int i=0;i<n;i++){boolean o=hot(at[i],y,tw[i],16);glass(g,at[i],y,tw[i],16,o?0x70000000:0x40000000,0x1CFFFFFF,7);}
   tabAt=approach(tabAt,tab,ClickGui.dtv*.8f);
   int a=Math.min(n-2,(int)tabAt);float f=Math.max(0,Math.min(1,tabAt-a));
   round(g,at[a]+Math.round((at[a+1]-at[a])*f),y,tw[a]+Math.round((tw[a+1]-tw[a])*f),16,acc(),7);
   for(int i=0;i<n;i++){boolean sel=i==tab,o=hot(at[i],y,tw[i],16);
    int col=sel?onSel():o?solid(4):solid(5);
    if(icons)g.tint("ui/m/"+TAB_ART[i],at[i]+5,y+4,8,8,col);
    g.push(at[i]+(icons?15:5),y+Math.round(8-4*tk),tk);g.text(loc(TABS[i]),0,0,col);g.pop();
    if(o&&click&&!sel){dir=i>tab?1:-1;tab=i;picking=-1;swapped=time;scroll=0;scrollPx=0;click=false;}}
   y+=22;
   float e=ease(swapped,0,260);if(e<1)g=layer(g,e,Math.round(18*dir*(1-e)),0);
  }
  int now=only?4:tab,gx=x0+PW+6,gw=area-PW-6,hover=-1;
  String extra=null;
  // conteúdo
  if(now==0)weapons(g,gx,y,bot,gw);
  else if(now==1||now==2||now==3){
   int gy=y;String k=now==1?"capa":"pet";
   if(now==1){
    gy=chips(g,gx,gy,gw,new String[]{CapePhoto.busy?"...":"Foto na capa","Padrão",Online.hidden()?"Fotos dos outros: não":"Fotos dos outros: sim","Denunciar (copia o Discord)"},n->{if(n==0)CapePhoto.choose();else if(n==1)CapePhoto.remove();else if(n==2)Online.toggleHidden();else net.minecraft.client.MinecraftClient.getInstance().keyboard.setClipboard("https://discord.gg/gKCuTuwNNN");});
   }else if(now==2){
    String[] names=new String[PACKS.length];for(int n=0;n<names.length;n++)names[n]=PACKS[n][0];
    gy=chips(g,gx,gy,gw,names,n->{List<String> p=Arrays.asList(PACKS[n]).subList(1,PACKS[n].length);boolean had=Cosmetics.worn.size()==p.size()&&Cosmetics.worn.containsAll(p);
     Cosmetics.worn.clear();if(!had)Cosmetics.worn.addAll(p);});
    // categorias em duas linhas (capas e pets têm aba própria)
    List<String[]> cs=new ArrayList<>();for(String[] c:Closet.CATS)if(!c[0].equals("capa")&&!c[0].equals("pet"))cs.add(c);
    for(int row=0;row<2;row++){String[] labels=new String[7];for(int n=0;n<7;n++)labels[n]=Closet.word(cs.get(row*7+n)[1]);
     int first=row*7;
     for(int n=0;n<7;n++){int bw=(gw+4)/7,bx=gx+n*bw;boolean sel=cs.get(first+n)[0].equals(cat2),o=hot(bx,gy,bw-4,14);
      round(g,bx,gy,bw-4,14,sel?acc(110):veil(o?2:1),7);center(g,labels[n],bx,gy+4,bw-4,sel||o?solid(4):solid(5),.7f);
      if(o&&click){click=false;cat2=cs.get(first+n)[0];scroll=0;scrollPx=0;}}
     gy+=17;}
    k=cat2;
   }
   List<String[]> l=new ArrayList<>();
   if(now==1)l.add(new String[]{"",loc("Sem capa|No cape|Sin capa")});
   for(String[] c:Closet.CATS)if(c[0].equals(k)){
    for(String[] w:Wear.LIST)if(Arrays.asList(c[2].split(",")).contains(w[0]))l.add(new String[]{w[0],w[lang==1?1:lang==0?2:3]});
    l.addAll(Closet.items(c));}
   extra=cosmeticGrid(g,l,gx,gy,bot,gw,dt,time);
  }else if(now==4){
   int gy=chips(g,gx,y,gw,new String[]{Emotes.walk?"Andar no emote: sim":"Andar no emote: não",FlagPhoto.busy?"...":"Foto da bandeira","Bandeira padrão"},
    i->{if(i==0)Emotes.walk=!Emotes.walk;else if(i==1)FlagPhoto.choose();else FlagPhoto.remove();});
   if(picking<0)hover=emoteGrid(g,gx,gy,bot,gw,dt,time);else picker(g,gx,gy,bot,gw);
  }else{g.text("Em breve",gx+4,y+6,solid(4));}
  // prévia: arrastar gira o boneco
  int ph=bot-y-(now==0?0:20);
  glass(g,x0,y,PW,bot-y,0x38000000,0x14FFFFFF,9);
  if(now==0){weaponPreview(g,x0,y,bot);return;}
  if(click&&hot(x0,y,PW,ph)){turning=true;lastX=mx;click=false;}
  if(!down)turning=false;
  if(turning){yaw+=(mx-lastX)*.04f;lastX=mx;}
  float t=(time%600000)/1000f;
  int em=picking>=0?picking:hover>=0?hover:Emotes.current;
  if(now!=4)em=-1;
  Collection<String> wear=extra!=null&&!extra.isEmpty()?with(extra):Cosmetics.worn;
  Preview.draw(g,x0,y+2,PW,ph-4,yaw,Preview.pose(em,t),em>=0?List.of():wear,em,t,1,y,bot);
  if(now!=4&&!Cosmetics.worn.isEmpty()&&button(g,loc("× Desequipar|× Unequip|× Quitar"),x0+6,bot-19,PW-12,15,false))Cosmetics.worn.clear();
  else if(now==4&&em>=0)center(g,Emotes.NAMES[em][lang==1?0:lang==0?1:2],x0,bot-13,PW,solid(4),.75f);
 }
 private static Collection<String> with(String id){Set<String> s=new LinkedHashSet<>(Cosmetics.worn);if(!s.contains(id))Closet.toggle(s,id);return s;}

 interface Pick{void run(int i);}
 private static int chips(Fallen.Gfx g,int x,int y,int w,String[] names,Pick pick){
  int bw=(w+4)/names.length;
  for(int i=0;i<names.length;i++){boolean o=hot(x+i*bw,y,bw-4,14);
   glass(g,x+i*bw,y,bw-4,14,o?0x70000000:0x40000000,0x1CFFFFFF,7);center(g,names[i],x+i*bw,y+4,bw-4,o?solid(4):solid(5),.75f);
   if(o&&click){click=false;pick.run(i);}}
  return y+18;
 }
 /** rolagem da grade; devolve o deslocamento em pixels */
 private static int roll(int total,int top,int bot,float dt){
  int max=Math.max(0,total-(bot-top));
  scroll=Math.min(scroll,(max+23)/24);scrollPx=approach(scrollPx,Math.min(scroll*24,max),dt);
  return Math.round(scrollPx);
 }
 private static final int TH=72;
 private static boolean tile(Fallen.Gfx v,int x,int y,int w,int top,int bot,String name,boolean sel){
  boolean o=my>=top&&my<bot&&hot(x,y,w,TH);
  glass(v,x,y,w,TH,sel?acc(0x30):o?0x60000000:0x40000000,sel?acc():o?0x40FFFFFF:0x14FFFFFF,7);
  // nome comprido vira duas linhas em vez de encolher
  float k=ClickGui.snap(.75f);var lines=ClickGui.wrap(name,Math.round((w-4)/k));
  for(int i=0;i<lines.size();i++)center(v,lines.get(i),x,y+TH-(lines.size()==1?11:18)+i*9+(k>.8f?0:1),w,sel?solid(4):solid(5),.75f);
  return o;
 }
 /** devolve o id do cosmético embaixo do mouse, para a prévia */
 private static String cosmeticGrid(Fallen.Gfx g,List<String[]> l,int x,int y,int bot,int w,float dt,long time){
  int cols=Math.max(2,(w+4)/70),tw=(w-(cols-1)*4)/cols,off=roll((l.size()+cols-1)/cols*(TH+4)-4,y,bot,dt);
  Fallen.Gfx v=clip(g,y,bot);String hover=null;float t=(time%600000)/1000f;
  for(int i=0;i<l.size();i++){
   int cx=x+i%cols*(tw+4),cy=y+i/cols*(TH+4)-off;if(cy>=bot||cy+TH<=y)continue;
   String id=l.get(i)[0];boolean sel=id.isEmpty()?Cosmetics.worn.stream().noneMatch(q->Closet.category(q).equals("capa")):Cosmetics.worn.contains(id);
   boolean o=tile(v,cx,cy,tw,y,bot,l.get(i)[1],sel);
   boolean behind=id.matches("cachecol_[abcfgh]")||id.startsWith("asa_")||List.of("capa","mochila","arma").contains(Closet.category(id));
   Preview.draw(g,cx+4,cy+2,tw-8,TH-20,behind?2.6f:.45f,Preview.IDLE,id.isEmpty()?List.of():List.of(id),-1,t,4,y,bot);
   if(sel&&!id.isEmpty())badge(v,loc("Ativo|On|Activo"),cx,cy,tw);
   if(o){hover=id;
    if(click){click=false;if(id.isEmpty())Cosmetics.worn.removeIf(q->Closet.category(q).equals("capa"));else Closet.toggle(Cosmetics.worn,id);}}
  }
  return hover;
 }
 private static int emoteGrid(Fallen.Gfx g,int x,int y,int bot,int w,float dt,long time){
  int cols=Math.max(2,(w+4)/70),tw=(w-(cols-1)*4)/cols,n=Emotes.NAMES.length,l=lang==1?0:lang==0?1:2;
  int off=roll((n+cols-1)/cols*(TH+4)-4,y,bot,dt),hover=-1;Fallen.Gfx v=clip(g,y,bot);float t=(time%600000)/1000f;
  for(int i=0;i<n;i++){
   int cx=x+i%cols*(tw+4),cy=y+i/cols*(TH+4)-off;if(cy>=bot||cy+TH<=y)continue;
   boolean o=tile(v,cx,cy,tw,y,bot,Emotes.NAMES[i][l],Emotes.slotOf(i)>=0);
   // só a miniatura com o mouse se mexe; as outras ficam numa pose parada
   Preview.draw(g,cx+4,cy+2,tw-8,TH-20,.45f,Preview.pose(i,o?t:1.3f),List.of(),-1,1.3f,4,y,bot);
   int s=Emotes.slotOf(i);if(s>=0)badge(v,loc("Roda |Wheel |Rueda ")+(s+1),cx,cy,tw);
   // clicar coloca na roda (escolhendo o lugar); clicar de novo tira
   if(o){hover=i;if(click){click=false;if(s>=0)Emotes.wheel[s]=-1;else picking=i;}}
  }
  return hover;
 }
 private static void badge(Fallen.Gfx v,String s,int x,int y,int w){center(v,s,x,y+3,w,acc(),.7f);}
 private static void picker(Fallen.Gfx g,int x,int y,int bot,int w){
  int cx=x+w/2,cy=(y+bot)/2,r=Math.max(52,Math.min((bot-y)/2-12,w/2-36));
  center(g,loc("Onde na roda?|Which slot?|¿En qué lugar?"),cx-32,cy-14,64,solid(4),.7f);
  boolean no=button(g,loc("Cancelar|Cancel|Cancelar"),cx-26,cy,52,14,false);
  int i=Fallen.ring(g,cx,cy,r,60,mx,my);
  if(no){picking=-1;click=false;}
  else if(click&&i>=0){Emotes.put(i,picking);picking=-1;click=false;}
 }
 // ---- armas e ferramentas: qualquer modelo em qualquer ferramenta ----
 static final String[] TOOLS={"Espada","Picareta","Machado","Pá","Enxada"};
 static int kind=1;static String pick;static boolean pending;
 private static void weapons(Fallen.Gfx g,int x,int y,int bot,int w){
  armas();
  String[] names={"Todas","Espadas","Picaretas","Machados"};int bw=(w+4)/names.length;
  for(int i=0;i<names.length;i++){boolean o=hot(x+i*bw,y,bw-4,14),sel=kind==i;
   round(g,x+i*bw,y,bw-4,14,sel?acc(90):veil(o?2:1),7);center(g,names[i],x+i*bw,y+4,bw-4,sel||o?solid(4):solid(5),.75f);
   if(o&&click){kind=i;scroll=0;scrollPx=0;click=false;}}
  y+=18;
  List<String[]> l=new ArrayList<>();for(String[] a:ARMAS)if(kind==0||a[0].equals(TIPOS[kind-1]))l.add(a);
  int cols=Math.max(2,(w+4)/70),tw=(w-(cols-1)*4)/cols;
  hoverArm=null;
  int off=roll((l.size()+cols-1)/cols*(TH+4)-4,y,bot,ClickGui.dtv);Fallen.Gfx v=clip(g,y,bot);
  for(int i=0;i<l.size();i++){String[] a=l.get(i);
   int cx=x+i%cols*(tw+4),cy=y+i/cols*(TH+4)-off;
   // imagem não dá para cortar ao meio: só desenha a linha quando a arma cabe inteira
   if(cy+50>bot||cy+4<y)continue;
   boolean o=tile(v,cx,cy,tw,y,bot,a[2],Arrays.asList(used).contains(a[1]));
   v.image("guarda/"+a[1]+"_0",cx+(tw-46)/2,cy+4,46,46);
   if(Arrays.asList(used).contains(a[1]))badge(v,loc("Ativo|On|Activo"),cx,cy,tw);
   if(o){hoverArm=a[1];if(click){click=false;pick=a[1];pending=true;
     if(Arrays.asList(used).contains(a[1])){for(int k=0;k<used.length;k++)if(a[1].equals(used[k]))used[k]=null;}
     else used[Math.max(0,Arrays.asList(TIPOS).indexOf(a[0]))]=a[1];}}
  }
 // barra mostra que a lista continua
  int tall=(l.size()+cols-1)/cols*(TH+4)-4,view=bot-y;
  if(tall>view){int h=Math.max(12,view*view/tall);round(g,x+w+2,y,3,view,veil(1),1);round(g,x+w+2,y+Math.round((view-h)*Math.min(1,off/(float)(tall-view))),3,h,acc(),1);}
 }
 private static void weaponPreview(Fallen.Gfx g,int x,int y,int bot){
  String show=hoverArm!=null?hoverArm:pick;
  if(show!=null){
   light(g,x+4,y+4,PW-8,PW-8,acc(70));
   g.image("guarda/"+show+"_"+(int)(now()/160%8),x+10,y+6,PW-20,PW-20);
   for(String[] a:ARMAS)if(a[1].equals(show))center(g,a[2],x,y+PW-10,PW,solid(4),.75f);
  }else center(g,"Escolha um item",x,y+40,PW,solid(5),.75f);
  // cinco botões: em quais ferramentas o modelo escolhido aparece
  int by=bot-78,hw=(PW-14)/2;
  center(g,"Usar em",x,by-9,PW,solid(5),.7f);
  for(int i=0;i<TOOLS.length;i++){
   int bx=x+5+(i%2)*(hw+4),yy=by+i/2*18,cw=i==4?PW-10:hw;boolean on=pick!=null&&pick.equals(used[i]),o=hot(bx,yy,cw,15);
   round(g,bx,yy,cw,15,on?acc():veil(o?2:1),8);center(g,TOOLS[i],bx,yy+5,cw,on?onAcc():o?solid(4):solid(5),.7f);
   if(o&&click&&pick!=null){click=false;used[i]=on?null:pick;pending=true;}
  }
  boolean any=false;for(String u:used)any|=u!=null;
  int ay=bot-19;
  if(pending){if(button(g,"Aplicar",x+5,ay,PW-10,15,true)){pending=false;equip();}}
  else if(any&&button(g,"Tirar tudo",x+5,ay,PW-10,15,false)){Arrays.fill(used,null);pending=true;}
 }
}
