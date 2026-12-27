package gg.fallen;
import static gg.fallen.Fallen.*;
import java.util.*;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;

/** menus e HUD: avisos, menu de pausa, telas de mundos/servidores, transição e encaixe do HUD */
final class Ui {
 // ---- salvo no perfil ----
 static boolean notices=true,snapping=true;
 static void reset(){notices=snapping=true;}
 static void write(List<String> out){out.add("@ui;"+(notices?1:0)+";"+(snapping?1:0));}
 static boolean read(String[] a){
  if(!a[0].equals("@ui"))return false;
  notices=a[1].equals("1");snapping=a[2].equals("1");return true;
 }

 // ---- aviso ao ligar ou desligar ----
 private record Note(String name,boolean on,long at){}
 private static final List<Note> list=new ArrayList<>();
 static void notice(String n,boolean enabled){
  if(!notices)return;
  list.removeIf(x->x.name.equals(n));list.add(new Note(n,enabled,now()));
  if(list.size()>4)list.remove(0);
 }
 static void notices(Gfx g,int sw,int sh){
  long t=now();list.removeIf(x->t-x.at>1800);
  int y=sh-52;
  for(int i=list.size()-1;i>=0;i--,y-=19){
   Note x=list.get(i);
   float in=ease(x.at,0,220),out=clamp((t-x.at-1500)/300f),a=in*(1-out);
   String s=tr(x.name)+"  "+tr(x.on?"ligado":"desligado");
   int w=mc().textRenderer.getWidth(s)+24,px=sw-w-6+Math.round(24*(1-in));
   Gfx l=layer(g,a,0,0);
   round(l,px,y,w,16,dark(0xE00E0E12,0),8);
   dot(l,px+7,y+5,6,x.on?0xFF35D07F:0xFFE5484D);
   l.text(s,px+17,y+4,WHITE);
  }
 }

 // ---- menu de pausa: painel desenhado atrás dos botões ----
 static void pause(Gfx g,Screen s){
  if(!(s instanceof GameMenuScreen))return;
  int x0=s.width,y0=s.height,x1=0,y1=0;
  for(Object e:s.children())if(e instanceof PressableWidget&&e instanceof ClickableWidget w){
   int x=Xy.x(w),y=Xy.y(w);
   x0=Math.min(x0,x);y0=Math.min(y0,y);x1=Math.max(x1,x+w.getWidth());y1=Math.max(y1,y+w.getHeight());
  }
  if(x1<=x0)return;
  accent();x0-=10;y0-=10;x1+=10;y1+=10;
  round(g,x0-1,y0-1,x1-x0+2,y1-y0+2,0x30FFFFFF,13);
  round(g,x0,y0,x1-x0,y1-y0,dark(0xE60A0A0D,0),12);
  round(g,x0+(x1-x0)/2-20,y0+3,40,2,COLORS[color],1);
  g.tint("logo",10,9,18,18,WHITE);g.tint("word",31,13,52,10,WHITE);
 }

 // ---- transição entre telas e telas de mundos/servidores ----
 private static Screen last;
 private static long changed;
 private static float fadeFrom;
 private static boolean pressed;
 private static final float[] hover=new float[3];
 private static long frame;
 static void opened(Screen s){
  pressed=true;
  if(s==last)return; // só mudou o tamanho da janela
  last=s;changed=now();
  boolean world=mc().world!=null;
  // no jogo, só nos menus: nunca pisca o inventário nem o chat
  boolean menu=s instanceof GameMenuScreen||s instanceof OptionsScreen||s instanceof GameOptionsScreen;
  fadeFrom=!world?.75f:menu?.35f:0;
 }
 static void after(Gfx g,Screen s,int mx,int my){
  if(!(s instanceof HandledScreen)&&!(s instanceof ChatScreen)){accent();frames(g,s,s,mx,my,false);}
  if(s instanceof SelectWorldScreen)worlds(g,s,0,mx,my);
  else if(s instanceof MultiplayerScreen)worlds(g,s,1,mx,my);
  float a=fadeFrom*(1-ease(changed,0,220));
  if(a>.01f)g.rect(0,0,s.width,s.height,fade(0xFF000000,a));
 }
 /** contorno na cor escolhida (ou rainbow) em botões, barras e campos do próprio Minecraft */
 private static void frames(Gfx g,Screen s,ParentElement from,int mx,int my,boolean inList){
  for(Element e:from.children()){
   if(e instanceof ClickableWidget w&&(e instanceof PressableWidget||e instanceof SliderWidget||e instanceof TextFieldWidget)){
    int x=Xy.x(w),y=Xy.y(w),wd=w.getWidth(),h=w.getHeight();
    // itens de lista rolados para fora da área não ganham contorno
    if(!w.visible||inList&&(y<32||y+h>s.height-32))continue;
    boolean o=w.active&&over(x,y,wd,h,mx,my);
    outline(g,x,y,wd,h,fade(0xFF000000|COLORS[color],!w.active?.25f:o?1f:.6f));
    if(o)g.rect(x+4,y+h-2,wd-8,1,0xFF000000|COLORS[color]);
   }else if(e instanceof ParentElement p)frames(g,s,p,mx,my,true);
  }
 }
 private static void outline(Gfx g,int x,int y,int w,int h,int c){
  g.rect(x+4,y,w-8,1,c);g.rect(x+4,y+h-1,w-8,1,c);g.rect(x,y+4,1,h-8,c);g.rect(x+w-1,y+4,1,h-8,c);
  for(int i=0;i<2;i++){int in=i==0?2:1,dy=i==0?1:2,len=i==0?2:1;
   g.rect(x+in,y+dy,len,1,c);g.rect(x+w-in-len,y+dy,len,1,c);g.rect(x+in,y+h-1-dy,len,1,c);g.rect(x+w-in-len,y+h-1-dy,len,1,c);}
 }

 /** barra lateral e moldura; a lista e os botões continuam sendo os do jogo */
 private static void worlds(Gfx g,Screen s,int tab,int mx,int my){
  accent();
  boolean down=mouse(),click=down&&!pressed;pressed=down;
  long t=now();float dt=Math.min(100,t-frame);frame=t;
  int sw=s.width,sh=s.height,margin=sw/2-160;
  float in=ease(changed,60,320);
  // linhas do destaque separando o topo e o rodapé
  int line=Math.round(150*in);
  round(g,sw/2-line,1,line*2,2,COLORS[color],1);
  round(g,sw/2-line,sh-3,line*2,2,COLORS[color],1);
  if(margin<34)return; // janela estreita: não cobre a lista
  int w=Math.min(84,margin-8),x=6-Math.round(20*(1-in)),y=sh/2-42;
  boolean labels=w>=70;if(!labels)w=28;
  Gfx l=layer(g,in,0,0);
  if(labels){l.tint("logo",x+4,y-24,14,14,WHITE);l.tint("word",x+21,y-21,42,8,WHITE);}
  round(l,x-1,y-1,w+2,86,0x30FFFFFF,11);
  round(l,x,y,w,84,dark(0xF20A0A0D,0),10);
  String[] icons={"ui/i_play","ui/i_people","ui/i_next"},names={"Um jogador","Multijogador","Menu"};
  for(int i=0;i<3;i++){
   int ry=y+4+i*26;boolean o=over(x+3,ry,w-6,24,mx,my);
   hover[i]=approach(hover[i],o||i==tab?1:0,dt);
   round(l,x+3,ry,w-6,24,i==tab?COLORS[color]:fade(0x30FFFFFF,hover[i]),8);
   int c=i==tab?ink():o?WHITE:DIM;
   l.tint(icons[i],x+(labels?9:w/2-5),ry+7,10,10,i==tab?ink():WHITE);
   if(labels)l.text(mc().textRenderer.trimToWidth(tr(names[i]),w-27),x+23,ry+8,c);
   if(o&&click&&i!=tab){
    Screen menu=Adapter.screen(true);
    mc().setScreen(i==0?new SelectWorldScreen(menu):i==1?new MultiplayerScreen(menu):menu);
    return;
   }
  }
 }

 // ---- encaixe e linhas guia no Editar HUD ----
 private static List<int[]> boxes=new ArrayList<>(),before=new ArrayList<>();
 private static final List<String> names=new ArrayList<>(),oldNames=new ArrayList<>();
 private static int lineX=-1,lineY=-1;
 static void begin(){
  before=boxes;boxes=new ArrayList<>();oldNames.clear();oldNames.addAll(names);names.clear();lineX=lineY=-1;
 }
 static void box(String n,int[] p,int w,int h){names.add(n);boxes.add(new int[]{p[0],p[1],w,h});}
 static void snap(String n,int[] p,int w,int h,int sw,int sh){
  if(!snapping)return;
  int[] x=best(n,p[0],w,sw,0),y=best(n,p[1],h,sh,1);
  if(x!=null){p[0]=x[0];lineX=x[1];}
  if(y!=null){p[1]=y[0];lineY=y[1];}
 }
 /** {novo início, posição da linha} do ponto mais próximo num eixo, ou null */
 private static int[] best(String n,int at,int size,int screen,int axis){
  List<int[]> c=new ArrayList<>();
  c.add(new int[]{4,4});c.add(new int[]{screen-size-4,screen-4});c.add(new int[]{(screen-size)/2,screen/2});
  for(int i=0;i<before.size();i++){
   if(oldNames.get(i).equals(n))continue;
   int s=before.get(i)[axis],len=before.get(i)[axis+2];
   c.add(new int[]{s,s});c.add(new int[]{s+len-size,s+len});c.add(new int[]{s+len+2,s+len+1});c.add(new int[]{s-size-2,s-1});
  }
  int[] found=null;int dist=6;
  for(int[] v:c)if(v[0]>=0&&v[0]<=screen-size&&Math.abs(v[0]-at)<dist){dist=Math.abs(v[0]-at);found=v;}
  return found;
 }
 static void guides(Gfx g,int sw,int sh){
  int c=COLORS[color]&0xFFFFFF|0xC0000000;
  if(lineX>=0)g.rect(Math.min(lineX,sw-1),0,1,sh,c);
  if(lineY>=0)g.rect(0,Math.min(lineY,sh-1),sw,1,c);
 }
}
