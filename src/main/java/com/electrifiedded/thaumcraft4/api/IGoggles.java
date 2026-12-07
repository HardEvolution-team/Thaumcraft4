package com.electrifiedded.thaumcraft4.api;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/** TC4 IGoggles: worn item that shows in-game aspect popups. */
public interface IGoggles {
    boolean showIngamePopups(ItemStack stack, EntityLivingBase wearer);
}
