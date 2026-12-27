package gg.fallen;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/** som ao acertar: toca só no seu jogo, quando o alvo leva dano */
final class HitSound {
 static final String[] NAMES={"Orbe","Flecha","Item","Golpe crítico"};
 static int normal,crit,volume,pitch,wait;
 private static float before,current;
 private static boolean critical;
 private static long last;
 static{reset();}
 static void reset(){normal=1;crit=3;volume=80;pitch=100;wait=50;}
 static void write(List<String> out){out.add("@hit;"+normal+";"+crit+";"+volume+";"+pitch+";"+wait);}
 static boolean read(String[] a){
  if(!a[0].equals("@hit"))return false;
  normal=ClickGui.range(Integer.parseInt(a[1]),0,3);crit=ClickGui.range(Integer.parseInt(a[2]),0,3);
  volume=ClickGui.range(Integer.parseInt(a[3]),0,100);pitch=ClickGui.range(Integer.parseInt(a[4]),50,200);
  wait=ClickGui.range(Integer.parseInt(a[5]),0,1000);return true;
 }
 static void tick(ClientPlayerEntity p){before=current;current=p.getAttackCooldownProgress(0);}
 /** estimativa de crítico no momento do clique */
 static void click(ClientPlayerEntity p){
  float charge=Math.max(p.getAttackCooldownProgress(0),Math.max(before,current));
  critical=charge>.9f&&p.fallDistance>0&&!p.isOnGround()&&!p.isClimbing()&&!p.isTouchingWater()&&!p.hasVehicle()&&!p.isSprinting();
 }
 static void hit(){
  long now=System.currentTimeMillis();if(now-last<wait)return;
  last=now;sound(critical?crit:normal);
 }
 static void sound(int i){
  if(volume==0)return;
  SoundEvent s=switch(i){
   case 0->SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
   case 1->SoundEvents.ENTITY_ARROW_HIT_PLAYER;
   case 2->SoundEvents.ENTITY_ITEM_PICKUP;
   default->SoundEvents.ENTITY_PLAYER_ATTACK_CRIT;
  };
  MinecraftClient.getInstance().getSoundManager().play(Snd.of(s,pitch/100f,volume/100f));
 }
}
