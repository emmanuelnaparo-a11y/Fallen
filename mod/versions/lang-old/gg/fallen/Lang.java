package gg.fallen;
import net.minecraft.client.MinecraftClient;
final class Lang { static void set(MinecraftClient m,String code){m.getLanguageManager().setLanguage(m.getLanguageManager().getLanguage(code));} }
