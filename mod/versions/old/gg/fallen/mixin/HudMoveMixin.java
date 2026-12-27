package gg.fallen.mixin;
import com.llamalad7.mixinextras.sugar.Local;
import gg.fallen.Adapter;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** desloca o desenho do jogo para onde foi colocado no Editar HUD */
@Mixin(InGameHud.class)
public abstract class HudMoveMixin {
 @Inject(method="renderScoreboardSidebar",at=@At("HEAD"))
 private void fallen$start0(CallbackInfo info,@Local(argsOnly=true) MatrixStack c){Adapter.moveStart(c,0);}
 @Inject(method="renderScoreboardSidebar",at=@At("RETURN"))
 private void fallen$end0(CallbackInfo info,@Local(argsOnly=true) MatrixStack c){Adapter.moveEnd(c,0);}
 @Inject(method="renderStatusEffectOverlay",at=@At("HEAD"))
 private void fallen$start2(CallbackInfo info,@Local(argsOnly=true) MatrixStack c){Adapter.moveStart(c,2);}
 @Inject(method="renderStatusEffectOverlay",at=@At("RETURN"))
 private void fallen$end2(CallbackInfo info,@Local(argsOnly=true) MatrixStack c){Adapter.moveEnd(c,2);}
}
