package gg.fallen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.client.util.math.MatrixStack;
public final class Adapter {
 public static boolean splash(MatrixStack c,Object key,float progress,boolean done){com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();com.mojang.blaze3d.systems.RenderSystem.enableBlend();return Fallen.splash(gfx(c),key,progress,done);}
 public static void inner(MatrixStack c,int w,int h){Fallen.inner(gfx(c),w,h);}
 public static void pause(MatrixStack c,Screen s){Ui.pause(gfx(c),s);}
 public static void moveStart(MatrixStack c,int i){int[] d=Hud.start(i);if(d!=null)gfx(c).push(d[0],d[1],1f);}
 public static void moveEnd(MatrixStack c,int i){if(Hud.end(i))gfx(c).pop();}
 public static void button(MatrixStack c,int x,int y,int w,int h,boolean active,boolean over){Widgets.button(gfx(c),x,y,w,h,active,over);}
 public static void slider(MatrixStack c,int x,int y,int w,int h,double value,boolean over){Widgets.slider(gfx(c),x,y,w,h,value,over);}
 static Fallen.Gfx gfx(MatrixStack c){return new Fallen.Gfx(){
  public void rect(int x,int y,int w,int h,int k){ net.minecraft.client.gui.DrawableHelper.fill(c,x,y,x+w,y+h,k); }
  public void push(int x,int y,float s){c.push();c.translate((float)x,(float)y,0f);c.scale(s,s,1f);}
  public void item(net.minecraft.item.ItemStack s,int x,int y){Icons.draw(c,s,x,y);}
  public void pop(){c.pop();}
  public void seg(float x,float y,float a,int len,int t,int k){c.push();c.translate(x,y,0f);Proj.rot(c,a);net.minecraft.client.gui.DrawableHelper.fill(c,0,-(t/2),len,t-t/2,k);c.pop();}
  public void text(String s,int x,int y,int k){ Fallen.mc().textRenderer.draw(c,s,x,y,k); }
  public void image(String n,int x,int y,int w,int h){var id=net.minecraft.util.Identifier.tryParse(n.indexOf(':')>0?n:"fallen:textures/"+n+".png");if(id==null)return;com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0,id);com.mojang.blaze3d.systems.RenderSystem.enableBlend();net.minecraft.client.gui.DrawableHelper.drawTexture(c,x,y,0,0,w,h,w,h);}
  public void tint(String n,int x,int y,int w,int h,int k){com.mojang.blaze3d.systems.RenderSystem.setShaderColor((k>>16&255)/255f,(k>>8&255)/255f,(k&255)/255f,(k>>>24)/255f);image(n,x,y,w,h);com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);}};}
 static void hud(){HudRenderCallback.EVENT.register((c,t)->Fallen.hud(gfx(c)));
  ScreenEvents.AFTER_INIT.register((mc,s,w,h)->{Ui.opened(s);ScreenEvents.afterRender(s).register((screen,c,mx,my,d)->Ui.after(gfx(c),screen,mx,my));});}
 static Screen screen(boolean menu){return new Screen(Text.literal("Fallen")){
  @Override protected void init(){Fallen.prev=true;}
  @Override public void render(MatrixStack c,int mx,int my,float d){if(menu)Fallen.menu(gfx(c),width,height,mx,my);else Fallen.gui(gfx(c),width,height,mx,my);}
  public boolean mouseScrolled(double x,double y,double v){Fallen.scroll(v);return true;}
  public boolean mouseScrolled(double x,double y,double h,double v){Fallen.scroll(v);return true;}
  @Override public boolean shouldPause(){return false;}
  @Override public boolean shouldCloseOnEsc(){return !menu&&!Fallen.softClose();}
  @Override public void removed(){if(!menu)Fallen.save();}
 };}
}
