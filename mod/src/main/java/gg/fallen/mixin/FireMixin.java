package gg.fallen.mixin;
import com.llamalad7.mixinextras.sugar.Local;
import gg.fallen.Pvp;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Fire: desce o fogo da primeira pessoa */
@Mixin(InGameOverlayRenderer.class)
public abstract class FireMixin {
 @Inject(method="renderFireOverlay",at=@At("HEAD"))
 private static void fallen$low(CallbackInfo info,@Local(argsOnly=true) MatrixStack m){m.push();m.translate(0f,-Pvp.fireDrop(),0f);}
 @Inject(method="renderFireOverlay",at=@At("RETURN"))
 private static void fallen$end(CallbackInfo info,@Local(argsOnly=true) MatrixStack m){m.pop();}
}
