package gg.fallen.mixin;
import gg.fallen.Fallen;
import gg.fallen.Proj;
import gg.fallen.View;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** nomes intermediários: iguais em todas as versões (o nome "bonito" mudou na 1.19.4) */
@Mixin(GameRenderer.class)
public abstract class ViewMixin {
 @Inject(method="method_3198",at=@At("HEAD"),cancellable=true,remap=false)
 private void fallen$tilt(MatrixStack m,float delta,CallbackInfo info){
  View.delta(delta);
  if(Fallen.active("Damage Tilt"))info.cancel();
 }
 @Inject(method="method_3198",at=@At("RETURN"),remap=false)
 private void fallen$afterTilt(MatrixStack m,float delta,CallbackInfo info){View.tilt(Proj.top(m));}
 @Inject(method="method_3186",at=@At("RETURN"),remap=false)
 private void fallen$afterBob(MatrixStack m,float delta,CallbackInfo info){View.bob(Proj.top(m));}
}
