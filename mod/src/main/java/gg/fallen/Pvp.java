package gg.fallen;
import static gg.fallen.Fallen.*;
import java.util.*;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** itens visuais do HUD, combo, distância, fogo, escudo, cor de dano e aviso de armadura */
public final class Pvp {
 // ---- salvo no perfil ----
 static int fire=30,shield=25,dmgColor=0,dmgPower=30,armorLimit=15;
 static void reset(){fire=30;shield=25;dmgColor=0;dmgPower=30;armorLimit=15;HitSound.reset();}
 static void write(List<String> out){out.add("@pvp;"+fire+";"+shield+";"+dmgColor+";"+dmgPower+";"+armorLimit);HitSound.write(out);}
 static boolean read(String[] a){
  if(HitSound.read(a))return true;
  if(!a[0].equals("@pvp"))return false;
  fire=ClickGui.range(Integer.parseInt(a[1]),5,50);shield=ClickGui.range(Integer.parseInt(a[2]),5,50);
  dmgColor=ClickGui.range(Integer.parseInt(a[3]),0,6);dmgPower=ClickGui.range(Integer.parseInt(a[4]),10,90);
  armorLimit=ClickGui.range(Integer.parseInt(a[5]),5,50);return true;
 }
 public static float fireDrop(){return active("Low Fire")?fire/100f:0;}
 public static float shieldDrop(ItemStack s){return active("Low Shield")&&s.isOf(Items.SHIELD)?shield/100f:0;}

 // ---- cor de dano ----
 private static final int VANILLA=0xB2FF0000;
 private static int applied=VANILLA;
 static int damageRgb(int i){
  int[] c={0xFF0000,COLORS[color]&0xFFFFFF,0xFFFFFF,0x22E06B,0x3B82F6,0xA855F7,0xFFD43B};return c[i];
 }

 // ---- combo e distância ----
 private static int combo,myHurt,lastHurt;
 private static double distance=-1,pendingDistance;
 private static long comboAt,clickAt;
 private static LivingEntity pending;
 private static boolean attacking;
 static void frame(){
  var m=mc();boolean d=m.currentScreen==null&&m.options.attackKey.isPressed();
  if(d&&!attacking&&m.targetedEntity instanceof LivingEntity e){
   var b=e.getBoundingBox();var p=m.player;
   double x=p.getX(),y=p.getEyeY(),z=p.getZ();
   double dx=x-Math.max(b.minX,Math.min(x,b.maxX)),dy=y-Math.max(b.minY,Math.min(y,b.maxY)),dz=z-Math.max(b.minZ,Math.min(z,b.maxZ));
   if(pending!=e)lastHurt=e.hurtTime;
   pending=e;pendingDistance=Math.sqrt(dx*dx+dy*dy+dz*dz);clickAt=now();HitSound.click(p);
  }
  attacking=d;
 }
 /** o golpe só conta quando o servidor confirma o dano no alvo */
 static void tick(){
  var m=mc();
  int want=active("Cor de dano")?(255-Math.round(dmgPower*2.55f))<<24|damageRgb(dmgColor):VANILLA;
  if(want!=applied&&m.gameRenderer!=null){Dmg.apply(want);applied=want;}
  if(m.player==null){combo=0;distance=-1;pending=null;return;}
  HitSound.tick(m.player);
  if(m.player.hurtTime>myHurt)combo=0;
  myHurt=m.player.hurtTime;
  if(pending!=null){
   int h=pending.hurtTime;
   if(h>lastHurt&&now()-clickAt<700){combo++;comboAt=now();distance=pendingDistance;pending=null;if(active("Hit Sound"))HitSound.hit();}
   else{lastHurt=h;if(now()-clickAt>=700)pending=null;}
  }
  if(combo>0&&now()-comboAt>3000)combo=0;
 }
 static String value(String n){
  if(n.equals("Combo"))return "Combo "+combo;
  if(n.equals("Distância do golpe"))return distance<0?"- m":Mods.f("%.2f m",distance);
  return null;
 }

 // ---- itens visuais do HUD ----
 static boolean widget(String n){return n.equals("Target HUD")||n.equals("Teclas")||n.equals("Status da armadura")||n.equals("Efeitos de poção")||n.equals("Bússola");}
 private static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 /** peças vestidas; no Editar HUD, sem armadura, mostra um exemplo */
 private static List<ItemStack> armor(boolean edit){
  List<ItemStack> l=new ArrayList<>();
  for(EquipmentSlot s:SLOTS){ItemStack i=mc().player.getEquippedStack(s);if(!i.isEmpty())l.add(i);}
  if(l.isEmpty()&&edit)for(var i:new net.minecraft.item.Item[]{Items.DIAMOND_HELMET,Items.DIAMOND_CHESTPLATE,Items.DIAMOND_LEGGINGS,Items.DIAMOND_BOOTS})l.add(new ItemStack(i));
  return l;
 }
 /** {textura, nome, tempo} */
 private static List<String[]> effects(boolean edit){
  List<String[]> l=new ArrayList<>();
  for(StatusEffectInstance e:mc().player.getStatusEffects()){
   String key=e.getTranslationKey();int s=e.getDuration()/20;
   l.add(new String[]{key.substring(key.lastIndexOf('.')+1),Text.translatable(key).getString()+(e.getAmplifier()>0?" "+(e.getAmplifier()+1):""),e.getDuration()<0?"**:**":Mods.f("%d:%02d",s/60,s%60)});
  }
  if(l.isEmpty()&&edit)l.add(new String[]{"speed",Text.translatable("effect.minecraft.speed").getString(),"1:30"});
  return l;
 }
 private static int tw(String s){return mc().textRenderer.getWidth(s);}
 /** {largura, altura}, ou null quando não há o que mostrar */
 static int[] dim(String n,boolean edit){
  switch(n){
   case "Target HUD":return edit||Emotes.target!=null?new int[]{Emotes.target==null||Emotes.target instanceof net.minecraft.entity.player.PlayerEntity?166:130,38}:null;
   case "Teclas":return new int[]{58,68};
   case "Bússola":return new int[]{182,18};
   case "Status da armadura":{int c=armor(edit).size();return c==0?null:new int[]{50,c*17+2};}
   case "Efeitos de poção":{
    var l=effects(edit);if(l.isEmpty())return null;int w=0;
    for(String[] e:l)w=Math.max(w,tw(e[1])+tw(e[2])+8);
    return new int[]{w+22,l.size()*14+2};
   }
   default:return null;
  }
 }
 private static final float[] glow=new float[7];
 private static long last;
 private static void panel(Gfx g,int x,int y,int w,int h){if(Hud.bg)round(g,x,y,w,h,Hud.fill(),Hud.radius);}
 private static void key(Gfx g,int i,String s,int x,int y,int w,int h,boolean down,float dt,int text){
  glow[i]=approach(glow[i],down?1:0,dt);
  panel(g,x,y,w,h);
  if(glow[i]>.02f)round(g,x,y,w,h,fade(0xFF000000|COLORS[color],glow[i]),Hud.radius);
  int c=glow[i]>.5f?ink():text;
  if(s!=null)g.text(s,x+(w-tw(s))/2,y+(h-8)/2,c);else g.rect(x+w/4,y+h/2-1,w/2,2,c);
 }
 static void draw(Gfx g,String n,boolean edit,int w,int h,int text){
  var o=mc().options;
  switch(n){
   case "Target HUD"->Fallen.targetHud(g);
   case "Teclas"->{
    long t=now();float dt=Math.min(100,t-last);last=t;
    key(g,0,"W",20,0,18,18,o.forwardKey.isPressed(),dt,text);
    key(g,1,"A",0,20,18,18,o.leftKey.isPressed(),dt,text);
    key(g,2,"S",20,20,18,18,o.backKey.isPressed(),dt,text);
    key(g,3,"D",40,20,18,18,o.rightKey.isPressed(),dt,text);
    key(g,4,"LMB",0,40,28,16,o.attackKey.isPressed(),dt,text);
    key(g,5,"RMB",30,40,28,16,o.useKey.isPressed(),dt,text);
    key(g,6,null,0,58,58,10,o.jumpKey.isPressed(),dt,text);
   }
   case "Status da armadura"->{
    panel(g,0,0,w,h);int y=1;
    for(ItemStack i:armor(edit)){
     g.item(i,2,y);
     if(i.getMaxDamage()>0){int left=i.getMaxDamage()-i.getDamage(),pc=left*100/i.getMaxDamage();
      g.text(""+left,21,y+4,pc<=armorLimit?0xFFE5484D:pc<=40?0xFFFFC043:text);}
     y+=17;
    }
   }
   case "Efeitos de poção"->{
    panel(g,0,0,w,h);int y=1;
    for(String[] e:effects(edit)){
     g.image("minecraft:textures/mob_effect/"+e[0]+".png",3,y+1,12,12);
     g.text(e[1],19,y+3,text);g.text(e[2],w-4-tw(e[2]),y+3,DIM);y+=14;
    }
   }
   case "Bússola"->{
    panel(g,0,0,w,h);
    String[] d=(lang==0?"N,NE,E,SE,S,SW,W,NW":lang==1?"N,NE,L,SE,S,SO,O,NO":"N,NE,E,SE,S,SO,O,NO").split(",");
    float bearing=((mc().player.getYaw()+180)%360+360)%360;
    for(int a=0;a<360;a+=15){
     float diff=((a-bearing)%360+540)%360-180;if(Math.abs(diff)>68)continue;
     int x=w/2+Math.round(diff*1.2f);
     if(a%45==0){String s=d[a/45];g.text(s,x-tw(s)/2,6,a==0?0xFFE5484D:text);}
     else g.rect(x,8,1,4,DIM);
    }
    g.rect(w/2,1,1,4,0xFF000000|COLORS[color]);
   }
   default->{}
  }
 }

 // ---- aviso de armadura quase quebrando ----
 static void warning(Gfx g,int sw){
  if(!active("Aviso de armadura")||mc().player==null)return;
  ItemStack worst=null;int low=armorLimit+1;
  for(EquipmentSlot s:SLOTS){ItemStack i=mc().player.getEquippedStack(s);
   if(i.getMaxDamage()>0){int pc=(i.getMaxDamage()-i.getDamage())*100/i.getMaxDamage();if(pc<low){low=pc;worst=i;}}}
  if(worst==null)return;
  String s=tr("Armadura quase quebrando")+" "+low+"%";
  int w=tw(s)+32,x=(sw-w)/2,y=34;
  round(g,x-1,y-1,w+2,22,fade(0xFFE5484D,.6f+.4f*(float)Math.sin(now()/220.0)),9);
  round(g,x,y,w,20,0xF00E0E12,8);
  g.item(worst,x+5,y+2);g.text(s,x+26,y+6,WHITE);
 }
}
