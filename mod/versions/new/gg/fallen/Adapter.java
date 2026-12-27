package gg.fallen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
public final class Adapter {
 public static boolean splash(DrawContext c,Object key,float progress,boolean done){return Fallen.splash(gfx(c),key,progress,done);}
 public static void inner(DrawContext c,int w,int h){Fallen.inner(gfx(c),w,h);}
 public static void pause(DrawContext c,Screen s){Ui.pause(gfx(c),s);}
 public static void moveStart(DrawContext c,int i){int[] d=Hud.start(i);if(d!=null)gfx(c).push(d[0],d[1],1f);}
 public static void moveEnd(DrawContext c,int i){if(Hud.end(i))gfx(c).pop();}
 public static void button(DrawContext c,int x,int y,int w,int h,boolean active,boolean over){Widgets.button(gfx(c),x,y,w,h,active,over);}
 public static void slider(DrawContext c,int x,int y,int w,int h,double value,boolean over){Widgets.slider(gfx(c),x,y,w,h,value,over);}
 static Fallen.Gfx gfx(DrawContext c){return new Fallen.Gfx(){
  public void rect(int x,int y,int w,int h,int k){ c.fill(x,y,x+w,y+h,k); }
  public void push(int x,int y,float s){Img.push(c,x,y,s);}
  public void item(net.minecraft.item.ItemStack s,int x,int y){Icons.draw(c,s,x,y);}
  public void pop(){Img.pop(c);}
  public void seg(float x,float y,float a,int len,int t,int k){Img.seg(c,x,y,a,len,t,k);}
  public void text(String s,int x,int y,int k){ c.drawText(Fallen.mc().textRenderer,s,x,y,k,false); }
  public void image(String n,int x,int y,int w,int h){var id=net.minecraft.util.Identifier.tryParse(n.indexOf(':')>0?n:"fallen:textures/"+n+".png");if(id!=null)Img.draw(c,id,x,y,w,h);}
  public void tint(String n,int x,int y,int w,int h,int k){var id=net.minecraft.util.Identifier.tryParse("fallen:textures/"+n+".png");if(id!=null)Img.tint(c,id,x,y,w,h,k);}};}
 static void hud(){HudRenderCallback.EVENT.register((c,t)->Fallen.hud(gfx(c)));
  ScreenEvents.AFTER_INIT.register((mc,s,w,h)->{Ui.opened(s);ScreenEvents.afterRender(s).register((screen,c,mx,my,d)->Ui.after(gfx(c),screen,mx,my));});}
 static Screen screen(boolean menu){return new BlurScreen(Text.literal("Fallen")){
  @Override protected void init(){Fallen.prev=true;}
  @Override public void render(DrawContext c,int mx,int my,float d){if(!menu&&Fallen.wantsBlur())blur(c,mx,my,d);if(menu)Fallen.menu(gfx(c),width,height,mx,my);else Fallen.gui(gfx(c),width,height,mx,my);}
  public boolean mouseScrolled(double x,double y,double v){Fallen.scroll(v);return true;}
  public boolean mouseScrolled(double x,double y,double h,double v){Fallen.scroll(v);return true;}
  @Override public boolean shouldPause(){return false;}
  @Override public boolean shouldCloseOnEsc(){return !menu&&!Fallen.softClose();}
  @Override public void removed(){if(!menu)Fallen.save();}
 };}
}
