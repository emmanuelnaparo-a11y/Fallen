package gg.fallen.mixin;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.widget.ClickableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClickableWidget.class)
public interface TextAccess {
 /** texto do jogo, que desliza quando não cabe */
 @Invoker("drawScrollableText") void fallen$text(MatrixStack c,TextRenderer font,int margin,int color);
}
