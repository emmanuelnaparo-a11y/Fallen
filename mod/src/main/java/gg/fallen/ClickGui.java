package gg.fallen;
import static gg.fallen.Fallen.*;
import java.util.*;

/** ClickGUI: barra lateral, favoritos, ajustes dentro do card, janela móvel com escala e temas.
    Só usa os desenhos de Fallen.Gfx, então é igual em todas as versões. */
final class ClickGui {
 // ---- salvo no perfil ----
 static int theme,alpha=97,scale=100,winW=700,winH=440; static float winX=.5f,winY=.5f;
 static final Set<String> favs=new LinkedHashSet<>();
 static void reset(){theme=0;alpha=97;scale=100;winW=700;winH=440;winX=winY=.5f;favs.clear();Mods.itemMask=3;Emotes.walk=true;Emotes.resetWheel();Cosmetics.worn.clear();}
 static void write(List<String> out){
  out.add("@walk;"+(Emotes.walk?1:0));out.add("@cos;"+String.join(",",Cosmetics.worn));
  out.add("@items;"+Mods.itemMask);
  out.add("@roda;"+Emotes.wheelText());
  out.add("@gui;"+theme+";"+alpha+";"+scale+";"+winW+";"+winH+";"+winX+";"+winY);
  for(String s:favs)out.add("@fav;"+s);
 }
 static boolean read(String[] a){
  if(a[0].equals("@cos")){if(a.length>1)for(String x:a[1].split(","))Cosmetics.worn.add(x);return true;}
  if(a[0].equals("@walk")){Emotes.walk=a[1].equals("1");return true;}
  if(a[0].equals("@roda")){Emotes.readWheel(a[1]);return true;}
  if(a[0].equals("@items")){Mods.itemMask=Integer.parseInt(a[1]);return true;}
  if(a[0].equals("@fav")){favs.add(a[1]);return true;}
  if(!a[0].equals("@gui"))return false;
  theme=range(Integer.parseInt(a[1]),0,3);alpha=range(Integer.parseInt(a[2]),40,100);scale=range(Integer.parseInt(a[3]),70,140);
  winW=range(Integer.parseInt(a[4]),640,900);winH=range(Integer.parseInt(a[5]),400,600);
  winX=clamp(Float.parseFloat(a[6]));winY=clamp(Float.parseFloat(a[7]));return true;
 }
 static int range(int v,int a,int b){return Math.max(a,Math.min(b,v));}

 // ---- temas: fundo, lateral, card, card com mouse, texto, texto fraco, trilho ----
 static final int[][] THEMES={
  {0x0A0A0D,0x101014,0x15151B,0x1D1D25,0xF5F3F4,0x80808C,0x2C2C34},
  {0xF1F1F4,0xE5E5EA,0xFFFFFF,0xF7F7FA,0x141418,0x6C6C78,0xCFCFD8},
  {0x130E20,0x1A132C,0x221939,0x2D214B,0xF4F0FF,0x9A8FBA,0x3B2E5E},
  {0x150A0C,0x1F0E11,0x291317,0x36191F,0xFFF1F2,0xB58C92,0x4A2329}};
 /** cor do destaque que acompanha cada tema */
 static final int[] THEME_COLOR={4,0,2,1};
 static int solid(int i){return 0xFF000000|THEMES[theme][i];}
 static int bg(int i){return Math.round(alpha*2.55f)<<24|THEMES[theme][i];}
 /** branco sobre tema branco sumiria: vira preto */
 static boolean bow(){return rainbow&&color==5;}
 static int acc(){int c=COLORS[color];return theme==1&&!bow()&&lum(c)>1900?INK:c;}
 static int acc(int a){return acc()&0xFFFFFF|a<<24;}
 static int lum(int c){return (c>>16&255)*3+(c>>8&255)*6+(c&255);}
 static int onAcc(){return bow()||lum(acc())>1400?INK:WHITE;}

 // ---- categorias e ícones 9x9 ----
 static final String[] CATS={"Todos|All|Todos","HUD|HUD|HUD","PvP|PvP|PvP","Mundo|World|Mundo","Utilidades|Utility|Utilidades","Guarda-roupa|Wardrobe|Vestuario","Emotes|Emotes|Gestos","Amigos|Friends|Amigos","Perfis|Profiles|Perfiles","Tema|Theme|Tema"};
 /** texto "português|inglês|espanhol" no idioma do jogo */
 static String loc(String s){return s.split("\\|")[lang==1?0:lang==0?1:2];}
 static final String[] CAT_ART={"cat0","cat2","cat3","cat7","cat4","wardrobe","cat8","jogadores_online","usuario","color_saturation"};
 static final int WARDROBE=5,EMOTES=6,FRIENDS=7,PROFILES=8,THEME=9;
 static boolean favOnly;
 /** categorias internas dos módulos que cada item da barra mostra */
 static boolean inCat(String c){return switch(cat){
  case 0->true;case 1->c.equals("HUD");case 2->c.equals("PvP");case 3->c.equals("Visual");
  case 4->c.equals("Jogo")||c.equals("Otimização")||c.equals("FPS");default->false;};}
 static final String[][] ICON={
  {"####.####","####.####","####.####","####.####",".........","####.####","####.####","####.####","####.####"},
  {".........","........#",".......##","......##.","#....##..","##..##...",".####....","..##.....","........."},
  {"#########","#.......#","#.......#","#.......#","#.......#","#########","....#....","..#####..","........."},
  {"......###",".....####","....###..","#..###...",".####....","..##.....",".####....","##..#....","#........"},
  {".........",".#######.","##.###.##","#...#.#.#","##.###.##","#########","###...###","##.....##","........."},
  {"....#....","..##.##..","##.....##","#.##.##.#","#...#...#","#...#...#","##..#..##","..##.##..","....#...."},
  {".....##..","....##...","...##....","..######.","....##...","...##....","..##.....",".##......","........."},
  {".........",".........","..#####..",".#..#..#.","#..###..#",".#..#..#.","..#####..",".........","........."},
  {"....##...","....##...",".#..#....","..####.#.","....#.#..","....#....","...#.#...","..#...#..",".##....#."},
  {".........","#...#...#","##.###.##","#########","#########",".#######.",".#######.",".........","........."}};
 static final String[] STAR={"....#....","....#....","...###...","#########",".#######.","..#####..","..##.##..",".##...##.","........."};
 static void icon(Gfx g,String[] m,int x,int y,int c){
  for(int j=0;j<m.length;j++)for(int i=0,n=m[j].length();i<n;i++)if(m[j].charAt(i)=='#'){
   int k=i;while(k<n&&m[j].charAt(k)=='#')k++;g.rect(x+i,y+j,k-i,1,c);i=k-1;}
 }

 // ---- estado da janela ----
 static final Set<String> open=new HashSet<>();
 static final Map<String,Float> expand=new HashMap<>();
 static float scrollPx,catY;
 /** pixels da tela por unidade da janela: inteiro, para a fonte e os cantos não entortarem */
 static float px=2; static boolean moving,sizing; static int grabX,grabY,fixX,fixY;
 static String tipName,sliding; static long tipAt;
 // ---- animações ----
 static final int DOCK=0,SIDE=58,CH=43,GAP=6;
 static long closing,swapAt; static float dtv; static int swapDir; static String lastQuery="";
 static final Map<String,Long> pops=new HashMap<>();
 static final Map<String,Float> fx=new HashMap<>();
 static final Map<String,String> SLUG=new HashMap<>();
 /** cada módulo tem o seu desenho em textures/ui/m */
 static String art(String n){return "ui/m/"+SLUG.computeIfAbsent(n,k->java.text.Normalizer.normalize(k,java.text.Normalizer.Form.NFD)
  .replaceAll("[^\\x00-\\x7F]","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_").replaceAll("^_|_$",""));}
 /** chega ao destino aos poucos, um valor por chave */
 static float soft(String key,boolean to){float v=approach(fx.getOrDefault(key,0f),to?1:0,dtv);fx.put(key,v);return v;}
 /** saída com um leve salto */
 static float back(long since,int delay,int dur){float t=Math.max(0,Math.min(1,(now()-since-delay)/(float)dur))-1;return 1+t*t*(2.7f*t+1.7f);}
 /** 0 -> 1 -> 0 logo depois de um clique */
 static float bump(String key){Long at=pops.get(key);if(at==null)return 0;float t=(now()-at)/320f;return t>=1?0:(float)Math.sin(Math.PI*t);}
 /** começa a fechar; a tela só sai quando a animação termina */
 static void close(){if(closing==0){closing=now();moving=sizing=false;sliding=null;}}
 // entrada do quadro, já em coordenadas da janela
 static int mx,my; static boolean click,rclick,down;
 static void intro(){closing=swapAt=0;swapDir=0;lastQuery="";pops.clear();fx.clear();moving=sizing=favOnly=false;sliding=tipName=null;scrollPx=0;catY=cat;Mods.cache=null;Mods.edit.clear();Wardrobe.picking=-1;}

 static boolean textual(String cat,String n){
  return cat.equals("HUD")||cat.equals("PvP")&&!n.equals("Freelook")&&!n.equals("Pop Tweaks")&&!n.equals("Hit Sound")&&!n.startsWith("Target");
 }
 /** altura dos ajustes dentro do card; 0 = módulo sem ajustes */
 static int body(String cat,String n){return Mods.ADJ.containsKey(n)?18:switch(n){
  case "Contador de itens"->8*14+22;
  case "Mira personalizada"->3*18+2*16+32+22;
  case "Target Ring"->2*16+18+100+22;
  case "HITBOX"->18+100+22;
  case "Pop Tweaks","Low Fire","Low Shield","Aviso de armadura"->18+22;
  case "Cor de dano"->16+18+22;
  case "Hit Sound"->2*16+3*18+16+22;
  case "Viewmodel"->7*18+22;
  case "Color Saturation"->2*18+22;
  default->textual(cat,n)?18+30+22:0;};
 }
 static String explain(String n,String info){return switch(n){
  case "Mira personalizada"->"Troca a mira do jogo";
  case "Target Ring"->"Anel em volta do alvo";
  case "HITBOX"->"Caixa em volta de jogadores e criaturas";
  case "Pop Tweaks"->"Diminui a animação do totem na tela";
  case "Viewmodel"->"Posição, tamanho e giro das mãos";
  case "Color Saturation"->"Ajusta a saturação e o contraste";
  default->info;};
 }
 static String fit(String s,int w){
  s=tr(s);var t=mc().textRenderer;
  return t.getWidth(s)<=w?s:t.trimToWidth(s,w-t.getWidth(".."))+"..";
 }
 /** quebra em até duas linhas; só corta o que não couber nem assim */
 static List<String> wrap(String s,int w){
  s=tr(s);var t=mc().textRenderer;List<String> out=new ArrayList<>();
  if(t.getWidth(s)<=w){out.add(s);return out;}
  String a="",b="";
  for(String word:s.split(" ")){String next=a.isEmpty()?word:a+" "+word;
   if(b.isEmpty()&&t.getWidth(next)<=w)a=next;else b=b.isEmpty()?word:b+" "+word;}
  if(!a.isEmpty())out.add(a);
  if(!b.isEmpty())out.add(t.getWidth(b)<=w?b:t.trimToWidth(b,w-t.getWidth(".."))+"..");
  return out;
 }
 /** corta o desenho fora da lista (sem depender do recorte de cada versão) */
 static Gfx clip(Gfx g,int top,int bot){return new Gfx(){
  int py;float ps=1;
  public void rect(int x,int y,int w,int h,int c){int a=Math.max(y,top),b=Math.min(y+h,bot);if(b>a)g.rect(x,a,w,b-a,c);}
  public void text(String s,int x,int y,int c){int a=py+Math.round(y*ps);if(a>=top-1&&a+Math.round(8*ps)<=bot+1)g.text(s,x,y,c);}
  public void image(String n,int x,int y,int w,int h){if(y>=top&&y+h<=bot)g.image(n,x,y,w,h);}
  public void tint(String n,int x,int y,int w,int h,int c){
   if(y>=top&&y+h<=bot)g.tint(n,x,y,w,h,c);else if(n.startsWith("ui/m/")){
    // ícone de card cortado pela borda: encolhe para caber na parte visível
    int a=Math.max(y,top),s=Math.min(y+h,bot)-a;if(s>=4)g.tint(n,x+(w-s)/2,a,s,s,c);
   }else if(n.startsWith("ui/c_")){
    boolean up=n.charAt(5)=='t',lf=n.endsWith("l");int k=Math.max(1,Math.round(px)),R=h*k;
    g.push(0,0,1f/k);
    for(int j=Math.max(0,(top-y)*k);j<Math.min(R,(bot-y)*k);j++){
     float dy=up?R-j-.5f:j+.5f,d=(float)Math.sqrt(Math.max(0,(float)R*R-dy*dy))*w/h;
     int full=(int)d,edge=Math.round((c>>>24)*(d-full)),yy=y*k+j,cx=lf?(x+w)*k:x*k;
     if(full>0)g.rect(lf?cx-full:cx,yy,full,1,c);
     if(edge>0)g.rect(lf?cx-full-1:cx+full,yy,1,1,c&0xFFFFFF|edge<<24);}
    g.pop();}}
  public void push(int x,int y,float s){py=y;ps=s;g.push(x,y,s);}
  public void pop(){py=0;ps=1;g.pop();}
  public void seg(float x,float y,float a,int len,int t,int c){g.seg(x,y,a,len,t,c);}};}
 /** borda fina de cantos redondos, sem tingir o miolo */
 static void outline(Gfx g,int x,int y,int w,int h,int c,int r){
  g.rect(x+r,y,w-2*r,1,c);g.rect(x+r,y+h-1,w-2*r,1,c);g.rect(x,y+r,1,h-2*r,c);g.rect(x+w-1,y+r,1,h-2*r,c);
  g.tint("ui/o"+r+"_tl",x,y,r,r,c);g.tint("ui/o"+r+"_tr",x+w-r,y,r,r,c);g.tint("ui/o"+r+"_bl",x,y+h-r,r,r,c);g.tint("ui/o"+r+"_br",x+w-r,y+h-r,r,r,c);
 }
 /** caixa de vidro: fundo translúcido com borda */
 static void glass(Gfx g,int x,int y,int w,int h,int fill,int line,int r){round(g,x,y,w,h,fill,r);outline(g,x,y,w,h,line,r);}
 /** texto sobre o destaque na barra lateral e nas abas */
 static int onSel(){return lum(acc())>2200?INK:WHITE;}
 static String en(String n){String[] a=Fallen.WORDS.get(n);return lang==1&&a!=null?a[1]:tr(n);}
 static boolean hot(int x,int y,int w,int h){return over(x,y,w,h,mx,my);}
 /** véu claro sobre o vidro (escuro no tema branco): 1 card, 2 com o mouse */
 static int veil(int k){return (k==1?0x14:0x26)<<24|(theme==1?0x000000:0xFFFFFF);}
 static float snap(float k){return Math.max(Math.min(2,Math.round(px)),Math.round(k*px+.15f))/px;}
 static void label(Gfx g,String s,int x,int y,int c,float k){g.push(x,y,snap(k));g.text(s,0,0,c);g.pop();}
 /** texto centralizado; diminui um pixel por vez antes de cortar */
 static void center(Gfx g,String s,int x,int y,int w,int c,float k){
  int tw=width(s);float wanted=k;k=snap(k);
  while(k*px>2.01f&&tw*k>w-4)k-=1/px;
  y+=Math.round((wanted-k)*4);
  if(tw*k>w-4){s=fit(s,Math.round((w-4)/k));tw=mc().textRenderer.getWidth(s);}
  g.push(x+Math.round((w-tw*k)/2),y,k);g.text(s,0,0,c);g.pop();
 }
 static void small(Gfx g,String s,int x,int y,int w,int c){
  int tw=width(s),n=Math.max(1,Math.round(.65f*px));
  while(n>1&&tw*n/px>w)n--;
  float k=n/px;g.push(x+Math.round((w-tw*k)/2),y,k);g.text(s,0,0,c);g.pop();
 }
 static boolean button(Gfx g,String s,int x,int y,int w,int h,boolean sel){
  boolean o=hot(x,y,w,h);
  float hv=soft("b:"+s+x,o);
  if(sel)round(g,x,y,w,h,acc(),7);else glass(g,x,y,w,h,mix(0x40000000,0x70000000,hv),mix(0x1CFFFFFF,0x40FFFFFF,hv),7);
  s=fit(s,w-6);g.text(s,x+(w-mc().textRenderer.getWidth(s))/2,y+(h-8)/2,sel?onAcc():mix(solid(5),solid(4),hv));
  return o&&click;
 }

 static void draw(Gfx raw,int sw,int sh,int rawX,int rawY,boolean clicked,boolean right,boolean held,float dt,long time,boolean inGame){
  dtv=dt;
  float out=closing==0?0:Math.min(1,(time-closing)/190f);
  if(out>=1){closing=0;mc().setScreen(null);
   // arma escolhida sem clicar em Aplicar também vale: aplica ao fechar
   if(Wardrobe.pending){Wardrobe.pending=false;Fallen.equip();}
   return;}
  boolean live=closing==0;
  rclick=right&&live;click=clicked&&live;down=held&&live;
  if(!down){moving=sizing=false;sliding=null;Mods.commit();}
  // tamanho e escala: nunca passa da tela (o dock fica embaixo da janela)
  float s=Math.min(scale/100f,Math.min((sw-8)/600f,(sh-8)/360f));
  float gsc=(float)mc().getWindow().getScaleFactor();
  s=Math.max(1,(float)Math.floor(s*gsc+.001f))/gsc;px=s*gsc;
  if(sizing){
   winW=range(Math.round((rawX+grabX-fixX)/s),640,900);winH=range(Math.round((rawY+grabY-fixY)/s),400,600);
  }
  int W=Math.min(winW,(int)((sw-8)/s)),H=Math.min(winH,(int)((sh-8)/s)-DOCK);
  float freeX=Math.max(1,sw-W*s),freeY=Math.max(1,sh-(H+DOCK)*s);
  if(moving){winX=clamp((rawX-grabX)/freeX);winY=clamp((rawY-grabY)/freeY);}
  if(sizing){winX=clamp(fixX/freeX);winY=clamp(fixY/freeY);}
  int ox=Math.round(winX*freeX),oy=Math.round(winY*freeY);
  mx=(int)Math.floor((rawX-ox)/s);my=(int)Math.floor((rawY-oy)/s);

  float in=ease(opened,0,300)*(1-out),zoom=.82f+.18f*back(opened,0,460)-.12f*out*out;
  boolean look=open.contains("Viewmodel")||open.contains("Color Saturation");
  raw.rect(0,0,sw,sh,fade(look?0x30000000:canBlur?0x08000000:0x30000000,in));
  raw.push(ox+Math.round(W*s*(1-zoom)/2),oy+Math.round((H*(1-zoom)/2+26*(1-in))*s),s*zoom);
  Gfx g=in<1?layer(raw,in,0,0):raw;
  // a janela se desdobra de cima para baixo
  int hh0=Math.round(H*(.3f+.7f*ease(opened,40,420)));
  // vidro: com desfoque o jogo aparece bem; sem ele (1.19 e 1.20.4) o painel é mais fechado
  glass(g,0,0,W,hh0,fade(bg(0),canBlur?.30f:.55f),theme==1?0x28000000:0x38FFFFFF,20);
  // ---- topo: símbolo, título, contador, favoritos, busca e fechar ----
  float a3=ease(opened,170,380);
  g.image("logo",SIDE/2-10,8,20,20);
  for(int k=65;k<=90;k++)if(live&&hit(k)&&query.length()<14){query+=(char)(k+32);scroll=0;}
  for(int k=48;k<=57;k++)if(live&&hit(k)&&query.length()<14){query+=(char)k;scroll=0;}
  if(live&&hit(32))query+=" ";if(live&&hit(259)&&!query.isEmpty())query=query.substring(0,query.length()-1);
  if(!query.equals(lastQuery)){lastQuery=query;listAt=time;swapDir=0;if(!query.isEmpty()&&cat>4)cat=0;}
  int x0=SIDE+8,searchW=120,sx=W-30-searchW;
  label(g,loc(CATS[cat]),x0,11,solid(4),1.5f);
  float focus=soft("search",!query.isEmpty()||hot(sx,9,searchW,17));
  int sww=Math.max(17,Math.round(searchW*a3));
  glass(g,sx,9,sww,17,0x40000000,mix(0x1CFFFFFF,acc(200),focus),7);
  if(a3>.85f){
   g.text(query.isEmpty()?"Buscar...":query,sx+8,13,query.isEmpty()?solid(5):solid(4));
   if(!query.isEmpty()&&time/450%2==0)g.rect(sx+9+width(query),12,1,10,acc());}
  boolean sh2=cat<=4&&hot(sx-22,9,18,17);
  if(cat<=4){glass(g,sx-22,9,17,17,favOnly?acc():sh2?0x70000000:0x40000000,0x1CFFFFFF,7);g.tint("ui/i_star",sx-18,13,9,9,favOnly?onAcc():solid(4));}
  if(sh2&&click){favOnly=!favOnly;scroll=0;scrollPx=0;listAt=time;swapDir=0;if(cat>4)cat=0;click=false;}
  String count=on.size()+(lang==1?" ligadas":lang==0?" on":" activos");int cn=width(count)+12;
  if(cat<=4){glass(g,sx-27-cn,9,cn,17,0x40000000,0x1CFFFFFF,7);g.text(count,sx-21-cn,13,solid(4));}
  boolean xo=hot(W-25,9,17,17);float xh=soft("x",xo);
  glass(g,W-25,9,17,17,mix(0x40000000,0x70000000,xh),0x1CFFFFFF,7);g.tint("ui/i_x",W-20,14,7,7,mix(solid(5),solid(4),xh));
  if(xo&&click)close();

  // ---- lista ----
  List<String[]> list=new ArrayList<>();int id=0;Map<String,String> base=new HashMap<>();
  for(String[] c:MODS)for(int k=1;k<c.length;k++)if(!Mods.INFO.containsKey(c[k]))base.put(c[k],INFO[id++]);
  for(String[] c:MODS)for(int k=1;k<c.length;k++){String n=c[k];
   if(n.equals("Contador de itens")||!Mods.supported(n)||!inCat(c[0])||favOnly&&!favs.contains(n)||!(tr(n)+" "+en(n)).toLowerCase().contains(query))continue;
   list.add(new String[]{n,explain(n,base.getOrDefault(n,Mods.INFO.get(n))),c[0]});}
  list.sort(Comparator.comparingInt(m->favs.contains(m[0])?0:1));
  boolean modules=cat<=4;
  int top=modules&&cat==0?52:34,bot=H-7,area=W-x0-10,cols=Math.max(1,Math.min(4,(area+GAP)/105)),cw=(area-(cols-1)*GAP)/cols;
  if(modules&&cat==0){g.text("Prontos para usar",x0+2,36,solid(5));int px=x0+8+width("Prontos para usar");
   for(String[] p:PRESETS){int bw=width(p[0])+14;if(button(g,p[0],px,33,bw,14,false))preset(p);px+=bw+4;}}
  if(!modules)list.clear();
  int[] used=new int[cols];
  for(int i=0;i<list.size();i++){String n=list.get(i)[0];
   float e=approach(expand.getOrDefault(n,0f),open.contains(n)?1:0,dt*1.6f);
   if(e>.995f)e=1;if(e<.005f)e=0;expand.put(n,e);
   used[i%cols]+=CH+Math.round(e*body(list.get(i)[2],n))+GAP;}
  int tall=0;for(int u:used)tall=Math.max(tall,u);
  int max=Math.max(0,tall-GAP-(bot-top)),steps=(max+23)/24;
  if(modules)scroll=Math.min(scroll,steps);
  if(modules)scrollPx=approach(scrollPx,Math.min(scroll*24,max),dt); // fora dos mods, cada página rola sozinha
  // as outras páginas entram deslizando do lado da categoria escolhida
  float pe=ease(listAt,0,280);Gfx page=pe<1?layer(g,pe,Math.round(22*swapDir*(1-pe)),Math.round((swapDir==0?12:0)*(1-pe))):g;
  if(cat==WARDROBE)Wardrobe.draw(page,x0,top,bot,area,dt,time,false);
  else if(cat==EMOTES)Wardrobe.draw(page,x0,top,bot,area,dt,time,true);
  else if(cat==FRIENDS){friends(page,x0,top,area);}
  else if(cat==PROFILES){profiles(page,x0,top,area,dt,time);}
  else if(list.isEmpty()){float ea=ease(listAt,0,300);layer(g,ea,0,Math.round(8*(1-ea))).text(favOnly&&query.isEmpty()?"Nenhum favorito":"Nada encontrado",x0+4,top+6,solid(5));}
  Gfx view=clip(g,top-2,bot+2);
  int[] at=new int[cols];String hovered=null;String[] tip=null;
  for(int i=0;i<list.size();i++){
   String n=list.get(i)[0],ct=list.get(i)[2];int col=i%cols,bh=body(ct,n);
   float e=expand.get(n);int ch=CH+Math.round(e*bh),x=x0+col*(cw+GAP),y=top+at[col]-Math.round(scrollPx);
   at[col]+=ch+GAP;
   if(y>=bot||y+ch<=top)continue;
   boolean a=on.contains(n),fav=favs.contains(n),inView=my>=top&&my<bot,o=inView&&hot(x,y,cw,CH);
   // cascata na diagonal; ao trocar de categoria os cards entram pelo lado dela
   float enter=ease(listAt,Math.min(i/cols+col,12)*40,300);
   float hv=approach(hover.getOrDefault(n,0f),o?1:0,dt);hover.put(n,hv);
   float t=approach(anim.getOrDefault(n,a?1f:0f),a?1:0,dt);anim.put(n,t);
   Gfx c=enter<1?layer(view,enter,Math.round(26*swapDir*(1-enter)),Math.round((swapDir==0?14:0)*(1-enter))):view;
   // com rainbow, cada card ligado fica num ponto diferente da volta de cores
   int ca=bow()?rainbow((time%6000)/6000.0+(col+i/cols)*.07):acc(),tint=ca&0xFFFFFF;
   glass(c,x,y,cw,ch,theme==1?0xB0FFFFFF:mix(mix(0x14FFFFFF,0x24FFFFFF,hv),tint|(bow()?0x48:0x26)<<24,t),
    theme==1?mix(0x20000000,tint|210<<24,t):mix(mix(0x1AFFFFFF,0x3CFFFFFF,hv),tint|(bow()?235:150)<<24,t),12);
   float press=bump(n);
   if(press>0)round(c,x,y,cw,ch,tint|Math.round(55*press)<<24,12);
   int is=12+Math.round(2*hv+2*press);
   c.tint(art(n),x+13-is/2,y+CH/2-is/2,is,is,mix(mix(solid(5),solid(4),.6f+.4f*hv),ca,bow()?t:0));
   // nome e descrição entre o ícone e o interruptor
   int room=cw-60;String name=tr(n);int nw=width(name);
   float nk=nw<=room?1:Math.max(.7f,room/(float)nw);
   label(c,nw*nk<=room?name:fit(name,Math.round(room/nk)),x+26,y+9,mix(solid(4),ca,bow()?t:0),nk);
   float dk=snap(.7f);var desc=wrap(list.get(i)[1],Math.round(room/dk));
   for(int k=0;k<desc.size();k++)label(c,desc.get(k),x+26,y+21+k*(dk>.8f?10:8),mix(solid(5),solid(4),.45f),.7f);
   // estrela no canto de cima, engrenagem no de baixo
   boolean onStar=hot(x+cw-15,y,15,14),onGear=hot(x+cw-15,y+CH-14,15,14);
   c.tint("ui/i_star",x+cw-11,y+4-Math.round(3*bump("*"+n)),7,7,fav?0xFFFFC043:solid(4)&0xFFFFFF|(o?0xA0:0x45)<<24);
   if(bh>0){int gs=7+Math.round(2*soft("g:"+n,o&&onGear));c.tint("ui/i_gear",x+cw-8-gs/2,y+CH-7-gs/2,gs,gs,e>.5f?acc():solid(4)&0xFFFFFF|(o?0xA0:0x45)<<24);}
   if(!Mods.ADJ.containsKey(n)){
    // a bolinha estica enquanto corre
    int kw=7+Math.round(16*t*(1-t));
    round(c,x+cw-31,y+CH/2-5,20,10,mix(0x50FFFFFF,ca,t),5);
    round(c,x+cw-30+Math.round(t*(18-kw)),y+CH/2-4,kw,8,0xFFFFFFFF,4);}
   if(o){hovered=n;tip=new String[]{n,list.get(i)[1],bh>0?"Botão direito: ajustes":""};}
   if(o&&(click||rclick)){
    if(click&&onStar){if(!favs.remove(n))favs.add(n);pops.put("*"+n,time);}
    else if(bh>0&&(rclick||Mods.ADJ.containsKey(n)||onGear)){if(!open.remove(n))open.add(n);pops.put(n,time);}
    else if(click){if(a)on.remove(n);else{on.add(n);Mods.exclusive(on,n);if(ct.equals("Otimização")){on.remove("Color Saturation");}}Ui.notice(n,!a);pops.put(n,time);}
    click=rclick=false;}
   if(e>0){
    boolean c0=click,r0=rclick;
    // ajustes só respondem com o card aberto e dentro da lista
    if(e<.9f||!inView)click=rclick=false;
    int ct0=Math.max(top,y+CH),cb=Math.min(bot,y+ch);
    g.rect(x+8,Math.max(top,Math.min(bot-1,y+CH-1)),cw-16,1,0x30808090);
    controls(layer(clip(g,ct0,cb),e*enter,0,Math.round(-6*(1-e))),n,ct,x+8,y+CH+4,cw-16,ct0,cb);
    click=c0;rclick=r0;
   }
  }
  if(max>0){int th=bot-top,h=Math.max(12,th*th/(th+max));int sbw=2+Math.round(2*soft("bar",hot(W-10,top,10,th)));
   round(g,W-3-sbw,top+Math.round((th-h)*scrollPx/max),sbw,h,0x80FFFFFF,2);}
  if(hot(W-14,H-14,14,14)||sizing)for(int i=0;i<3;i++)for(int j=0;j<=i;j++)dot(g,W-8-j*3,H-13+i*3,2,solid(5));

  dock(g,W,H,time,inGame);

  // ---- arrastar pelo topo, redimensionar pelo canto ----
  if(click&&hot(W-14,H-14,14,14)){sizing=true;fixX=ox;fixY=oy;grabX=Math.round(ox+W*s)-rawX;grabY=Math.round(oy+H*s)-rawY;}
  else if(click&&(hot(sx+searchW,0,W-50-sx-searchW,30)||hot(0,0,sx,30))){moving=true;grabX=rawX-ox;grabY=rawY-oy;}
  raw.pop();

  // ---- explicação ao passar o mouse ----
  if(hovered==null||moving||sizing){tipName=null;return;}
  if(!hovered.equals(tipName)){tipName=hovered;tipAt=time;}
  float k=ease(tipAt,450,160);if(k<=0)return;
  List<String> lines=new ArrayList<>();lines.add(tr(tip[0]));
  StringBuilder line=new StringBuilder();
  for(String word:tr(tip[1]).split(" ")){
   if(line.length()>0&&mc().textRenderer.getWidth(line+" "+word)>170){lines.add(line.toString());line.setLength(0);}
   if(line.length()>0)line.append(' ');line.append(word);}
  lines.add(line.toString());
  if(!tip[2].isEmpty())lines.add(tr(tip[2]));
  int tw=0;for(String l:lines)tw=Math.max(tw,mc().textRenderer.getWidth(l));
  int bw=tw+14,hh=lines.size()*11+8,tx=range(rawX+10,4,Math.max(4,sw-bw-4)),ty=rawY+12+hh>sh?rawY-hh-6:rawY+12;
  Gfx box=layer(raw,k,0,0);
  round(box,tx-1,ty-1,bw+2,hh+2,acc(110),8);round(box,tx,ty,bw,hh,0xFF000000|THEMES[theme][0],7);
  for(int i=0;i<lines.size();i++)box.text(lines.get(i),tx+7,ty+6+i*11,i==0?solid(4):solid(5));
 }

 static void friends(Gfx g,int x0,int top,int area){
  g.text("Em breve",x0+4,top+6,solid(4));
  var l=wrap("Precisa do servidor do Fallen",area-8);
  for(int i=0;i<l.size();i++)g.text(l.get(i),x0+4,top+20+i*10,solid(5));
 }

 static final String[][] PRESETS={{"PvP","FPS","CPS","Ping","Teclas","Auto Sprint"},{"Survival","FPS","Coordenadas","Direção","Relógio","Brilho total"},{"Clean","FPS"}};
 static void preset(String[] pick){
  for(String[] p:PRESETS)for(int k=1;k<p.length;k++)on.remove(p[k]);
  for(String n:new String[]{"Servidor","Tempo de jogo","Data","Memória"})on.remove(n);
  for(int k=1;k<pick.length;k++)on.add(pick[k]);
  Ui.notice(pick[0],true);click=false;
 }
 static void profiles(Gfx g,int x0,int top,int area,float dt,long time){
  int pw=(area-8)/3;
  g.text("Prontos",x0+4,top+2,solid(5));
  for(int i=0;i<3;i++)if(button(g,PRESETS[i][0],x0+i*(pw+4),top+14,pw,20,false))preset(PRESETS[i]);
  g.text("Meus perfis",x0+4,top+44,solid(5));
  int sw3=area/3,y=top+56;
  profX=approach(profX,(profile-1)*48,dt);
  round(g,x0,y,area,20,veil(1),10);round(g,x0+2+Math.round(profX/48f*sw3),y+2,sw3-4,16,acc(),8);
  for(int i=0;i<3;i++){int cx=x0+i*sw3;String l=fit(tr("Perfil")+" "+(i+1),sw3-6);boolean o=hot(cx,y,sw3,20);
   g.text(l,cx+(sw3-width(l))/2,y+6,Math.abs(profX-i*48)<24?onAcc():o?solid(4):solid(5));
   if(o&&click&&i+1!=profile){save();profile=i+1;load();anim.clear();expand.clear();open.clear();listAt=time;swapDir=0;click=false;}}
 }

 /** barra lateral: ícone e nome de cada categoria, a escolhida destacada */
 static void dock(Gfx g,int W,int H,long time,boolean inGame){
  int n=CATS.length,rh=Math.min(29,(H-62)/(n-2));
  g.rect(SIDE,8,1,H-16,0x14FFFFFF);
  catY=approach(catY,cat>FRIENDS?cat-2:cat,dtv*.8f);
  round(g,8,34+Math.round(catY*rh),SIDE-16,rh-2,acc(),8);
  for(int i=0;i<n;i++){
   if(i==EMOTES||i==FRIENDS)continue;
   int y=34+(i>FRIENDS?i-2:i)*rh;boolean o=hot(4,y,SIDE-8,rh-2),sel=i==cat;
   float hv=soft("h:"+i,o),in=ease(listAt==0?time:opened,80+i*30,260);
   Gfx d=in<1?layer(g,in,-Math.round(14*(1-in)),0):g;
   if(!sel&&hv>.02f)round(d,8,y,SIDE-16,rh-2,fade(veil(2),hv),8);
   int col=sel?onSel():mix(solid(5),solid(4),.4f+.6f*hv);
   d.tint("ui/m/"+CAT_ART[i],SIDE/2-5,y+rh/2-10,10,10,col);
   small(d,loc(CATS[i]),4,y+rh/2+2,SIDE-8,col);
   if(o&&click&&i==THEME){panel=1;note="";click=false;}
   else if(o&&click&&!sel){swapDir=i>cat?1:-1;cat=i;scroll=0;scrollPx=0;listAt=time;Wardrobe.picking=-1;click=false;}
  }
  if(inGame){boolean o=hot(4,H-22,SIDE-8,16);glass(g,6,H-23,SIDE-12,16,o?0x70000000:0x40000000,0x1CFFFFFF,7);
   small(g,tr("Editar HUD"),4,H-18,SIDE-8,solid(4));if(o&&click)edit=true;}
 }

 // ---- controles dentro do card ----
 static int slider(Gfx g,String id,String label,int v,int min,int max,String unit,int x,int y,int w){
  String val=v+unit;int vw=mc().textRenderer.getWidth(val);
  g.text(fit(label,w-vw-4),x,y,solid(5));g.text(val,x+w-vw,y,solid(4));
  if(click&&hot(x-2,y+8,w+4,9))sliding=id;
  if(id.equals(sliding)&&down)v=min+Math.round((max-min)*clamp((mx-x-3)/(float)(w-6)));
  int p=Math.round((w-6)*clamp((v-min)/(float)(max-min)));
  round(g,x,y+11,w,3,solid(6),1);if(p>0)round(g,x,y+11,p+3,3,acc(),1);int kd=7+Math.round(3*soft("s:"+id,id.equals(sliding)||hot(x-2,y+8,w+4,9)));dot(g,x+p+3-kd/2,y+12-kd/2,kd,theme==1?INK:WHITE);
  return v;
 }
 /** clique avança, botão direito volta */
 static int cycle(Gfx g,String label,String[] opts,int v,int x,int y,int w){
  int bw=Math.min(62,w*3/5);boolean o=hot(x+w-bw,y,bw,13);
  g.text(fit(label,w-bw-4),x,y+3,solid(5));button(g,opts[v],x+w-bw,y,bw,13,false);
  if(o&&click)v=(v+1)%opts.length;else if(o&&rclick)v=(v+opts.length-1)%opts.length;
  return v;
 }
 /** fundo escuro fixo: as prévias usam branco */
 static void stage(Gfx g,int x,int y,int w,int h){round(g,x,y,w,h,0xFF1B1B21,7);}
 static void controls(Gfx g,String n,String cat,int x,int y,int w,int top,int bot){
  int bh=body(cat,n);
  var adj=Mods.ADJ.get(n);
  if(adj!=null){Mods.option(adj[0],slider(g,n,n,Mods.option(adj[0]),Integer.parseInt(adj[1]),Integer.parseInt(adj[2]),"",x,y,w));return;}
  switch(n){
   case "Contador de itens"->{for(int i=0;i<16;i++)if(button(g,Mods.NAMES[i],x+i%2*(w/2+1),y+i/2*14,w/2-1,13,(Mods.itemMask>>i&1)==1))Mods.itemMask^=1<<i;}
   case "Mira personalizada"->{
    mira[0]=cycle(g,"Formato",new String[]{"Cruz","T","Ponto"},mira[0],x,y,w);
    mira[1]=slider(g,n+1,"Tamanho",mira[1],1,12,"",x,y+16,w);
    mira[2]=slider(g,n+2,"Espaço",mira[2],0,8,"",x,y+34,w);
    mira[3]=slider(g,n+3,"Espessura",mira[3],1,4,"",x,y+52,w);
    mira[4]=cycle(g,"Cor",new String[]{"Tema","Branca"},mira[4],x,y+70,w);
    stage(g,x,y+86,w,30);if(y+86>=top&&y+116<=bot)crosshair(g,x+w/2,y+101);
   }
   case "Target Ring"->{
    World.ring[0]=cycle(g,"Estilo",new String[]{"Anel","Duplo","Scan","Cantos","Giro","Base"},World.ring[0],x,y,w);
    World.ring[1]=slider(g,n,"Espessura",World.ring[1],1,6,"",x,y+16,w);
    World.ring[2]=cycle(g,"Cor",new String[]{"Tema","Branca","Vida"},World.ring[2],x,y+34,w);
    stage(g,x,y+50,w,96);if(y+50>=top&&y+146<=bot)World.preview(g,x+w/2,y+136,false);
   }
   case "HITBOX"->{
    World.boxThick=slider(g,n,"Espessura",World.boxThick,1,6,"",x,y,w);
    stage(g,x,y+18,w,96);if(y+18>=top&&y+114<=bot)World.preview(g,x+w/2,y+104,true);
   }
   case "Pop Tweaks"->pop=slider(g,n,"Tamanho",pop,10,100,"%",x,y,w);
   case "Low Fire"->Pvp.fire=slider(g,n,"Abaixar",Pvp.fire,5,50,"%",x,y,w);
   case "Low Shield"->Pvp.shield=slider(g,n,"Abaixar",Pvp.shield,5,50,"%",x,y,w);
   case "Aviso de armadura"->Pvp.armorLimit=slider(g,n,"Avisar abaixo de",Pvp.armorLimit,5,50,"%",x,y,w);
   case "Cor de dano"->{
    for(int i=0;i<7;i++){int cx=x+i*14;if(i==Pvp.dmgColor)dot(g,cx-1,y,13,acc());dot(g,cx,y+1,11,0xFF000000|Pvp.damageRgb(i));
     if(click&&hot(cx,y,12,13))Pvp.dmgColor=i;}
    Pvp.dmgPower=slider(g,n,"Intensidade",Pvp.dmgPower,10,90,"%",x,y+16,w);
   }
   case "Hit Sound"->{
    HitSound.normal=cycle(g,"Som",HitSound.NAMES,HitSound.normal,x,y,w);
    HitSound.crit=cycle(g,"Som crítico",HitSound.NAMES,HitSound.crit,x,y+16,w);
    HitSound.volume=slider(g,n,"Volume",HitSound.volume,0,100,"%",x,y+32,w);
    HitSound.pitch=slider(g,n+1,"Tom",HitSound.pitch,50,200,"%",x,y+50,w);
    HitSound.wait=slider(g,n+2,"Intervalo",HitSound.wait,0,1000," ms",x,y+68,w);
    if(button(g,"Ouvir",x,y+86,w,13,false))HitSound.sound(HitSound.normal);
   }
   case "Viewmodel"->{for(int i=0;i<7;i++)Viewmodel.v[i]=slider(g,n+i,Viewmodel.NAMES[i],Viewmodel.v[i],Viewmodel.MIN[i],Viewmodel.MAX[i],"",x,y+i*18,w);}
   case "Color Saturation"->{
    Saturation.sat=slider(g,n+0,"Saturação da cor",Saturation.sat,0,200,"%",x,y,w);
    Saturation.contrast=slider(g,n+1,"Contraste",Saturation.contrast,80,140,"%",x,y+18,w);
   }
   default->{
    int pc=Math.round(size.getOrDefault(n,1f)*100),now=slider(g,n,"Tamanho",pc,60,300,"%",x,y,w);
    if(now!=pc)size.put(n,now/100f);
    g.text("Cor do texto",x,y+19,solid(5));
    Integer cur=ink.get(n);
    for(int i=0;i<COLORS.length;i++){int cx=x+i*14;
     if(cur!=null&&cur==i||cur==null&&i==0)dot(g,cx-1,y+29,13,acc());
     dot(g,cx,y+30,11,COLORS[i]);
     if(click&&hot(cx,y+30,12,11))ink.put(n,i);}
   }
  }
  if(button(g,"Restaurar",x,y+bh-23,w,15,false))restore(n);
 }
 static void restore(String n){
  switch(n){
   case "Contador de itens"->Mods.itemMask=3;
   case "Mira personalizada"->System.arraycopy(new int[]{0,4,2,1,1},0,mira,0,5);
   case "Target Ring"->System.arraycopy(new int[]{0,2,0},0,World.ring,0,3);
   case "HITBOX"->World.boxThick=2;
   case "Pop Tweaks"->pop=40;
   case "Low Fire"->Pvp.fire=30;
   case "Low Shield"->Pvp.shield=25;
   case "Aviso de armadura"->Pvp.armorLimit=15;
   case "Cor de dano"->{Pvp.dmgColor=0;Pvp.dmgPower=30;}
   case "Hit Sound"->HitSound.reset();
   case "Viewmodel"->System.arraycopy(Viewmodel.BASE,0,Viewmodel.v,0,7);
   case "Color Saturation"->{Saturation.sat=130;Saturation.contrast=100;}
   default->{size.remove(n);ink.remove(n);rel.remove(n);pos.remove(n);}
  }
 }
}
