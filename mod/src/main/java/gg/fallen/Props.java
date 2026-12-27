package gg.fallen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** desenha os acessórios do emote por cima do jogo, sem código diferente por versão */
final class Props {
 static void draw(Fallen.Gfx g){
  MinecraftClient m=MinecraftClient.getInstance();
  others(g,m);
  float[] p=Emotes.pose();
  if(p==null||View.proj==null||m.world==null||m.player==null||m.options.getPerspective().isFirstPerson()||m.player.isInvisible())return;
  // andando: usa as pernas que o jogo acabou de animar, senão a calça e o sapato sumiam
  if(Float.isNaN(p[9])){float[] l=Emotes.legs;p[9]=l[0];p[10]=l[1];p[11]=l[2];p[12]=l[3];p[13]=p[14]=0;}
  var all=Shapes.build(Emotes.current,(Fallen.now()-Emotes.start)/1000f,p);if(all.isEmpty())return;
  render(g,m.player,Emotes.yaw(View.delta),all,Shapes.body(p));
 }
 /** acessórios dos emotes de quem está por perto (no máximo 6, para não pesar) */
 private static void others(Fallen.Gfx g,MinecraftClient m){
  if(View.proj==null||m.world==null||m.player==null)return;
  int shown=0;
  for(var o:m.world.getPlayers()){
   if(shown>=6)return;
   if(o.isInvisible()||m.player.distanceTo(o)>32)continue;
   float[] p=Sala.pose(o);if(p==null||Float.isNaN(p[9]))continue;
   int[] flagPic=(o==m.player)?Shapes.picture:Online.flagPic(o.getUuidAsString().replace("-",""));
   var all=Shapes.build(Sala.emote(o),Sala.time(o),p,flagPic);if(all.isEmpty())continue;
   render(g,o,o.bodyYaw,all,Shapes.body(p));shown++;
  }
 }
 /** faces no espaço do modelo de um jogador -> tela */
 static void render(Fallen.Gfx g,net.minecraft.entity.player.PlayerEntity who,float bodyYaw,java.util.List<Shapes.Face> all,Shapes.Box[] body){
  MinecraftClient m=MinecraftClient.getInstance();
  if(View.proj==null||all.isEmpty())return;
  var camera=m.gameRenderer.getCamera();Vec3d cam=World.cameraPos(camera);if(cam==null)return;
  Vec3d base=World.base(who);
  // parede entre a câmera e o jogador = não desenha
  if(m.world.raycast(new RaycastContext(cam,base.add(0,1.2,0),RaycastContext.ShapeType.VISUAL,RaycastContext.FluidHandling.NONE,m.player)).getType()!=HitResult.Type.MISS)return;
  // modelo -> mundo: mesma escala (0,9375), altura e giro do corpo que o jogo usa
  double a=Math.toRadians(180-bodyYaw),ca=Math.cos(a),sa=Math.sin(a),k=.9375/16,up=1.501*.9375;
  double ex=cam.x-base.x,ey=cam.y-base.y,ez=cam.z-base.z;
  float[] eye=Shapes.v((float)(-(ex*ca-ez*sa)/k),(float)((up-ey)/k),(float)((ex*sa+ez*ca)/k));
  double yaw=Math.toRadians(camera.getYaw()),pitch=Math.toRadians(camera.getPitch());
  double sy=Math.sin(yaw),cy=Math.cos(yaw),sp=Math.sin(pitch),cp=Math.cos(pitch);
  int sw=m.getWindow().getFramebufferWidth(),sh=m.getWindow().getFramebufferHeight();
  g.push(0,0,1f/(float)m.getWindow().getScaleFactor());
  faces:for(var f:Shapes.visible(all,body,eye)){
   float[][] q=new float[f.p.length][];
   for(int i=0;i<q.length;i++){
    double x=-f.p[i][0]*k,y=up-f.p[i][1]*k,z=f.p[i][2]*k;
    double dx=x*ca+z*sa+ex*-1,dy=y-ey,dz=-x*sa+z*ca-ez;
    double vx=-cy*dx-sy*dz,vy=-sy*sp*dx+cp*dy+cy*sp*dz,fwd=-sy*cp*dx-sp*dy+cy*cp*dz;
    float[] c=View.clip((float)vx,(float)vy,(float)-fwd);
    if(c[3]<.05f)continue faces;
    q[i]=new float[]{(c[0]/c[3]+1)*sw/2,(1-c[1]/c[3])*sh/2};
   }
   Shapes.fill(q,2,sw,sh,(x0,x1,y,h)->g.rect(x0,y,x1-x0,h,f.color));
  }
  g.pop();
 }
}
