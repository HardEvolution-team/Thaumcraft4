package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.nbt.NBTTagCompound;

/** TC4 TileCrystal: the side the cluster grows from (1.7 side index, 1 = on the floor). */
public class TileCrystal extends TileThaumcraft {
    public short orientation = 1;

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        orientation = tag.getShort("orientation");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setShort("orientation", orientation);
    }
}
