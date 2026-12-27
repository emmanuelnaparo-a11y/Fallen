package gg.fallen.mixin;
import gg.fallen.Adapter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
 @Inject(method="renderBackground",at=@At("HEAD"),cancellable=true)
 private void fallen$bg(DrawContext c,int mx,int my,float d,CallbackInfo info){
  if(MinecraftClient.getInstance().world!=null)return;
  Screen s=(Screen)(Object)this;Adapter.inner(c,s.width,s.height);info.cancel();
 }
 /** no jogo: painel do menu de pausa atrás dos botões */
 @Inject(method="renderBackground",at=@At("TAIL"))
 private void fallen$pause(DrawContext c,int mx,int my,float d,CallbackInfo info){
  Adapter.pause(c,(Screen)(Object)this);
 }
}
