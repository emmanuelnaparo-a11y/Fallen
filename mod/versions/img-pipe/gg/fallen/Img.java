package gg.fallen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
final class Img { static void draw(DrawContext c,Identifier id,int x,int y,int w,int h){c.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED,id,x,y,0,0,w,h,w,h);}
 static void tint(DrawContext c,Identifier id,int x,int y,int w,int h,int k){c.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED,id,x,y,0,0,w,h,w,h,k);} 
 static void push(DrawContext c,int x,int y,float s){c.getMatrices().pushMatrix();c.getMatrices().translate((float)x,(float)y);c.getMatrices().scale(s,s);}
 static void pop(DrawContext c){c.getMatrices().popMatrix();}
 static void seg(DrawContext c,float x,float y,float a,int len,int t,int k){var m=c.getMatrices();m.pushMatrix();m.translate(x,y);m.rotate(a);c.fill(0,-(t/2),len,t-t/2,k);m.popMatrix();} }
