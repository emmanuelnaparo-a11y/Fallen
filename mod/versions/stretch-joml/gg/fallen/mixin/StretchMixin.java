package gg.fallen.mixin;
import gg.fallen.Fallen;
import gg.fallen.Proj;
import gg.fallen.View;
import org.joml.Matrix4f;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class StretchMixin {
 @Inject(method="getBasicProjectionMatrix",at=@At("RETURN"),cancellable=true)
 private void fallen$stretch(CallbackInfoReturnable<Matrix4f> cir){
  float x=Fallen.stretch();
  if(x!=1f)cir.getReturnValue().scaleLocal(x,1f,1f);
  View.projection(Proj.columns(cir.getReturnValue()));
 }
}
