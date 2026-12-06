package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.world.LegacyChestGenHooks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Shared bits of the TC4 structure generators (LocationIsValidSpawn, spawners, chests). */
final class StructureUtil {
    private StructureUtil() {}

    static Block at(World w, int x, int y, int z) {
        return w.getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    /** TC4 LocationIsValidSpawn: ground of a valid block with at most 2 blocks of cover and air above it. */
    static boolean validSpawn(World world, int i, int j, int k, Block... valid) {
        int distanceToAir = 0;
        Block check = at(world, i, j, k);
        while (check != Blocks.AIR) {
            if (j + distanceToAir >= world.getHeight()) return false;
            check = at(world, i, j + ++distanceToAir, k);
        }
        if (distanceToAir > 2) return false;
        j += distanceToAir - 1;
        Block block = at(world, i, j, k), above = at(world, i, j + 1, k), below = at(world, i, j - 1, k);
        for (Block v : valid) {
            if (above != Blocks.AIR) return false;
            if (block == v) return true;
            if ((block == Blocks.SNOW_LAYER || block == Blocks.TALLGRASS) && below == v) return true;
        }
        return false;
    }

    static void set(World w, int x, int y, int z, IBlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, 2);
    }

    static void spawner(World w, int x, int y, int z, String entity) {
        BlockPos p = new BlockPos(x, y, z);
        w.setBlockState(p, Blocks.MOB_SPAWNER.getDefaultState(), 2);
        TileEntity te = w.getTileEntity(p);
        if (te instanceof TileEntityMobSpawner sp) sp.getSpawnerBaseLogic().setEntityId(new ResourceLocation(entity));
    }

    /** TC4 chest + WeightedRandomChestContent.generateChestContents(ChestGenHooks category) -> 1.12 loot table. */
    static void chest(World w, int x, int y, int z, Block chestBlock, String category, Random rand) {
        BlockPos p = new BlockPos(x, y, z);
        w.setBlockState(p, chestBlock.getDefaultState(), 2);
        if (w.getTileEntity(p) instanceof TileEntityChest c) LegacyChestGenHooks.fillChest(c, category, rand);
    }
}
