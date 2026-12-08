package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.blocks.BlockMirror;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 BlockMirrorItem render passes: pass 0 = frame icon, pass 1 = pane (open pane when linked); drawn as a flat card. */
public class BlockMirrorItemRenderer implements IItemRenderer {
    private static final ResourceLocation PANE = new ResourceLocation("thaumcraft4", "textures/blocks/mirrorpane.png");
    private static final ResourceLocation PANE_OPEN = new ResourceLocation("thaumcraft4", "textures/blocks/mirrorpaneopen.png");

    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return false; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        int md = item.getMetadata();
        BlockMirror b = (BlockMirror) ConfigBlocks.blockMirror;
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableCull();
        Minecraft mc = Minecraft.getMinecraft();
        boolean gui = type == ItemRenderType.INVENTORY;
        if (gui) { // 1.7 gui pixel space (y down): the 16x16 slot
            GlStateManager.translate(0, 16, 0);
            GlStateManager.scale(16, -16, 1);
        } else GlStateManager.translate(-0.5F, -0.5F, 0.03F);
        mc.getTextureManager().bindTexture(md % 2 == 1 ? PANE_OPEN : PANE);
        TileMirrorRenderer.quad(0, 1);
        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        if (gui) { GlStateManager.translate(0, 0, 0.01F); TileMirrorRenderer.flat(md < 6 ? b.icon : b.iconEss); }
        else TileMirrorRenderer.extruded(md < 6 ? b.icon : b.iconEss, 0.0625F);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}
