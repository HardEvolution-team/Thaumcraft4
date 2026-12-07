package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/** TC4 ItemGirdleHover (Girdle of Featherfall): slowly cancels fall distance. */
public class ItemGirdleHover extends TC4Bauble {
    public ItemGirdleHover() { super(new int[]{0}, "hovergirdle"); }
    @Override public BaubleType getBaubleType(ItemStack s) { return BaubleType.BELT; }
    @Override public void onWornTick(ItemStack s, EntityLivingBase player) { if (player.fallDistance > 0.0F) player.fallDistance -= 0.33F; }
}
