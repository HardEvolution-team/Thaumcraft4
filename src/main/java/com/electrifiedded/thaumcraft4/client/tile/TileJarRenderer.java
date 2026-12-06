package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.blocks.BlockJar;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;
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

/** TC4 TileJarRenderer (jar part): the essentia as a glowing coloured block inside the jar and the label with the locked aspect. */
public class TileJarRenderer extends TileEntitySpecialRenderer<TileJarFillable> {
    private static final ResourceLocation LABEL = new ResourceLocation("thaumcraft4", "textures/models/label.png");

    @Override
    public void render(TileJarFillable tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        render(tile, x, y, z, tile.getWorld() == null ? 15728880 : tile.getWorld().getCombinedLight(tile.getPos(), 0));
    }

    /** also used by the inventory item (world == null) */
    public void render(TileJarFillable tile, double x, double y, double z, int light) {
        if (tile.amount > 0 && tile.aspect != null) liquid(tile, x, y, z, light);
        if (tile.aspectFilter != null) label(tile, x, y, z);
    }

    private void liquid(TileJarFillable te, double x, double y, double z, int light) {
        BlockJar jar = (BlockJar) ConfigBlocks.blockJar;
        TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("thaumcraft4:blocks/animatedglow");
        float level = (float) te.amount / te.maxAmount * 0.625F;
        double x0 = 0.25, x1 = 0.75, y0 = 0.0625, y1 = 0.0625 + level;
        int c = te.aspect.getColor();
        float r = (c >> 16 & 255) / 255.0F, g = (c >> 8 & 255) / 255.0F, b = (c & 255) / 255.0F;
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        int bright = Math.max(200, light & 65535);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, bright, Math.max(200, light >> 16 & 65535));
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        float u0 = sprite.getMinU(), u1 = sprite.getMaxU(), v0 = sprite.getMinV(), v1 = sprite.getMaxV();
        // bottom, top, north, south, west, east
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
        bb.pos(ax, ay, az).tex(u0, v1).color(r, g, b, 1).endVertex();
        bb.pos(bx, by, bz).tex(u1, v1).color(r, g, b, 1).endVertex();
        bb.pos(cx, cy, cz).tex(u1, v0).color(r, g, b, 1).endVertex();
        bb.pos(dx, dy, dz).tex(u0, v0).color(r, g, b, 1).endVertex();
    }

    private void label(TileJarFillable tile, double x, double y, double z) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.4, z + 0.5);
        switch (tile.facing) {
            case 3 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(270.0F, 0, 1, 0);
            case 5 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            default -> { }
        }
        // north (facing 2) = -z side in 1.12; the 1.7 model was drawn upside down + mirrored, so the label sits on the -z face looking out
        GlStateManager.rotate(180.0F, 0, 1, 0);
        float rot = (tile.aspectFilter.getTag().hashCode() + tile.getPos().getX() + tile.facing) % 4 - 2;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.0F, -0.315F);
        GlStateManager.rotate(rot, 0, 0, 1);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        bindTexture(LABEL);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX);
        double h = 0.25;
        bb.pos(-h, h, 0).tex(1, 0).endVertex();
        bb.pos(h, h, 0).tex(0, 0).endVertex();
        bb.pos(h, -h, 0).tex(0, 1).endVertex();
        bb.pos(-h, -h, 0).tex(1, 1).endVertex();
        t.draw();
        GlStateManager.translate(0.0F, 0.0F, -0.001F);
        GlStateManager.rotate(180.0F, 0, 1, 0);
        GlStateManager.scale(0.021, -0.021, 0.021);
        AspectRender.drawTag(-8, -8, tile.aspectFilter, 0, false);
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
