package com.electrifiedded.thaumcraft4.api.wands;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** TC4 IWandable (block or tile entity). side = 1.7 side index (EnumFacing.getIndex()), md = block meta. */
public interface IWandable {
    /** @return -1 = not handled, 0 = handled/fail, 1 = handled/success */
    int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md);

    /** right click in air on the looked-at block; non-null result = new held stack */
    ItemStack onWandRightClick(World world, ItemStack wand, EntityPlayer player);

    void onUsingWandTick(ItemStack wand, EntityPlayer player, int count);

    void onWandStoppedUsing(ItemStack wand, World world, EntityPlayer player, int count);
}
