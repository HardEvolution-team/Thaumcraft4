package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.items.ItemJarFilled;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillableVoid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;

/** TC4 ItemJarFilledRenderer / the jar block as an item: glass body + the essentia and label of a (dummy) jar tile. */
public class ItemJarFilledRenderer implements IItemRenderer {
    private static final TileJarRenderer TESR = new TileJarRenderer();

    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.rotate(90.0F, 0, 1, 0);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        if (item.getItem() instanceof ItemJarFilled ij) {
            TileJarFillable t = item.getMetadata() == 3 ? new TileJarFillableVoid() : new TileJarFillable();
            AspectList aspects = ij.getAspects(item);
            if (aspects != null && aspects.size() == 1) {
                t.amount = aspects.getAmount(aspects.getAspects()[0]);
                t.aspect = aspects.getAspects()[0];
            }
            t.aspectFilter = ij.getFilter(item);
            t.facing = 5;
            TESR.render(t, 0, 0, 0, 15728880);
        } else if (item.getMetadata() == 1) {
            TileJarBrainRenderer.renderBrain(new com.electrifiedded.thaumcraft4.tiles.TileJarBrain(), 0, 0, 0, 0);
        }
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        BlockMetalDeviceItemRenderer.renderBakedBlock(LegacyMetaBlock.state(ConfigBlocks.blockJar, item.getMetadata()));
        GlStateManager.disableBlend();
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
