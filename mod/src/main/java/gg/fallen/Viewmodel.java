package gg.fallen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

/** posição, tamanho e giro das mãos; X, giro Y e inclinação são espelhados entre a direita e a esquerda */
public final class Viewmodel {
 /** afastar, altura, distância, tamanho %, giro X, giro Y, inclinação */
 static final int[] v={0,0,0,100,0,0,0};
 static final String[] NAMES={"Afastar","Altura","Distância","Tamanho","Giro X","Giro Y","Inclinar"};
 static final int[] MIN={-20,-20,-20,30,-90,-90,-90},MAX={20,20,20,200,90,90,90},BASE={0,0,0,100,0,0,0};
 public static void push(MatrixStack m,AbstractClientPlayerEntity player,Hand hand,net.minecraft.item.ItemStack item){
  m.push();
  m.translate(0f,-Pvp.shieldDrop(item),0f);
  if(!Fallen.active("Viewmodel"))return;
  boolean right=(hand==Hand.MAIN_HAND)==(player.getMainArm()==Arm.RIGHT);
  float side=right?1:-1,k=v[3]/100f;
  // gira e aumenta em volta de onde a mão fica, para ela não fugir da tela
  float x=side*.56f,y=-.52f,z=-.72f;
  m.translate(x+side*v[0]*.03f,y+v[1]*.03f,z-v[2]*.04f);
  Proj.rotate(m,v[4],side*v[5],side*v[6]);
  m.scale(k,k,k);
  m.translate(-x,-y,-z);
 }
}
