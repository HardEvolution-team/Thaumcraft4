package com.electrifiedded.thaumcraft4.api;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** TC4 IVisDiscountGear: armour/bauble giving a vis discount in percent. */
public interface IVisDiscountGear {
    int getVisDiscount(ItemStack stack, EntityPlayer player, Aspect aspect);
}
