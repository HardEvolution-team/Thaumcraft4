package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileWandPedestal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/** TC4 TileWandPedestalRenderer: the wand/amulet hovers and spins above the pedestal, a wispy line runs to the node it drains. */
public class TileWandPedestalRenderer extends TileEntitySpecialRenderer<TileWandPedestal> {
    @Override
    public void render(TileWandPedestal ped, double x, double y, double z, float pt, int destroyStage, float alpha) {
        if (ped.getWorld() == null || ped.getStackInSlot(0).isEmpty()) return;
        float ticks = Minecraft.getMinecraft().getRenderViewEntity().ticksExisted + pt;
        float h = MathHelper.sin(ticks % 32767.0F / 16.0F) * 0.05F;
        ItemStack is = ped.getStackInSlot(0).copy();
        is.setCount(1);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.15F + h, (float) z + 0.5F);
        GlStateManager.rotate(ticks % 360.0F, 0, 1, 0);
        GlStateManager.color(1, 1, 1, 1);
        RenderHelper.enableStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItem(is, ItemCameraTransforms.TransformType.GROUND);
        GlStateManager.popMatrix();
        if (ped.draining) {
            double sx = ped.getPos().getX() + 0.5, sy = ped.getPos().getY() + 1.65 - h * 2.0F, sz = ped.getPos().getZ() + 0.5;
            double ex = ped.drainX + 0.5, ey = ped.drainY + 0.5, ez = ped.drainZ + 0.5;
            TileNodeRenderer.drawFloatyLine(x + 0.5, y + 1.65 - h * 2.0F, z + 0.5, ex - sx, ey - sy, ez - sz, ex, ey, ez,
                    ped.drainColor, -0.02F, Math.min(ticks, 10.0F) / 10.0F, 0.15F);
        }
    }
}
