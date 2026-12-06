package com.electrifiedded.thaumcraft4.api.crafting;

import net.minecraft.world.World;

/** Blocks around an infusion altar that add stability (candles, skulls...). */
public interface IInfusionStabiliser {
    boolean canStabaliseInfusion(World world, int x, int y, int z);
}
