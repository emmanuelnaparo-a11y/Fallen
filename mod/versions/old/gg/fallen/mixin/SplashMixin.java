package gg.fallen.mixin;
import gg.fallen.Adapter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public abstract class SplashMixin {
 @Shadow private float progress;
 @Shadow private long reloadCompleteTime;
 /** carregamento pronto: a Mojang não é mais desenhada, só a saída do Fallen */
 @Inject(method="render",at=@At("HEAD"),cancellable=true)
 private void fallen$done(MatrixStack c,int mouseX,int mouseY,float delta,CallbackInfo info){
  if(reloadCompleteTime<0)return;
  info.cancel();
  var mc=MinecraftClient.getInstance();
  if(mc.currentScreen!=null)mc.currentScreen.render(c,0,0,delta);
  if(Adapter.splash(c,this,progress,true))mc.setOverlay(null);
 }
 @Inject(method="render",at=@At("TAIL"))
 private void fallen$splash(MatrixStack c,int mouseX,int mouseY,float delta,CallbackInfo info){Adapter.splash(c,this,progress,reloadCompleteTime>=0);}
}
