package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.tileentity.LegacyTileEntity;

/** TC4 TileTable: marker tile of the plain table (and of the second half of the research table, metas 6-13). */
public class TileTable extends LegacyTileEntity {
    @Override
    public boolean isTicking() { return false; }

    @Override
    public boolean shouldRefresh(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.state.IBlockState oldState, net.minecraft.block.state.IBlockState newState) {
        return com.electrifiedded.thaumcraft4.blocks.BlockTable.tileChanges(oldState, newState);
    }
}
