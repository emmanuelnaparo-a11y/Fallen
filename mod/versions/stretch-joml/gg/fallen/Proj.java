package gg.fallen;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** matemática de matriz da 1.19.3 em diante */
public final class Proj {
 /** cada coluna é a matriz aplicada a um eixo */
 public static float[][] columns(Matrix4f m){
  float[][] c=new float[4][];
  for(int i=0;i<4;i++){Vector4f v=new Vector4f(i==0?1:0,i==1?1:0,i==2?1:0,i==3?1:0).mul(m);c[i]=new float[]{v.x,v.y,v.z,v.w};}
  return c;
 }
 public static float[][] top(MatrixStack s){return columns(s.peek().getPositionMatrix());}
 static void rotate(MatrixStack s,float x,float y,float z){var a=net.minecraft.util.math.RotationAxis.POSITIVE_X;s.multiply(a.rotationDegrees(x));s.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(y));s.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(z));}
 static void rot(MatrixStack s,float a){s.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation(a));}
}
