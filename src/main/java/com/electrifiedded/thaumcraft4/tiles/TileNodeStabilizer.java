package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 TileNodeStabilizer (blockStoneDevice 9 / advanced 10): locks the node above while unpowered; count drives the piston animation. */
public class TileNodeStabilizer extends TileThaumcraft {
    public int count = 0;
    public int lock = 0;

    public TileNodeStabilizer() {}
    public TileNodeStabilizer(int metadata) { lock = metadata == 9 ? 1 : 2; }

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (!world.isRemote || pos.getY() >= world.getHeight() - 1) return;
        BlockPos up = pos.up();
        int md = LegacyMetaBlock.meta(world, up);
        if (world.getBlockState(up).getBlock() == ConfigBlocks.blockAiry && (md == 0 || md == 5) && !world.isBlockPowered(pos)) {
            if (count < 37) count++;
        } else if (count > 0) count--;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos, pos.add(1, 2, 1)); }
}
