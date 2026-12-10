package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileEldritchNothing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

/** TC4 TileEldritchNothingRenderer: texgen parallax tunnel on every face that is not against an opaque block. */
public class TileEldritchNothingRenderer extends TileEntitySpecialRenderer<TileEldritchNothing> {
    @Override
    public void render(TileEldritchNothing te, double x, double y, double z, float f, int destroyStage, float alpha) {
        if (te.getWorld() == null || Minecraft.getMinecraft().getRenderViewEntity() == null) return;
        BlockPos p = te.getPos();
        EldritchVoidPlanes v = EldritchVoidPlanes.I;
        v.inrange = Minecraft.getMinecraft().getRenderViewEntity().getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) < 100.0; // 16-layer tunnel only within 10 blocks: the Outer Lands are full of exposed void faces (was 22 blocks, ~100 GL calls per face)
        GlStateManager.disableFog(); GlStateManager.disableCull();
        if (open(te, p.up())) v.drawPlaneYNeg(x, y, z, f);
        if (open(te, p.down())) v.drawPlaneYPos(x, y, z, f);
        if (open(te, p.north())) v.drawPlaneZPos(x, y, z, f);
        if (open(te, p.south())) v.drawPlaneZNeg(x, y, z, f);
        if (open(te, p.west())) v.drawPlaneXPos(x, y, z, f);
        if (open(te, p.east())) v.drawPlaneXNeg(x, y, z, f);
        GlStateManager.enableFog(); GlStateManager.enableCull();
    }

    /** TC4 drew a face unless the neighbour was opaque; the void block itself was opaque there (here it is not), so skip it too - else every face between two void blocks drew the 16-layer tunnel */
    private static boolean open(TileEldritchNothing te, BlockPos n) {
        net.minecraft.block.state.IBlockState s = te.getWorld().getBlockState(n);
        return !s.isOpaqueCube() && s.getBlock() != te.getBlockType();
    }
}
