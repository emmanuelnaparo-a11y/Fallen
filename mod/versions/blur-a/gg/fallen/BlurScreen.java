package gg.fallen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** até a 1.20.4 o jogo não tem desfoque */
public class BlurScreen extends Screen{
 protected BlurScreen(Text title){super(title);}
 protected void blur(DrawContext c,int mx,int my,float d){}
 public void renderBackground(DrawContext c,int mx,int my,float d){}
}
