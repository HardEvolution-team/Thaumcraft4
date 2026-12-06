package com.electrifiedded.thaumcraft4.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** TC4 IWarpingGear: equipped items that add temporary warp pressure to the warp-event roll. */
public interface IWarpingGear {
    int getWarp(ItemStack stack, EntityPlayer player);
}
