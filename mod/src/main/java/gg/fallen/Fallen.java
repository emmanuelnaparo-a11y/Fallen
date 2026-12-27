package gg.fallen;
import java.nio.file.*;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.player.PlayerEntity;
import java.time.LocalTime;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.entity.effect.*;
import org.lwjgl.glfw.GLFW;

public class Fallen implements ClientModInitializer {
 interface Gfx { void rect(int x,int y,int w,int h,int c); void text(String s,int x,int y,int c); void image(String n,int x,int y,int w,int h); void tint(String n,int x,int y,int w,int h,int c); default void push(int x,int y,float s){} default void pop(){} default void item(net.minecraft.item.ItemStack s,int x,int y){} default void seg(float x,float y,float angle,int len,int t,int c){} }
 static final int RED=0xFFE5484D,WHITE=0xFFF5F3F4,INK=0xFF101012,DIM=0xFF8B90A0,CARD=0xFF121724,LINE=0x18FFFFFF;
 static final String[][] MODS=Mods.merge(new String[][]{{"HUD","FPS","Coordenadas","Direção","Relógio","Memória","Ping","Servidor","Tempo de jogo","Data"},{"PvP","CPS","Teclas"},{"Jogo","Auto Sprint","Zoom (C)","Brilho total","Auto Andar","Auto Agachar"}});
 static final int[] COLORS={WHITE,RED,0xFF8B5CF6,0xFF3B82F6,0xFF9DF36A,0xFFFF7AB6}; // a ultima e a cor personalizada
 static int red=255,green=122,blue=182,panel; static boolean rainbow,rprev; static String note="";
 /** mira: formato, tamanho, espaco, espessura, usar branco */
 static final int[] mira={0,4,2,1,1};
 public static boolean tagged(net.minecraft.client.network.PlayerListEntry e){return Online.has(e);}
 public static boolean active(String n){return on.contains(n)&&!blocked(n);}
 /** o Hypixel não permite estes: ficam desligados lá */
 static boolean blocked(String n){
  if(!n.equals("Freelook")&&!n.equals("Target HUD"))return false;
  var m=net.minecraft.client.MinecraftClient.getInstance();var e=m==null?null:m.getCurrentServerEntry();
  return e!=null&&e.address.toLowerCase(java.util.Locale.ROOT).contains("hypixel");
 }
 /** tamanho da animação do totem, em % */
 static int pop=40;
 public static float popScale(){return on.contains("Pop Tweaks")?pop/100f:1;}
 static int lang; // 0 ingles, 1 portugues, 2 espanhol
 static final Map<String,String[]> WORDS=new HashMap<>();
 static{for(String r:new String[]{"Um jogador|Singleplayer|Un jugador","Segure Alt e olhe em volta|Hold Alt to look around|Mantén Alt para mirar alrededor","Seus mundos|Your worlds|Tus mundos","Multijogador|Multiplayer|Multijugador","Servidores|Servers|Servidores","Módulos|Modules|Módulos","HUD e PvP|HUD and PvP|HUD y PvP","Opções|Options|Opciones","Vídeo e controles|Video and controls|Video y controles","Sair|Quit|Salir","Fechar o jogo|Close the game|Cerrar el juego","Todos|All|Todos","Ativos|Active|Activos","Jogo|Game|Juego","Itens|Items|Objetos","ativo|active|activo","ativos|active|activos","Perfil|Profile|Perfil","Cor    |Color    |Color    ","Editar HUD|Edit HUD|Editar HUD","Otimização|Boost|Optimizar","Concluir|Done|Listo","Buscar módulo|Search module|Buscar módulo","Nada encontrado|Nothing found|Sin resultados","Cores e perfil|Colors and profile|Colores y perfil","Vermelho|Red|Rojo","Verde|Green|Verde","Azul|Blue|Azul","Copiar perfil|Copy profile|Copiar perfil","Colar perfil|Paste profile|Pegar perfil","Copiado! Cole para o colega.|Copied! Send it to a friend.|¡Copiado! Envíalo a un amigo.","Não é um perfil Fallen.|Not a Fallen profile.|No es un perfil Fallen.","Não deu certo.|It did not work.|No funcionó.","Mira|Crosshair|Mira","Vida e distância do alvo|Target health and distance|Vida y distancia del objetivo","Anel em volta do alvo|Ring around the target|Anillo en el objetivo","Em: Espada|On: Sword|En: Espada","Em: Picareta|On: Pickaxe|En: Pico","Em: Machado|On: Axe|En: Hacha","Guarda-roupa|Wardrobe|Vestuario","Espadas|Swords|Espadas","Picaretas|Pickaxes|Picos","Machados|Axes|Hachas","Equipar|Equip|Equipar","Equipado|Equipped|Equipado","Tirar|Remove|Quitar","Escolha um item|Pick an item|Elige un objeto","Ponto: tamanho · botão direito: cor|Dot: size · right click: color|Punto: tamaño · clic derecho: color","Cruz|Cross|Cruz","Ponto|Dot|Punto","Tamanho|Size|Tamaño","Espaço|Gap|Espacio","Espessura|Thickness|Grosor","Cor: branca|Color: white|Color: blanco","Cor: do tema|Color: theme|Color: del tema","Coordenadas|Coordinates|Coordenadas","Direção|Direction|Dirección","Relógio|Clock|Reloj","Memória|Memory|Memoria","Velocidade|Speed|Velocidad","Teclas|Keys|Teclas","Vida|Health|Vida","Fome|Hunger|Hambre","Armadura|Armor|Armadura","Brilho total|Fullbright|Brillo total","Mira personalizada|Custom crosshair|Mira personalizada","Botão direito: ajustar|Right click: settings|Clic derecho: ajustar","Esconder scoreboard|Hide scoreboard|Ocultar marcador","Esconder bossbar|Hide bossbar|Ocultar barra de jefe","Esconder efeitos|Hide effects|Ocultar efectos","Anel|Ring|Anillo","Duplo|Double|Doble","Scan|Scan|Escáner","Cantos|Corners|Esquinas","Giro|Spin|Giro","Base|Square|Base","Cor: da vida|Color: health|Color: vida","Tela não treme no hit|No shake when hit|Sin temblor al golpe","Botão direito: estilos|Right click: styles|Clic derecho: estilos","Botão direito: grossura|Right click: thickness|Clic derecho: grosor"}){String[] a=r.split("\\|");WORDS.put(a[0],a);}}
 static{for(String r:Words.MORE){String[] a=r.split("\\|");WORDS.putIfAbsent(a[0],a);}}
 static String tr(String s){String[] a=WORDS.get(s);return lang==1||a==null?s:a[lang==0?1:2];}
 static Gfx words(Gfx g){return new Gfx(){
  public void rect(int x,int y,int w,int h,int c){g.rect(x,y,w,h,c);}
  public void text(String s,int x,int y,int c){g.text(tr(s),x,y,c);}
  public void image(String n,int x,int y,int w,int h){g.image(n,x,y,w,h);}
  public void tint(String n,int x,int y,int w,int h,int c){g.tint(n,x,y,w,h,c);}
  public void push(int x,int y,float s){g.push(x,y,s);}
  public void pop(){g.pop();}
  public void item(net.minecraft.item.ItemStack s,int x,int y){g.item(s,x,y);}
  public void seg(float x,float y,float a,int len,int t,int c){g.seg(x,y,a,len,t,c);}};}
 static final Map<String,Float> size=new HashMap<>();static final Map<String,Integer> ink=new HashMap<>();
 static String resize;static boolean editRight;
 static int tipo,alvo; static final String[] TIPOS={"s","p","a"},chosen={null,null,null,null,null},used={null,null,null,null,null};
 static final List<String[]> ARMAS=new ArrayList<>();
 static void armas(){
  if(!ARMAS.isEmpty())return;
  try(var in=Fallen.class.getResourceAsStream("/assets/fallen/wardrobe.txt")){for(String l:new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).split("\n"))ARMAS.add(l.split(";"));}catch(Exception e){}
  try{for(String l:Files.readAllLines(dirf("fallen-guarda.txt"))){String[] a=l.split(";");int i=Integer.parseInt(a[0]);used[i]=chosen[i]=a[1];}}catch(Exception e){}
 }
 /** grava um resource pack com as armas escolhidas, liga e recarrega */
 /** antes da 1.21.11 o jogo não carrega ângulos livres: usa o modelo ajustado */
 static String pasta(String w){
  String v=net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("minecraft").get().getMetadata().getVersion().getFriendlyString();
  String[] p=v.split("[.\\-+ ]");int menor=p.length>2&&p[2].matches("\\d+")?Integer.parseInt(p[2]):0;
  boolean antiga=p[0].equals("1")&&(Integer.parseInt(p[1])<21||p[1].equals("21")&&menor<11);
  return antiga&&Fallen.class.getResource("/assets/fallen/models/item/wo/"+w+".json")!=null?"wo/":"w/";
 }
 static void equip(){
  try{
   Path root=mc().runDirectory.toPath().resolve("resourcepacks/FallenGuarda"),as=root.resolve("assets/minecraft");
   String[][] items={{"sword"},{"pickaxe"},{"axe"},{"shovel"},{"hoe"}};List<String> saved=new ArrayList<>();
   Files.createDirectories(as.resolve("models/item"));Files.createDirectories(as.resolve("items"));
   Files.writeString(root.resolve("pack.mcmeta"),"{\"pack\":{\"pack_format\":15,\"supported_formats\":[9,99],\"min_format\":9,\"max_format\":99,\"description\":\"Fallen\"}}");
   for(int i=0;i<items.length;i++){
    for(String m:new String[]{"wooden","stone","iron","copper","golden","diamond","netherite"}){
     String n=m+"_"+items[i][0];Path old=as.resolve("models/item/"+n+".json"),now=as.resolve("items/"+n+".json");
     Files.deleteIfExists(old);Files.deleteIfExists(now);
     if(used[i]==null)continue;
     Files.writeString(old,"{\"parent\":\"fallen:item/"+pasta(used[i])+used[i]+"\"}");
     Files.writeString(now,"{\"model\":{\"type\":\"minecraft:model\",\"model\":\"fallen:item/"+pasta(used[i])+used[i]+"\"}}");
    }
    if(used[i]!=null)saved.add(i+";"+used[i]);
   }
   Files.write(dirf("fallen-guarda.txt"),saved);
   var o=mc().options;String id="file/FallenGuarda";
   o.resourcePacks.remove(id);o.resourcePacks.add(id);if(!o.incompatibleResourcePacks.contains(id))o.incompatibleResourcePacks.add(id);
   mc().getResourcePackManager().scanPacks();o.addResourcePackProfilesToManager(mc().getResourcePackManager());o.write();
   mc().setScreen(null);mc().reloadResources();
  }catch(Exception e){e.printStackTrace();}
 }
 static void wardrobe(Gfx g,int sw,int sh,int mx,int my,boolean click){
  armas();int x=sw/2-190,y=sh/2-115;
  g.rect(0,0,sw,sh,0xC0000000);round(g,x,y,380,230,0xF80A0A0D,12);
  g.text("Guarda-roupa",x+12,y+12,WHITE);
  if(pill(g,"X",x+352,y+7,18,18,false,mx,my,click)){panel=0;return;}
  int t=segment(g,new String[]{"Espadas","Picaretas","Machados"},x+130,y+7,68,tipo,mx,my,click);if(t>=0&&t!=tipo){tipo=t;alvo=t;scroll=0;}
  List<String[]> list=new ArrayList<>();for(String[] a:ARMAS)if(a[0].equals(TIPOS[tipo]))list.add(a);
  round(g,x+10,y+32,106,188,0xFF121217,9);
  String c=chosen[tipo];
  if(c!=null){g.image("guarda/"+c+"_"+(int)(now()/160%8),x+11,y+36,104,104);
   for(String[] a:list)if(a[1].equals(c))g.text(mc().textRenderer.trimToWidth(a[2],100),x+14,y+142,WHITE);
  }else g.text("Escolha um item",x+18,y+80,DIM);
  // onde a aparência vai ser aplicada: qualquer item em qualquer ferramenta
  if(pill(g,new String[]{"Em: Espada","Em: Picareta","Em: Machado"}[alvo],x+16,y+156,94,16,false,mx,my,click))alvo=(alvo+1)%3;
  if(c!=null&&pill(g,c.equals(used[alvo])?"Equipado":"Equipar",x+16,y+176,94,18,c.equals(used[alvo]),mx,my,click)){used[alvo]=c;equip();return;}
  if(used[alvo]!=null&&pill(g,"Tirar",x+16,y+198,94,18,false,mx,my,click)){used[alvo]=null;equip();return;}
  int rows=(list.size()+4)/5;scroll=Math.min(scroll,Math.max(0,rows-3));
  for(int i=scroll*5;i<Math.min(list.size(),scroll*5+15);i++){
   String[] a=list.get(i);int cx=x+122+(i%5)*50,cy=y+32+(i/5-scroll)*63;boolean o=over(cx,cy,47,60,mx,my),sel=a[1].equals(chosen[tipo]);
   round(g,cx,cy,47,60,sel?tint(90):o?0xFF22222A:0xFF15151B,7);
   g.image("guarda/"+a[1]+"_0",cx+3,cy+3,41,41);
   g.text(mc().textRenderer.trimToWidth(a[2],43),cx+3,cy+48,sel?WHITE:DIM);
   if(o&&click)chosen[tipo]=a[1];
  }
 }
 static void targetHud(Gfx g){
  var e=Emotes.target!=null?Emotes.target:mc().player;if(e==null)return; // no Editar HUD, sem alvo, mostra você
  int x=0,y=0;
  int pad=e instanceof PlayerEntity?36:0,w=130+pad;
  float f=clamp(e.getHealth()/Math.max(1,e.getMaxHealth()));
  round(g,x-1,y-1,w+2,40,tint(120),9);round(g,x,y,w,38,0xF00D0D12,8);
  if(e instanceof PlayerEntity p){
   var img=headOf(p);
   if(img==null)round(g,x+4,y+3,32,32,0xFF2C2C34,4);
   else{face(g,img,8,8,8,8,x+4,y+3,4,4,1,y+35);face(g,img,40,8,8,8,x+4,y+3,4,4,1,y+35);}
  }
  g.text(mc().textRenderer.trimToWidth(e.getName().getString(),118),x+7+pad,y+6,WHITE);
  g.text(Mods.f("%.1f HP  %.1fm",e.getHealth(),mc().player.distanceTo(e)),x+7+pad,y+18,DIM);
  round(g,x+7+pad,y+30,116,4,0xFF2C2C34,2);
  if(f>0)round(g,x+7+pad,y+30,Math.max(4,Math.round(116*f)),4,f>.5f?0xFF35D07F:f>.25f?0xFFFFC043:0xFFE5484D,2);
 }
 // ---- cabeça da skin do alvo ----
 static final Map<UUID,java.awt.image.BufferedImage> heads=new java.util.concurrent.ConcurrentHashMap<>();
 static final Set<UUID> asked=new HashSet<>();
 static java.awt.image.BufferedImage headOf(PlayerEntity p){
  UUID id=p.getUuid();var img=heads.get(id);
  if(img==null&&asked.add(id)){
   String url=profileSkin(p),name=p.getName().getString();
   Thread t=new Thread(()->{
    var skin=url==null?null:download(url);
    if(skin==null)try{
     String uid=json("https://api.mojang.com/users/profiles/minecraft/"+name).get("id").getAsString();
     String b64=json("https://sessionserver.mojang.com/session/minecraft/profile/"+uid).getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
     skin=download(textureUrl(b64));
    }catch(Exception x){}
    if(skin==null)try(var in=Fallen.class.getResourceAsStream("/assets/fallen/textures/skin_default.png")){skin=javax.imageio.ImageIO.read(in);}catch(Exception x){}
    if(skin!=null)heads.put(id,skin);
   },"fallen-head");t.setDaemon(true);t.start();
  }
  return img;
 }
 /** skin que o próprio servidor mandou (a mesma que o jogo mostra). Reflexão porque o authlib mudou de nome entre versões */
 static String profileSkin(PlayerEntity p){
  try{
   Object profile=p.getGameProfile();
   Object props=call(profile,"getProperties","properties");
   @SuppressWarnings("unchecked") var map=(com.google.common.collect.Multimap<Object,Object>)props;
   for(Object pr:map.get("textures"))return textureUrl((String)call(pr,"getValue","value"));
  }catch(Exception e){}
  return null;
 }
 static Object call(Object o,String a,String b)throws Exception{
  try{return o.getClass().getMethod(a).invoke(o);}catch(NoSuchMethodException e){return o.getClass().getMethod(b).invoke(o);}
 }
 static String textureUrl(String b64){
  var root=new com.google.gson.Gson().fromJson(new String(Base64.getDecoder().decode(b64),java.nio.charset.StandardCharsets.UTF_8),com.google.gson.JsonObject.class);
  return root.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
 }
 /** só baixa dos servidores oficiais, como o próprio jogo */
 static java.awt.image.BufferedImage download(String url){
  try{
   var u=new java.net.URL(url.replace("http://","https://"));String h=u.getHost();
   if(!h.endsWith(".minecraft.net")&&!h.endsWith(".mojang.com"))return null;
   var c=u.openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);
   try(var in=c.getInputStream()){return javax.imageio.ImageIO.read(in);}
  }catch(Exception e){return null;}
 }
 /** os 8 espaços em círculo; devolve o que está embaixo do mouse, ou -1 */
 static int ring(Gfx g,int cx,int cy,int r,int w,int mx,int my){
  int l=lang==1?0:lang==0?1:2,over=-1;
  for(int i=0;i<8;i++){
   double a=i*Math.PI/4-Math.PI/2;int x=cx+(int)Math.round(Math.cos(a)*r)-w/2,y=cy+(int)Math.round(Math.sin(a)*r)-11,e=Emotes.wheel[i];
   boolean o=over(x,y,w,22,mx,my),run=e>=0&&Emotes.current==e;if(o)over=i;
   ClickGui.glass(g,x,y,w,22,o||run?tint(210):0x90101014,run?WHITE:0x38FFFFFF,9);
   ClickGui.center(g,e<0?ClickGui.loc("Vazio|Empty|Vacío"):Emotes.NAMES[e][l],x,y+7,w,o||run?ink():e<0?DIM:WHITE,.8f);
  }
  return over;
 }
 static void wheel(Gfx g,int sw,int sh,int mx,int my,boolean click){
  int cx=sw/2,cy=sh/2;ClickGui.px=(float)mc().getWindow().getScaleFactor();
  g.rect(0,0,sw,sh,0x40000000);dot(g,cx-112,cy-112,224,0x700A0A0D);dot(g,cx-32,cy-32,64,0x9017171E);
  g.text("Emotes",cx-width("Emotes")/2,cy-4,WHITE);
  int i=ring(g,cx,cy,84,64,mx,my);
  if(click&&i>=0&&Emotes.wheel[i]>=0){
   if(Emotes.current==Emotes.wheel[i])Emotes.stop();else Emotes.play(Emotes.wheel[i]);
   mc().setScreen(null);panel=0;}
 }
 /** a versão sabe desfocar o fundo */
 static boolean canBlur;
 /** desfoca só atrás do menu principal; no editor de HUD e na roda de emotes o jogo fica nítido */
 public static boolean wantsBlur(){return mc().world!=null&&!edit&&panel<=1&&!ClickGui.open.contains("Viewmodel")&&!ClickGui.open.contains("Color Saturation");}
 static void accent(){COLORS[5]=rainbow?rainbow(now()%12000/12000.0):0xFF000000|red<<16|green<<8|blue;}
 /** volta de cores com o mesmo brilho o tempo todo (espaço OKLab): sem trechos que disparam */
 static int rainbow(double turn){
  double a=.12*Math.cos(turn*2*Math.PI),b=.12*Math.sin(turn*2*Math.PI),L=.75;
  double l=Math.pow(L+.3963377774*a+.2158037573*b,3),m=Math.pow(L-.1055613458*a-.0638541728*b,3),s=Math.pow(L-.0894841775*a-1.2914855480*b,3);
  return 0xFF000000|srgb(4.0767416621*l-3.3077115913*m+.2309699292*s)<<16|srgb(-1.2684380046*l+2.6097574011*m-.3413193965*s)<<8|srgb(-.0041960863*l-.7034186147*m+1.7076147010*s);
 }
 static int srgb(double v){v=Math.max(0,Math.min(1,v));return (int)Math.round(255*(v<=.0031308?12.92*v:1.055*Math.pow(v,1/2.4)-.055));}
 static int color=4,profile=1; static String query=""; static double speed,lx,lz,vspeed,ly; static boolean walk,sneak,right;
 static final List<Long> rclicks=new ArrayList<>(); static final boolean[] held=new boolean[350];
 static boolean hit(int k){boolean d=key(k),r=d&&!held[k];held[k]=d;return r;}
 static Path dirf(String n){return FabricLoader.getInstance().getConfigDir().resolve(n);}
 static final Set<String> on=new HashSet<>(); static final Map<String,int[]> pos=new HashMap<>(); static final Map<String,float[]> rel=new HashMap<>(); static final List<Long> clicks=new ArrayList<>();
 static final long START=System.currentTimeMillis(); static long second; static int cat,fps,frames; static Integer fov;
 static boolean edit,left,shift,prev,sprint,bright; static String drag;
 static MinecraftClient mc(){return MinecraftClient.getInstance();}
 static boolean key(int k){return GLFW.glfwGetKey(mc().getWindow().getHandle(),k)==GLFW.GLFW_PRESS;}
 static boolean mouse(){return GLFW.glfwGetMouseButton(mc().getWindow().getHandle(),0)==GLFW.GLFW_PRESS;}
 /** quanto a imagem 3D é esticada na horizontal (1 = normal) */
 public static float stretch(){
  if(!on.contains("Esticada 4:3"))return 1;
  var w=mc().getWindow();
  return Math.max(1f,w.getFramebufferWidth()*3f/(Math.max(1,w.getFramebufferHeight())*4f));
 }
 static void load(){
  on.clear();pop=40;rel.clear();System.arraycopy(Viewmodel.BASE,0,Viewmodel.v,0,7);Saturation.sat=130;Saturation.contrast=100;pos.clear();size.clear();ink.clear();color=4;red=255;green=122;blue=182;rainbow=false;System.arraycopy(new int[]{0,4,2,1,1},0,mira,0,5);System.arraycopy(new int[]{0,2,0},0,World.ring,0,3);World.boxThick=2;ClickGui.reset();Ui.reset();Pvp.reset();Hud.reset();
  try{for(String line:Files.readAllLines(dirf("fallen-"+profile+".txt"))){String[] a=line.split(";");
   if(ClickGui.read(a)||Ui.read(a)||Hud.read(a)||Pvp.read(a))continue;
   if(a[0].equals("@cor"))color=Math.floorMod(Integer.parseInt(a[1]),COLORS.length);
   else if(a[0].equals("@rgb")){red=Integer.parseInt(a[1]);green=Integer.parseInt(a[2]);blue=Integer.parseInt(a[3]);rainbow=a[4].equals("1");}
   else if(a[0].equals("@mira")){for(int i=0;i<5;i++)mira[i]=Integer.parseInt(a[i+1]);}
   else if(a[0].equals("@ring")){for(int i=0;i<3;i++)World.ring[i]=Integer.parseInt(a[i+1]);}
   else if(a[0].equals("@vm")){for(int i=0;i<7;i++)Viewmodel.v[i]=Math.max(Viewmodel.MIN[i],Math.min(Viewmodel.MAX[i],Integer.parseInt(a[i+1])));}
   else if(a[0].equals("@sat")){Saturation.sat=Integer.parseInt(a[1]);Saturation.contrast=Integer.parseInt(a[2]);}
   else if(a[0].equals("@rel"))rel.put(a[1],new float[]{Float.parseFloat(a[2]),Float.parseFloat(a[3])});
   else if(a[0].equals("@pop"))pop=Math.max(10,Math.min(100,Integer.parseInt(a[1])));
   else if(a[0].equals("@box"))World.boxThick=Integer.parseInt(a[1]);
   else if(a[0].equals("@tam"))size.put(a[1],Float.parseFloat(a[2]));
   else if(a[0].equals("@txt"))ink.put(a[1],Math.floorMod(Integer.parseInt(a[2]),COLORS.length));
   else{if(a[1].equals("1"))on.add(a[0]);if(a.length>3)pos.put(a[0],new int[]{Integer.parseInt(a[2]),Integer.parseInt(a[3])});}}}catch(Exception e){}
 }
 @Override public void onInitializeClient(){
  try{profile=Integer.parseInt(Files.readString(dirf("fallen-perfil.txt")).trim());}catch(Exception e){}
  load();
  FlagPhoto.load();CapePhoto.load();
  Adapter.hud();
  Keys.register();
  ClientTickEvents.END_CLIENT_TICK.register(m->tick());
 }
 static void save(){
  edit=false;List<String> out=new ArrayList<>();
  for(String[] g:MODS)for(int i=1;i<g.length;i++){int[] p=rel.containsKey(g[i])?null:pos.get(g[i]);out.add(g[i]+";"+(on.contains(g[i])?1:0)+(p==null?"":";"+p[0]+";"+p[1]));}
  size.forEach((k,v)->out.add("@tam;"+k+";"+v));ink.forEach((k,v)->out.add("@txt;"+k+";"+v));out.add("@cor;"+color);out.add("@rgb;"+red+";"+green+";"+blue+";"+(rainbow?1:0));out.add("@ring;"+World.ring[0]+";"+World.ring[1]+";"+World.ring[2]);out.add("@box;"+World.boxThick);out.add("@pop;"+pop);
  StringBuilder vm=new StringBuilder("@vm");for(int x:Viewmodel.v)vm.append(';').append(x);out.add(vm.toString());
  out.add("@sat;"+Saturation.sat+";"+Saturation.contrast);rel.forEach((k,r)->out.add("@rel;"+k+";"+r[0]+";"+r[1]));out.add("@mira;"+mira[0]+";"+mira[1]+";"+mira[2]+";"+mira[3]+";"+mira[4]);
  ClickGui.write(out);Ui.write(out);Hud.write(out);Pvp.write(out);
  try{Files.write(dirf("fallen-"+profile+".txt"),out);Files.writeString(dirf("fallen-perfil.txt"),""+profile);}catch(Exception e){}
 }
 /** o client segue o idioma do Minecraft, mesmo quando é trocado nas opções do jogo */
 static void syncLang(){String c=mc().options.language;lang=c.startsWith("pt")?1:c.startsWith("es")?2:0;}
 static void changeLang(int i){
  String code=new String[]{"en_us","pt_br","es_es"}[i];var m=mc();
  if(code.equals(m.options.language))return;
  m.options.language=code;Lang.set(m,code);m.options.write();lang=i;m.reloadResources();
 }
 static void tick(){
  MinecraftClient m=mc();Online.tick();syncLang();Emotes.tick();Cosmetics.tick();Pvp.tick();while(Keys.emote.wasPressed())if(m.player!=null&&m.currentScreen==null){intro();panel=4;scroll=0;prev=mouse();m.setScreen(Adapter.screen(false));}
  if(m.getOverlay()==null&&fov==null)Mods.apply(on);if(m.currentScreen instanceof TitleScreen)m.setScreen(Adapter.screen(true));boolean s=key(GLFW.GLFW_KEY_RIGHT_SHIFT);
  if(s&&!shift&&m.player!=null&&m.currentScreen==null){prev=mouse();query="";for(int k=48;k<=90;k++)hit(k);intro();m.setScreen(Adapter.screen(false));}
  shift=s;Freelook.tick();if(m.player==null)return;
  speed=Math.hypot(m.player.getX()-lx,m.player.getZ()-lz)*20;lx=m.player.getX();lz=m.player.getZ();vspeed=(m.player.getY()-ly)*20;ly=m.player.getY();
  if(m.currentScreen==null&&hit(66)&&on.contains("Waypoints"))Mods.waypoint(true);
  boolean w=on.contains("Auto Andar")&&m.currentScreen==null;if(w||walk)m.options.forwardKey.setPressed(w);walk=w;
  boolean c=on.contains("Auto Agachar")&&m.currentScreen==null;if(c||sneak)m.options.sneakKey.setPressed(c);sneak=c;
  boolean run=on.contains("Auto Sprint")&&m.options.forwardKey.isPressed();
  if(run||sprint)m.options.sprintKey.setPressed(run);sprint=run;
  boolean z=on.contains("Zoom (C)")&&m.currentScreen==null&&key(GLFW.GLFW_KEY_C);
  if(z&&fov==null){fov=m.options.getFov().getValue();m.options.getFov().setValue(30);}
  else if(!z&&fov!=null){m.options.getFov().setValue(fov);fov=null;}
  if(on.contains("Brilho total")){m.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,400,0,false,false));bright=true;}
  else if(bright){m.player.removeStatusEffect(StatusEffects.NIGHT_VISION);bright=false;}
 }
 static String value(String n){
  MinecraftClient m=mc();var p=m.player;
  return switch(n){
   case "FPS"->fps+" FPS";
   case "Coordenadas"->"XYZ "+(int)Math.floor(p.getX())+" "+(int)Math.floor(p.getY())+" "+(int)Math.floor(p.getZ());
   case "Direção"->tr(new String[]{"Sul","Oeste","Norte","Leste"}[Math.floorMod(Math.round(p.getYaw()/90f),4)]);
   case "Relógio"->LocalTime.now().toString().substring(0,5);
   case "Memória"->(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576+" MB";
   case "Ping"->{var e=m.getNetworkHandler().getPlayerListEntry(p.getUuid());yield (e==null?0:e.getLatency())+" ms";}
   case "Servidor"->m.getCurrentServerEntry()==null?tr("Um jogador"):m.textRenderer.getWidth(m.getCurrentServerEntry().address)>108?m.textRenderer.trimToWidth(m.getCurrentServerEntry().address,100)+"...":m.getCurrentServerEntry().address;
   case "Tempo de jogo"->(System.currentTimeMillis()-START)/60000+" min";
   case "CPS"->clicks.size()+" CPS";
   case "Teclas"->(key(87)?"[W]":" W ")+(key(65)?"[A]":" A ")+(key(83)?"[S]":" S ")+(key(68)?"[D]":" D ");
   case "Vida"->tr("Vida")+" "+(int)Math.ceil(p.getHealth());
   case "Fome"->tr("Fome")+" "+p.getHungerManager().getFoodLevel();
   case "Armadura"->tr("Armadura")+" "+p.getArmor();
   case "Velocidade"->String.format("%.1f ",speed)+tr("blocos/s");
   case "Chunk"->"Chunk "+((int)Math.floor(p.getX())>>4)+" "+((int)Math.floor(p.getZ())>>4);
   case "Rotação"->"Yaw "+Math.floorMod(Math.round(p.getYaw()),360)+" Pitch "+Math.round(p.getPitch());
   case "Data"->java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
   case "Nível XP"->tr("Nível")+" "+p.experienceLevel;
   case "CPS direito"->rclicks.size()+" "+tr("CPS dir.");
   case "Item na mão"->p.getMainHandStack().isEmpty()?tr("Mão vazia"):p.getMainHandStack().getName().getString()+" x"+p.getMainHandStack().getCount();
   case "Durabilidade"->p.getMainHandStack().getMaxDamage()==0?tr("Sem durabilidade"):tr("Durab.")+" "+(p.getMainHandStack().getMaxDamage()-p.getMainHandStack().getDamage());
   default->{String s=Pvp.value(n);yield s!=null?s:Mods.value(n);}};
 }
 static void items(Gfx g,int mx,int my,boolean down,boolean click){
  int ax=4,ay=4;Ui.begin();
  for(String[] c:MODS)for(int k=1;k<c.length;k++){String n=c[k];if(!active(n))continue;int[] dim=Pvp.widget(n)?Pvp.dim(n,edit):null;String v=Pvp.widget(n)?null:value(n);if(v==null&&dim==null)continue;
   int h=dim!=null?dim[1]:13,w=dim!=null?dim[0]:mc().textRenderer.getWidth(v)+8,sw=mc().getWindow().getScaledWidth(),sh=mc().getWindow().getScaledHeight();
   float g0=Hud.text/100f,z=size.getOrDefault(n,1f)*g0;int zw=(int)Math.ceil(w*z),zh=(int)Math.ceil(h*z);
   float[] r=rel.get(n);int[] p=pos.get(n);
   if(r!=null)p=new int[]{Math.round(r[0]*Math.max(0,sw-zw)),Math.round(r[1]*Math.max(0,sh-zh))};
   else if(p!=null){p=new int[]{Math.max(0,Math.min(p[0],sw-zw)),Math.max(0,Math.min(p[1],sh-zh))};if(edit)keep(n,p[0],p[1],sw-zw,sh-zh);}
   else if(n.equals("Bússola"))p=new int[]{(sw-zw)/2,2};
   else if(n.equals("Target HUD"))p=new int[]{Math.min(sw/2+22,sw-zw),Math.min(sh/2+14,sh-zh)};
   else{if(ay+zh>sh){ax+=120;ay=4;}p=new int[]{ax,ay};ay+=zh+2;}
   if(edit&&click&&over(p[0]+zw-4,p[1]+zh-4,9,9,mx,my)){resize=n;keep(n,p[0],p[1],sw-zw,sh-zh);}
   else if(click&&resize==null&&over(p[0],p[1],zw,zh,mx,my))drag=n;
   if(edit&&editRight&&over(p[0],p[1],zw,zh,mx,my))ink.put(n,(ink.getOrDefault(n,0)+1)%COLORS.length);
   if(down&&n.equals(drag)){p[0]=Math.max(0,Math.min(mx-zw/2,sw-zw));p[1]=Math.max(0,Math.min(my-zh/2,sh-zh));Ui.snap(n,p,zw,zh,sw,sh);keep(n,p[0],p[1],sw-zw,sh-zh);}
   if(down&&n.equals(resize)){float s=Math.max(.6f,Math.min(3f,(mx-p[0])/(w*g0)));size.put(n,s);keep(n,p[0],p[1],sw-(int)Math.ceil(w*s*g0),sh-(int)Math.ceil(h*s*g0));}
   Ui.box(n,p,zw,zh);
   g.push(p[0],p[1],z);Integer tc=ink.get(n);int col=tc==null?Hud.plain():COLORS[tc];
   if(dim!=null)Pvp.draw(g,n,edit,w,h,col);else{if(Hud.bg)round(g,0,0,w,13,Hud.fill(),Hud.radius);g.text(v,4,3,col);}g.pop();
   if(edit)dot(g,p[0]+zw-3,p[1]+zh-3,7,WHITE);}
 }
 static void hud(Gfx g){
  accent();
  long now=System.currentTimeMillis();frames++;if(now-second>=1000){fps=frames;frames=0;second=now;}
  boolean d=mouse();if(d&&!left&&mc().currentScreen==null)clicks.add(now);left=d;clicks.removeIf(t->now-t>1000);
  boolean r=GLFW.glfwGetMouseButton(mc().getWindow().getHandle(),1)==GLFW.GLFW_PRESS;if(r&&!right&&mc().currentScreen==null)rclicks.add(now);right=r;rclicks.removeIf(t->now-t>1000);
  if(mc().player!=null&&!mc().options.hudHidden&&(mc().currentScreen==null||mc().currentScreen instanceof ChatScreen)){World.draw(g);Cosmetics.draw(g);Props.draw(g);}
  View.reset();
  if(mc().player!=null){Pvp.frame();if(!mc().options.hudHidden&&mc().currentScreen==null)Pvp.warning(g,mc().getWindow().getScaledWidth());}
  if(mc().player!=null&&!mc().options.hudHidden&&(mc().currentScreen==null||mc().currentScreen instanceof ChatScreen))Ui.notices(g,mc().getWindow().getScaledWidth(),mc().getWindow().getScaledHeight());
  if(mc().player!=null&&!mc().options.hudHidden&&mc().currentScreen==null){items(g,-1,-1,false,false);
   if(on.contains("Mira personalizada")){crosshair(g,mc().getWindow().getScaledWidth()/2,mc().getWindow().getScaledHeight()/2);}}
 }
 static int scroll;
 static void scroll(double v){scroll=Math.max(0,scroll-(int)Math.signum(v));}
 /** guarda o lugar como fração do espaço livre: canto continua canto em qualquer tamanho de janela */
 static void keep(String n,int x,int y,int freeW,int freeH){rel.put(n,new float[]{clamp(x/(float)Math.max(1,freeW)),clamp(y/(float)Math.max(1,freeH))});}
 /** retângulo de cantos lisos: os cantos são texturas em alta resolução */
 static void round(Gfx g,int x,int y,int w,int h,int c){round(g,x,y,w,h,c,7);}
 static void round(Gfx g,int x,int y,int w,int h,int c,int r){
  r=Math.min(r,Math.min(w,h)/2);if(r<1){g.rect(x,y,w,h,c);return;}
  if(w>2*r)g.rect(x+r,y,w-2*r,h,c);
  if(h>2*r){g.rect(x,y+r,r,h-2*r,c);g.rect(x+w-r,y+r,r,h-2*r,c);}
  g.tint("ui/c_tl",x,y,r,r,c);g.tint("ui/c_tr",x+w-r,y,r,r,c);g.tint("ui/c_bl",x,y+h-r,r,r,c);g.tint("ui/c_br",x+w-r,y+h-r,r,r,c);
 }
 static void dot(Gfx g,int x,int y,int d,int c){g.tint("ui/circle",x,y,d,d,c);}
 static void light(Gfx g,int x,int y,int w,int h,int c){g.tint("ui/glow",x,y,w,h,c);}
 static int tint(int a){return COLORS[color]&0xFFFFFF|a<<24;}
 static boolean over(int x,int y,int w,int h,int mx,int my){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
 static int ink(){int c=COLORS[color];if(rainbow&&color==5)return INK;return (c>>16&255)*3+(c>>8&255)*6+(c&255)>1400?INK:WHITE;}
 static int width(String s){return mc().textRenderer.getWidth(tr(s));}
 static boolean pill(Gfx g,String s,int x,int y,int w,int h,boolean sel,int mx,int my,boolean click){
  boolean o=over(x,y,w,h,mx,my);round(g,x,y,w,h,sel?COLORS[color]:o?0x38FFFFFF:0x16FFFFFF,h/2);
  g.text(s,x+(w-width(s))/2,y+(h-8)/2,sel?ink():o?WHITE:DIM);return o&&click;
 }
 static int segment(Gfx g,String[] l,int x,int y,int w,int sel,int mx,int my,boolean click){
  round(g,x,y,w*l.length+4,18,0x14FFFFFF,9);int hit=-1;
  for(int i=0;i<l.length;i++){int sx=x+2+i*w;boolean o=over(sx,y+2,w,14,mx,my);
   if(i==sel)round(g,sx,y+2,w,14,COLORS[color],7);
   g.text(l[i],sx+(w-width(l[i]))/2,y+5,i==sel?ink():o?WHITE:DIM);if(o&&click)hit=i;}
  return hit;
 }
 static final Map<String,Float> anim=new HashMap<>(),hover=new HashMap<>();
 static final String[] INFO={"Quadros por segundo","Sua posição XYZ","Para onde você olha","Hora do computador","RAM em uso","Latência do servidor","Endereço conectado","Minutos desde a abertura","Data de hoje","Cliques por segundo","Teclas W A S D","Corre ao andar","Segure C para aproximar","Visão noturna","Anda sozinho","Fica agachado"};
 static boolean press(){boolean d=mouse(),c=d&&!prev;prev=d;if(!d){drag=null;resize=null;}return c;}
 // ---- animações do ClickGUI ----
 static long opened,listAt,last; static float profX;
 static long now(){return System.nanoTime()/1000000;}
 /** progresso de 0 a 1, com saída suave, começando "delay" ms depois de "since" */
 static float ease(long since,int delay,int dur){float t=Math.max(0,Math.min(1,(now()-since-delay)/(float)dur));return 1-(1-t)*(1-t)*(1-t);}
 static float approach(float v,float to,float dt){return v+(to-v)*(1-(float)Math.exp(-dt/55f));}
 static int fade(int c,float a){return c&0xFFFFFF|Math.round((c>>>24)*Math.max(0,Math.min(1,a)))<<24;}
 static int glow(float a){return fade(tint(255),a);}
 /** mesma tela, com transparência e deslocamento */
 static Gfx layer(Gfx g,float a,int dx,int dy){return new Gfx(){
  public void rect(int x,int y,int w,int h,int c){int k=fade(c,a);if(w>0&&h>0&&k>>>24>0)g.rect(x+dx,y+dy,w,h,k);}
  public void text(String s,int x,int y,int c){int k=fade(c,a);if(k>>>24>7)g.text(s,x+dx,y+dy,k);}
  public void image(String n,int x,int y,int w,int h){if(a>.6f)g.image(n,x+dx,y+dy,w,h);}
  public void tint(String n,int x,int y,int w,int h,int c){int k=fade(c,a);if(w>0&&h>0&&k>>>24>3)g.tint(n,x+dx,y+dy,w,h,k);}
  public void push(int x,int y,float s){g.push(x,y,s);}
  public void pop(){g.pop();}
  public void item(net.minecraft.item.ItemStack s,int x,int y){g.item(s,x,y);}
  public void seg(float x,float y,float r,int len,int t,int c){g.seg(x,y,r,len,t,fade(c,a));}};}
 /** dois pontos de luz macios percorrendo a borda */
 static void comet(Gfx g,int x,int y,int w,int h,float pos,float a){if(on.contains("Modo minimalista"))return;
  int per=2*(w+h);
  for(int i=0;i<44;i++){int d=Math.floorMod((int)(pos*per)-i*2,per),px,py,s=10-i/7;float k=1-i/44f;
   if(d<w){px=x+d;py=y;}else if(d<w+h){px=x+w;py=y+d-w;}else if(d<2*w+h){px=x+w-(d-w-h);py=y+h;}else{px=x;py=y+h-(d-2*w-h);}
   if(px<x+10)px=x+10;if(px>x+w-10)px=x+w-10;if(d>=w&&d<w+h){px=x+w;py=Math.max(y+10,Math.min(py,y+h-10));}else if(d>=2*w+h){px=x;py=Math.max(y+10,Math.min(py,y+h-10));}
   light(g,px-s/2,py-s/2,s,s,glow(a*k*.3f));}
 }
 static void particles(Gfx g,int sw,int sh,float a){if(on.contains("Modo minimalista"))return;
  double t=now()/1000.0;
  for(int i=0;i<46;i++){double speed=6+(i*7%13),px=(i*97.31+Math.sin(t*.6+i)*9)%sw,py=sh-((t*speed+i*53.7)%(sh+20));
   int s=i%7==0?7:3+i%3;light(g,(int)px,(int)py,s,s,glow(a*(.25f+(i%5)*.12f)));}
 }
 static void crosshair(Gfx g,int x,int y){
  int f=mira[0],n=mira[1],e=mira[2],t=mira[3],c=mira[4]==1?WHITE:COLORS[color],h=t/2;
  if(f==2){dot(g,x-n/2,y-n/2,Math.max(2,n),c);return;}
  g.rect(x-e-n,y-h,n,t,c);g.rect(x+e+1,y-h,n,t,c);g.rect(x-h,y+e+1,t,n,c);
  if(f==0)g.rect(x-h,y-e-n,t,n,c);
 }
 static int slider(Gfx g,String l,int v,int min,int max,int x,int y,int mx,int my,boolean down){
  if(down&&over(x+66,y-3,128,14,mx,my))v=min+Math.round((max-min)*clamp((mx-x-70)/120f));
  g.text(l,x,y,WHITE);round(g,x+70,y+2,120,4,0xFF2C2C34,2);
  int p=Math.round(120f*(v-min)/(max-min));if(p>0)round(g,x+70,y+2,p,4,COLORS[color],2);
  dot(g,x+66+p,y,8,WHITE);g.text(""+v,x+198,y,DIM);return v;
 }
 /** janela de aparência e perfil (os ajustes dos módulos ficam dentro do card) */
 static void settings(Gfx g,int sw,int sh,int mx,int my,boolean down,boolean click){
  float k=Math.min(1,(sh-4)/236f);
  g.rect(0,0,sw,sh,0xA0000000);g.push(0,0,k);
  mx=(int)(mx/k);my=(int)(my/k);
  int x=(int)(sw/k)/2-120,y=(int)(sh/k)/2-116;
  round(g,x,y,240,232,0xB00A0A0D,18);
  g.text("Cores e perfil",x+12,y+12,WHITE);
  if(pill(g,"X",x+212,y+7,18,18,false,mx,my,click))panel=0;
  for(int i=0;i<COLORS.length;i++){int cx=x+12+i*24;if(i==color)dot(g,cx-2,y+30,20,WHITE);dot(g,cx,y+32,16,COLORS[i]);if(click&&over(cx,y+32,16,16,mx,my)){color=i;rainbow=false;}}
  int r=slider(g,"Vermelho",red,0,255,x+12,y+60,mx,my,down),gr=slider(g,"Verde",green,0,255,x+12,y+76,mx,my,down),b=slider(g,"Azul",blue,0,255,x+12,y+92,mx,my,down);
  if(r!=red||gr!=green||b!=blue){red=r;green=gr;blue=b;rainbow=false;color=5;}
  if(pill(g,"Rainbow",x+12,y+108,70,18,rainbow,mx,my,click)){rainbow=!rainbow;color=rainbow?5:color;}
  if(pill(g,"Avisos",x+85,y+108,42,18,Ui.notices,mx,my,click))Ui.notices=!Ui.notices;
  int li=segment(g,new String[]{"EN","PT","ES"},x+130,y+108,32,lang,mx,my,click);
  if(li>=0)changeLang(li);
  g.text("Tema",x+12,y+131,DIM);
  int th=segment(g,new String[]{"Preto","Branco","Roxo","Vermelho"},x+12,y+142,53,ClickGui.theme,mx,my,click);
  if(th>=0){ClickGui.theme=th;color=ClickGui.THEME_COLOR[th];rainbow=false;}
  ClickGui.alpha=slider(g,"Opacidade",ClickGui.alpha,40,100,x+12,y+166,mx,my,down);
  ClickGui.scale=slider(g,"Escala",ClickGui.scale,70,140,x+12,y+182,mx,my,down);
  if(pill(g,"Copiar perfil",x+12,y+198,104,18,false,mx,my,click))share(false);
  if(pill(g,"Colar perfil",x+124,y+198,104,18,false,mx,my,click))share(true);
  g.text(note,x+12,y+220,DIM);
  g.pop();
 }
 /** perfil vai e volta pela área de transferência, para mandar aos colegas */
 static void share(boolean paste){
  try{
   Path file=dirf("fallen-"+profile+".txt");
   if(!paste){save();mc().keyboard.setClipboard("FALLEN1\n"+Files.readString(file));note="Copiado! Cole para o colega.";return;}
   String t=mc().keyboard.getClipboard().replace("\r","").trim();
   if(!t.startsWith("FALLEN1\n")||t.length()>20000){note="Não é um perfil Fallen.";return;}
   Files.writeString(file,t.substring(8));load();anim.clear();note=tr("Perfil")+" "+profile+" "+tr("importado.");
  }catch(Exception e){note="Não deu certo.";}
 }
 static void gui(Gfx raw,int sw,int sh,int mx,int my){
  boolean click=press(),down=mouse(),inGame=mc().player!=null;raw=words(raw);
  boolean rd=GLFW.glfwGetMouseButton(mc().getWindow().getHandle(),1)==GLFW.GLFW_PRESS,rclick=rd&&!rprev;rprev=rd;accent();
  long time=now();float dt=Math.min(100,time-last);last=time;
  if(edit&&inGame){Hud.editor(raw,sw,sh,mx,my,down,click,rclick);return;}
  // aberto pelo menu inicial não há mundo atrás: desenha o fundo do Fallen
  if(!inGame)inner(raw,sw,sh);
  // cada painel entra subindo e aparecendo
  if(panel!=seenPanel){seenPanel=panel;panelAt=time;if(panel==0){listAt=time;ClickGui.swapDir=0;}}
  if(panel>0){float p=ease(panelAt,0,260);if(p<1)raw=layer(raw,p,0,Math.round(16*(1-p)));}
  if(panel==4){wheel(raw,sw,sh,mx,my,click);return;}
  if(panel==3){wardrobe(raw,sw,sh,mx,my,click);return;}
  if(panel>0){settings(raw,sw,sh,mx,my,down,click);return;}
  ClickGui.draw(raw,sw,sh,mx,my,click,rclick,down,dt,time,inGame);
  Ui.notices(raw,sw,sh);
 }
 static int seenPanel; static long panelAt;
 /** ESC no ClickGUI: fecha com animação (devolve true quando segura o fechamento do jogo) */
 static boolean softClose(){if(panel!=0||edit)return false;ClickGui.close();return true;}
 /** reinicia a animação de abertura */
 static void intro(){panel=seenPanel=0;opened=last=now();listAt=opened+180;profX=(profile-1)*48;hover.clear();ClickGui.intro();}
 // ---- tela de carregamento "A Queda" (desenhada por cima da tela da Mojang) ----
 static Object splashKey;static long splashStart,splashDone=-1;static boolean reloading;
 static float clamp(float v){return Math.max(0,Math.min(1,v));}
 static float back(float t){t=clamp(t)-1;return 1+t*t*(2.7f*t+1.7f);}
 /** true quando a saída terminou e a tela pode ser fechada. A animação grande só toca ao abrir o jogo */
 static boolean splash(Gfx g,Object key,float progress,boolean done){
  long time=now();
  // cada carregamento é um objeto novo: assim uma travada não reinicia a animação
  if(key!=splashKey){reloading=splashKey!=null;splashKey=key;splashStart=time;splashDone=-1;}
  if(done){progress=1;if(splashDone<0)splashDone=time;}
  long fadeAt=splashDone<0?Long.MAX_VALUE:reloading?splashDone+150:Math.max(splashDone+350,splashStart+2100);
  float out=time<fadeAt?0:clamp((time-fadeAt)/(reloading?300f:600f)),a=1-out;
  if(out>=1)return true;
  int sw=mc().getWindow().getScaledWidth(),sh=mc().getWindow().getScaledHeight();
  float k=Math.min(sw/1400f,sh/1080f),ox=(sw-1920*k)/2,oy=(sh-1080*k)/2,t=time-splashStart;
  g.rect(0,0,sw,sh,fade(0xFF000000,a));
  // troca de textura / F3+T: tela simples, só o nome e a barra
  if(reloading){
   int ww=Math.min(160,sw/2),wh=ww*3/16,bx=(sw-ww)/2,by=sh/2;
   light(g,bx-40,by-wh-20,ww+80,wh+40,fade(0x40FFFFFF,a));
   g.tint("word",bx,by-wh-4,ww,wh,fade(0xFFFFFFFF,a));
   round(g,bx,by+8,ww,3,fade(0xFF26262C,a),1);
   int fill=Math.round(ww*clamp(progress));if(fill>2)round(g,bx,by+8,fill,3,fade(0xFFFFFFFF,a),1);
   return false;
  }
  // 1. um cometa cai do alto
  if(t<650){float p=clamp(t/600f);p*=p;
   for(int i=0;i<28;i++){float q=Math.max(0,p-i*.018f),s=150-i*4.5f;
    place(g,"ui/glow",ox,oy,k,1560-600*q,-200+860*q,s,s,a*(1-i/28f));}}
  // 2. impacto: clarão, ondas no chão e faíscas
  float hit=t-600;
  if(hit>0){
   place(g,"ui/glow",ox,oy,k,960,660,1500,420,a*(.14f+.75f*clamp(1-hit/500f)));
   for(int i=0;i<3;i++){float r=clamp((hit-i*170)/900f);if(r>0&&r<1)place(g,"ui/ring",ox,oy,k,960,660,200+1900*ease(splashStart,600+i*170,900),40+360*ease(splashStart,600+i*170,900),a*(1-r));}
   if(hit<1100)for(int i=0;i<46;i++){float s=hit/1000f,vx=(i*137%200-100)*7f,vy=-(250+i*91%520);
    place(g,"ui/glow",ox,oy,k,960+vx*s,660+vy*s+620*s*s,22+i%4*9,22+i%4*9,a*clamp(1-hit/1100f));}
  }
  // penas caindo
  for(int i=0;i<16;i++){float s=.35f+i%5*.16f,py=(t*(.07f+i%4*.025f)+i*173)%1350-150,px=(i*263.7f)%1920+(float)Math.sin(t/700.0+i)*60;
   place(g,"intro/feather",ox,oy,k,px,py,64*s,160*s,a*(.12f+i%3*.09f)*clamp(t/900f));}
  // 3. as letras caem uma a uma e acendem conforme o jogo carrega
  String name="fallen";
  for(int i=0;i<6;i++){
   float fall=clamp((t-620-i*105)/420f);if(fall<=0)continue;
   float x=960+(i-2.5f)*185*(1+.5f*out),y=480-620*(1-back(fall))*(1-fall*.3f)-260*out*out;
   float lit=clamp(progress*6-i)*clamp((t-1050-i*105)/200f);
   place(g,"intro/letter_"+name.charAt(i)+"_o",ox,oy,k,x,y,256,320,a*fall);
   if(lit>0){place(g,"ui/glow",ox,oy,k,x,y,330,380,a*.16f*lit);place(g,"intro/letter_"+name.charAt(i)+"_f",ox,oy,k,x,y,256,320,a*lit);
    if(lit<1)place(g,"ui/glow",ox,oy,k,x,y,300,300,a*(float)Math.sin(lit*Math.PI)*.8f);}
  }
  // horizonte de luz que cresce com o progresso
  float grow=ease(splashStart,900,500),len=Math.max(20,1200*clamp(progress))*grow;
  place(g,"ui/glow",ox,oy,k,960,662,len,14,a*grow);
  place(g,"ui/glow",ox,oy,k,960,662,len*.6f,6,a*grow);
  int d=Math.max(3,Math.round(14*k));
  for(int i=0;i<3;i++){float p=.5f+.5f*(float)Math.sin(time/220.0-i*1.4);dot(g,sw/2+(i-1)*d*3-d/2,Math.round(oy+790*k),d,fade(0xFFFFFFFF,a*grow*(.15f+.85f*p*p)));}
  return false;
 }
 /** desenha uma imagem centrada num ponto da arte 1920x1080 */
 static void place(Gfx g,String n,float ox,float oy,float k,float cx,float cy,float w,float h,float a){
  if(a<=.015f)return;int iw=Math.max(1,Math.round(w*k)),ih=Math.max(1,Math.round(h*k));
  g.tint(n,Math.round(ox+cx*k-iw/2f),Math.round(oy+cy*k-ih/2f),iw,ih,fade(0xFFFFFFFF,a));
 }

 // ---- menu principal ----
 static long uiStart,menuSeen;
 static final Map<String,Float> menuHover=new HashMap<>(),menuSlide=new HashMap<>();
 static void menu(Gfx g,int sw,int sh,int mx,int my){
  boolean click=press();long time=now();syncLang();g=words(g);
  // enquanto o carregamento ainda está saindo, a entrada dos botões espera
  if(mc().getOverlay()!=null){click=false;uiStart=time;}
  else if(time-menuSeen>400)uiStart=time;
  float dt=Math.min(100,time-menuSeen);menuSeen=time;
  backdrop(g,sw,sh);
  portal(g,sw,sh,mx,my,click,time);
  menuUi(g,sw,sh,mx,my,click,time,dt);
 }
 static void backdrop(Gfx g,int sw,int sh){
  float k=Math.max(sw/1920f,sh/1080f);int w=(int)Math.ceil(1920*k),h=(int)Math.ceil(1080*k);
  g.rect(0,0,sw,sh,0xFF000000);g.image("bg",(sw-w)/2,(sh-h)/2,w,h);
 }
 /** fundo das telas internas (Multijogador, Opções, Um jogador...) */
 static void inner(Gfx g,int sw,int sh){backdrop(g,sw,sh);g.rect(0,0,sw,sh,dark(0xB8000000,0));}
 /** fundo escuro dos menus na cor do tema (o tema Branco mantém o escuro, senão o texto branco some) */
 static int dark(int c,int i){return ClickGui.theme==1?c:c&0xFF000000|ClickGui.THEMES[ClickGui.theme][i];}
 static final String[] ICONS={"ui/i_play","ui/i_people","ui/i_grid","ui/i_gear","ui/i_power"};
 static void menuUi(Gfx g,int sw,int sh,int mx,int my,boolean click,long time,float dt){
  MinecraftClient m=mc();accent();
  String[][] it={{"Um jogador","Seus mundos"},{"Multijogador","Servidores"},{"Módulos","HUD e PvP"},{"Opções","Vídeo e controles"},{"Sair","Fechar o jogo"}};
  float head=ease(uiStart,0,450);
  Gfx top=layer(g,head,0,-Math.round(8*(1-head)));
  int y=Math.max(42,sh/2-74),x=22,w=178,h=28;
  top.image("word",x+4,y-33,83,16);
  String user=m.getSession().getUsername();
  round(top,x+2,y-14,width(user)+22,12,0x66000000,6);dot(top,x+7,y-11,6,0xFF35D07F);
  top.text(user,x+17,y-12,0xFFD6D6DC);
  if(Online.count>=0){String on2=Online.count+" online";int ow=width(on2)+22,ox2=x+width(user)+30;round(top,ox2,y-14,ow,12,0x66000000,6);top.tint("tag",ox2+3,y-13,10,10,0xFFFFFFFF);top.text(on2,ox2+16,y-12,0xFFD6D6DC);}
  String v="Minecraft "+FabricLoader.getInstance().getModContainer("minecraft").get().getMetadata().getVersion().getFriendlyString();
  top.text(v,sw-width(v)-10,sh-16,0xFF9A9A9A);
  for(int i=0;i<it.length;i++){
   float e=ease(uiStart,100+i*70,500);int ry=y+4+i*33;boolean o=over(x,ry,w,h,mx,my);
   // duas curvas: a cor responde rápido e o movimento vem um pouco atrás
   float on=approach(menuHover.getOrDefault(it[i][0],0f),o?1:0,dt);menuHover.put(it[i][0],on);
   float mv=approach(menuSlide.getOrDefault(it[i][0],0f),o?1:0,dt*.6f);menuSlide.put(it[i][0],mv);
   int down=o&&mouse()?1:0,grow=Math.round(8*mv)-2*down;
   Gfx row=layer(g,e,-Math.round(40*(1-e)),0);
   int bx=x+down,by=ry+down,bw=w+grow,bh=h-2*down,r=bh/2;
   round(row,bx+1,by+3,bw,bh,0x50000000,r);
   for(int k=4;k>0;k--)round(row,bx-k,by-k,bw+2*k,bh+2*k,glow(on*.05f*(5-k)),r+k);
   round(row,bx-1,by-1,bw+2,bh+2,mix(0x38FFFFFF,glow(1),on),r+1);
   round(row,bx,by,bw,bh,mix(dark(0xF4121218,2),0xFF000000|COLORS[color],on),r);
   int c=ink();
   dot(row,bx+4,by+4,bh-8,mix(0x1EFFFFFF,0xFF101012,on));
   row.tint(ICONS[i],bx+4+(bh-8)/2-6,by+bh/2-6,12,12,0xFFFFFFFF);
   row.text(it[i][0],bx+32,by+bh/2-9,mix(0xFFFFFFFF,c,on));
   row.text(it[i][1],bx+32,by+bh/2+2,mix(0xFF80808A,fade(c,.65f),on));
   row.tint("ui/i_next",bx+bw-20+Math.round(3*mv),by+bh/2-5,10,10,mix(0x60FFFFFF,c,on));
   if(o&&click&&e>.9f){Screen last=m.currentScreen;
    switch(i){case 0->m.setScreen(new SelectWorldScreen(last));case 1->m.setScreen(new MultiplayerScreen(last));case 2->{query="";scroll=0;intro();m.setScreen(Adapter.screen(false));}case 3->m.setScreen(new OptionsScreen(last,m.options));default->m.scheduleStop();}
    return;}
  }
 }
 // ---- skin da conta conectada (API oficial da Mojang) ----
 static volatile java.awt.image.BufferedImage skin; static volatile boolean slim; static String skinFor;
 static com.google.gson.JsonObject json(String url)throws Exception{
  var c=new java.net.URL(url).openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);
  try(var r=new java.io.InputStreamReader(c.getInputStream(),java.nio.charset.StandardCharsets.UTF_8)){return new com.google.gson.Gson().fromJson(r,com.google.gson.JsonObject.class);}
 }
 static void loadSkin(){
  String name=mc().getSession().getUsername();if(name.equals(skinFor))return;skinFor=name;skin=null;slim=false;
  Thread t=new Thread(()->{
   try{
    String id=json("https://api.mojang.com/users/profiles/minecraft/"+name).get("id").getAsString();
    String b64=json("https://sessionserver.mojang.com/session/minecraft/profile/"+id).getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
    var tex=new com.google.gson.Gson().fromJson(new String(Base64.getDecoder().decode(b64),java.nio.charset.StandardCharsets.UTF_8),com.google.gson.JsonObject.class).getAsJsonObject("textures").getAsJsonObject("SKIN");
    var img=javax.imageio.ImageIO.read(new java.net.URL(tex.get("url").getAsString().replace("http://","https://")));
    if(name.equals(skinFor)){slim=tex.has("metadata");skin=img;}
   }catch(Exception e){
    try(var in=Fallen.class.getResourceAsStream("/assets/fallen/textures/skin_default.png")){if(name.equals(skinFor))skin=javax.imageio.ImageIO.read(in);}catch(Exception x){}
   }
  },"fallen-skin");t.setDaemon(true);t.start();
 }
 /** face da skin desenhada pixel a pixel; nada aparece abaixo de "floor" */
 static void face(Gfx g,java.awt.image.BufferedImage img,int u,int v,int w,int h,float x,float y,float pw,float ph,float shade,float floor){
  if(u+w>img.getWidth()||v+h>img.getHeight())return;
  for(int r=0;r<h;r++)for(int q=0;q<w;q++){
   int c=img.getRGB(u+q,v+r);if(c>>>24<128)continue;
   int x0=Math.round(x+q*pw),x1=Math.round(x+(q+1)*pw),y0=Math.round(y+r*ph),y1=Math.round(Math.min(floor,y+(r+1)*ph));
   if(x1>x0&&y1>y0)g.rect(x0,y0,x1-x0,y1-y0,0xFF000000|(int)((c>>16&255)*shade)<<16|(int)((c>>8&255)*shade)<<8|(int)((c&255)*shade));
  }
 }
 /** (cx,cy) é o centro do boneco; s o pixel da skin; sx e sy giram e amassam */
 static void body(Gfx g,float cx,float cy,float s,float sx,float sy,float floor){
  var img=skin;if(img==null)return;boolean old=img.getHeight()<64;int a=slim?3:4;
  float left=cx-8*s*sx,top=cy+16*s-32*s*sy;
  int[][] P={{4,20,4,12,4,20,4,36},{old?4:20,old?20:52,4,12,8,20,4,52},{20,20,8,12,4,8,20,36},{44,20,a,12,4-a,8,44,36},{old?44:36,old?20:52,a,12,12,8,52,52},{8,8,8,8,4,0,40,8}};
  for(int[] p:P){
   face(g,img,p[0],p[1],p[2],p[3],left+p[4]*s*sx,top+p[5]*s*sy,s*sx,s*sy,1,floor);
   if(!old||p[5]==0)face(g,img,p[6],p[7],p[2],p[3],left+p[4]*s*sx,top+p[5]*s*sy,s*sx,s*sy,1,floor);
  }
 }
 static long portalStart,portalFor;
 static void spark(Gfx g,float ox,float oy,float k,float x,float y,float w,float h,float a){place(g,"ui/glow",ox,oy,k,x,y,w,h,a);}
 /** buraco negro carrega, explode, o boneco sai girando, pousa em cima do buraco e o buraco fecha */
 static void portal(Gfx g,int sw,int sh,int mx,int my,boolean click,long time){
  float k=Math.min(sw/1920f,sh/1080f),ox=sw-1920*k,oy=(sh-1080*k)/2;
  if(portalFor!=uiStart){portalFor=uiStart;portalStart=uiStart;}
  long t=time-portalStart;float open=clamp(t/700f),charge=clamp((t-300)/1000f),burst=(t-1300)/1000f;
  float cx=1380,cy=850;
  // depois do pouso o buraco encolhe até sumir
  float shut=clamp((t-3300)/900f),hs=open*(1-shut*shut),hw=900*back(open)*(1-shut*shut),hh=360*back(open)*(1-shut*shut);
  loadSkin();
  g.tint("ui/glow",Math.round(ox+(cx-800)*k),Math.round(oy+(cy-850)*k),Math.round(1300*k),Math.round(1150*k),fade(0xF0000000,hs));
  spark(g,ox,oy,k,cx,cy,1200,520,(.2f+.3f*charge*clamp(1-burst))*hs);
  if(hs>0)place(g,"hole",ox,oy,k,cx,cy,hw,hh,hs);
  // matéria sendo puxada
  for(int i=0;i<80;i++){float q=(t/(1900f-700*charge)+i*.137f)%1,r=560*(1-q)+40,an=i*2.4f+q*8,z=4+q*11;
   spark(g,ox,oy,k,cx+(float)Math.cos(an)*r,cy+(float)Math.sin(an)*r*.34f,z,z,hs*(float)Math.sin(q*Math.PI));}
  if(burst>0){
   float flash=clamp(1-burst/.9f);
   spark(g,ox,oy,k,cx,cy-330,260,900,.8f*flash);spark(g,ox,oy,k,cx,cy-300,70,1000,flash);
   for(int i=0;i<3;i++){float r=clamp((burst-i*.14f)/.8f);if(r>0&&r<1)place(g,"ui/ring",ox,oy,k,cx,cy,300+1100*r,110+420*r,1-r);}
   // jato de partículas saindo do buraco
   if(burst<1.8f)for(int i=0;i<110;i++){float e=burst-(i%11)*.03f;if(e<=0)continue;
    float vx=(i*67%200-100)*4.2f,vy=-(380+i*113%720),z=8+i%5*5;
    spark(g,ox,oy,k,cx+vx*e,cy+vy*e+520*e*e,z,z*(1+Math.abs(vy+1040*e)/420f),clamp(1.6f-e));}
  }
  // trajeto: sai do buraco girando e desce até ficar em pé sobre ele
  float up=ease(portalStart,1350,750),down=clamp((t-2100)/600f),land=(t-2700)/1000f;
  float px=cx,py=cy+270-690*up+(cy-272-430)*down*down;
  float spin=(float)Math.cos((1-up)*Math.PI*4),sx=Math.max(.08f,Math.abs(spin));
  float sy=1;
  if(land>0){sy=1-.16f*(float)(Math.exp(-land*7)*Math.cos(land*18))+.012f*(float)Math.sin(time/500.0)*clamp(land-.5f);}
  if(t>1350){
   if(t<2700)for(int i=1;i<14;i++){float z=60-i*3;spark(g,ox,oy,k,px+(float)Math.sin(i*2.1f+t/90f)*22,py+i*(down>0?-4:34),z,z,.5f*(1-i/14f));}
   spark(g,ox,oy,k,px,py,520,720,.2f+.08f*(float)Math.sin(time/600.0));
   if(land>0)spark(g,ox,oy,k,px,cy,360,60,.45f);
   body(g,ox+px*k,oy+py*k,17*k,sx,sy,up<1?oy+cy*k:sh);
  }
  // a borda da frente só cobre o boneco enquanto ele ainda está saindo
  if(hs>0&&up<1)place(g,"hole_front",ox,oy,k,cx,cy,hw,hh,hs);
  if(land>0&&land<1){
   place(g,"ui/ring",ox,oy,k,px,cy,160+520*land,40+130*land,1-land);
   for(int i=0;i<36;i++){float d=(i%2==0?1:-1)*(60+i*53%260),z=10+i%4*7;
    spark(g,ox,oy,k,px+d*(1-(1-land)*(1-land)),cy-10-(float)Math.sin(Math.PI*land)*(20+i*31%110),z,z,1-land);}
  }
  // brasas subindo sem parar
  if(t>1300)for(int i=0;i<34;i++){float q=(time/(2600f+i*53%1400)+i*.291f)%1,z=5+i%4*4;
   spark(g,ox,oy,k,cx+(i*97%520-260)+(float)Math.sin(q*6+i)*30,cy-q*620,z,z,.9f*(1-shut)*(float)Math.sin(q*Math.PI));}
  if(shut>=1&&click&&over(Math.round(ox+(px-150)*k),Math.round(oy+(py-280)*k),Math.round(300*k),Math.round(560*k),mx,my))portalStart=time-300;
 }
 static int mix(int a,int b,float t){int r=0;for(int i=0;i<32;i+=8)r|=Math.round((a>>>i&255)+((b>>>i&255)-(a>>>i&255))*t)<<i;return r;}
}
