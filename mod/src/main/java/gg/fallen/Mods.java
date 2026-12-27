package gg.fallen;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.*;
import net.minecraft.text.Text;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import org.lwjgl.glfw.GLFW;

/** módulos extras: informações na tela, contadores de itens e atalhos de opções */
final class Mods {
 /** categoria, nome, descrição e (só nos atalhos) chave=valor do options.txt */
 static final String[] LIST={
 "Otimização|Perfil Leve|8 chunks, sem extras|renderDistance=8,simulationDistance=8,particles=1,entityDistanceScaling=0.75,renderClouds=\"fast\",enableVsync=false,maxFps=260,ao=false,entityShadows=false,improvedTransparency=false,graphicsMode=0,biomeBlendRadius=0,mipmapLevels=0,bobView=false,prioritizeChunkUpdates=0,menuBackgroundBlurriness=0,screenEffectScale=0.0,fovEffectScale=0.0",
 "Otimização|Perfil Turbo|5 chunks, mais FPS|renderDistance=5,simulationDistance=5,particles=2,entityDistanceScaling=0.5,renderClouds=\"false\",weatherRadius=3,enableVsync=false,maxFps=260,ao=false,entityShadows=false,improvedTransparency=false,graphicsMode=0,biomeBlendRadius=0,mipmapLevels=0,bobView=false,prioritizeChunkUpdates=0,menuBackgroundBlurriness=0,screenEffectScale=0.0,fovEffectScale=0.0",
 "Otimização|Perfil Batata|2 chunks, o máximo|renderDistance=2,simulationDistance=5,particles=2,entityDistanceScaling=0.5,renderClouds=\"false\",weatherRadius=3,glintStrength=0.0,enableVsync=false,maxFps=260,ao=false,entityShadows=false,improvedTransparency=false,graphicsMode=0,biomeBlendRadius=0,mipmapLevels=0,bobView=false,prioritizeChunkUpdates=0,menuBackgroundBlurriness=0,screenEffectScale=0.0,fovEffectScale=0.0",
 "Visual|Modo minimalista|Sem partículas e brilho",
 "FPS|Distância de render|Chunks visíveis","FPS|Simulação|Chunks ativos","FPS|Limite de FPS|260 = sem limite",
 "Visual|FOV|Campo de visão","Visual|Escala da GUI|0 = automática",
 
 
 "HUD|Posição exata|XYZ com decimais",
 
 
 
 "HUD|Nome do servidor|Nome salvo na lista","HUD|Jogadores online|Quantos no servidor","HUD|Waypoints|Tecla B marca o local",
 "PvP|Distância do golpe|Último acerto","PvP|Aviso de armadura|Quando vai quebrar",
 "Visual|Low Fire|Fogo mais baixo na tela","Visual|Low Shield|Escudo mais baixo na tela","Visual|Cor de dano|Cor de quem leva golpe",
 "PvP|Hit Sound|Botão direito: ajustar","PvP|Freelook|Segure Alt e olhe em volta","PvP|Pop Tweaks|Botão direito: tamanho","PvP|Target HUD|Vida e distância do alvo","PvP|Target Ring|Botão direito: estilos","PvP|Efeitos de poção|Efeitos e tempo","PvP|Status da armadura|Durabilidade por peça","PvP|Contador de totens|Totens no inventário","PvP|Recarga de ataque|Força do golpe",
 
 
 
 
 "Jogo|Pulo automático|Sobe blocos sozinho|autoJump=true","Jogo|Alternar agachar|Um toque agacha|toggleCrouch=true","Jogo|Alternar correr|Um toque corre|toggleSprint=true",
 "Jogo|Inverter mouse X|Eixo horizontal|invertXMouse=true","Jogo|Inverter mouse Y|Eixo vertical|invertYMouse=true","Jogo|Rolagem discreta|Um item por giro|discrete_mouse_scroll=true",
 "Jogo|Legendas|Legendas dos sons|showSubtitles=true","Jogo|Áudio direcional|Som 3D (HRTF)|directionalAudio=true","Jogo|Sem ícone de salvamento|Esconde o aviso|showAutosaveIndicator=false",
 "Jogo|Salvar rascunhos do chat|Mantém o texto|saveChatDrafts=true","Jogo|Sugestões de comando|Autocompletar|autoSuggestions=true","Jogo|Esconder frases do menu|Sem splash text|hideSplashTexts=true",
 "Jogo|Janela sem bordas|Tira a barra da janela",
 
 
 
 
 "FPS|Sem VSync|Desliga o VSync|enableVsync=false",
 "FPS|Sem iluminação suave|Mais leve|ao=false","FPS|Sem sombras de entidades|Mais leve|entityShadows=false","FPS|Sem transparência avançada|Mais leve|improvedTransparency=false,graphicsMode=1",
 "Visual|Viewmodel|Botão direito: ajustar","Visual|Color Saturation|Botão direito: ajustar",
 "Visual|Sem desfoque no menu|Fundo nítido|menuBackgroundBlurriness=0","Visual|Debug reduzido|F3 enxuto|reducedDebugInfo=true","Visual|Sem vinheta|Sem bordas escuras|vignette=false",
 "Visual|Sem balanço|Câmera firme|bobView=false","Visual|Sem efeito de FOV|FOV não muda|fovEffectScale=0.0","Visual|Damage Tilt|Tela não treme no hit",
 "Visual|HITBOX|Botão direito: grossura",
 "Visual|Sem distorção|Náusea e portal|screenEffectScale=0.0","Visual|Sem pulso de escuridão|Efeito Darkness|darknessEffectScale=0.0","Visual|Sem brilho de encantamento|Sem glint|glintStrength=0.0",
 "Visual|Sem clarão de raio|Céu não pisca|hideLightningFlashes=true","Visual|Alto contraste|Interface forte|highContrast=true","Visual|Contorno de bloco forte|Mira mais visível|highContrastBlockOutline=true",
 "Visual|Texto sem fundo|Fundo só no chat|backgroundForChatOnly=true",
 
 "Visual|Esconder scoreboard|Tira o placar da tela","Visual|Esconder bossbar|Tira a barra do chefe","Visual|Esconder efeitos|Ícones de poção no topo",
 "Visual|Esticada 4:3|Estilo CS",
 "Visual|Mira personalizada|Botão direito: ajustar",
 "Visual|Mochila Fallen|Mochila de estrela caída","Visual|Luvas de boxe|Luvas vermelhas","Visual|Pet Estrela|Mini buraco negro"};

 static final Map<String,Map<String,String>> OPTS=new HashMap<>();
 static final Map<String,String> INFO=new HashMap<>();
 static{for(String line:LIST){String[] a=line.split("\\|");INFO.put(a[1],a[2]);
  if(a.length>3){Map<String,String> m=new LinkedHashMap<>();for(String kv:a[3].split(",")){String[] p=kv.split("=");m.put(p[0],p[1]);}OPTS.put(a[1],m);}}}

 /** junta os módulos extras às categorias que já existiam */
 static String[][] merge(String[][] base){
  Map<String,List<String>> g=new LinkedHashMap<>();
  for(String[] c:base)g.put(c[0],new ArrayList<>(Arrays.asList(c)));
  for(String line:LIST){String[] a=line.split("\\|");g.computeIfAbsent(a[0],k->new ArrayList<>(List.of(k))).add(a[1]);}
  return g.values().stream().map(l->l.toArray(new String[0])).toArray(String[][]::new);
 }
 static MinecraftClient mc(){return MinecraftClient.getInstance();}
 static Path optionsFile(){return mc().runDirectory.toPath().resolve("options.txt");}
 static Map<String,String> readOptions()throws Exception{
  Map<String,String> m=new LinkedHashMap<>();
  for(String l:Files.readAllLines(optionsFile())){int i=l.indexOf(':');if(i>0)m.put(l.substring(0,i),l.substring(i+1));}
  return m;
 }
 static Set<String> keys;
 /** esconde atalhos que a versão do jogo não tem */
 static boolean supported(String n){
  var o=OPTS.get(n);if(o==null)return true;
  if(keys==null)try{mc().options.write();keys=readOptions().keySet();}catch(Exception e){return true;}
  return o.keySet().stream().anyMatch(keys::contains);
 }
 /** dois atalhos que mexem na mesma opção não ficam ligados juntos */
 static void exclusive(Set<String> on,String n){
  var o=OPTS.get(n);if(o!=null)on.removeIf(x->!x.equals(n)&&OPTS.containsKey(x)&&!Collections.disjoint(OPTS.get(x).keySet(),o.keySet()));
 }
 static Map<String,String> orig,applied;
 static boolean borderless;
 /** liga as opções dos módulos ativos e devolve o valor antigo ao desligar */
 static void apply(Set<String> on){
  MinecraftClient m=mc();
  boolean b=on.contains("Janela sem bordas");
  if(b!=borderless){borderless=b;long h=m.getWindow().getHandle();GLFW.glfwSetWindowAttrib(h,GLFW.GLFW_DECORATED,b?0:1);if(b)GLFW.glfwMaximizeWindow(h);else GLFW.glfwRestoreWindow(h);}
  Path backup=Fallen.dirf("fallen-opcoes-originais.txt");
  if(orig==null){orig=new LinkedHashMap<>();applied=new LinkedHashMap<>();
   try{for(String l:Files.readAllLines(backup)){int i=l.indexOf(':');if(i>0)orig.put(l.substring(0,i),l.substring(i+1));}}catch(Exception e){}
   if(!orig.isEmpty())applied=null;}
  Map<String,String> want=new LinkedHashMap<>();
  for(String n:on)if(OPTS.containsKey(n))want.putAll(OPTS.get(n));
  if(want.equals(applied))return;
  try{
   m.options.write();var now=readOptions();
   for(var it=orig.entrySet().iterator();it.hasNext();){var e=it.next();if(!want.containsKey(e.getKey())){now.put(e.getKey(),e.getValue());it.remove();}}
   for(var e:want.entrySet()){String old=now.get(e.getKey());if(old==null)continue;orig.putIfAbsent(e.getKey(),old);
    // na 1.19.2 a iluminação suave é um número
    now.put(e.getKey(),e.getKey().equals("ao")&&orig.get("ao").matches("\\d")?"0":e.getValue());}
   List<String> out=new ArrayList<>();now.forEach((k,v)->out.add(k+":"+v));
   Files.write(optionsFile(),out);
   List<String> saved=new ArrayList<>();orig.forEach((k,v)->saved.add(k+":"+v));Files.write(backup,saved);
   reload();
  }catch(Exception e){e.printStackTrace();}
  applied=want;cache=null;
 }
 static void reload(){
  var m=mc();m.options.load();m.options.write();m.getWindow().setVsync(m.options.getEnableVsync().getValue());
  m.onResolutionChanged();if(m.world!=null)m.worldRenderer.reload();
 }
 // ---- contador de itens ----
 static int itemMask=3;
 static final String[] NAMES={"Maçãs douradas","Pérolas","Flechas","Frascos de XP","Foguetes","TNT","Pedregulho","Obsidiana","Diamantes","Ferro","Ouro","Bifes","Pães","Tochas","Água","Élitros"};
 static final String[] IDS={"GOLDEN_APPLE","ENDER_PEARL","ARROW","EXPERIENCE_BOTTLE","FIREWORK_ROCKET","TNT","COBBLESTONE","OBSIDIAN","DIAMOND","IRON_INGOT","GOLD_INGOT","COOKED_BEEF","BREAD","TORCH","WATER_BUCKET","ELYTRA"};
 // ---- controles deslizantes de vídeo: grava só ao soltar o mouse ----
 static final Map<String,String[]> ADJ=Map.of("Distância de render",new String[]{"renderDistance","2","32"},"Simulação",new String[]{"simulationDistance","5","32"},
  "Limite de FPS",new String[]{"maxFps","10","260"},"FOV",new String[]{"fov","30","110"},"Escala da GUI",new String[]{"guiScale","0","4"});
 static Map<String,String> cache;static final Map<String,String> edit=new HashMap<>();
 static int option(String k){
  if(cache==null)try{mc().options.write();cache=readOptions();}catch(Exception e){cache=new HashMap<>();}
  try{float v=Float.parseFloat(edit.getOrDefault(k,cache.get(k)));return Math.round(k.equals("fov")?70+v*40:v);}catch(Exception e){return k.equals("fov")?70:0;}
 }
 static void option(String k,int v){if(v!=option(k))edit.put(k,k.equals("fov")?""+(v-70)/40f:""+v);}
 static void commit(){
  if(edit.isEmpty())return;
  try{mc().options.write();var now=readOptions();edit.forEach((k,v)->{if(now.containsKey(k))now.put(k,v);if(orig!=null)orig.remove(k);});
   List<String> out=new ArrayList<>();now.forEach((k,v)->out.add(k+":"+v));Files.write(optionsFile(),out);
   List<String> saved=new ArrayList<>();if(orig!=null)orig.forEach((k,v)->saved.add(k+":"+v));Files.write(Fallen.dirf("fallen-opcoes-originais.txt"),saved);reload();
  }catch(Exception e){e.printStackTrace();}
  edit.clear();cache=null;
 }

 static double[] way;static String wayKey;
 static String place(){var m=mc();return (m.getCurrentServerEntry()!=null?m.getCurrentServerEntry().address:m.getServer()!=null?m.getServer().getSaveProperties().getLevelName():"?")+"|"+m.world.getRegistryKey().getValue().getPath();}
 static void waypoint(boolean save){
  var m=mc();String k=place();Properties p=new Properties();Path f=Fallen.dirf("fallen-waypoints.properties");
  if(!save&&k.equals(wayKey))return;
  try(var in=Files.newInputStream(f)){p.load(in);}catch(Exception e){}
  if(save){p.setProperty(k,m.player.getX()+" "+m.player.getY()+" "+m.player.getZ());try(var o=Files.newOutputStream(f)){p.store(o,null);}catch(Exception e){}}
  wayKey=k;String v=p.getProperty(k);way=v==null?null:Arrays.stream(v.split(" ")).mapToDouble(Double::parseDouble).toArray();
 }
 static int count(Item... items){
  var inv=mc().player.getInventory();int n=0;
  for(int i=0;i<inv.size();i++){ItemStack s=inv.getStack(i);for(Item t:items)if(s.isOf(t)){n+=s.getCount();break;}}
  return n;
 }
 static Item[] items(String id){return switch(id){
  case "GOLDEN_APPLE"->new Item[]{Items.GOLDEN_APPLE,Items.ENCHANTED_GOLDEN_APPLE};case "ENDER_PEARL"->new Item[]{Items.ENDER_PEARL};
  case "ARROW"->new Item[]{Items.ARROW,Items.SPECTRAL_ARROW,Items.TIPPED_ARROW};case "EXPERIENCE_BOTTLE"->new Item[]{Items.EXPERIENCE_BOTTLE};
  case "FIREWORK_ROCKET"->new Item[]{Items.FIREWORK_ROCKET};case "TNT"->new Item[]{Items.TNT};case "COBBLESTONE"->new Item[]{Items.COBBLESTONE};
  case "OBSIDIAN"->new Item[]{Items.OBSIDIAN};case "DIAMOND"->new Item[]{Items.DIAMOND};case "IRON_INGOT"->new Item[]{Items.IRON_INGOT};
  case "GOLD_INGOT"->new Item[]{Items.GOLD_INGOT};case "COOKED_BEEF"->new Item[]{Items.COOKED_BEEF};case "BREAD"->new Item[]{Items.BREAD};
  case "TORCH"->new Item[]{Items.TORCH};case "WATER_BUCKET"->new Item[]{Items.WATER_BUCKET};default->new Item[]{Items.ELYTRA};};}
 static String f(String fmt,Object... a){return String.format(Locale.ROOT,fmt,a);}
 static String stack(ItemStack s){return s.isEmpty()?"-":s.getName().getString()+" x"+s.getCount();}

 static String value(String n){
  MinecraftClient m=mc();var p=m.player;var w=m.world;BlockPos at=p.getBlockPos();
  if(n.equals("Contador de itens"))return "";
  if(false){List<String> l=new ArrayList<>();for(int i=0;i<IDS.length;i++)if((itemMask>>i&1)==1)l.add(Fallen.tr(NAMES[i])+" "+count(items(IDS[i])));return l.isEmpty()?null:String.join(" | ",l);}
  String dim=w.getRegistryKey().getValue().getPath();
  return switch(n){
   case "Saturação"->Fallen.tr("Saturação")+f(" %.1f",p.getHungerManager().getSaturationLevel());
   case "Absorção"->Fallen.tr("Absorção")+f(" %.0f",p.getAbsorptionAmount());
   case "Experiência"->"XP "+Math.round(p.experienceProgress*100)+"%";
   case "Ar"->Fallen.tr("Ar")+" "+Math.max(0,p.getAir()*100/p.getMaxAir())+"%";
   case "Modo de jogo"->Fallen.tr("Modo")+" "+Fallen.tr(m.interactionManager.getCurrentGameMode().name().toLowerCase(Locale.ROOT));
   case "Usuário"->m.getSession().getUsername();
   case "Posição do bloco"->Fallen.tr("Bloco")+" "+at.getX()+" "+at.getY()+" "+at.getZ();
   case "Posição exata"->f("%.3f %.3f %.3f",p.getX(),p.getY(),p.getZ());
   case "Escala da interface"->"GUI "+(int)m.getWindow().getScaleFactor();
   case "Resolução"->m.getWindow().getFramebufferWidth()+"x"+m.getWindow().getFramebufferHeight();
   case "Entidades"->{int c=0;for(var e:w.getEntities())c++;yield "Entidades "+c;}
   case "Memória alocada"->Fallen.tr("Máx.")+" "+Runtime.getRuntime().maxMemory()/1048576+" MB";
   case "Threads da CPU"->Runtime.getRuntime().availableProcessors()+" threads";
   case "Versão do Java"->"Java "+System.getProperty("java.version");
   case "Versão do Minecraft"->"MC "+FabricLoader.getInstance().getModContainer("minecraft").get().getMetadata().getVersion().getFriendlyString();
   case "Mods carregados"->FabricLoader.getInstance().getAllMods().size()+" mods";
   case "Relógio com segundos"->java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
   case "Nome do servidor"->m.getCurrentServerEntry()==null?Fallen.tr("Um jogador"):m.getCurrentServerEntry().name;
   case "Um jogador (aviso)"->Fallen.tr(m.isInSingleplayer()?"Um jogador":"Multijogador");
   case "Jogadores online"->m.getNetworkHandler().getPlayerList().size()+" online";
   case "Waypoints"->{waypoint(false);if(way==null)yield Fallen.tr("Waypoint: aperte B");
    double dx=way[0]-p.getX(),dz=way[2]-p.getZ();float rel=net.minecraft.util.math.MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(-dx,dz))-p.getYaw());
    yield Fallen.tr("Waypoint")+f(" %.0fm ",Math.sqrt(dx*dx+dz*dz))+Fallen.tr(Math.abs(rel)<30?"em frente":Math.abs(rel)>150?"atrás":rel>0?"à direita":"à esquerda");}
   case "Efeitos de poção"->{List<String> l=new ArrayList<>();for(StatusEffectInstance e:p.getStatusEffects()){int s=e.getDuration()/20;l.add(Text.translatable(e.getTranslationKey()).getString()+(e.getAmplifier()>0?" "+(e.getAmplifier()+1):"")+(s<0?"":f(" %d:%02d",s/60,s%60)));}yield l.isEmpty()?Fallen.tr("Sem efeitos"):String.join(", ",l);}
   case "Status da armadura"->{List<String> l=new ArrayList<>();for(EquipmentSlot s:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}){ItemStack i=p.getEquippedStack(s);l.add(i.getMaxDamage()==0?"-":""+(i.getMaxDamage()-i.getDamage()));}yield Fallen.tr("Armadura")+" "+String.join(" / ",l);}
   case "Contador de totens"->Fallen.tr("Totens")+": "+count(Items.TOTEM_OF_UNDYING);
   case "Recarga de ataque"->Fallen.tr("Ataque")+" "+Math.round(p.getAttackCooldownProgress(0)*100)+"%";
   case "Mão secundária"->"Offhand: "+stack(p.getOffHandStack());
   case "Slot da hotbar"->{int s=0;for(int i=0;i<9;i++)if(p.getInventory().getStack(i)==p.getMainHandStack()){s=i+1;break;}yield "Slot "+s;}
   case "Slots livres"->{int c=0;for(int i=0;i<36;i++)if(p.getInventory().getStack(i).isEmpty())c++;yield c+" "+Fallen.tr("slots livres");}
   default->null;};
 }
}
