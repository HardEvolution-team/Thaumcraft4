package com.electrifiedded.thaumcraft4.world.dim;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.WorldSavedData;

/** TC4 MapBossData: how many boss rooms the world has opened (picks the boss of the next one). */
public class MapBossData extends WorldSavedData {
    public int bossCount;

    public MapBossData(String name) { super(name); }

    @Override public void readFromNBT(NBTTagCompound nbt) { bossCount = nbt.getInteger("bossCount"); }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger("bossCount", bossCount);
        return nbt;
    }
}
