package gg.fallen;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
/** 1.19.2 e 1.19.3 não recebem a matriz: ela é aplicada por fora, para a escala valer */
final class Icons {
 static void draw(MatrixStack c,ItemStack s,int x,int y){
  var view=RenderSystem.getModelViewStack();view.push();view.multiplyPositionMatrix(c.peek().getPositionMatrix());RenderSystem.applyModelViewMatrix();
  Fallen.mc().getItemRenderer().renderInGuiWithOverrides(s,x,y);
  view.pop();RenderSystem.applyModelViewMatrix();
 }
}
