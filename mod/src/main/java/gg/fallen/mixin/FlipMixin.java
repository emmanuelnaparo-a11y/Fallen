package gg.fallen.mixin;
import com.mojang.blaze3d.systems.RenderSystem;
import gg.fallen.Saturation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** último momento antes de o quadro aparecer na tela; igual em todas as versões */
@Mixin(value=RenderSystem.class,remap=false)
public abstract class FlipMixin {
 @Inject(method="flipFrame",at=@At("HEAD"),remap=false)
 private static void fallen$color(CallbackInfo info){Saturation.apply();}
}
