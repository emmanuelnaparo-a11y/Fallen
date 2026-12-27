package gg.fallen;
import gg.fallen.mixin.OverlayAccess;
import net.minecraft.client.MinecraftClient;
/** pinta as linhas de "levou dano" da textura de sobreposição (a 1.21.2 trocou a função de cor) */
final class Dmg {
 static void apply(int c){
  var texture=((OverlayAccess)MinecraftClient.getInstance().gameRenderer.getOverlayTexture()).fallen$texture();
  var image=texture.getImage();if(image==null)return;
  for(int y=0;y<8;y++)for(int x=0;x<16;x++)image.setColorArgb(x,y,c);
  texture.upload();
 }
}
