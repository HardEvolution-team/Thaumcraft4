package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;

/** TC4 TileArcaneLamp: every tick puts an invisible light (BlockAiry 3) in a random dark air spot within 16 blocks. */
public class TileArcaneLamp extends TileThaumcraft implements ILampFacing {
    public EnumFacing facing = EnumFacing.DOWN;

    @Override public boolean isTicking() { return true; }
    @Override public EnumFacing getFacing() { return facing; }
    @Override public void setFacing(EnumFacing f) { facing = f; }

    @Override
    public void updateEntity() {
        if (world.isRemote) return;
        int x = pos.getX() + world.rand.nextInt(16) - world.rand.nextInt(16);
        int z = pos.getZ() + world.rand.nextInt(16) - world.rand.nextInt(16);
        BlockPos col = new BlockPos(x, 0, z);
        if (!world.isBlockLoaded(col)) return;
        int y = pos.getY() + world.rand.nextInt(16) - world.rand.nextInt(16);
        int h = world.getHeight(x, z);
        if (y > h + 4) y = h + 4;
        if (y < 5) y = 5;
        BlockPos p = new BlockPos(x, y, z);
        if (world.isAirBlock(p) && world.getBlockState(p).getBlock() != ConfigBlocks.blockAiry && world.getLightFor(EnumSkyBlock.BLOCK, p) < 9)
            world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockAiry, 3), 3);
    }

    public void removeLights() {
        for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-15, -15, -15), pos.add(15, 15, 15))) {
            if (world.getBlockState(p).getBlock() == ConfigBlocks.blockAiry && LegacyMetaBlock.meta(world, p) == 3) world.setBlockToAir(p.toImmutable());
        }
    }

    @Override public void readCustomNBT(NBTTagCompound t) { facing = EnumFacing.byIndex(t.getInteger("orientation")); }
    @Override public void writeCustomNBT(NBTTagCompound t) { t.setInteger("orientation", facing.getIndex()); }
}
