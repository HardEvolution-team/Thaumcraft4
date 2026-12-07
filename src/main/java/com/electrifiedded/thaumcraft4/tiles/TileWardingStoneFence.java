package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.util.math.BlockPos;

/** TC4 TileWardingStoneFence: the invisible fence block removes itself when no warding stone is 1-2 blocks below. */
public class TileWardingStoneFence extends TileThaumcraft {
    int count = 0;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (world.isRemote) return;
        if (count == 0) count = world.rand.nextInt(100);
        if (++count % 100 == 0 && !stoneBelow(1) && !stoneBelow(2)) world.setBlockToAir(pos);
    }

    private boolean stoneBelow(int d) {
        BlockPos p = pos.down(d);
        return world.getBlockState(p).getBlock() == ConfigBlocks.blockCosmeticSolid && LegacyMetaBlock.meta(world, p) == 3;
    }
}
