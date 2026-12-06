package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileEldritchAltar;
import com.electrifiedded.thaumcraft4.world.dim.MazeHooks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** TC4 WorldGenEldritchRing: 7x7 obsidian/tile ring with an altar + obelisk in the middle (banners come with 9.3). */
public class WorldGenEldritchRing implements ThaumcraftWorldGenerator.RingGen {
    private static final Block[] VALID = {Blocks.STONE, Blocks.SAND, Blocks.PACKED_ICE, Blocks.GRASS, Blocks.GRAVEL, Blocks.DIRT};

    private static boolean valid(World w, int i, int j, int k) { return StructureUtil.validSpawn(w, i, j, k, VALID); }

    @Override
    public boolean generate(World world, Random rand, int chunkX, int chunkZ, int i, int j, int k) {
        if (!(valid(world, i - 3, j, k - 3) && valid(world, i, j, k) && valid(world, i + 3, j, k) && valid(world, i + 3, j, k + 3)
                && valid(world, i, j, k + 3) && !MazeHooks.check.mazesInRange(chunkX, chunkZ, 0, 0))) return false;
        IBlockState tile = LegacyMetaBlock.state(ConfigBlocks.blockCosmeticSolid, 1);
        IBlockState air = Blocks.AIR.getDefaultState();
        for (int x = i - 3; x <= i + 3; x++) {
            for (int z = k - 3; z <= k + 3; z++) {
                if ((x == i - 3 || x == i + 3) && (z == k - 3 || z == k + 3)) continue;
                for (int q = -4; q < 5; q++) {
                    BlockPos p = new BlockPos(x, j + q, z);
                    IBlockState bb = world.getBlockState(p);
                    if (q <= 0 || bb.getBlock().isReplaceable(world, p) || !bb.getMaterial().blocksMovement() || bb.getBlock().isLeaves(bb, world, p)) {
                        StructureUtil.set(world, x, j + q, z, rand.nextInt(4) == 0 ? Blocks.OBSIDIAN.getDefaultState() : tile);
                    }
                    if (q > 0) StructureUtil.set(world, x, j + q, z, air);
                }
                if (x == i && z == k) {
                    StructureUtil.set(world, x, j + 1, z, LegacyMetaBlock.state(ConfigBlocks.blockEldritch, 0));
                    StructureUtil.set(world, x, j, z, tile);
                    int r = rand.nextInt(10);
                    if (world.getTileEntity(new BlockPos(x, j + 1, z)) instanceof TileEldritchAltar altar) {
                        if (r >= 1 && r <= 4) { altar.setSpawner(true); altar.setSpawnType((byte) 0); }
                        else if (r == 6 || r == 7) { altar.setSpawner(true); altar.setSpawnType((byte) 1); }
                    }
                    StructureUtil.set(world, x, j + 3, z, LegacyMetaBlock.state(ConfigBlocks.blockEldritch, 1));
                    for (int a = 4; a <= 7; a++) StructureUtil.set(world, x, j + a, z, LegacyMetaBlock.state(ConfigBlocks.blockEldritch, 2));
                } else if (((x == i - 3 || x == i + 3) && Math.abs((z - k) % 2) == 1 || (z == k - 3 || z == k + 3) && Math.abs((x - i) % 2) == 1)
                        && Math.abs(x - i) != Math.abs(z - k)) {
                    StructureUtil.set(world, x, j, z, tile);
                    StructureUtil.set(world, x, j + 1, z, LegacyMetaBlock.state(ConfigBlocks.blockEldritch, 3));
                }
            }
        }
        return true;
    }
}
