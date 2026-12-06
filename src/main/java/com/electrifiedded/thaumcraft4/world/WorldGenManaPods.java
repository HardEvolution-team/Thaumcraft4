package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileManaPod;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/** TC4 WorldGenManaPods: climbs from y looking for the underside of a log (magical biome) and hangs a half-grown pod. */
public class WorldGenManaPods extends WorldGenerator {
    @Override
    public boolean generate(World world, Random rand, BlockPos start) {
        int x = start.getX(), y = start.getY(), z = start.getZ();
        int l = x, i1 = z;
        while (y < Math.min(128, world.getHeight(x, z))) {
            BlockPos p = new BlockPos(x, y, z);
            if (world.isAirBlock(p) && world.isAirBlock(p.down())) {
                if (ConfigBlocks.blockManaPod.canPlaceBlockOnSide(world, p, net.minecraft.util.EnumFacing.DOWN)) {
                    world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockManaPod, 2 + rand.nextInt(5)), 2);
                    if (world.getTileEntity(p) instanceof TileManaPod pod) pod.checkGrowth();
                    break;
                }
            } else {
                x = l + rand.nextInt(4) - rand.nextInt(4);
                z = i1 + rand.nextInt(4) - rand.nextInt(4);
            }
            y++;
        }
        return true;
    }
}
