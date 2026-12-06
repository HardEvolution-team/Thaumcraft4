package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TilePedestal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/** TC4 TilePedestalRenderer: the stored item hovers (bobbing, spinning) above the pedestal, blocks twice as big. */
public class TilePedestalRenderer extends TileEntitySpecialRenderer<TilePedestal> {
    @Override
    public void render(TilePedestal ped, double x, double y, double z, float pt, int destroyStage, float alpha) {
        if (ped.getWorld() == null || ped.getStackInSlot(0).isEmpty()) return;
        float ticks = Minecraft.getMinecraft().getRenderViewEntity().ticksExisted + pt;
        ItemStack is = ped.getStackInSlot(0).copy();
        is.setCount(1);
        GlStateManager.pushMatrix();
        float h = MathHelper.sin(ticks % 32767.0F / 16.0F) * 0.05F;
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.15F + h, (float) z + 0.5F);
        GlStateManager.rotate(ticks % 360.0F, 0, 1, 0);
        float s = is.getItem() instanceof ItemBlock ? 1.0F : 0.7F;
        GlStateManager.scale(s, s, s);
        GlStateManager.color(1, 1, 1, 1);
        RenderHelper.enableStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItem(is, ItemCameraTransforms.TransformType.GROUND);
        GlStateManager.popMatrix();
    }
}
