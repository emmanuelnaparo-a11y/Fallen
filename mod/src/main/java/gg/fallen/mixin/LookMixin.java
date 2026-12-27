package gg.fallen.mixin;
import gg.fallen.Freelook;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class LookMixin {
 @Inject(method="changeLookDirection",at=@At("HEAD"),cancellable=true)
 private void fallen$look(double dx,double dy,CallbackInfo info){if(Freelook.look((Entity)(Object)this,dx,dy))info.cancel();}
}
