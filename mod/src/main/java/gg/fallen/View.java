package gg.fallen;

/** guarda as matrizes que o jogo usou no mundo neste quadro, para as linhas caírem no lugar exato */
public final class View {
 static float[][] proj,stack;static float delta=1;static boolean hasDelta;
 public static void projection(float[][] m){if(proj==null)proj=m;}
 public static void delta(float d){if(!hasDelta){delta=d;hasDelta=true;}}
 /** tremida de dano e balanço da câmera; só vale o primeiro quadro do mundo (a mão vem depois) */
 public static void tilt(float[][] m){if(stack==null)stack=m;}
 static boolean bobbed;
 public static void bob(float[][] m){if(!bobbed){stack=m;bobbed=true;}}
 static void reset(){proj=null;stack=null;bobbed=false;hasDelta=false;}
 static float[] mul(float[][] m,float x,float y,float z,float w){
  float[] r=new float[4];for(int i=0;i<4;i++)r[i]=m[0][i]*x+m[1][i]*y+m[2][i]*z+m[3][i]*w;return r;
 }
 /** ponto relativo à câmera (já girado) para coordenadas de tela antes da divisão */
 static float[] clip(float x,float y,float z){
  if(stack==null)return mul(proj,x,y,z,1);
  float[] a=mul(stack,x,y,z,1);
  // até a 1.20.4 a pilha já traz a projeção; depois ela vem separada
  return Math.abs(stack[3][3]-1)<.5f?mul(proj,a[0],a[1],a[2],a[3]):a;
 }
}
