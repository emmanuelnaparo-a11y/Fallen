package gg.fallen.mixin;
import gg.fallen.Fallen;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class HudMixin {
 @Inject(method="renderScoreboardSidebar",at=@At("HEAD"),cancellable=true)
 private void fallen$renderScoreboardSidebar(CallbackInfo info){if(Fallen.active("Esconder scoreboard"))info.cancel();}
 @Inject(method="renderStatusEffectOverlay",at=@At("HEAD"),cancellable=true)
 private void fallen$renderStatusEffectOverlay(CallbackInfo info){if(Fallen.active("Esconder efeitos"))info.cancel();}
 @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
 private void fallen$renderCrosshair(CallbackInfo info){if(Fallen.active("Mira personalizada"))info.cancel();}
}
