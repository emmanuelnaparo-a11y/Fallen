package gg.fallen.mixin;
import com.llamalad7.mixinextras.sugar.Local;
import gg.fallen.Adapter;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** desloca o desenho do jogo para onde foi colocado no Editar HUD */
@Mixin(BossBarHud.class)
public abstract class BossMoveMixin {
 @Inject(method="render",at=@At("HEAD"))
 private void fallen$start1(CallbackInfo info,@Local(argsOnly=true) MatrixStack c){Adapter.moveStart(c,1);}
 @Inject(method="render",at=@At("RETURN"))
 private void fallen$end1(CallbackInfo info,@Local(argsOnly=true) MatrixStack c){Adapter.moveEnd(c,1);}
}
