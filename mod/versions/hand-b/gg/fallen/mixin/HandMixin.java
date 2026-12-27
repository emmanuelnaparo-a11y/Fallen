package gg.fallen.mixin;
import gg.fallen.Viewmodel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HandMixin {
 @Inject(method="renderFirstPersonItem",at=@At("HEAD"))
 private void fallen$before(AbstractClientPlayerEntity player,float tickDelta,float pitch,Hand hand,float swing,ItemStack item,float equip,MatrixStack m,OrderedRenderCommandQueue out,int light,CallbackInfo info){Viewmodel.push(m,player,hand,item);}
 @Inject(method="renderFirstPersonItem",at=@At("RETURN"))
 private void fallen$after(AbstractClientPlayerEntity player,float tickDelta,float pitch,Hand hand,float swing,ItemStack item,float equip,MatrixStack m,OrderedRenderCommandQueue out,int light,CallbackInfo info){m.pop();}
}
