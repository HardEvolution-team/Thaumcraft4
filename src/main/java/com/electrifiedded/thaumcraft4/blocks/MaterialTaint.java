package com.electrifiedded.thaumcraft4.blocks;

import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

/** TC4 MaterialTaint: not solid, not replaceable, lets light through, blocks movement, destroyed by pistons. */
public class MaterialTaint extends Material {
    /** TC4 Config.fluxGoomaterial (flux goo / flux gas) */
    public static final Material FLUX_GOO = new MaterialTaint(MapColor.GRASS);
    /** TC4 Config.taintMaterial (taint blocks, stage 4.6) */
    public static final Material TAINT = new MaterialTaint(MapColor.GRASS);

    public MaterialTaint(MapColor color) { super(color); }

    @Override public boolean isSolid() { return false; }
    @Override public boolean isReplaceable() { return false; }
    @Override public boolean blocksLight() { return false; }
    @Override public boolean blocksMovement() { return true; }
    @Override public EnumPushReaction getPushReaction() { return EnumPushReaction.DESTROY; }
}
