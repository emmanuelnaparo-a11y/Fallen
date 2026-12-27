package gg.fallen.mixin;
import gg.fallen.Emotes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.entity.player.PlayerEntity.class)
public abstract class CapeHideMixin {
 @Inject(method={"isPartVisible","isModelPartVisible"},at=@At("HEAD"),cancellable=true)
 private void fallen$cape(@Coerce Object part,CallbackInfoReturnable<Boolean> info){
  if(((Enum<?>)part).name().equals("CAPE")&&Emotes.hideCape(this))info.setReturnValue(false);
 }
}
