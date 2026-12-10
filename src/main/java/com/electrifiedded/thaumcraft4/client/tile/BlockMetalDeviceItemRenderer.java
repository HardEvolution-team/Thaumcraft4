package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;

/**
 * TC4 BlockMetalDeviceRenderer.renderInventoryBlock: crucible / lamps / alchemical construct (baked block model),
 * alembic, relay and pedestal (their TESR model). Each meta draws its own shape (before 1.0.2 every meta but the
 * crucible drew the vis relay).
 */
public class BlockMetalDeviceItemRenderer implements IItemRenderer {
    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        int md = item.getMetadata();
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        switch (md) {
            case 1 -> {
                GlStateManager.translate(-0.5F, 0.0F, -0.5F); // TC4: (-0.5, 0, -0.5); the TESR already drops the model 0.4 when tile has no world
                TileEntityRendererDispatcher.instance.render(new com.electrifiedded.thaumcraft4.tiles.TileAlembic(), 0.0, 0.0, 0.0, 0.0F);
            }
            case 2 -> {
                GlStateManager.translate(-0.5F, -0.5F, -0.5F);
                TileVisRelayRenderer.renderRelay(1, -1, false, 0, true, 0, 0, 0);
            }
            case 14 -> {
                // TC4: glScaled(1.5) + translate(-0.5, -0.25, -0.5)
                GlStateManager.scale(1.5, 1.5, 1.5);
                GlStateManager.translate(-0.5F, -0.25F,-0.5F);
                TileVisRelayRenderer.renderRelay(1, -1, false, 0, false, 0, 0, 0);
            }
            default -> {
                if (md == 0) GlStateManager.rotate(90.0F, 0, 1, 0);
                GlStateManager.translate(-0.5F, -0.5F, -0.5F);
                Minecraft.getMinecraft().getTextureManager().bindTexture(net.minecraft.client.renderer.texture.TextureMap.LOCATION_BLOCKS_TEXTURE);
                renderBakedBlock(LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, md));
            }
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }

    /**
     * 1.12 renderModelBrightness rotates 90 deg about Y around the corner origin by itself (1.7 renderBlockAsItem did not);
     * undo it so the baked model stays centred in the slot/hand.
     */
    public static void renderBakedBlock(net.minecraft.block.state.IBlockState state) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(-90.0F, 0, 1, 0);
        Minecraft.getMinecraft().getBlockRendererDispatcher().renderBlockBrightness(state, 1.0F);
        GlStateManager.popMatrix();
    }
}
