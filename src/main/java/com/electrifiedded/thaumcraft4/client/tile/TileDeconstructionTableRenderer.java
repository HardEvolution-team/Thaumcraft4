package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileDeconstructionTableRenderer: worktable model with its own texture, a thaumometer on top, the item being broken down and the aspect. */
public class TileDeconstructionTableRenderer extends TileEntitySpecialRenderer<TileDeconstructionTable> {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/decontable.png");

    public static void renderTable(double x, double y, double z) {
        TileArcaneWorkbenchRenderer.renderTable(x, y, z, TEX);
        if (ConfigItems.itemThaumometer == null) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y + 0.92F, (float) z + 0.5F);
        GlStateManager.scale(0.8, 0.8, 0.8);
        TileArcaneWorkbenchRenderer.renderInFrame(new ItemStack(ConfigItems.itemThaumometer));
        GlStateManager.popMatrix();
    }

    @Override
    public void render(TileDeconstructionTable te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        renderTable(x, y, z);
        if (te.getWorld() == null) return;
        float ticks = Minecraft.getMinecraft().getRenderViewEntity().ticksExisted + pt;
        ItemStack in = te.getStackInSlot(0);
        if (!in.isEmpty()) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x + 0.5F, (float) y + 1.15F + MathHelper.sin(ticks / 14.0F) * 0.05F, (float) z + 0.5F);
            GlStateManager.rotate(ticks % 360.0F, 0, 1, 0);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 1);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 0.75F);
            ItemStack is = in.copy();
            is.setCount(1);
            Minecraft.getMinecraft().getRenderItem().renderItem(is, ItemCameraTransforms.TransformType.FIXED);
            GlStateManager.disableBlend();
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }
        if (te.aspect != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x + 0.5F, (float) y + 1.081F, (float) z + 0.5F);
            GlStateManager.rotate(90.0F, 1, 0, 0);
            GlStateManager.rotate(ticks % 360.0F, 0, 0, 1);
            GlStateManager.scale(0.024, 0.024, 0.024);
            AspectRender.drawTag(-8, -8, te.aspect, 0.0F, 0, 0.0, 1, 0.8F, false);
            GlStateManager.popMatrix();
        }
    }
}
