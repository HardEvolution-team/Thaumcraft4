package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import java.util.Random;

/** TC4 WorldGenHilltopStones: obsidian ring above y 85 with a wisp spawner under a dungeon chest (node added by the caller). */
public class WorldGenHilltopStones {
    private static final Block[] VALID = {Blocks.STONE, Blocks.GRASS, Blocks.DIRT};

    private static boolean valid(World w, int i, int j, int k) {
        return j >= 85 && StructureUtil.validSpawn(w, i, j, k, VALID);
    }

    public boolean generate(World world, Random rand, int i, int j, int k) {
        if (!(valid(world, i - 2, j, k - 2) && valid(world, i, j, k) && valid(world, i + 2, j, k)
                && valid(world, i + 2, j, k + 2) && valid(world, i, j, k + 2))) return false;
        Biome biome = world.getBiome(new BlockPos(i, 0, k));
        IBlockState replace = biome.topBlock;
        boolean genVines = !biome.getEnableSnow();
        IBlockState tile = LegacyMetaBlock.state(ConfigBlocks.blockCosmeticSolid, 1), totem = LegacyMetaBlock.state(ConfigBlocks.blockCosmeticSolid, 0);
        for (int x = i - 3; x <= i + 3; x++) {
            for (int z = k - 3; z <= k + 3; z++) {
                if ((x == i - 3 || x == i + 3) && (z == k - 3 || z == k + 3)) continue;
                StructureUtil.set(world, x, j, z, rand.nextBoolean() ? tile : Blocks.OBSIDIAN.getDefaultState());
                boolean stop = false;
                for (int y = 1; y < 5; y++) {
                    if (j - y < 0) continue;
                    Block b = StructureUtil.at(world, x, j - y, z);
                    if (replace != null && b == Blocks.SNOW_LAYER || b == Blocks.RED_FLOWER || b == Blocks.YELLOW_FLOWER
                            || b == Blocks.TALLGRASS || b == Blocks.AIR) StructureUtil.set(world, x, j - y, z, replace);
                    if (x == i && z == k && y == 1) {
                        StructureUtil.set(world, x, j + y, z, tile);
                        StructureUtil.chest(world, x, j + y + 1, z, Blocks.CHEST, "dungeonChest", rand);
                        StructureUtil.spawner(world, x, j + y - 1, z, "thaumcraft4:wisp"); // TC4 "Thaumcraft.Wisp", mob in 12.1
                    }
                    if (!stop && ((x == i - 3 || x == i + 3) && Math.abs((z - k) % 2) == 1 || (z == k - 3 || z == k + 3) && Math.abs((x - i) % 2) == 1)) {
                        StructureUtil.set(world, x, j + y, z, totem);
                        if (y >= 2 && rand.nextBoolean()) {
                            stop = true;
                            if (genVines) {
                                if (rand.nextInt(3) == 0 && world.isAirBlock(new BlockPos(x - 1, j + y, z))) growVines(world, x - 1, j + y, z, 8);
                                if (rand.nextInt(3) == 0 && world.isAirBlock(new BlockPos(x + 1, j + y, z))) growVines(world, x + 1, j + y, z, 2);
                                if (rand.nextInt(3) == 0 && world.isAirBlock(new BlockPos(x, j + y, z - 1))) growVines(world, x, j + y, z - 1, 1);
                                if (rand.nextInt(3) == 0 && world.isAirBlock(new BlockPos(x, j + y, z + 1))) growVines(world, x, j + y, z + 1, 4);
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    @SuppressWarnings("deprecation")
    private static void growVines(World w, int x, int y, int z, int meta) {
        IBlockState vine = Blocks.VINE.getStateFromMeta(meta);
        StructureUtil.set(w, x, y, z, vine);
        for (int n = 4; w.isAirBlock(new BlockPos(x, --y, z)) && n > 0; n--) StructureUtil.set(w, x, y, z, vine);
    }
}
