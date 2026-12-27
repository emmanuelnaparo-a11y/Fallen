package gg.fallen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
final class Icons {
 static void draw(MatrixStack c,ItemStack s,int x,int y){Fallen.mc().getItemRenderer().renderInGuiWithOverrides(c,s,x,y);}
}
