package gg.fallen;
import static gg.fallen.Fallen.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.*;
import net.minecraft.client.network.PlayerListEntry;

/** quem usa o Fallen: um pedido a cada 5 min ao servidor online (endereco e conta vem do launcher) */
final class Online {
 static final String URL=System.getProperty("fallen.online","");
 static final String ME=System.getProperty("fallen.uuid","").replace("-","");
 static volatile int count=-1;
 static volatile Map<String,List<String>> who=Map.of();
 static volatile Map<String,int[]> capePics=Map.of();
 static volatile Map<String,int[]> flagPics=Map.of();
 static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
 private static volatile long next; private static String lastServer=""; private static volatile boolean busy;private static boolean again;
 static boolean enabled(){return URL.startsWith("https://")&&ME.length()==32;}

 static void tick(){
  if(!enabled())return;
  Sala.tick();
  if(busy)return;
  long t=now();var e=mc().getCurrentServerEntry();
  String server=e==null?"":e.address;
  // ao entrar num servidor: avisa em 2 s e de novo 15 s depois, quando a lista do tab ja encheu
  if(!server.equals(lastServer)){lastServer=server;next=t+(server.isEmpty()?0:2000);again=!server.isEmpty();}
  if(t<next)return;
  if(key.isEmpty()){if(e==null||mc().world!=null){next=t+300000;login();}return;}
  if(again&&!server.isEmpty()){again=false;next=t+15000;}else next=t+300000;
  send(server.isEmpty()?Collections.emptyList():tabIds());
 }

 private static List<String> tabIds(){
  List<String> out=new ArrayList<>();
  var h=mc().getNetworkHandler();if(h==null)return out;
  for(PlayerListEntry e:h.getPlayerList()){String id=idOf(e);if(id!=null&&!id.equals(ME)&&out.size()<100)out.add(id);}
  return out;
 }
 /** o tipo do perfil mudou de classe para record na 1.21.9: tenta os dois nomes */
 static String idOf(PlayerListEntry e){
  try{Object p=e.getProfile();
   for(String n:new String[]{"getId","id"})try{return String.valueOf(p.getClass().getMethod(n).invoke(p)).replace("-","");}catch(NoSuchMethodException x){}
  }catch(Exception x){}
  return null;
 }
 private static String mine(){
  StringBuilder b=new StringBuilder();
 for(String c:Cosmetics.worn){if(b.length()>0)b.append(',');b.append('"').append(c).append('"');}
  return b.toString();
 }
 static volatile String key="";
 private static CompletableFuture<HttpResponse<String>> post(String url,String body){
  return HTTP.sendAsync(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8)).header("content-type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
 }
 /** prova a conta pela Mojang; o token so vai para a propria Mojang */
 private static void login(){
  busy=true;
  String id="fallen"+UUID.randomUUID().toString().replace("-",""),name=mc().getSession().getUsername();
  post("https://sessionserver.mojang.com/session/minecraft/join","{\"accessToken\":\""+mc().getSession().getAccessToken()+"\",\"selectedProfile\":\""+ME+"\",\"serverId\":\""+id+"\"}")
   .thenCompose(r->post(URL+"/auth","{\"name\":\""+name+"\",\"serverId\":\""+id+"\"}"))
   .whenComplete((r,err)->{
    if(err==null&&r.statusCode()==200){Matcher k=Pattern.compile("\"k\":\"([0-9a-f.]+)\"").matcher(r.body());if(k.find()){key=k.group(1);next=0;}}
    busy=false;});
 }
 private static void send(List<String> ids){
  busy=true;
  StringBuilder w=new StringBuilder();for(String s:ids){if(w.length()>0)w.append(',');w.append('"').append(s).append('"');}
  String pc=CapePhoto.custom?encode(Shapes.capePic):"";
  String pf=FlagPhoto.custom?encode(Shapes.picture):"";
  post(URL+"/ping","{\"k\":\""+key+"\",\"c\":["+mine()+"],\"w\":["+w+"],\"pc\":\""+pc+"\",\"pf\":\""+pf+"\"}")
   .whenComplete((r,err)->{busy=false;if(err==null){if(r.statusCode()==200)parse(r.body());else if(r.statusCode()==401)key="";}});
 }
 static boolean hidden(){return java.nio.file.Files.exists(Fallen.dirf("fallen-sem-fotos"));}
 static void toggleHidden(){
  try{var f=Fallen.dirf("fallen-sem-fotos");if(!java.nio.file.Files.deleteIfExists(f))java.nio.file.Files.createFile(f);}catch(Exception e){}
  capePics=Map.of();flagPics=Map.of();next=0;
 }
 private static void parse(String s){
  Matcher n=Pattern.compile("\"online\":(\\d+)").matcher(s);if(n.find())count=Integer.parseInt(n.group(1));
  Map<String,List<String>> m=new HashMap<>();
  Matcher p=Pattern.compile("\"([0-9a-f]{32})\":\\[([^\\]]*)\\]").matcher(s);
  while(p.find()){List<String> l=new ArrayList<>();Matcher q=Pattern.compile("\"([a-z_]+)\"").matcher(p.group(2));while(q.find())l.add(q.group(1));m.put(p.group(1),l);}
  Map<String,int[]> newCape=new HashMap<>(capePics);
  Map<String,int[]> newFlag=new HashMap<>(flagPics);
  Matcher pm=Pattern.compile("\"([0-9a-f]{32})\":\\{\"pc\":\"([A-Za-z0-9+/=]*)\",\"pf\":\"([A-Za-z0-9+/=]*)\"\\}").matcher(s);
  while(pm.find()){
   String id=pm.group(1);
   int[] c=decode(pm.group(2),Shapes.CW*Shapes.CH);
   int[] f=decode(pm.group(3),Shapes.FW*Shapes.FH);
   if(c==null)newCape.remove(id);else newCape.put(id,c);
   if(f==null)newFlag.remove(id);else newFlag.put(id,f);
  }
  boolean hide=hidden();
  capePics=hide?Map.of():newCape;
  flagPics=hide?Map.of():newFlag;
  who=m;
 }
 /** esse jogador da lista usa o Fallen? */
 static boolean has(PlayerListEntry e){String id=idOf(e);return id!=null&&(id.equals(ME)&&enabled()||who.containsKey(id));}
 static int[] capePic(String id){int[] a=capePics.get(id);return a==null?Shapes.capeEmblem():a;}
 static int[] flagPic(String id){int[] a=flagPics.get(id);return a==null?Shapes.emblem():a;}
 static String encode(int[] a){
  java.nio.ByteBuffer bb=java.nio.ByteBuffer.allocate(a.length*4);
  for(int c:a)bb.putInt(c);
  return java.util.Base64.getEncoder().encodeToString(bb.array());
 }
 static int[] decode(String s,int n){
  if(s==null||s.isEmpty())return null;
  try{
   byte[] b=java.util.Base64.getDecoder().decode(s);
   if(b.length!=n*4)return null;
   java.nio.ByteBuffer bb=java.nio.ByteBuffer.wrap(b);
   int[] a=new int[n];
   for(int i=0;i<n;i++)a[i]=bb.getInt();
   return a;
  }catch(Exception e){return null;}
 }
}