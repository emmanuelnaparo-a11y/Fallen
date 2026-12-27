package gg.fallen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
final class Img { static void draw(DrawContext c,Identifier id,int x,int y,int w,int h){c.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured,id,x,y,0,0,w,h,w,h);}
 static void tint(DrawContext c,Identifier id,int x,int y,int w,int h,int k){c.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured,id,x,y,0,0,w,h,w,h,k);} 
 static void push(DrawContext c,int x,int y,float s){c.getMatrices().push();c.getMatrices().translate((float)x,(float)y,0f);c.getMatrices().scale(s,s,1f);}
 static void pop(DrawContext c){c.getMatrices().pop();}
 static void seg(DrawContext c,float x,float y,float a,int len,int t,int k){var m=c.getMatrices();m.push();m.translate(x,y,0f);Proj.rot(m,a);c.fill(0,-(t/2),len,t-t/2,k);m.pop();} }
