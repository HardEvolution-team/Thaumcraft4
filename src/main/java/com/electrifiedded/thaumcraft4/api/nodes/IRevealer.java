package com.electrifiedded.thaumcraft4.api.nodes;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/** Head armour that shows aura nodes (Goggles of Revealing). */
public interface IRevealer {
    boolean showNodes(ItemStack stack, EntityLivingBase wearer);
}
