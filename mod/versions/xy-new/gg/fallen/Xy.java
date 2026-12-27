package gg.fallen;
import net.minecraft.client.gui.widget.ClickableWidget;
/** posição dos botões: a 1.19.3 trocou os campos x/y por getX()/getY() */
final class Xy {
 static int x(ClickableWidget w){return w.getX();}
 static int y(ClickableWidget w){return w.getY();}
}
