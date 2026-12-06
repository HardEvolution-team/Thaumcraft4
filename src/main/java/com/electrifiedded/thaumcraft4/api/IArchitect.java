package com.electrifiedded.thaumcraft4.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;

/** TC4 IArchitect (BlockCoordinates -> BlockPos). */
public interface IArchitect {
    ArrayList<BlockPos> getArchitectBlocks(ItemStack stack, World world, int x, int y, int z, int side, EntityPlayer player);

    boolean showAxis(ItemStack stack, World world, EntityPlayer player, int side, EnumAxis axis);

    enum EnumAxis { X, Y, Z }
}
