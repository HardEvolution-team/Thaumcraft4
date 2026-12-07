package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.blocks.BlockCustomPlant;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileEtherealBloom;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** TC4 TileEtherealBloomRenderer: growing glowing flower (stalk, leaves, petals, crystal core, vis strip) driven by growthCounter. */
public class TileEtherealBloomRenderer extends TileEntitySpecialRenderer<TileEtherealBloom> {
    private static final ResourceLocation CRYSTAL = new ResourceLocation("thaumcraft4", "textures/models/crystalcapacitor.png");

    @Override
    public void render(TileEtherealBloom tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        BlockCustomPlant block = (BlockCustomPlant) ConfigBlocks.blockCustomPlant;
        float rc1 = tile.growthCounter + pt, rc2 = rc1, rc3 = rc1 - 33.0F, rc4 = rc1 - 66.0F;
        rc1 = Math.min(rc1, 100.0F);
        rc2 = Math.min(rc2, 50.0F);
        rc3 = Math.max(0.0F, Math.min(rc3, 33.0F));
        rc4 = Math.max(0.0F, Math.min(rc4, 33.0F));
        float scale1 = rc1 / 100.0F, scale2 = rc2 / 60.0F + 0.1666666F, scale3 = rc3 / 33.0F, scale4 = rc4 / 33.0F * 0.7F;

        GlStateManager.pushMatrix();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003921569F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        GlStateManager.disableLighting();
        // vis strip
        GlStateManager.pushMatrix();
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        bindTexture(TileNodeRenderer.NODETEX);
        TileNodeRenderer.renderFacingStrip(x + 0.5, y + scale1, z + 0.5, 0.0F, scale1, 1.0F, 6, tile.counter % 32, 11197951);
        GlStateManager.enableCull();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
        // crystal core
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5 - scale4 / 8.0F, y + scale1 - scale4 / 6.0F, z + 0.5 - scale4 / 8.0F);
        GlStateManager.scale(scale4 / 4.0F, scale4 / 3.0F, scale4 / 4.0F);
        bindTexture(CRYSTAL);
        cube();
        GlStateManager.popMatrix();
        // lower leaves
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.25, z + 0.5);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        for (int a = 0; a < 4; a++) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(scale3, scale1, scale3);
            GlStateManager.rotate(90 * a, 0, 1, 0);
            quad(block.iconLeaves, 1.0F);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
        // petals
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.6, z + 0.5);
        GlStateManager.rotate(45.0F, 0, 1, 0);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        for (int a = 0; a < 4; a++) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(scale4, scale1 * 0.7F, scale4);
            GlStateManager.rotate(90 * a, 0, 1, 0);
            quad(block.iconLeaves, 1.0F);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
        // stalk
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        for (int a = 0; a < 4; a++) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0, (1.0F - scale1) / 2.0F, 0.0);
            GlStateManager.scale(scale2, scale1, scale2);
            GlStateManager.rotate(90 * a, 0, 1, 0);
            quad(block.iconStalk, 1.0F);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.popMatrix();
    }

    /** TC4 UtilsFX.renderQuadCenteredFromIcon(blend = 771 additive-alpha) */
    private void quad(com.electrifiedded.archaiclib.v1710.api.client.IIcon icon, float opacity) {
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 200, 200);
        float u1 = icon.getMaxU(), v2 = icon.getMinV(), u3 = icon.getMinU(), v4 = icon.getMaxV();
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        bb.pos(-0.5, 0.5, 0).tex(u1, v4).color(1, 1, 1, opacity).endVertex();
        bb.pos(0.5, 0.5, 0).tex(u3, v4).color(1, 1, 1, opacity).endVertex();
        bb.pos(0.5, -0.5, 0).tex(u3, v2).color(1, 1, 1, opacity).endVertex();
        bb.pos(-0.5, -0.5, 0).tex(u1, v2).color(1, 1, 1, opacity).endVertex();
        t.draw();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
    }

    /** TC4 ModelCube: a 16x16x16 box (texture 64x32, UV origin 0,0) scaled by 1/16 around the block centre. */
    private void cube() {
        float s = 0.5F, w = 64.0F, h = 32.0F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        // simple full-face mapping of the 4 side tiles of the box net (top/bottom use the upper strip)
        for (int f = 0; f < 6; f++) {
            float u0, v0;
            switch (f) { case 0 -> { u0 = 16; v0 = 16; } case 1 -> { u0 = 48; v0 = 16; } case 2 -> { u0 = 32; v0 = 16; }
                         case 3 -> { u0 = 0; v0 = 16; } case 4 -> { u0 = 16; v0 = 0; } default -> { u0 = 32; v0 = 0; } }
            float ua = u0 / w, ub = (u0 + 16) / w, va = v0 / h, vb = (v0 + 16) / h;
            float[][] c = switch (f) {
                case 0 -> new float[][]{{-s, s, -s}, {s, s, -s}, {s, -s, -s}, {-s, -s, -s}};
                case 1 -> new float[][]{{s, s, s}, {-s, s, s}, {-s, -s, s}, {s, -s, s}};
                case 2 -> new float[][]{{s, s, -s}, {s, s, s}, {s, -s, s}, {s, -s, -s}};
                case 3 -> new float[][]{{-s, s, s}, {-s, s, -s}, {-s, -s, -s}, {-s, -s, s}};
                case 4 -> new float[][]{{-s, s, s}, {s, s, s}, {s, s, -s}, {-s, s, -s}};
                default -> new float[][]{{-s, -s, -s}, {s, -s, -s}, {s, -s, s}, {-s, -s, s}};
            };
            bb.pos(c[0][0], c[0][1], c[0][2]).tex(ua, va).color(1, 1, 1, 1).endVertex();
            bb.pos(c[1][0], c[1][1], c[1][2]).tex(ub, va).color(1, 1, 1, 1).endVertex();
            bb.pos(c[2][0], c[2][1], c[2][2]).tex(ub, vb).color(1, 1, 1, 1).endVertex();
            bb.pos(c[3][0], c[3][1], c[3][2]).tex(ua, vb).color(1, 1, 1, 1).endVertex();
        }
        t.draw();
    }
}
