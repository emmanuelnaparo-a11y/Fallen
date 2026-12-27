package gg.fallen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vector4f;

/** matemática de matriz da 1.19.2 */
public final class Proj {
 public static float[][] columns(Matrix4f m){
  float[][] c=new float[4][];
  for(int i=0;i<4;i++){Vector4f v=new Vector4f(i==0?1:0,i==1?1:0,i==2?1:0,i==3?1:0);v.transform(m);c[i]=new float[]{v.getX(),v.getY(),v.getZ(),v.getW()};}
  return c;
 }
 public static float[][] top(MatrixStack s){return columns(s.peek().getPositionMatrix());}
 static void rotate(MatrixStack s,float x,float y,float z){s.multiply(net.minecraft.util.math.Vec3f.POSITIVE_X.getDegreesQuaternion(x));s.multiply(net.minecraft.util.math.Vec3f.POSITIVE_Y.getDegreesQuaternion(y));s.multiply(net.minecraft.util.math.Vec3f.POSITIVE_Z.getDegreesQuaternion(z));}
 static void rot(MatrixStack s,float a){s.multiply(net.minecraft.util.math.Vec3f.POSITIVE_Z.getRadialQuaternion(a));}
}
