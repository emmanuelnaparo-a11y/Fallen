package gg.fallen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;

/** segurar a tecla (Alt esquerdo) gira só a câmera; o personagem continua olhando para onde estava */
public final class Freelook {
 public static boolean looking;
 public static float yaw,pitch;
 static Perspective before;

 static void tick(){
  MinecraftClient m=MinecraftClient.getInstance();
  boolean want=Fallen.active("Freelook")&&m.player!=null&&m.currentScreen==null&&Emotes.current<0&&Keys.freelook.isPressed();
  if(want&&!looking){
   before=m.options.getPerspective();yaw=m.player.getYaw();pitch=m.player.getPitch();looking=true;
   m.options.setPerspective(Perspective.THIRD_PERSON_BACK);
  }else if(!want&&looking){looking=false;m.options.setPerspective(before);}
 }
 /** true quando o movimento do mouse foi para a câmera e não para o personagem */
 public static boolean look(Entity e,double dx,double dy){
  if(!looking||e!=MinecraftClient.getInstance().player)return false;
  yaw+=(float)dx*.15f;pitch=Math.max(-90,Math.min(90,pitch+(float)dy*.15f));
  return true;
 }
}
