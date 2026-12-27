package gg.fallen;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import static org.lwjgl.opengl.GL33C.*;

/** filtro de cor sobre o quadro pronto. OpenGL direto para funcionar em todas as versões;
 *  todo estado alterado volta ao que era, porque o jogo guarda uma cópia dele */
public final class Saturation {
 static int sat=130,contrast=100;
 static int program,vao,texture,width,height,uSat,uContrast;static boolean broken;
 static final String VERT="#version 150\nout vec2 uv;void main(){uv=vec2((gl_VertexID<<1)&2,gl_VertexID&2);gl_Position=vec4(uv*2.0-1.0,0.0,1.0);}";
 static final String FRAG="#version 150\nuniform sampler2D img;uniform float sat;uniform float con;in vec2 uv;out vec4 color;void main(){vec3 c=texture(img,uv).rgb;c=mix(vec3(dot(c,vec3(0.2126,0.7152,0.0722))),c,sat);color=vec4(clamp((c-0.5)*con+0.5,0.0,1.0),1.0);}";

 public static void apply(){
  if(broken||!Fallen.active("Color Saturation")||sat==100&&contrast==100)return;
  var mc=MinecraftClient.getInstance();if(mc==null||mc.world==null)return;
  int[] w=new int[1],h=new int[1];GLFW.glfwGetFramebufferSize(GLFW.glfwGetCurrentContext(),w,h);
  if(w[0]<1||h[0]<1)return;
  int oldProgram=glGetInteger(GL_CURRENT_PROGRAM),oldVao=glGetInteger(GL_VERTEX_ARRAY_BINDING),oldActive=glGetInteger(GL_ACTIVE_TEXTURE);
  int oldRead=glGetInteger(GL_READ_FRAMEBUFFER_BINDING),oldDraw=glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING),oldUnpack=glGetInteger(GL_PIXEL_UNPACK_BUFFER_BINDING);
  glActiveTexture(GL_TEXTURE0);
  int oldTexture=glGetInteger(GL_TEXTURE_BINDING_2D),oldSampler=glGetInteger(GL_SAMPLER_BINDING);
  int[] view=new int[4],mask=new int[4],polygon=new int[2];glGetIntegerv(GL_VIEWPORT,view);glGetIntegerv(GL_COLOR_WRITEMASK,mask);glGetIntegerv(GL_POLYGON_MODE,polygon);
  int[] caps={GL_BLEND,GL_DEPTH_TEST,GL_CULL_FACE,GL_SCISSOR_TEST,GL_STENCIL_TEST,GL_COLOR_LOGIC_OP,GL_FRAMEBUFFER_SRGB};boolean[] was=new boolean[caps.length];
  for(int i=0;i<caps.length;i++){was[i]=glIsEnabled(caps[i]);glDisable(caps[i]);}
  try{
   if(program==0)build();
   glBindFramebuffer(GL_FRAMEBUFFER,0);glBindBuffer(GL_PIXEL_UNPACK_BUFFER,0);glBindSampler(0,0);
   glBindTexture(GL_TEXTURE_2D,texture);
   if(w[0]!=width||h[0]!=height){width=w[0];height=h[0];glTexImage2D(GL_TEXTURE_2D,0,GL_RGB8,width,height,0,GL_RGB,GL_UNSIGNED_BYTE,0L);}
   glCopyTexSubImage2D(GL_TEXTURE_2D,0,0,0,0,0,width,height);
   glViewport(0,0,width,height);glColorMask(true,true,true,true);glPolygonMode(GL_FRONT_AND_BACK,GL_FILL);
   glUseProgram(program);glUniform1f(uSat,sat/100f);glUniform1f(uContrast,contrast/100f);
   glBindVertexArray(vao);glDrawArrays(GL_TRIANGLES,0,3);
  }catch(Exception e){broken=true;e.printStackTrace();}
  finally{
   glUseProgram(oldProgram);glBindVertexArray(oldVao);
   glBindTexture(GL_TEXTURE_2D,oldTexture);glBindSampler(0,oldSampler);glActiveTexture(oldActive);
   glBindBuffer(GL_PIXEL_UNPACK_BUFFER,oldUnpack);
   glBindFramebuffer(GL_READ_FRAMEBUFFER,oldRead);glBindFramebuffer(GL_DRAW_FRAMEBUFFER,oldDraw);
   glViewport(view[0],view[1],view[2],view[3]);glColorMask(mask[0]!=0,mask[1]!=0,mask[2]!=0,mask[3]!=0);glPolygonMode(GL_FRONT_AND_BACK,polygon[0]);
   for(int i=0;i<caps.length;i++)if(was[i])glEnable(caps[i]);
  }
 }
 static int shader(int type,String source){
  int s=glCreateShader(type);glShaderSource(s,source);glCompileShader(s);
  if(glGetShaderi(s,GL_COMPILE_STATUS)==0)throw new IllegalStateException(glGetShaderInfoLog(s));
  return s;
 }
 static void build(){
  int p=glCreateProgram(),a=shader(GL_VERTEX_SHADER,VERT),b=shader(GL_FRAGMENT_SHADER,FRAG);
  glAttachShader(p,a);glAttachShader(p,b);glLinkProgram(p);glDeleteShader(a);glDeleteShader(b);
  if(glGetProgrami(p,GL_LINK_STATUS)==0)throw new IllegalStateException(glGetProgramInfoLog(p));
  uSat=glGetUniformLocation(p,"sat");uContrast=glGetUniformLocation(p,"con");
  int old=glGetInteger(GL_CURRENT_PROGRAM);glUseProgram(p);glUniform1i(glGetUniformLocation(p,"img"),0);glUseProgram(old);
  vao=glGenVertexArrays();texture=glGenTextures();width=height=0;
  int bound=glGetInteger(GL_TEXTURE_BINDING_2D);glBindTexture(GL_TEXTURE_2D,texture);
  glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
  glBindTexture(GL_TEXTURE_2D,bound);program=p;
 }
}
