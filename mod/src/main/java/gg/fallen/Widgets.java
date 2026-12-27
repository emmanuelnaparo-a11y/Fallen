package gg.fallen;

/** botões e sliders das telas internas até a 1.20.1, nas mesmas cores dos sprites usados a partir da 1.20.2 */
final class Widgets {
 static void frame(Fallen.Gfx g,int x,int y,int w,int h,int border,int body){
  Fallen.round(g,x,y,w,h,border,5);Fallen.round(g,x+1,y+1,w-2,h-2,body,4);
 }
 static void button(Fallen.Gfx g,int x,int y,int w,int h,boolean active,boolean over){
  if(!active)frame(g,x,y,w,h,0xBE505055,0xA51D1D20);
  else frame(g,x,y,w,h,over?0xFFFFFFFF:0xFF9696A0,over?0xFA4C4C54:0xF1212127);
 }
 static void slider(Fallen.Gfx g,int x,int y,int w,int h,double value,boolean over){
  frame(g,x,y,w,h,over?0xFFFFFFFF:0xFF9696A0,0xF516161B);
  frame(g,x+(int)(value*(w-8)),y,8,h,0xFFFFFFFF,over?0xFFFFFFFF:0xFFBEBEBE);
 }
}
