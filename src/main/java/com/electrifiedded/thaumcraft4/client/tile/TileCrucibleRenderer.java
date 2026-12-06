package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileCrucible;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.RenderHelper;

/** TC4 TileCrucibleRenderer: the water surface, tinted toward the aspects' colour as the pot fills with vis. */
public class TileCrucibleRenderer extends TileEntitySpecialRenderer<TileCrucible> {
    @Override
    public void render(TileCrucible cr, double x, double y, double z, float pt, int destroyStage, float alpha) {
        if (cr.tank.getFluidAmount() <= 0) return;
        TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("minecraft:blocks/water_still");
        float recolor = cr.tagAmount() / 100.0F;
        if (recolor > 0.0F) recolor = 0.5F + recolor / 2.0F;
        float r = 1.0F, g = 1.0F - recolor / 3.0F, b = 1.0F - recolor, a = 1.0F - recolor / 2.0F;
        bindTexture(net.minecraft.client.renderer.texture.TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + cr.getFluidHeight(), z);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        int light = cr.getWorld().getCombinedLight(cr.getPos().up(), 0);
        int lu = light >> 16 & 65535, lv = light & 65535;
        float in = 0.123F;
        net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit, lu, lv);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        float u0 = sprite.getMinU(), u1 = sprite.getMaxU(), v0 = sprite.getMinV(), v1 = sprite.getMaxV();
        bb.pos(in, 0, in).tex(u0, v0).color(r, g, b, a).endVertex();
        bb.pos(in, 0, 1 - in).tex(u0, v1).color(r, g, b, a).endVertex();
        bb.pos(1 - in, 0, 1 - in).tex(u1, v1).color(r, g, b, a).endVertex();
        bb.pos(1 - in, 0, in).tex(u1, v0).color(r, g, b, a).endVertex();
        t.draw();
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
