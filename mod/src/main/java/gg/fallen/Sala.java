package gg.fallen;
import static gg.fallen.Fallen.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.entity.player.PlayerEntity;

/** emotes dos outros usuários do Fallen no mesmo servidor, em tempo real */
public final class Sala {
 private record Remote(int emote,long start){}
 private static final Map<String,Remote> REMOTE=new ConcurrentHashMap<>();
 private static final Map<String,double[]> last=new HashMap<>();
 private static final Set<String> moving=new HashSet<>();
 private static volatile WebSocket socket;
 private static volatile boolean connecting;
 private static String room="";
 private static int sent=-1,generation;
 private static long retry,keep;

 static void tick(){
  var e=mc().getCurrentServerEntry();
  String want=e==null||mc().world==null||Online.key.isEmpty()?"":hash(e.address);
  if(!want.equals(room)){close();room=want;retry=0;}
  if(room.isEmpty())return;
  long t=now();var ws=socket;
  if(ws==null||ws.isOutputClosed()||ws.isInputClosed()){
   if(!connecting&&t>=retry){retry=t+30000;connect();}
   return;
  }
  if(Emotes.current!=sent){sent=Emotes.current;ws.sendText(Integer.toString(sent),true);}
  if(t>=keep){keep=t+30000;ws.sendPing(java.nio.ByteBuffer.allocate(0));}
  for(var p:mc().world.getPlayers()){
   String id=id(p);if(!REMOTE.containsKey(id))continue;
   double[] o=last.put(id,new double[]{p.getX(),p.getZ()});
   if(o!=null&&Math.hypot(p.getX()-o[0],p.getZ()-o[1])>.03)moving.add(id);else moving.remove(id);
  }
 }
 private static void connect(){
  connecting=true;int mine=generation;
  URI uri=URI.create("wss://"+Online.URL.substring(8).replaceAll("/$","")+"/sala?s="+room);
  Online.HTTP.newWebSocketBuilder().header("authorization",Online.key).buildAsync(uri,new WebSocket.Listener(){
   final StringBuilder buffer=new StringBuilder();
   @Override public CompletionStage<?> onText(WebSocket w,CharSequence data,boolean end){
    buffer.append(data);
    if(end){if(mine==generation)read(buffer.toString());buffer.setLength(0);}
    w.request(1);return null;
   }
  }).whenComplete((w,err)->mc().execute(()->{
   connecting=false;if(w==null)return;
   if(mine!=generation){w.abort();return;}
   socket=w;sent=-1;REMOTE.clear();
  }));
 }
 private static void read(String s){
  String[] a=s.split(" ");if(a.length!=3)return;
  try{int i=Integer.parseInt(a[1]);
   if(i<0||i>=Emotes.NAMES.length)REMOTE.remove(a[0]);
   else REMOTE.put(a[0],new Remote(i,now()-Long.parseLong(a[2])));
  }catch(NumberFormatException x){}
 }
 private static void close(){
  generation++;var w=socket;socket=null;if(w!=null)w.abort();
  REMOTE.clear();last.clear();moving.clear();sent=-1;connecting=false;
 }
 private static String hash(String address){
  try{String a=address.trim().toLowerCase(Locale.ROOT).replaceAll(":25565$","").replaceAll("\\.$","");
   byte[] d=MessageDigest.getInstance("SHA-256").digest(a.getBytes(StandardCharsets.UTF_8));
   StringBuilder b=new StringBuilder();for(byte x:d)b.append(String.format("%02x",x&255));return b.toString();
  }catch(java.security.NoSuchAlgorithmException x){return "";}
 }
 private static String id(PlayerEntity p){return p.getUuidAsString().replace("-","");}

 /** emote que o jogador está fazendo, ou -1 */
 static int emote(PlayerEntity p){var r=REMOTE.get(id(p));return r==null||p==mc().player?-1:r.emote;}
 static float time(PlayerEntity p){var r=REMOTE.get(id(p));return r==null?0:(now()-r.start)/1000f;}
 /** pose de outro jogador; NaN nas pernas quando ele está andando */
 public static float[] pose(PlayerEntity p){
  int i=emote(p);if(i<0)return null;
  float t=time(p),k=Emotes.ramp(t,0,.35f);
  float[] r=Arrays.copyOf(Emotes.frame(i,t),15);
  for(int j=0;j<15;j++)r[j]*=k;
  if(moving.contains(id(p)))for(int j=9;j<15;j++)r[j]=Float.NaN;
  return r;
 }
 /** versões novas: o desenho só informa a posição, então procura quem está ali */
 public static float[] poseAt(double x,double y,double z){
  if(REMOTE.isEmpty()||mc().world==null)return null;
  for(var p:mc().world.getPlayers()){
   if(emote(p)<0)continue;
   var b=World.base(p);double dx=b.x-x,dy=b.y-y,dz=b.z-z;
   if(p.squaredDistanceTo(x,y,z)<.6||dx*dx+dy*dy+dz*dz<.6)return pose(p);
  }
  return null;
 }
}
