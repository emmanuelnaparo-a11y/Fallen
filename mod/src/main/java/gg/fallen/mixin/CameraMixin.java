package gg.fallen.mixin;
import gg.fallen.Freelook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** com o freelook ligado, a câmera usa os ângulos dele */
@Mixin(Camera.class)
public abstract class CameraMixin {
 @ModifyArg(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Camera;setRotation(FF)V"),index=0)
 private float fallen$yaw(float yaw){return Freelook.looking?Freelook.yaw:yaw;}
 @ModifyArg(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Camera;setRotation(FF)V"),index=1)
 private float fallen$pitch(float pitch){return Freelook.looking?Freelook.pitch:pitch;}
}
