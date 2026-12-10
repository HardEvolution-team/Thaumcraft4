package com.electrifiedded.thaumcraft4.mixin;

import com.electrifiedded.thaumcraft4.items.ItemThaumometer;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The Thaumometer draws both arms itself: hide the empty main-hand arm when it sits in the off hand. */
@Mixin(ItemRenderer.class)
public class ItemRendererThaumometerMixin {
    @Inject(method = "renderItemInFirstPerson(Lnet/minecraft/client/entity/AbstractClientPlayer;FFLnet/minecraft/util/EnumHand;FLnet/minecraft/item/ItemStack;F)V",
            at = @At("HEAD"), cancellable = true)
    private void tc4$noThirdArm(AbstractClientPlayer player, float pt, float pitch, EnumHand hand, float swing,
                                ItemStack stack, float equip, CallbackInfo ci) {
        if (hand == EnumHand.MAIN_HAND && stack.isEmpty() && player.getHeldItemOffhand().getItem() instanceof ItemThaumometer) ci.cancel();
    }
}
