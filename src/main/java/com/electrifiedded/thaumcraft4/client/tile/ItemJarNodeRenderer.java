package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.items.ItemJarNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;

/** TC4 ItemJarNodeRenderer: the jarred node (crossed node quads) inside the glass jar. */
public class ItemJarNodeRenderer implements IItemRenderer {
    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        if (item.getItem() instanceof ItemJarNode jn) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.5, 0.4, 0.5);
            ItemNodeRenderer.renderCrossed(jn.getAspects(item), jn.getNodeType(item), jn.getNodeModifier(item));
            GlStateManager.popMatrix();
        }
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        BlockMetalDeviceItemRenderer.renderBakedBlock(LegacyMetaBlock.state(ConfigBlocks.blockJar, 2));
        GlStateManager.disableBlend();
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
