package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileNodeEnergized;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** TC4 TileNodeEnergizedRenderer: the node itself, visible without goggles, inside an animated lightning ring. */
public class TileNodeEnergizedRenderer extends TileEntitySpecialRenderer<TileNodeEnergized> {
    private static final ResourceLocation RING = new ResourceLocation("thaumcraft4", "textures/items/lightningringv.png");
    /** lightningringv.png is one row of 16 square frames */
    private static final int FRAMES = 16;

    @Override
    public boolean isGlobalRenderer(TileNodeEnergized te) {
        return true; // the node is drawn larger than its block, like TileNodeRenderer
    }

    @Override
    public void render(TileNodeEnergized tile, double x, double y, double z, float partialTicks, int destroyStage, float alphaIn) {
        Entity viewer = Minecraft.getMinecraft().getRenderViewEntity();
        if (viewer == null) return;
        int seed = tile.getPos().getX();
        TileNodeRenderer.renderNode(viewer, 64.0, true, false, 1.0F, x, y, z, seed, tile.getAuraBase(), tile.getNodeType(), tile.getNodeModifier(), partialTicks);

        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        GlStateManager.disableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 220.0F, 220.0F);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003921569F);
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        bindTexture(RING);
        int frame = (int) Math.floorMod(System.nanoTime() / 40000000L + seed, (long) FRAMES);
        double u0 = (double) frame / FRAMES, u1 = (frame + 1.0) / FRAMES;
        // right = (rx, 0, rz), up = (ux, uy, uz) of the camera
        float s = 0.33F, a = 0.9F;
        float rx = ActiveRenderInfo.getRotationX() * s, rz = ActiveRenderInfo.getRotationZ() * s;
        float ux = ActiveRenderInfo.getRotationYZ() * s, uy = ActiveRenderInfo.getRotationXZ() * s, uz = ActiveRenderInfo.getRotationXY() * s;
        Tessellator tes = Tessellator.getInstance();
        BufferBuilder buf = tes.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        buf.pos(-rx - ux, -uy, -rz - uz).tex(u0, 1).color(1.0F, 1.0F, 1.0F, a).endVertex();
        buf.pos(-rx + ux, uy, -rz + uz).tex(u1, 1).color(1.0F, 1.0F, 1.0F, a).endVertex();
        buf.pos(rx + ux, uy, rz + uz).tex(u1, 0).color(1.0F, 1.0F, 1.0F, a).endVertex();
        buf.pos(rx - ux, -uy, rz - uz).tex(u0, 0).color(1.0F, 1.0F, 1.0F, a).endVertex();
        tes.draw();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.depthMask(true);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}
