package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.util.math.AxisAlignedBB;

/** TC4 TileJar: base of all jar tiles. */
public class TileJar extends TileThaumcraft {
    @Override public boolean isTicking() { return true; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos, pos.add(1, 1, 1)); }
}
