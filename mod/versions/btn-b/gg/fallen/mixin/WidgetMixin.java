package gg.fallen.mixin;
import gg.fallen.Adapter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** botões e sliders arredondados nas versões sem sprites de interface */
@Mixin(ClickableWidget.class)
public abstract class WidgetMixin {
 @Inject(method="renderButton",at=@At("HEAD"),cancellable=true)
 private void fallen$button(MatrixStack c,int mx,int my,float delta,CallbackInfo info){
  ClickableWidget w=(ClickableWidget)(Object)this;
   if(!(w instanceof SliderWidget)&&(!(w instanceof PressableWidget)||w instanceof CheckboxWidget))return;
  int x=w.getX(),y=w.getY(),width=w.getWidth(),height=w.getHeight();
  if(w instanceof SliderWidget)Adapter.slider(c,x,y,width,height,((WidgetAccess)w).fallen$value(),w.isHovered());
  else Adapter.button(c,x,y,width,height,w.active,w.isHovered());
  int color=w.active?0xFFFFFF:0xA0A0A0;
  net.minecraft.client.gui.DrawableHelper.drawCenteredText(c,MinecraftClient.getInstance().textRenderer,w.getMessage(),x+width/2,y+(height-8)/2,color);
  info.cancel();
 }
}
