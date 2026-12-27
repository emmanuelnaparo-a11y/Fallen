package gg.fallen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

/** emotes (só o seu jogo mostra) e alvo do PvP */
public final class Emotes {
 static final String[][] NAMES={{"Acenar","Wave","Saludar"},{"Palmas","Clap","Aplaudir"},{"Dab","Dab","Dab"},{"Vitória","Victory","Victoria"},
  {"Dança","Dance","Baile"},{"Flexionar","Flex","Flexionar"},{"Continência","Salute","Saludo"},{"Zumbi","Zombie","Zombi"},
  {"Helicóptero","Helicopter","Helicóptero"},{"Facepalm","Facepalm","Facepalm"},{"Voar","Fly","Volar"},{"Guitarra","Air guitar","Guitarra"},
  {"Balanço","Sway dance","Vaivén"},{"Electro Shuffle","Electro Shuffle","Electro Shuffle"},{"Samba do Zé","Zé samba","Samba do Zé"},{"Terno","Suit up","Traje"},
  {"Moeda","Coin toss","Moneda"},{"Dinheiro","Count cash","Contar dinero"},{"Encarar","Stare down","Mirada"},{"Fumar","Smoke","Fumar"},{"Dom Fallen","Dom Fallen","Dom Fallen"},{"Bandeira de guerra","War flag","Bandera de guerra"},{"Rajada","Burst fire","Ráfaga"},{"Sentinela","Sentinel","Centinela"}};
 /** deixa continuar o emote andando: as pernas voltam a ser as do jogo */
 static boolean walk=true;
 /** as 8 posições da roda (tecla G), no sentido do relógio a partir do topo; -1 = vazia */
 static final int[] wheel={0,1,2,3,4,5,6,7};
 static void resetWheel(){for(int i=0;i<8;i++)wheel[i]=i;}
 static int slotOf(int e){for(int i=0;i<8;i++)if(wheel[i]==e)return i;return -1;}
 static void put(int slot,int e){int old=slotOf(e);if(old>=0)wheel[old]=-1;wheel[slot]=e;}
 static String wheelText(){StringBuilder b=new StringBuilder();for(int e:wheel)b.append(b.length()>0?",":"").append(e);return b.toString();}
 static void readWheel(String s){String[] a=s.split(",");for(int i=0;i<8&&i<a.length;i++){int e=Integer.parseInt(a[i]);wheel[i]=e>=0&&e<NAMES.length?e:-1;}}
 static int current=-1;static long start;static Perspective before;
 static void play(int i){var m=MinecraftClient.getInstance();if(m.player==null)return;if(current<0)before=m.options.getPerspective();
  // parte de onde o corpo está (parado ou no emote anterior) e entra suave no novo
  float[] now=blended();from=now!=null?now:new float[15];current=i;start=Fallen.now();yawNow=yawBefore=m.player.bodyYaw;m.options.setPerspective(Perspective.THIRD_PERSON_FRONT);}
 static void stop(){if(current<0)return;current=-1;MinecraftClient.getInstance().options.setPerspective(before);}
 /** cabeça(x,y,z) braço direito(x,y,z) braço esquerdo(x,y,z) perna direita(x,z) perna esquerda(x,z) tronco(giro,inclinação); NaN = pernas do jogo */
 public static float[] pose(){
  float[] p=blended();if(p==null)return null;
  if(walk&&Fallen.speed>.6){for(int i=9;i<15;i++)p[i]=Float.NaN;}
  return p;
 }
 static float[] from=new float[15];
 static float[] blended(){
  if(current<0)return null;
  float t=(Fallen.now()-start)/1000f,k=ramp(t,0,.35f);
  float[] p=java.util.Arrays.copyOf(frame(current,t),15);
  if(k<1)for(int i=0;i<15;i++)p[i]=from[i]+(p[i]-from[i])*k;
  return p;
 }
 /** pernas do jogo neste quadro (frente/lado direita, frente/lado esquerda), para a calça acompanhar o passo */
 static final float[] legs=new float[4];
 public static void legs(float a,float b,float c,float d){legs[0]=a;legs[1]=b;legs[2]=c;legs[3]=d;}
 static boolean posed,warned;
 public static void posed(){posed=true;}
 /** com capa do client vestida, a capa oficial do meu boneco some (senão ficam duas) */
 public static boolean hideCape(Object who){
  return who==MinecraftClient.getInstance().player&&Cosmetics.worn.stream().anyMatch(q->"capa".equals(Closet.category(q))||q.equals("cape"));
 }
 /** o boneco sendo desenhado sou eu? vale a posição do tick ou a suavizada, para não perder em queda ou voo */
 public static boolean mine(double x,double y,double z){
  var m=MinecraftClient.getInstance();if(m.player==null)return false;
  var b=World.base(m.player);double dx=b.x-x,dy=b.y-y,dz=b.z-z;
  boolean me=m.player.squaredDistanceTo(x,y,z)<.6||dx*dx+dy*dy+dz*dz<.6;
  if(me)posed=true;return me;
 }
 /** 0 -> 1 suave entre os instantes a e b */
 /** rajada: {arma levantada, disparando, varredura} */
 static float[] burst(float t){
  float u=t%6,m=ramp(u,0,.8f)-ramp(u,4.7f,5.5f),fire=u>1&&u<4.5f&&(u-1)%1.2f<.75f&&(int)(u*16)%2==0?1:0;
  return new float[]{m,fire,(float)Math.sin((u-1)*1.8f)*.45f*(ramp(u,1,1.5f)-ramp(u,4,4.7f))};
 }
 /** sentinela: {mirando, disparando} */
 static float[] guard(float t){
  float u=t%7,m=ramp(u,2,2.8f)-ramp(u,5.6f,6.4f);
  return new float[]{m,u>3&&u<5.4f&&(u-3)%.8f<.45f&&(int)(u*16)%2==0?1:0};
 }
 static float ramp(float t,float a,float b){float k=Math.max(0,Math.min(1,(t-a)/(b-a)));return k*k*(3-2*k);}
 static float[] frame(int i,float t){
  float s=(float)Math.sin(t*8),c=(float)Math.cos(t*8),a=Math.abs(s);
  float b=(float)Math.sin(t*4),q=(float)Math.sin(t*12),h=(float)Math.sin(t*14);
  return switch(i){
   case 0->new float[]{0,0,.1f,-.1f,0,2.5f+s*.4f, 0,0,-.05f, 0,0,0,0};
   case 1->new float[]{.1f,0,0,-1.3f,-.45f+a*.4f,0, -1.3f,.45f-a*.4f,0, 0,0,0,0};
   case 2->new float[]{.6f,.5f+b*.1f,0, -1.6f+b*.25f,-.9f,0, -.3f+b*.2f,0,-2.0f+b*.3f, 0,0,0,0, b*.15f,0};
   case 3->new float[]{-.3f,0,0,0,0,2.6f+s*.2f, 0,0,-2.6f-s*.2f, 0,.1f,0,-.1f};
   case 4->new float[]{0,s*.4f,s*.2f,-1f+s,0,.5f, -1f-s,0,-.5f, s*.5f,.1f,-s*.5f,-.1f};
   case 5->new float[]{0,s*.3f,0,0,0,1.6f+a*.3f, 0,0,-1.6f-a*.3f, 0,.15f,0,-.15f};
   case 6->new float[]{0,b*.2f,0, -2.3f+b*.25f,-.7f+b*.15f,0, b*.45f,0,-.15f, 0,0,0,0, b*.12f,0};
   case 7->new float[]{.2f,0,s*.15f,-1.55f+s*.1f,0,0, -1.55f-s*.1f,0,0, s*.3f,0,-s*.3f,0};
   case 8->new float[]{0,t*9%6.283f-3.14f,0, b*.35f,0,1.57f+b*.55f, -b*.35f,0,-1.57f+b*.55f, c*.2f,0,-c*.2f,0};
   case 9->new float[]{.5f,b*.12f,0, -2.0f+b*.2f,-.55f,0, b*.5f,0,-.2f, 0,0,0,0, b*.1f,0};
   case 10->new float[]{-.4f,0,0,.3f,0,1.6f+s*.7f, .3f,0,-1.6f-s*.7f, .3f,0,.3f,0};
   case 11->new float[]{.25f+a*.2f,0,0,-.6f+s*.5f,-.4f,0, -1.2f,.6f,0, -.2f,.2f,0,-.2f};
   case 12->new float[]{0,0,b*.25f, -.2f+s*.3f,0,1.4f+b*.7f, -.2f-s*.3f,0,-1.4f+b*.7f, Math.max(0,b)*-.8f,.25f, Math.max(0,-b)*-.8f,-.25f, 0,b*.18f};
   case 13->{float up=ramp((float)Math.sin(t*3),-.3f,.3f);yield new float[]{.15f,b*.2f,0, -1.3f-up*1.3f,-.7f+q*.25f,0, -1.3f-up*1.3f,.7f+q*.25f,0, q*.8f,.12f, -q*.8f,-.12f, b*.35f,0};}
   case 14->new float[]{.05f,0,b*.15f, -.9f+h*.15f,0,1.1f, -2.75f,.45f,0, h*.45f,.04f, -h*.45f,-.04f, (float)Math.sin(t*7)*.28f,(float)Math.sin(t*7)*.08f};
   case 15->{float u=t%4,hat=ramp(u,1.8f,2.3f)-ramp(u,3.3f,3.9f),tug=(float)Math.sin(t*9)*.08f*(1-hat);yield new float[]{.2f*hat,0,0, -.95f-1.85f*hat+tug,-.65f+.2f*hat,0, -.95f+tug,.65f,0, 0,.08f, 0,-.08f, 0,0};}
   case 16->{float u=t%2,fly=u<1.2f?(float)Math.sin(u/1.2f*Math.PI):0,flick=ramp(u,0,.12f)-ramp(u,.2f,.5f);yield new float[]{-.55f*fly,-.2f,0, -.9f-.5f*flick,-.25f,0, .15f,0,-.15f, 0,.05f, 0,-.05f, 0,0};}
   case 17->new float[]{.45f,0,0, -1.05f+Math.max(0,q)*.2f,-.55f-Math.max(0,q)*.25f,0, -1.0f,.55f,0, 0,.08f, 0,-.08f, 0,0};
   case 18->new float[]{.18f,(float)Math.sin(t*1.2)*.12f,0, -.85f+b*.25f,-.85f,0, -.75f-b*.25f,.85f,0, 0,.15f, 0,-.15f, b*.12f,b*.06f};
   case 20->{float u=t%8,spin=ramp(u,2.4f,2.8f)-ramp(u,5,5.4f),hat=ramp(u,5.6f,6.2f)-ramp(u,7,7.6f);
    float[] rest={-.08f,(float)Math.sin(t*1.3f)*.15f,0, -.55f,.05f,.18f, .05f,0,-.12f, -.04f,.12f, .04f,-.12f, 0,0},
     turn={-.15f,-.25f,0, -1.35f,-.15f,.35f, -.2f,0,-.55f, -.18f,.14f, .14f,-.14f, -.15f,0};
    float[] r=new float[15];for(int k=0;k<15;k++)r[k]=rest[k]+(turn[k]-rest[k])*spin;
    r[6]+=(-2.75f-r[6])*hat;r[7]+=(.45f-r[7])*hat;r[8]*=1-hat;r[0]+=.22f*hat;yield r;}
   case 21->{float u=t%7,plant=ramp(u,3,3.5f)-ramp(u,6.4f,7),w=(float)Math.sin(t*3.4f);
    float[] wave={-.15f,w*.25f,0, -2.1f,-.35f+w*.45f,0, -1.8f,.35f+w*.45f,0, -.1f,.14f, .1f,-.14f, w*.25f,0},stand={-.1f,0,0, -1.0f,.35f,0, -1.55f,-.1f,-.1f, -.05f,.14f, .05f,-.14f, 0,0};
    float[] r=new float[15];for(int k=0;k<15;k++)r[k]=wave[k]+(stand[k]-wave[k])*plant;yield r;}
   case 22->{float[] f=burst(t);float m=f[0],kick=f[1]*.09f,w=f[2];
    yield new float[]{.06f*m-kick*.5f,w,0, -.35f-.9f*m-kick,-.08f+w,0, -.45f-.9f*m-kick,.55f+w,0, -.22f,.16f, .2f,-.16f, 0,0};}
   case 23->{float[] g=guard(t);float m=g[0],kick=g[1]*.1f;
    yield new float[]{.05f*m-kick*.4f,(float)Math.sin(t*1.1f)*.35f*(1-m),.14f*m, -1f-.45f*m-kick,-.05f*m,0, -1.55f*m-kick*m,.6f*m,-.25f*(1-m), -.25f,.1f, .2f,-.1f, 0,0};}
   default->{float u=t%5,m=ramp(u,0,.8f)-ramp(u,2,2.8f);yield new float[]{-.25f*(ramp(u,2.4f,3)-ramp(u,4,4.8f)),0,0, -.25f-1.55f*m,-.5f*m,0, .05f,0,-.08f, 0,.05f, 0,-.05f, 0,0};}
  };
 }
 static float yawNow,yawBefore;
 static float yaw(float delta){float d=((yawNow-yawBefore)%360+540)%360-180;return yawBefore+d*delta;}
 static LivingEntity target;static long seen;
 static void tick(){
  var m=MinecraftClient.getInstance();var p=m.player;if(p==null){stop();target=null;return;}
  if(current>=0&&(!walk&&(Fallen.speed>.6||Math.abs(Fallen.vspeed)>2)||m.options.attackKey.isPressed()||m.options.sneakKey.isPressed()))stop();
  yawBefore=yawNow;yawNow=p.bodyYaw;
  if(current>=0&&!posed&&!warned&&Fallen.now()-start>1500){warned=true;System.out.println("[Fallen] emote tocando, mas a pose nao chegou no boneco (EmoteMixin nao aplicou)");}
  if(m.crosshairTarget instanceof EntityHitResult h&&h.getEntity() instanceof LivingEntity e){target=e;seen=Fallen.now();}
  if(target!=null&&(!target.isAlive()||Fallen.now()-seen>3000||p.distanceTo(target)>24))target=null;
 }
}
