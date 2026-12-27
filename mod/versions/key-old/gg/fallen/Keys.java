package gg.fallen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
final class Keys {
 static KeyBinding emote,freelook;
 /** aparece em Opções > Controles, onde a tecla G pode ser trocada */
 static void register(){emote=KeyBindingHelper.registerKeyBinding(new KeyBinding("Fallen Emotes",InputUtil.Type.KEYSYM,org.lwjgl.glfw.GLFW.GLFW_KEY_G,"Fallen"));
  freelook=KeyBindingHelper.registerKeyBinding(new KeyBinding("Fallen Freelook",InputUtil.Type.KEYSYM,org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT,"Fallen"));}
}
