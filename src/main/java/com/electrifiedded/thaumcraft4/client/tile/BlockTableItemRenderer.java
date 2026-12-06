package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

/** TC4 BlockTableRenderer.renderInventoryBlock: table TESR as the item (research-table metas: full double table with tools + notes). */
public class BlockTableItemRenderer implements IItemRenderer {
    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        int md = item.getMetadata();
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.rotate(90.0F, 0, 1, 0);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        if (md == 0 || md == 1) {
            TileTableRenderer.renderTable(0, 0, 0, 0);
        } else if (md >= 2 && md <= 9) {
            GlStateManager.translate(-0.5F, 0, 0);
            TileResearchTableRenderer.renderTable(0, new ItemStack(ConfigItems.itemInkwell), new ItemStack(ConfigItems.itemResearchNotes), 0, 0, 0);
        } else {
            if (md == 15) TileArcaneWorkbenchRenderer.renderTable(0, 0, 0);
            else TileDeconstructionTableRenderer.renderTable(0, 0, 0); // 14 = deconstruction table
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
