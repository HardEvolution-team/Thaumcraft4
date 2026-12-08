package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;

/** TC4 BlockWoodenDeviceRenderer.renderInventoryBlock: bellows = its TESR model, planks etc. = the baked cube. */
public class BlockWoodenDeviceItemRenderer implements IItemRenderer {
    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        int md = item.getMetadata();
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        if (md == 0) {
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            TileBellowsRenderer.renderItem();
        } else if (md == 4 || md == 5) {
            TileArcaneBoreRenderer.renderItem(md == 5);
        } else if (md == 8) {
            TileBannerRenderer.renderItem(item);
        } else {
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(net.minecraft.client.renderer.texture.TextureMap.LOCATION_BLOCKS_TEXTURE);
            BlockMetalDeviceItemRenderer.renderBakedBlock(LegacyMetaBlock.state(ConfigBlocks.blockWoodenDevice, md));
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
