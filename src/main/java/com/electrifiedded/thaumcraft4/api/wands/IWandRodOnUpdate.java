package com.electrifiedded.thaumcraft4.api.wands;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IWandRodOnUpdate {
    void onUpdate(ItemStack stack, EntityPlayer player);
}
