package gg.fallen;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** foto da capa oficial: fica em config/fallen-capa e é reduzida para os blocos do pano */
final class CapePhoto {
 static volatile boolean busy,custom;
 static Path file(){return Fallen.dirf("fallen-capa");}
 static void load(){if(Files.exists(file()))custom=use(file());}
 /** corta o centro na proporção do pano e tira a média de cada bloco */
 static boolean use(Path path){
  try{
   BufferedImage img=javax.imageio.ImageIO.read(path.toFile());if(img==null)return false;
   int w=img.getWidth(),h=img.getHeight(),cw=Math.min(w,h*Shapes.CW/Shapes.CH),ch=Math.min(h,w*Shapes.CH/Shapes.CW),x0=(w-cw)/2,y0=(h-ch)/2;
   if(cw<1||ch<1)return false;
   int[] out=new int[Shapes.CW*Shapes.CH];
   for(int y=0;y<Shapes.CH;y++)for(int x=0;x<Shapes.CW;x++){
    long r=0,g=0,b=0;
    for(int j=0;j<4;j++)for(int i=0;i<4;i++){
     int c=img.getRGB(x0+Math.min(cw-1,(x*4+i)*cw/(Shapes.CW*4)),y0+Math.min(ch-1,(y*4+j)*ch/(Shapes.CH*4)));
     int a=c>>>24;r+=((c>>16&255)*a+255*(255-a))/255;g+=((c>>8&255)*a+255*(255-a))/255;b+=((c&255)*a+255*(255-a))/255;}
    out[y*Shapes.CW+x]=0xFF000000|(int)(r/16)<<16|(int)(g/16)<<8|(int)(b/16);
   }
   Shapes.capePic=out;return true;
  }catch(Exception|OutOfMemoryError e){return false;}
 }
 /** a janela de arquivos abre em outra linha de execução para o jogo não congelar */
 static void choose(){
  if(busy)return;busy=true;
  Thread t=new Thread(()->{
   try{
    String chosen=TinyFileDialogs.tinyfd_openFileDialog("Fallen - PNG / JPG","",null,null,false);
    if(chosen!=null){Path from=Path.of(chosen);
     if(use(from)){Files.copy(from,file(),StandardCopyOption.REPLACE_EXISTING);custom=true;}}
   }catch(Throwable e){e.printStackTrace();}
   finally{busy=false;}
  },"fallen-capa");t.setDaemon(true);t.start();
 }
 static void remove(){try{Files.deleteIfExists(file());}catch(Exception e){}Shapes.capePic=Shapes.capeEmblem();custom=false;}
}
