package com.electrifiedded.thaumcraft4.tiles;

import net.minecraft.util.EnumFacing;

/** facing (= side the lamp hangs on) of the three TC4 arcane lamps, set by BlockMetalDeviceItem */
public interface ILampFacing {
    EnumFacing getFacing();
    void setFacing(EnumFacing f);
}
