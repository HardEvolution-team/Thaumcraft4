package com.electrifiedded.thaumcraft4.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockStem;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;

/** TC4 CropUtils (lamp/harvest part): grown-crop check + lamp blacklist (registry name + "@" + meta). */
public final class CropUtils {
    public static final Set<String> standardCrops = new HashSet<>(), clickableCrops = new HashSet<>(), stackedCrops = new HashSet<>(), lampBlacklist = new HashSet<>();

    private CropUtils() {}

    private static String key(Block b, int md) { return b.getRegistryName() + "@" + md; }

    public static void blacklistLamp(Block b, int meta) {
        if (meta == 32767) for (int a = 0; a < 16; a++) lampBlacklist.add(key(b, a));
        else lampBlacklist.add(key(b, meta));
    }

    public static boolean isGrownCrop(World world, BlockPos pos) {
        IBlockState s = world.getBlockState(pos);
        Block bi = s.getBlock();
        if (world.isAirBlock(pos)) return false;
        int md = bi.getMetaFromState(s);
        boolean found = false;
        for (int a = 0; a < 16 && !found; a++) found = standardCrops.contains(key(bi, a)) || clickableCrops.contains(key(bi, a)) || stackedCrops.contains(key(bi, a));
        if (bi instanceof BlockCrops c) return c.isMaxAge(s) && !found;
        if (bi instanceof BlockNetherWart) return s.getValue(BlockNetherWart.AGE) >= 3;
        if (bi instanceof BlockCocoa) return s.getValue(BlockCocoa.AGE) >= 2;
        return bi instanceof IGrowable g && !(bi instanceof BlockStem) && !g.canGrow(world, pos, s, world.isRemote)
                || standardCrops.contains(key(bi, md)) || clickableCrops.contains(key(bi, md))
                || stackedCrops.contains(key(bi, md)) && world.getBlockState(pos.down()).getBlock() == bi;
    }

    public static boolean doesLampGrow(World world, BlockPos pos) {
        IBlockState s = world.getBlockState(pos);
        return !lampBlacklist.contains(key(s.getBlock(), s.getBlock().getMetaFromState(s)));
    }
}
