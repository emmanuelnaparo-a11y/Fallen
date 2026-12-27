package gg.fallen.mixin;
import gg.fallen.Adapter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** botões e sliders arredondados nas versões sem sprites de interface */
@Mixin({PressableWidget.class,SliderWidget.class})
public abstract class WidgetMixin {
 @Inject(method="renderButton",at=@At("HEAD"),cancellable=true)
 private void fallen$button(MatrixStack c,int mx,int my,float delta,CallbackInfo info){
  ClickableWidget w=(ClickableWidget)(Object)this;
  int x=w.getX(),y=w.getY(),width=w.getWidth(),height=w.getHeight();
  if(w instanceof SliderWidget)Adapter.slider(c,x,y,width,height,((WidgetAccess)w).fallen$value(),w.isSelected());
  else Adapter.button(c,x,y,width,height,w.active,w.isSelected());
  int color=w.active?0xFFFFFF:0xA0A0A0;
  ((TextAccess)w).fallen$text(c,MinecraftClient.getInstance().textRenderer,2,color);
  info.cancel();
 }
}
