package gg.fallen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** 1.20.5 a 1.21.5: o fundo do jogo já vem desfocado, mas só quando a tela pede */
public class BlurScreen extends Screen{
 protected BlurScreen(Text title){super(title);Fallen.canBlur=true;}
 protected void blur(DrawContext c,int mx,int my,float d){renderBackground(c,mx,my,d);}
}
