package gg.fallen.mixin;
import gg.fallen.Emotes;
import gg.fallen.Sala;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class EmoteMixin {
 @Inject(method="setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V",at=@At("TAIL"))
 private void fallen$emote(BipedEntityRenderState e,CallbackInfo info){
  var mc=MinecraftClient.getInstance();if(mc.player==null)return;
  boolean me=Emotes.mine(e.x,e.y,e.z);float[] p=me?Emotes.pose():Sala.poseAt(e.x,e.y,e.z);if(p==null)return;
  BipedEntityModel<?> m=(BipedEntityModel<?>)(Object)this;m.head.pitch=p[0];m.head.yaw=p[1];m.head.roll=p[2];m.rightArm.pitch=p[3];m.rightArm.yaw=p[4];m.rightArm.roll=p[5];m.leftArm.pitch=p[6];m.leftArm.yaw=p[7];m.leftArm.roll=p[8];
  if(me&&Float.isNaN(p[9]))Emotes.legs(m.rightLeg.pitch,m.rightLeg.roll,m.leftLeg.pitch,m.leftLeg.roll);
  if(!Float.isNaN(p[9])){m.rightLeg.pitch=p[9];m.rightLeg.roll=p[10];m.leftLeg.pitch=p[11];m.leftLeg.roll=p[12];m.body.yaw=p[13];m.body.roll=p[14];}
  
 }
}
