package gg.fallen;
import static gg.fallen.Fallen.*;
import java.util.*;

/** aparência do HUD, Editar HUD com desfazer e posição do placar, bossbar e efeitos */
public final class Hud {
 // ---- salvo no perfil ----
 static boolean bg=true; static int bgColor=0,bgAlpha=69,radius=6,text=100;
 /** deslocamento em fração da tela: placar, bossbar, efeitos */
 static final float[][] mov=new float[3][2];
 static void reset(){bg=true;bgColor=0;bgAlpha=69;radius=6;text=100;for(float[] m:mov)m[0]=m[1]=0;}
 static void write(List<String> out){
  out.add("@hud;"+(bg?1:0)+";"+bgColor+";"+bgAlpha+";"+radius+";"+text);
  for(int i=0;i<3;i++)out.add("@mov;"+i+";"+mov[i][0]+";"+mov[i][1]);
 }
 static boolean read(String[] a){
  if(a[0].equals("@hud")){bg=a[1].equals("1");bgColor=ClickGui.range(Integer.parseInt(a[2]),0,6);bgAlpha=ClickGui.range(Integer.parseInt(a[3]),10,100);
   radius=ClickGui.range(Integer.parseInt(a[4]),0,6);text=ClickGui.range(Integer.parseInt(a[5]),60,200);return true;}
  if(!a[0].equals("@mov"))return false;
  int i=ClickGui.range(Integer.parseInt(a[1]),0,2);
  mov[i][0]=Math.max(-1,Math.min(1,Float.parseFloat(a[2])));mov[i][1]=Math.max(-1,Math.min(1,Float.parseFloat(a[3])));return true;
 }

 // ---- fundo e texto ----
 static int back(int i){return i==0?0x0B0E16:i==1?0xFFFFFF:COLORS[i-1]&0xFFFFFF;}
 static int fill(){return Math.round(bgAlpha*2.55f)<<24|back(bgColor);}
 /** cor do texto quando o módulo não tem cor própria: escura se o fundo for branco */
 static int plain(){return bg&&bgColor==1&&bgAlpha>40?INK:WHITE;}

 // ---- mover placar, bossbar e efeitos (chamado pelos mixins) ----
 private static final String[] HIDE={"Esconder scoreboard","Esconder bossbar","Esconder efeitos"};
 private static final int[] depth=new int[3];
 /** deslocamento a aplicar agora, ou null se não houver (ou se já foi aplicado) */
 static int[] start(int i){
  if(active(HIDE[i])||depth[i]++>0)return null;
  var w=mc().getWindow();
  return new int[]{Math.round(mov[i][0]*w.getScaledWidth()),Math.round(mov[i][1]*w.getScaledHeight())};
 }
 /** true quando é hora de desfazer o deslocamento */
 static boolean end(int i){return !active(HIDE[i])&&--depth[i]==0;}

 // ---- desfazer ----
 private static final Deque<String> history=new ArrayDeque<>();
 private static String pending;
 private static String snapshot(){
  List<String> out=new ArrayList<>();
  new TreeMap<>(rel).forEach((k,r)->out.add("@rel;"+k+";"+r[0]+";"+r[1]));
  new TreeMap<>(pos).forEach((k,p)->out.add("@pos;"+k+";"+p[0]+";"+p[1]));
  new TreeMap<>(size).forEach((k,v)->out.add("@tam;"+k+";"+v));
  new TreeMap<>(ink).forEach((k,v)->out.add("@txt;"+k+";"+v));
  write(out);return String.join("\n",out);
 }
 private static void undo(){
  String s=history.poll();if(s==null)return;
  rel.clear();pos.clear();size.clear();ink.clear();
  for(String line:s.split("\n")){
   String[] a=line.split(";");if(read(a))continue;
   switch(a[0]){
    case "@rel"->rel.put(a[1],new float[]{Float.parseFloat(a[2]),Float.parseFloat(a[3])});
    case "@pos"->pos.put(a[1],new int[]{Integer.parseInt(a[2]),Integer.parseInt(a[3])});
    case "@tam"->size.put(a[1],Float.parseFloat(a[2]));
    case "@txt"->ink.put(a[1],Integer.parseInt(a[2]));
   }
  }
 }

 // ---- tela Editar HUD ----
 private static int moving=-1,grabX,grabY;
 private static boolean inPanel;
 private static final String[] NAMES={"Placar","Barra do chefe","Efeitos"};
 static void editor(Gfx g,int sw,int sh,int mx,int my,boolean down,boolean click,boolean rclick){
  g.rect(0,0,sw,sh,0x80000000);
  if((click||rclick)&&pending==null)pending=snapshot();
  boolean busy=drag!=null||resize!=null||moving>=0;
  int px=sw/2-117,py=sh-130;
  boolean onPanel=!busy&&over(px,py,234,92,mx,my);
  if(click)inPanel=onPanel;
  if(!down){moving=-1;inPanel=false;}
  boolean free=click&&!onPanel&&!over(sw/2-108,sh-30,140,18,mx,my);

  // placar, bossbar e efeitos: um quadro para arrastar no lugar de cada um
  int[][] box={{sw-92,sh/2-40,90,80},{sw/2-91,3,182,18},{sw-52,1,50,50}};
  for(int i=0;i<3;i++){
   if(active(HIDE[i]))continue;
   int w=box[i][2],h=box[i][3];
   int[] p={box[i][0]+Math.round(mov[i][0]*sw),box[i][1]+Math.round(mov[i][1]*sh)};
   p[0]=ClickGui.range(p[0],0,Math.max(0,sw-w));p[1]=ClickGui.range(p[1],0,Math.max(0,sh-h));
   if(free&&over(p[0],p[1],w,h,mx,my)){moving=i;grabX=mx-p[0];grabY=my-p[1];free=false;}
   if(down&&moving==i){
    p[0]=ClickGui.range(mx-grabX,0,Math.max(0,sw-w));p[1]=ClickGui.range(my-grabY,0,Math.max(0,sh-h));
    Ui.snap("#"+i,p,w,h,sw,sh);
    mov[i][0]=(p[0]-box[i][0])/(float)sw;mov[i][1]=(p[1]-box[i][1])/(float)sh;
   }
   round(g,p[0],p[1],w,h,moving==i?0x60FFFFFF:0x30FFFFFF,6);
   g.text(mc().textRenderer.trimToWidth(tr(NAMES[i]),w-4),p[0]+3,p[1]+h/2-4,WHITE);
  }
  editRight=rclick&&!onPanel;
  items(g,mx,my,down,free);
  for(int i=0;i<3;i++)if(!active(HIDE[i]))Ui.box("#"+i,new int[]{ClickGui.range(box[i][0]+Math.round(mov[i][0]*sw),0,Math.max(0,sw-box[i][2])),ClickGui.range(box[i][1]+Math.round(mov[i][1]*sh),0,Math.max(0,sh-box[i][3]))},box[i][2],box[i][3]);
  Ui.guides(g,sw,sh);

  // some enquanto algo é arrastado, para não atrapalhar
  if(!busy){
   boolean c=click&&onPanel,d=down&&inPanel;
   round(g,px,py,234,92,0xF20A0A0D,10);
   if(pill(g,"Fundo",px+8,py+5,62,15,bg,mx,my,c))bg=!bg;
   for(int i=0;i<7;i++){int cx=px+80+i*15;
    if(i==bgColor)dot(g,cx-2,py+5,15,WHITE);dot(g,cx,py+7,11,0xFF000000|back(i));
    if(c&&over(cx,py+6,13,13,mx,my))bgColor=i;}
   bgAlpha=slider(g,"Opacidade",bgAlpha,10,100,px+8,py+26,mx,my,d);
   radius=slider(g,"Cantos",radius,0,6,px+8,py+41,mx,my,d);
   text=slider(g,"Texto",text,60,200,px+8,py+56,mx,my,d);
   if(pill(g,"Desfazer",px+8,py+72,106,15,false,mx,my,c)||key(341)&&hit(90)){undo();pending=null;}
   if(pill(g,"Restaurar",px+120,py+72,106,15,false,mx,my,c)){reset();rel.clear();pos.clear();size.clear();ink.clear();}
   g.text("Ponto: tamanho · botão direito: cor",sw/2-90,py-12,WHITE);
  }
  if(!down&&!rclick&&pending!=null){
   if(!pending.equals(snapshot())){history.push(pending);if(history.size()>50)history.removeLast();}
   pending=null;
  }
  if(pill(g,"Encaixe",sw/2-108,sh-30,70,18,Ui.snapping,mx,my,click))Ui.snapping=!Ui.snapping;
  if(pill(g,"Concluir",sw/2-32,sh-30,64,18,true,mx,my,click)){edit=false;history.clear();pending=null;moving=-1;}
 }
}
