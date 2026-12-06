package com.electrifiedded.thaumcraft4.util;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 TileBellows.getBellows: number of arcane bellows (wooden device meta 0) next to a machine; the real TileBellows (with orientation / redstone) comes with 8.4. */
public final class Bellows {
    private Bellows() {}

    public static int count(World world, BlockPos pos, EnumFacing... dirs) {
        int n = 0;
        if (ConfigBlocks.blockWoodenDevice == null) return 0;
        for (EnumFacing d : dirs) {
            IBlockState st = world.getBlockState(pos.offset(d));
            if (st.getBlock() == ConfigBlocks.blockWoodenDevice && LegacyMetaBlock.meta(st) == 0) n++;
        }
        return n;
    }
}
