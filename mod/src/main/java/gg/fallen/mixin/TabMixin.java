package gg.fallen.mixin;
import gg.fallen.Fallen;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** simbolo do Fallen (buraco negro) antes do nome na lista do TAB */
@Mixin(PlayerListHud.class)
public abstract class TabMixin {
 @Inject(method="getPlayerName",at=@At("RETURN"),cancellable=true)
 private void fallen$tag(PlayerListEntry e,CallbackInfoReturnable<Text> r){
  if(Fallen.tagged(e))r.setReturnValue(Text.literal("\uE000 ").append(r.getReturnValue()));
 }
}
