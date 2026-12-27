package gg.fallen.mixin;
import gg.fallen.Emotes;
import gg.fallen.Sala;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class EmoteMixin {
 @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("HEAD"))
 private void fallen$clear(LivingEntity e,float a,float b,float c,float d,float f,CallbackInfo info){
  BipedEntityModel<?> m=(BipedEntityModel<?>)(Object)this;m.head.roll=0;m.body.roll=0;m.hat.roll=0;
  // sobra de giro dos braços de um emote para o outro
  m.rightArm.roll=0;m.leftArm.roll=0;
  // a 1.19 não zera o giro das pernas: sobrava o do emote anterior
  m.rightLeg.roll=0;m.leftLeg.roll=0;
 }
 @Inject(method="setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
 private void fallen$emote(LivingEntity e,float a,float b,float c,float d,float f,CallbackInfo info){
  var mc=MinecraftClient.getInstance();boolean me=e==mc.player;
  float[] p=me?Emotes.pose():e instanceof net.minecraft.entity.player.PlayerEntity o?Sala.pose(o):null;
  if(p==null)return;
  if(me)Emotes.posed();
  BipedEntityModel<?> m=(BipedEntityModel<?>)(Object)this;m.head.pitch=p[0];m.head.yaw=p[1];m.head.roll=p[2];m.rightArm.pitch=p[3];m.rightArm.yaw=p[4];m.rightArm.roll=p[5];m.leftArm.pitch=p[6];m.leftArm.yaw=p[7];m.leftArm.roll=p[8];
  if(me&&Float.isNaN(p[9]))Emotes.legs(m.rightLeg.pitch,m.rightLeg.roll,m.leftLeg.pitch,m.leftLeg.roll);
  if(!Float.isNaN(p[9])){m.rightLeg.pitch=p[9];m.rightLeg.roll=p[10];m.leftLeg.pitch=p[11];m.leftLeg.roll=p[12];m.body.yaw=p[13];m.body.roll=p[14];}
  m.hat.copyTransform(m.head);
 }
}
