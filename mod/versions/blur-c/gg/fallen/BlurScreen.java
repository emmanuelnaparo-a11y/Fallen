package gg.fallen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** 1.21.6+: o jogo chama o fundo sozinho antes do desenho (e só aceita um desfoque por quadro) */
public class BlurScreen extends Screen{
 protected BlurScreen(Text title){super(title);Fallen.canBlur=true;}
 protected void blur(DrawContext c,int mx,int my,float d){}
 @Override public void renderBackground(DrawContext c,int mx,int my,float d){if(Fallen.wantsBlur())super.renderBackground(c,mx,my,d);}
}
