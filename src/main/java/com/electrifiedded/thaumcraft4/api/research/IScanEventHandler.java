package com.electrifiedded.thaumcraft4.api.research;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** TC4 IScanEventHandler: extra Thaumometer targets when no entity/block is pointed at. */
public interface IScanEventHandler {
    ScanResult scanPhenomena(ItemStack stack, World world, EntityPlayer player);
}
