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
        v.inrange = Minecraft.getMinecraft().getRenderViewEntity().getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) < 512.0;
        GlStateManager.disableFog(); GlStateManager.disableCull();
        if (!te.getWorld().getBlockState(p.up()).isOpaqueCube()) v.drawPlaneYNeg(x, y, z, f);
        if (!te.getWorld().getBlockState(p.down()).isOpaqueCube()) v.drawPlaneYPos(x, y, z, f);
        if (!te.getWorld().getBlockState(p.north()).isOpaqueCube()) v.drawPlaneZPos(x, y, z, f);
        if (!te.getWorld().getBlockState(p.south()).isOpaqueCube()) v.drawPlaneZNeg(x, y, z, f);
        if (!te.getWorld().getBlockState(p.west()).isOpaqueCube()) v.drawPlaneXPos(x, y, z, f);
        if (!te.getWorld().getBlockState(p.east()).isOpaqueCube()) v.drawPlaneXNeg(x, y, z, f);
        GlStateManager.enableFog(); GlStateManager.enableCull();
    }
}
