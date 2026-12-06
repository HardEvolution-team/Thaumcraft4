package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

/** TC4 BlockCrystalRenderer.renderInventoryBlock: the cluster TESR drawn for the item (1.7 inventory-block frame). */
public class BlockCrystalItemRenderer implements IItemRenderer {
    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        int md = item.getMetadata();
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        if (md <= 6) {
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            TileCrystalRenderer.renderCluster(md, 1, md, 0, 0, 0);
        } else if (md == 7) {
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            TileEldritchCrystalRenderer.renderCrystal(1, 0, 0, 0, 0);
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
