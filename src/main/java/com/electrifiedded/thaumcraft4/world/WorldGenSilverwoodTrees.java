package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.world.LegacyTreeGen;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

import java.util.Random;

/** TC4 WorldGenSilverwoodTrees: 4-armed trunk with roots, round crown, a knot (aura node) in the trunk, shimmerleaf around on worldgen. */
public class WorldGenSilverwoodTrees extends LegacyTreeGen {
    private final int minTreeHeight;
    private final int randomTreeHeight;
    private final boolean worldgen;

    public WorldGenSilverwoodTrees(boolean doBlockNotify, int minTreeHeight, int randomTreeHeight) {
        super(doBlockNotify);
        this.worldgen = !doBlockNotify;
        this.minTreeHeight = minTreeHeight;
        this.randomTreeHeight = randomTreeHeight;
    }

    private static boolean free(World world, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        IBlockState s = world.getBlockState(p);
        return s.getBlock().isAir(s, world, p) || s.getBlock().isLeaves(s, world, p) || s.getBlock().isReplaceable(world, p);
    }

    private void log(World world, int x, int y, int z, int meta) {
        setBlockAndNotifyAdequately(world, x, y, z, ConfigBlocks.blockMagicalLog, meta);
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        int height = random.nextInt(randomTreeHeight) + minTreeHeight;
        boolean flag = true;
        if (y < 1 || y + height + 1 > 256) return false;
        for (int i1 = y; i1 <= y + 1 + height; i1++) {
            int spread = 1;
            if (i1 == y) spread = 0;
            if (i1 >= y + 1 + height - 2) spread = 3;
            for (int j1 = x - spread; j1 <= x + spread && flag; j1++)
                for (int k1 = z - spread; k1 <= z + spread && flag; k1++) {
                    if (i1 >= 0 && i1 < 256) {
                        if (!free(world, j1, i1, k1) && i1 > y) flag = false;
                    } else flag = false;
                }
        }
        if (!flag) return false;
        BlockPos soilPos = new BlockPos(x, y - 1, z);
        IBlockState soil = world.getBlockState(soilPos);
        boolean isSoil = soil.getBlock().canSustainPlant(soil, world, soilPos, EnumFacing.UP, (IPlantable) Blocks.SAPLING);
        if (!isSoil || y >= 256 - height - 1) return false;
        soil.getBlock().onPlantGrow(soil, world, soilPos, new BlockPos(x, y, z));
        int start = y + height - 5;
        int end = y + height + 3 + random.nextInt(3);
        for (int k2 = start; k2 <= end; k2++) {
            int cty = MathHelper.clamp(k2, y + height - 3, y + height);
            for (int xx = x - 5; xx <= x + 5; xx++)
                for (int zz = z - 5; zz <= z + 5; zz++) {
                    double d3 = xx - x, d4 = k2 - cty, d5 = zz - z;
                    double dist = d3 * d3 + d4 * d4 + d5 * d5;
                    BlockPos p = new BlockPos(xx, k2, zz);
                    IBlockState s = world.getBlockState(p);
                    if (dist < 10 + random.nextInt(8) && s.getBlock().canBeReplacedByLeaves(s, world, p)) {
                        setBlockAndNotifyAdequately(world, xx, k2, zz, ConfigBlocks.blockMagicalLeaves, 1);
                    }
                }
        }
        int chance = (int) (height * 1.5);
        boolean lastblock = false;
        int h;
        for (h = 0; h < height; h++) {
            if (free(world, x, y + h, z)) {
                if (h > 0 && !lastblock && random.nextInt(chance) == 0) {
                    log(world, x, y + h, z, 2);
                    ThaumcraftWorldGenerator.createRandomNodeAt(world, x, y + h, z, random, true, false, false);
                    chance += height;
                    lastblock = true;
                } else {
                    log(world, x, y + h, z, 1);
                    lastblock = false;
                }
                log(world, x - 1, y + h, z, 1);
                log(world, x + 1, y + h, z, 1);
                log(world, x, y + h, z - 1, 1);
                log(world, x, y + h, z + 1, 1);
            }
        }
        log(world, x, y + h, z, 1);
        log(world, x - 1, y, z - 1, 1);
        log(world, x + 1, y, z + 1, 1);
        log(world, x - 1, y, z + 1, 1);
        log(world, x + 1, y, z - 1, 1);
        if (random.nextInt(3) != 0) log(world, x - 1, y + 1, z - 1, 1);
        if (random.nextInt(3) != 0) log(world, x + 1, y + 1, z + 1, 1);
        if (random.nextInt(3) != 0) log(world, x - 1, y + 1, z + 1, 1);
        if (random.nextInt(3) != 0) log(world, x + 1, y + 1, z - 1, 1);
        log(world, x - 2, y, z, 5);
        log(world, x + 2, y, z, 5);
        log(world, x, y, z - 2, 9);
        log(world, x, y, z + 2, 9);
        log(world, x - 2, y - 1, z, 1);
        log(world, x + 2, y - 1, z, 1);
        log(world, x, y - 1, z - 2, 1);
        log(world, x, y - 1, z + 2, 1);
        log(world, x - 1, y + (height - 4), z - 1, 1);
        log(world, x + 1, y + (height - 4), z + 1, 1);
        log(world, x - 1, y + (height - 4), z + 1, 1);
        log(world, x + 1, y + (height - 4), z - 1, 1);
        if (random.nextInt(3) == 0) log(world, x - 1, y + (height - 5), z - 1, 1);
        if (random.nextInt(3) == 0) log(world, x + 1, y + (height - 5), z + 1, 1);
        if (random.nextInt(3) == 0) log(world, x - 1, y + (height - 5), z + 1, 1);
        if (random.nextInt(3) == 0) log(world, x + 1, y + (height - 5), z - 1, 1);
        log(world, x - 2, y + (height - 4), z, 5);
        log(world, x + 2, y + (height - 4), z, 5);
        log(world, x, y + (height - 4), z - 2, 9);
        log(world, x, y + (height - 4), z + 2, 9);
        if (worldgen) new WorldGenCustomFlowers(ConfigBlocks.blockCustomPlant, 2).generate(world, random, x, y, z);
        return true;
    }
}
