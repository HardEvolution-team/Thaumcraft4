package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

/** TC4 BlockStoneDeviceRenderer.renderInventoryBlock: pedestal = baked block model, matrix = its TESR. */
public class BlockStoneDeviceItemRenderer implements IItemRenderer {
    private static final TileInfusionMatrixRenderer MATRIX = new TileInfusionMatrixRenderer();

    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        int md = item.getMetadata();
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        if (md == 2) {
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            MATRIX.renderMatrix(null, 0, 0, 0, 0);
        } else if (md == 9 || md == 10) {
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            TileNodeStabilizerRenderer.renderStabilizer(new com.electrifiedded.thaumcraft4.tiles.TileNodeStabilizer(md), 0, 0, 0, 0);
        } else if (md == 13) {
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            TileArcaneWorkbenchRenderer.renderTable(0, 0, 0, TileFocalManipulatorRenderer.TEX);
        } else if (md == 11) {
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            TileNodeStabilizerRenderer.renderConverter(new com.electrifiedded.thaumcraft4.tiles.TileNodeConverter(), 0, 0, 0);
        } else {
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(net.minecraft.client.renderer.texture.TextureMap.LOCATION_BLOCKS_TEXTURE);
            BlockMetalDeviceItemRenderer.renderBakedBlock(LegacyMetaBlock.state(ConfigBlocks.blockStoneDevice, md));
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
