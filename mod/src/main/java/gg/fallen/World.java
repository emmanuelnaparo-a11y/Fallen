package gg.fallen;
import java.lang.reflect.Field;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Target Ring e HITBOX. Só aparece o que você já enxerga: nada atravessa parede */
final class World {
 /** estilo, espessura, cor */
 static final int[] ring={0,2,0};
 static int boxThick=2;
 interface Seg{void add(double x0,double y0,double z0,double x1,double y1,double z1);}

 static void line(Seg s,double[] a,double[] b){s.add(a[0],a[1],a[2],b[0],b[1],b[2]);}
 static void square(Seg s,double r,double y){
  s.add(-r,y,-r,r,y,-r);s.add(r,y,-r,r,y,r);s.add(r,y,r,-r,y,r);s.add(-r,y,r,-r,y,-r);
 }
 static void box(Seg s,double r,double h){
  square(s,r,0);square(s,r,h);
  for(int i=0;i<4;i++){double x=(i&1)==0?-r:r,z=(i&2)==0?-r:r;s.add(x,0,z,x,h,z);}
 }
 static void arc(Seg s,double r,double y,double start,double sweep,int n){
  for(int i=0;i<n;i++){double a=start+sweep*i/n,b=start+sweep*(i+1)/n;
   s.add(Math.cos(a)*r,y,Math.sin(a)*r,Math.cos(b)*r,y,Math.sin(b)*r);}
 }
 static void corners(Seg s,double r,double h){
  double e=r*.5,v=h*.14;
  for(int i=0;i<8;i++){double x=(i&1)==0?-r:r,y=(i&4)==0?0:h,z=(i&2)==0?-r:r;
   double[] p={x,y,z};
   line(s,p,new double[]{x-Math.signum(x)*e,y,z});
   line(s,p,new double[]{x,y,z-Math.signum(z)*e});
   line(s,p,new double[]{x,y==0?v:h-v,z});
  }
 }
 /** os estilos ficam em cima da hitbox, sem tapar o meio do alvo */
 static void shape(Seg s,double w,double h){
  double half=w/2,r=w*.72,t=Fallen.now()/1000.0,full=Math.PI*2;
  switch(ring[0]){
   case 1->{arc(s,r,.03,0,full,28);arc(s,r,h,0,full,28);}
   case 2->arc(s,r,h*(.5-.5*Math.cos(t*2.4)),0,full,28);
   case 3->corners(s,half,h);
   case 4->{for(int i=0;i<3;i++)arc(s,r,.03,t*2.2+i*full/3,full/5,7);}
   case 5->square(s,half,.03);
   default->arc(s,r,.03,0,full,28);
  }
 }
 static int color(float health){
  if(ring[2]==1)return Fallen.WHITE;
  if(ring[2]==2)return health>.5f?0xFF35D07F:health>.25f?0xFFFFC043:0xFFE5484D;
  return Fallen.COLORS[Fallen.color];
 }

 static void pixelLine(Fallen.Gfx g,float x0,float y0,float x1,float y1,int t,int c){
  float dx=x1-x0,dy=y1-y0;int len=Math.round((float)Math.hypot(dx,dy));
  if(len<1)len=1;
  g.seg(x0,y0,(float)Math.atan2(dy,dx),len+t/2,t,c);
 }

 static Field posField;
 /** a posição da câmera é o único campo Vec3d dela; assim não depende do nome em cada versão */
 static Vec3d cameraPos(Camera camera){
  try{
   if(posField==null)for(Field f:Camera.class.getDeclaredFields())
    if(f.getType()==Vec3d.class&&!java.lang.reflect.Modifier.isStatic(f.getModifiers())){f.setAccessible(true);posField=f;break;}
   return (Vec3d)posField.get(camera);
  }catch(Exception e){return null;}
 }

 static void draw(Fallen.Gfx g){
  MinecraftClient m=MinecraftClient.getInstance();
  boolean boxes=Fallen.active("HITBOX"),rings=Fallen.active("Target Ring")&&Emotes.target!=null;
  if(View.proj==null||m.world==null||(!boxes&&!rings))return;
  Camera camera=m.gameRenderer.getCamera();Vec3d cam=cameraPos(camera);if(cam==null)return;
  g.push(0,0,1f/(float)m.getWindow().getScaleFactor());
  if(boxes){
   int drawn=0;
   for(Entity e:m.world.getEntities()){
    // itens, orbes, quadros e suportes de armadura ficam de fora
    if(!(e instanceof net.minecraft.entity.LivingEntity)||e instanceof net.minecraft.entity.decoration.ArmorStandEntity)continue;
    if(e==m.player&&m.options.getPerspective().isFirstPerson())continue;
    if(!e.isAlive()||e.isInvisibleTo(m.player)||e.squaredDistanceTo(m.player)>32*32)continue;
    Vec3d base=base(e);
    box(world(g,m,camera,cam,base,e.getHeight(),boxThick,Fallen.WHITE),e.getWidth()/2,e.getHeight());
    if(++drawn>=32)break;
   }
  }
  if(rings){
   var e=Emotes.target;
   if(e.isAlive()&&!e.isInvisibleTo(m.player))
    shape(world(g,m,camera,cam,base(e),e.getHeight(),ring[1],color(e.getHealth()/Math.max(1,e.getMaxHealth()))),e.getWidth(),e.getHeight());
  }
  g.pop();
 }
 /** pés da entidade, com o movimento suavizado entre os ticks */
 static Vec3d base(Entity e){return e.getCameraPosVec(View.delta).add(0,e.getY()-e.getEyeY(),0);}

 static Seg world(Fallen.Gfx g,MinecraftClient m,Camera camera,Vec3d cam,Vec3d base,double height,int thick,int color){
  double yaw=Math.toRadians(camera.getYaw()),pitch=Math.toRadians(camera.getPitch());
  double sy=Math.sin(yaw),cy=Math.cos(yaw),sp=Math.sin(pitch),cp=Math.cos(pitch);
  int sw=m.getWindow().getFramebufferWidth(),sh=m.getWindow().getFramebufferHeight();
  return (x0,y0,z0,x1,y1,z1)->{
   int n=Math.max(1,(int)Math.ceil(Math.sqrt((x1-x0)*(x1-x0)+(y1-y0)*(y1-y0)+(z1-z0)*(z1-z0))/.5));
   for(int i=0;i<n;i++){
    double a=(double)i/n,b=(double)(i+1)/n,mid=(a+b)/2;
    float[][] p=new float[2][];
    for(int k=0;k<2;k++){double t=k==0?a:b;
     double dx=base.x+x0+(x1-x0)*t-cam.x,dy=base.y+y0+(y1-y0)*t-cam.y,dz=base.z+z0+(z1-z0)*t-cam.z;
     double ex=-cy*dx-sy*dz,ey=-sy*sp*dx+cp*dy+cy*sp*dz,fwd=-sy*cp*dx-sp*dy+cy*cp*dz;
     p[k]=View.clip((float)ex,(float)ey,(float)-fwd);}
    // corta o que passa para trás da câmera
    float near=.05f;
    if(p[0][3]<near&&p[1][3]<near)continue;
    for(int k=0;k<2;k++)if(p[k][3]<near){float[] o=p[1-k];float f=(near-p[k][3])/(o[3]-p[k][3]);
     float[] c=new float[4];for(int j=0;j<4;j++)c[j]=p[k][j]+(o[j]-p[k][j])*f;p[k]=c;}
    float ax=(p[0][0]/p[0][3]+1)*sw/2,ay=(1-p[0][1]/p[0][3])*sh/2,bx=(p[1][0]/p[1][3]+1)*sw/2,by=(1-p[1][1]/p[1][3])*sh/2;
    if(Math.max(ax,bx)<0||Math.min(ax,bx)>sw||Math.max(ay,by)<0||Math.min(ay,by)>sh)continue;
    // bloco na frente = não desenha
    double px=x0+(x1-x0)*mid,py=y0+(y1-y0)*mid,pz=z0+(z1-z0)*mid;
    Vec3d point=new Vec3d(base.x+px*.98,base.y+Math.max(.03,Math.min(py,height-.02)),base.z+pz*.98);
    if(m.world.raycast(new RaycastContext(cam,point,RaycastContext.ShapeType.VISUAL,RaycastContext.FluidHandling.NONE,m.player)).getType()!=HitResult.Type.MISS)continue;
    pixelLine(g,ax,ay,bx,by,thick,color);
   }
  };
 }
 /** desenho de exemplo dentro da janela de ajustes */
 static void preview(Fallen.Gfx g,int x,int y,boolean hitbox){
  float k=(float)MinecraftClient.getInstance().getWindow().getScaleFactor();
  int t=hitbox?boxThick:ring[1],c=hitbox?Fallen.WHITE:color(1);
  double cs=Math.cos(.6),sn=Math.sin(.6),size=44;
  g.push(0,0,1f/k);
  Seg flat=(x0,y0,z0,x1,y1,z1)->pixelLine(g,
   (float)(x+(x0*cs-z0*sn)*size)*k,(float)(y-y0*size+(x0*sn+z0*cs)*size*.4)*k,
   (float)(x+(x1*cs-z1*sn)*size)*k,(float)(y-y1*size+(x1*sn+z1*cs)*size*.4)*k,t,c);
  if(hitbox)box(flat,.3,1.8);
  else{
   // contorno apagado só para mostrar onde fica o alvo
   box((x0,y0,z0,x1,y1,z1)->pixelLine(g,
    (float)(x+(x0*cs-z0*sn)*size)*k,(float)(y-y0*size+(x0*sn+z0*cs)*size*.4)*k,
    (float)(x+(x1*cs-z1*sn)*size)*k,(float)(y-y1*size+(x1*sn+z1*cs)*size*.4)*k,1,0x40FFFFFF),.3,1.8);
   shape(flat,.6,1.8);
  }
  g.pop();
 }
}
