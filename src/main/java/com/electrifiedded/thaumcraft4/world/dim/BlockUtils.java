package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** The bits of TC4 BlockUtils the maze generators use. */
final class BlockUtils {
    private BlockUtils() {}

    static boolean isBlockAdjacentToAtleast(IBlockAccess world, int x, int y, int z, Block id, int md, int amount, int range) {
        int count = 0;
        for (int xx = -range; xx <= range; xx++) for (int yy = -range; yy <= range; yy++) for (int zz = -range; zz <= range; zz++) {
            if (xx != 0 || yy != 0 || zz != 0) {
                if (LegacyWorld.getBlock(world, x + xx, y + yy, z + zz) == id && (md == 32767 || LegacyWorld.getBlockMetadata(world, x + xx, y + yy, z + zz) == md)) count++;
                if (count >= amount) return true;
            }
        }
        return count >= amount;
    }

    static boolean isBlockAdjacentToAtleast(IBlockAccess world, int x, int y, int z, Block id, int md, int amount) {
        return isBlockAdjacentToAtleast(world, x, y, z, id, md, amount, 1);
    }

    static int countExposedSides(World world, int x, int y, int z) {
        int count = 0;
        for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) if (world.isAirBlock(new BlockPos(x + d.offsetX, y + d.offsetY, z + d.offsetZ))) count++;
        return count;
    }

    static boolean isBlockExposed(World world, int x, int y, int z) {
        for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS)
            if (!world.getBlockState(new BlockPos(x + d.offsetX, y + d.offsetY, z + d.offsetZ)).isOpaqueCube()) return true;
        return false;
    }

    static boolean isAdjacentToSolidBlock(World world, int x, int y, int z) { return com.electrifiedded.thaumcraft4.world.WorldUtils.isAdjacentToSolidBlock(world, x, y, z); }
}
