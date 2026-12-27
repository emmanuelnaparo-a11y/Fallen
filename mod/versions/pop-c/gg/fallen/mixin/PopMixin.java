package gg.fallen.mixin;
import com.mojang.blaze3d.systems.RenderSystem;
import gg.fallen.Fallen;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pop Tweaks na 1.19: encolhe o desenho inteiro em volta do centro da tela */
@Mixin(GameRenderer.class)
public abstract class PopMixin {
 private boolean fallen$scaled;
 @Inject(method="renderFloatingItem",at=@At("HEAD"))
 private void fallen$before(int w,int h,float delta,CallbackInfo info){
  float k=Fallen.popScale();fallen$scaled=k!=1f;if(!fallen$scaled)return;
  MatrixStack m=RenderSystem.getModelViewStack();m.push();
  m.translate(w/2.0,h/2.0,0);m.scale(k,k,1);m.translate(-w/2.0,-h/2.0,0);
  RenderSystem.applyModelViewMatrix();
 }
 @Inject(method="renderFloatingItem",at=@At("RETURN"))
 private void fallen$after(int w,int h,float delta,CallbackInfo info){
  if(!fallen$scaled)return;fallen$scaled=false;
  RenderSystem.getModelViewStack().pop();RenderSystem.applyModelViewMatrix();
 }
}
