package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileFocalManipulatorRenderer: the worktable model (wandtable.png) with the focus spinning above it. */
public class TileFocalManipulatorRenderer extends TileEntitySpecialRenderer<TileFocalManipulator> {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/wandtable.png");

    @Override
    public void render(TileFocalManipulator te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        TileArcaneWorkbenchRenderer.renderTable(x, y, z, TEX);
        ItemStack st = te.getStackInSlot(0);
        if (te.getWorld() == null || !(st.getItem() instanceof ItemFocusBasic)) return;
        float ticks = Minecraft.getMinecraft().getRenderViewEntity().ticksExisted + pt;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.0F + MathHelper.sin(ticks / 14.0F) * 0.1F + 0.3F, (float) z + 0.5F);
        GlStateManager.rotate(ticks % 360.0F, 0, 1, 0);
        TileArcaneWorkbenchRenderer.renderInFrame(st.copy());
        GlStateManager.popMatrix();
    }
}
