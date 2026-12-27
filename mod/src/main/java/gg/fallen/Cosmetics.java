package gg.fallen;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;

/** quem veste o quê: os meus e os dos outros usuários do Fallen (Online.who) */
final class Cosmetics {
 static final Set<String> worn=new LinkedHashSet<>();
 private static final class State{float yaw,before,pet,petBefore,move;double x,z;boolean seen;}
 private static final Map<PlayerEntity,State> states=new WeakHashMap<>();

 private static Collection<String> of(MinecraftClient m,PlayerEntity p){
  if(p==m.player)return Emotes.current<0?worn:List.of();
  if(Sala.emote(p)>=0)return List.of();
  var list=Online.who.get(p.getUuidAsString().replace("-",""));return list==null?List.of():list;
 }
 private static float near(float from,float to,float k){return from+(((to-from)%360+540)%360-180)*k;}
 static void tick(){
  var m=MinecraftClient.getInstance();if(m.world==null)return;
  for(PlayerEntity p:m.world.getPlayers()){
   if(of(m,p).isEmpty())continue;
   State s=states.computeIfAbsent(p,k->new State());
   if(!s.seen){s.yaw=s.before=s.pet=s.petBefore=p.bodyYaw;s.x=p.getX();s.z=p.getZ();s.seen=true;}
   s.before=s.yaw;s.yaw=p.bodyYaw;s.petBefore=s.pet;s.pet=near(s.pet,p.bodyYaw,.15f);
   float speed=(float)Math.min(1,Math.hypot(p.getX()-s.x,p.getZ()-s.z)*4);s.move+=(speed-s.move)*.35f;s.x=p.getX();s.z=p.getZ();
  }
 }
 static void draw(Fallen.Gfx g){
  var m=MinecraftClient.getInstance();if(m.world==null||m.player==null)return;
  int drawn=0;float t=(Fallen.now()%600000)/1000f,d=View.delta;
  for(PlayerEntity p:m.world.getPlayers()){
   var items=of(m,p);State s=states.get(p);
   if(items.isEmpty()||s==null||p.isInvisible()||p.getPose()!=EntityPose.STANDING||p.squaredDistanceTo(m.player)>24*24)continue;
   if(p==m.player&&m.options.getPerspective().isFirstPerson())continue;
   float yaw=near(s.before,s.yaw,d),head=(float)Math.toRadians(((p.headYaw-yaw)%360+540)%360-180);
   float[] pose={(float)Math.toRadians(p.getPitch()),head,0, 0,0,.05f, 0,0,-.05f, 0,0,0,0,0,0};
   float turn=(float)Math.toRadians(((near(s.petBefore,s.pet,d)-yaw)%360+540)%360-180);
   int[] capePic=(p==m.player)?Shapes.capePic:Online.capePic(p.getUuidAsString().replace("-",""));
   Props.render(g,p,yaw,Wear.build(items,t,pose,s.move,turn,capePic),Shapes.body(pose));
   if(++drawn>=6)break;
  }
 }
}
