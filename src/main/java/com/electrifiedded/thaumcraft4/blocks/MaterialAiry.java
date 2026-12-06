package com.electrifiedded.thaumcraft4.blocks;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

/** TC4 MaterialAiry: not solid, does not block light, blocks movement, destroyed by pistons. */
public class MaterialAiry extends Material {
    public static final Material AIRY = new MaterialAiry(MapColor.AIR);

    public MaterialAiry(MapColor color) {
        super(color);
        setNoPushMobility(); // 1.7 mobility 1 = destroyed by pistons
    }

    @Override public boolean isSolid() { return false; }
    @Override public boolean isReplaceable() { return false; }
    @Override public boolean blocksLight() { return false; }
    @Override public boolean blocksMovement() { return true; }
}
