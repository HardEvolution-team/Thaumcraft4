package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/** TC4 WorldGenCustomFlowers: 18 tries in 8x4x8 around the point, on grass or sand. */
public class WorldGenCustomFlowers extends WorldGenerator {
    private final Block plantBlock;
    private final int plantBlockMeta;

    public WorldGenCustomFlowers(Block block, int meta) {
        this.plantBlock = block;
        this.plantBlockMeta = meta;
    }

    public boolean generate(World world, Random r, int x, int y, int z) {
        for (int i = 0; i < 18; i++) {
            BlockPos p = new BlockPos(x + r.nextInt(8) - r.nextInt(8), y + r.nextInt(4) - r.nextInt(4), z + r.nextInt(8) - r.nextInt(8));
            if (p.getY() < 1 || p.getY() > 255 || !world.isBlockLoaded(p)) continue;
            Block below = world.getBlockState(p.down()).getBlock();
            if (world.isAirBlock(p) && (below == Blocks.GRASS || below == Blocks.SAND)) {
                world.setBlockState(p, LegacyMetaBlock.state(plantBlock, plantBlockMeta), 3);
            }
        }
        return true;
    }

    @Override
    public boolean generate(World world, Random rand, BlockPos pos) {
        return generate(world, rand, pos.getX(), pos.getY(), pos.getZ());
    }
}
