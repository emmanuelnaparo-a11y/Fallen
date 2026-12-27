package gg.fallen.mixin;
import gg.fallen.Fallen;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public abstract class BossBarMixin {
 @Inject(method="render",at=@At("HEAD"),cancellable=true)
 private void fallen$bossbar(CallbackInfo info){if(Fallen.active("Esconder bossbar"))info.cancel();}
}
