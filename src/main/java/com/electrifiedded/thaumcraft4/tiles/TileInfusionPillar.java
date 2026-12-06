package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;

/** TC4 TileInfusionPillar: lower half of an altar pillar (stone device meta 3), orientation 2-5 = corner of the altar. */
public class TileInfusionPillar extends TileThaumcraft {
    public byte orientation = 0;

    @Override public boolean isTicking() { return false; }

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.add(-1, -1, -1), pos.add(2, 3, 2)); }

    @Override public void readCustomNBT(NBTTagCompound tag) { orientation = tag.getByte("orientation"); }
    @Override public void writeCustomNBT(NBTTagCompound tag) { tag.setByte("orientation", orientation); }
}
