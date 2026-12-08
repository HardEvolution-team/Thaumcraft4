package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.blocks.BlockMirror;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileMirror;
import com.electrifiedded.thaumcraft4.tiles.TileMirrorEssentia;
import com.electrifiedded.thaumcraft4.tiles.TileMirrorLink;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * TC4 TileMirrorRenderer: the 1/16-thick frame (the block icon extruded), a glass pane in front of it and, while the link is up
 * and the mirror is in view, the animated tunnel planes (MirrorPlanes, generated) behind the pane. Instability makes the pane shake.
 */
public class TileMirrorRenderer extends TileEntitySpecialRenderer<TileMirrorLink> {
    private static final ResourceLocation PANE = new ResourceLocation("thaumcraft4", "textures/blocks/mirrorpane.png");
    private static final ResourceLocation PANE_OPEN = new ResourceLocation("thaumcraft4", "textures/blocks/mirrorpanetrans.png");

    @Override
    public void render(TileMirrorLink te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        int orientation = te.getBlockMetadata() % 6;
        float instability = 0.0F;
        if (te instanceof TileMirror tm && tm.instability > 0) instability = mc.world.rand.nextFloat() * (tm.instability / 10000.0F);
        int light = te.getWorld().getCombinedLight(te.getPos(), 0);
        boolean open = false;
        if (te.linked && mc.player != null && TileNodeRenderer.isVisibleTo(1.5F, mc.player, te.getPos().getX(), te.getPos().getY(), te.getPos().getZ())) {
            open = true;
            MirrorPlanes p = MirrorPlanes.I;
            GlStateManager.pushMatrix();
            GlStateManager.disableFog();
            GlStateManager.disableCull();
            switch (orientation) {
                case 0 -> p.drawPlaneYPos(x, y, z, pt);
                case 1 -> p.drawPlaneYNeg(x, y, z, pt);
                case 2 -> p.drawPlaneZPos(x, y, z, pt);
                case 3 -> p.drawPlaneZNeg(x, y, z, pt);
                case 4 -> p.drawPlaneXPos(x, y, z, pt);
                default -> p.drawPlaneXNeg(x, y, z, pt);
            }
            GlStateManager.enableCull();
            GlStateManager.enableFog();
            GlStateManager.popMatrix();
        }
        // glass pane
        GlStateManager.pushMatrix();
        translate(x, y, z, orientation, 0.02F + instability);
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 65535, light >> 16);
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(open ? PANE_OPEN : PANE);
        quad(0, 1);
        GlStateManager.popMatrix();
        // frame
        GlStateManager.pushMatrix();
        translate(x, y, z, orientation, 0.0F);
        IIcon icon = te instanceof TileMirrorEssentia ? ((BlockMirror) ConfigBlocks.blockMirror).iconEss : ((BlockMirror) ConfigBlocks.blockMirror).icon;
        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        extruded(icon, 0.0625F);
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    /** 1.7 UtilsFX.renderQuadFromTexture for a single frame: a unit quad at z = 0 */
    static void quad(float u0, float u1) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        b.pos(0, 0, 0).tex(u0, 1).endVertex();
        b.pos(1, 0, 0).tex(u1, 1).endVertex();
        b.pos(1, 1, 0).tex(u1, 0).endVertex();
        b.pos(0, 1, 0).tex(u0, 0).endVertex();
        t.draw();
    }

    /** the sprite as a plain unit quad at z = 0 (gui icon) */
    static void flat(IIcon icon) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        b.pos(0, 0, 0).tex(icon.getMinU(), icon.getMaxV()).endVertex();
        b.pos(1, 0, 0).tex(icon.getMaxU(), icon.getMaxV()).endVertex();
        b.pos(1, 1, 0).tex(icon.getMaxU(), icon.getMinV()).endVertex();
        b.pos(0, 1, 0).tex(icon.getMinU(), icon.getMinV()).endVertex();
        t.draw();
    }

    /** 1.7 ItemRenderer.renderItemIn2D: the sprite as a card of the given thickness, front at z = 0, back at z = -thickness */
    static void extruded(IIcon icon, float thickness) {
        float u0 = icon.getMinU(), u1 = icon.getMaxU(), v0 = icon.getMinV(), v1 = icon.getMaxV();
        float uc = (u0 + u1) / 2, vc = (v0 + v1) / 2;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        b.pos(0, 0, 0).tex(u1, v1).endVertex();
        b.pos(1, 0, 0).tex(u0, v1).endVertex();
        b.pos(1, 1, 0).tex(u0, v0).endVertex();
        b.pos(0, 1, 0).tex(u1, v0).endVertex();
        b.pos(0, 1, -thickness).tex(u1, v0).endVertex();
        b.pos(1, 1, -thickness).tex(u0, v0).endVertex();
        b.pos(1, 0, -thickness).tex(u0, v1).endVertex();
        b.pos(0, 0, -thickness).tex(u1, v1).endVertex();
        // edges
        b.pos(0, 0, 0).tex(uc, vc).endVertex(); b.pos(0, 0, -thickness).tex(uc, vc).endVertex();
        b.pos(1, 0, -thickness).tex(uc, vc).endVertex(); b.pos(1, 0, 0).tex(uc, vc).endVertex();
        b.pos(0, 1, 0).tex(uc, vc).endVertex(); b.pos(1, 1, 0).tex(uc, vc).endVertex();
        b.pos(1, 1, -thickness).tex(uc, vc).endVertex(); b.pos(0, 1, -thickness).tex(uc, vc).endVertex();
        b.pos(0, 0, 0).tex(uc, vc).endVertex(); b.pos(0, 1, 0).tex(uc, vc).endVertex();
        b.pos(0, 1, -thickness).tex(uc, vc).endVertex(); b.pos(0, 0, -thickness).tex(uc, vc).endVertex();
        b.pos(1, 0, 0).tex(uc, vc).endVertex(); b.pos(1, 0, -thickness).tex(uc, vc).endVertex();
        b.pos(1, 1, -thickness).tex(uc, vc).endVertex(); b.pos(1, 1, 0).tex(uc, vc).endVertex();
        t.draw();
    }

    private static void translate(double x, double y, double z, int orientation, float off) {
        switch (orientation) {
            case 0 -> { GlStateManager.translate(x, y + 1, z + 1); GlStateManager.rotate(-90, 1, 0, 0); }
            case 1 -> { GlStateManager.translate(x, y, z); GlStateManager.rotate(90, 1, 0, 0); }
            case 2 -> GlStateManager.translate(x, y, z + 1);
            case 3 -> { GlStateManager.translate(x + 1, y, z); GlStateManager.rotate(180, 0, 1, 0); }
            case 4 -> { GlStateManager.translate(x + 1, y, z + 1); GlStateManager.rotate(90, 0, 1, 0); }
            default -> { GlStateManager.translate(x, y, z); GlStateManager.rotate(-90, 0, 1, 0); }
        }
        GlStateManager.translate(0, 0, -off);
    }
}
