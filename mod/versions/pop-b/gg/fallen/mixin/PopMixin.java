package gg.fallen.mixin;
import gg.fallen.Fallen;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Pop Tweaks: diminui o totem que aparece na tela */
@Mixin(InGameOverlayRenderer.class)
public abstract class PopMixin {
 @ModifyArg(method="renderFloatingItem",at=@At(value="INVOKE",target="Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"),index=0)
 private float fallen$popX(float v){return v*Fallen.popScale();}
 @ModifyArg(method="renderFloatingItem",at=@At(value="INVOKE",target="Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"),index=1)
 private float fallen$popY(float v){return v*Fallen.popScale();}
 @ModifyArg(method="renderFloatingItem",at=@At(value="INVOKE",target="Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"),index=2)
 private float fallen$popZ(float v){return v*Fallen.popScale();}
}
