package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileEldritchNothing;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

/** TC4 TileEldritchNothingRenderer: a tunnel plane on every face that is not against an opaque block. */
public class TileEldritchNothingRenderer extends TileEntitySpecialRenderer<TileEldritchNothing> {
    @Override
    public void render(TileEldritchNothing te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        if (te.getWorld() == null) return;
        for (EnumFacing f : EnumFacing.values()) {
            BlockPos q = te.getPos().offset(f);
            if (!te.getWorld().getBlockState(q).isOpaqueCube()) EldritchPlanes.draw(f.getIndex(), x, y, z, 1, 0.0F);
        }
    }
}
