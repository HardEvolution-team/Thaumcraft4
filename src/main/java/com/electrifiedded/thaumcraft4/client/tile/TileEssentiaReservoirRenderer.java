package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

/** TC4 TileEssentiaReservoirRenderer: reservoir.obj turned to the tube face + a glowing liquid column whose colour cycles through the stored aspects. */
public class TileEssentiaReservoirRenderer extends TileEntitySpecialRenderer<TileEssentiaReservoir> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/reservoir.obj"));
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/reservoir.png");

    @Override
    public void render(TileEssentiaReservoir tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        int light = tile.getWorld() != null ? tile.getWorld().getCombinedLight(tile.getPos(), 0) : 15728880;
        body(x, y, z, light);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        switch (tile.facing.getIndex()) {
            case 0 -> GlStateManager.rotate(-90.0F, 1, 0, 0);
            case 1 -> GlStateManager.rotate(90.0F, 1, 0, 0);
            case 3 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            case 5 -> GlStateManager.rotate(-90.0F, 0, 1, 0);
            default -> {}
        }
        GlStateManager.translate(0.0, 0.0, -0.5);
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        MODEL.renderAll();
        GlStateManager.popMatrix();
        if (tile.displayAspect != null && tile.essentia.visSize() != 0) liquid(tile, x, y, z);
    }

    /** the 2/16..14/16 glass body TC4 drew with renderStandardBlock + the essentiareservoir icon */
    static void body(double x, double y, double z, int light) {
        TextureAtlasSprite sp = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("thaumcraft4:blocks/essentiareservoir");
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();
        GlStateManager.color(1, 1, 1, 1);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 65535, light >> 16 & 65535);
        double a = 2 / 16.0, b = 14 / 16.0;
        float u0 = sp.getMinU(), u1 = sp.getMaxU(), v0 = sp.getMinV(), v1 = sp.getMaxV();
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        float[] sh = {0.5F, 1.0F, 0.8F, 0.8F, 0.6F, 0.6F};
        // down, up, north, south, west, east
        face(bb, a, a, a, b, a, a, b, a, b, a, a, b, u0, v0, u1, v1, sh[0]);
        face(bb, a, b, b, b, b, b, b, b, a, a, b, a, u0, v0, u1, v1, sh[1]);
        face(bb, b, a, a, a, a, a, a, b, a, b, b, a, u0, v0, u1, v1, sh[2]);
        face(bb, a, a, b, b, a, b, b, b, b, a, b, b, u0, v0, u1, v1, sh[3]);
        face(bb, a, a, a, a, a, b, a, b, b, a, b, a, u0, v0, u1, v1, sh[4]);
        face(bb, b, a, b, b, a, a, b, b, a, b, b, b, u0, v0, u1, v1, sh[5]);
        t.draw();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private static void face(BufferBuilder bb, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz,
                             double dx, double dy, double dz, float u0, float v0, float u1, float v1, float s) {
        bb.pos(ax, ay, az).tex(u0, v1).color(s, s, s, 1.0F).endVertex();
        bb.pos(bx, by, bz).tex(u1, v1).color(s, s, s, 1.0F).endVertex();
        bb.pos(cx, cy, cz).tex(u1, v0).color(s, s, s, 1.0F).endVertex();
        bb.pos(dx, dy, dz).tex(u0, v0).color(s, s, s, 1.0F).endVertex();
    }

    private void liquid(TileEssentiaReservoir te, double x, double y, double z) {
        TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("thaumcraft4:blocks/animatedglow");
        float level = (float) te.essentia.visSize() / te.maxAmount;
        double x0 = 3 / 16.0, x1 = 13 / 16.0, y0 = 3 / 16.0, y1 = y0 + 10 / 16.0 * level;
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 200, 200);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        float u0 = sprite.getMinU(), u1 = sprite.getMaxU(), v0 = sprite.getMinV(), v1 = sprite.getMaxV();
        float r = te.cr, g = te.cg, b = te.cb;
        quad(bb, x0, y0, x0, x1, y0, x0, x1, y0, x1, x0, y0, x1, u0, v0, u1, v1, r, g, b);
        quad(bb, x0, y1, x1, x1, y1, x1, x1, y1, x0, x0, y1, x0, u0, v0, u1, v1, r, g, b);
        quad(bb, x1, y0, x0, x0, y0, x0, x0, y1, x0, x1, y1, x0, u0, v0, u1, v1, r, g, b);
        quad(bb, x0, y0, x1, x1, y0, x1, x1, y1, x1, x0, y1, x1, u0, v0, u1, v1, r, g, b);
        quad(bb, x0, y0, x0, x0, y0, x1, x0, y1, x1, x0, y1, x0, u0, v0, u1, v1, r, g, b);
        quad(bb, x1, y0, x1, x1, y0, x0, x1, y1, x0, x1, y1, x1, u0, v0, u1, v1, r, g, b);
        t.draw();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void quad(BufferBuilder bb, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz,
                             double dx, double dy, double dz, float u0, float v0, float u1, float v1, float r, float g, float b) {
        bb.pos(ax, ay, az).tex(u0, v1).color(r, g, b, 0.9F).endVertex();
        bb.pos(bx, by, bz).tex(u1, v1).color(r, g, b, 0.9F).endVertex();
        bb.pos(cx, cy, cz).tex(u1, v0).color(r, g, b, 0.9F).endVertex();
        bb.pos(dx, dy, dz).tex(u0, v0).color(r, g, b, 0.9F).endVertex();
    }
}
