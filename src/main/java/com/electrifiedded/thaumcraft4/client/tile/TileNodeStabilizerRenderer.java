package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.tiles.TileNodeConverter;
import com.electrifiedded.thaumcraft4.tiles.TileNodeStabilizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/** TC4 TileNodeStabilizerRenderer + TileNodeConverterRenderer: node_stabilizer.obj lock + 4 pistons, glowing overlay, bubble over a locked node. */
public class TileNodeStabilizerRenderer extends TileEntitySpecialRenderer<TileEntity> {
    static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/node_stabilizer.obj"));
    private static final ResourceLocation STAB = new ResourceLocation("thaumcraft4", "textures/models/node_stabilizer.png");
    private static final ResourceLocation STAB_OVER = new ResourceLocation("thaumcraft4", "textures/models/node_stabilizer_over.png");
    private static final ResourceLocation CONV = new ResourceLocation("thaumcraft4", "textures/models/node_converter.png");
    private static final ResourceLocation CONV_OVER = new ResourceLocation("thaumcraft4", "textures/models/node_converter_over.png");
    private static final ResourceLocation BUBBLE = new ResourceLocation("thaumcraft4", "textures/misc/node_bubble.png");

    private static int ticks() {
        Entity e = Minecraft.getMinecraft().getRenderViewEntity();
        return e != null ? e.ticksExisted : 0;
    }

    private static void bind(ResourceLocation r) { Minecraft.getMinecraft().getTextureManager().bindTexture(r); }

    private static void light(int j) { OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536); }

    @Override
    public void render(TileEntity te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        if (te instanceof TileNodeStabilizer s) renderStabilizer(s, x, y, z, pt);
        else if (te instanceof TileNodeConverter c) renderConverter(c, x, y, z);
    }

    public static void renderStabilizer(TileNodeStabilizer tile, double x, double y, double z, float pt) {
        boolean inWorld = tile.getWorld() != null;
        int lock = inWorld ? (LegacyMetaBlock.meta(tile.getWorld(), tile.getPos()) == 10 ? 2 : 1) : tile.lock;
        int bright = inWorld ? tile.getWorld().getCombinedLight(tile.getPos(), 0) : 15728880;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y, z + 0.5);
        GlStateManager.rotate(90.0F, -1.0F, 0.0F, 0.0F);
        GlStateManager.color(1, 1, 1, 1);
        bind(STAB);
        MODEL.renderPart("lock");
        for (int a = 0; a < 4; a++) {
            GlStateManager.pushMatrix();
            if (inWorld) light(bright);
            GlStateManager.rotate(90 * a, 0, 0, 1);
            GlStateManager.rotate(45.0F, 0, 1, 0);
            GlStateManager.translate(0, 0, tile.count / 100.0F);
            bind(STAB);
            MODEL.renderPart("piston");
            if (lock == 2) GlStateManager.color(1.0F, 0.2F, 0.2F, 1.0F);
            if (inWorld) {
                float scale = MathHelper.sin((ticks() + a * 5) / 3.0F) * 0.1F + 0.9F;
                light(50 + (int) (170.0F * (tile.count / 37.0F * scale)));
            }
            bind(STAB_OVER);
            MODEL.renderPart("piston");
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
        if (tile.count > 0 && inWorld) {
            float a = (MathHelper.sin(ticks() / 8.0F) * 0.1F + 0.5F) * tile.count / 37.0F;
            int c = lock == 1 ? 0xFFFFFF : 0xFF4444;
            GlStateManager.pushMatrix();
            GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003921569F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.depthMask(false);
            GlStateManager.disableLighting();
            bind(BUBBLE);
            GlStateManager.translate(x + 0.5, y + 1.5, z + 0.5);
            net.minecraft.client.renderer.entity.RenderManager rm = Minecraft.getMinecraft().getRenderManager();
            GlStateManager.rotate(-rm.playerViewY, 0, 1, 0);
            GlStateManager.rotate(rm.playerViewX, 1, 0, 0);
            float s = 0.9F;
            Tessellator t = Tessellator.getInstance();
            BufferBuilder b = t.getBuffer();
            b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
            float r = (c >> 16 & 255) / 255F, g = (c >> 8 & 255) / 255F, bl = (c & 255) / 255F;
            b.pos(-s, -s, 0).tex(0, 1).color(r, g, bl, a).endVertex();
            b.pos(s, -s, 0).tex(1, 1).color(r, g, bl, a).endVertex();
            b.pos(s, s, 0).tex(1, 0).color(r, g, bl, a).endVertex();
            b.pos(-s, s, 0).tex(0, 0).color(r, g, bl, a).endVertex();
            t.draw();
            GlStateManager.enableLighting();
            GlStateManager.depthMask(true);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
            GlStateManager.popMatrix();
        }
    }

    private static void statusColour(int status) {
        if (status == 2) GlStateManager.color(1.0F, 0.0F, 0.3F, 1.0F);
        else if (status == 1) GlStateManager.color(1.0F, 0.6F, 0.1F, 1.0F);
        else GlStateManager.color(0.5F, 1.0F, 0.5F, 1.0F);
    }

    public static void renderConverter(TileNodeConverter tile, double x, double y, double z) {
        boolean inWorld = tile.getWorld() != null;
        int bright = inWorld ? tile.getWorld().getCombinedLight(tile.getPos(), 0) : 15728880;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 1.0, z + 0.5);
        bind(CONV);
        GlStateManager.rotate(90.0F, 1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        float v = Math.min(50, tile.count) / 137.0F;
        MODEL.renderPart("lock");
        statusColour(tile.status);
        if (inWorld) {
            float scale = MathHelper.sin(ticks() / 3.0F) * 0.1F + 0.9F;
            light(50 + (int) (170.0F * (v * 2.5F * scale)));
        }
        bind(CONV_OVER);
        MODEL.renderPart("lock");
        GlStateManager.color(1, 1, 1, 1);
        for (int a = 0; a < 4; a++) {
            GlStateManager.pushMatrix();
            if (inWorld) light(bright);
            GlStateManager.rotate(90 * a, 0, 0, 1);
            GlStateManager.rotate(45.0F, 0, 1, 0);
            GlStateManager.translate(0, 0, v);
            bind(CONV);
            MODEL.renderPart("piston");
            statusColour(tile.status);
            if (inWorld) {
                float scale = MathHelper.sin((ticks() + a * 5) / 3.0F) * 0.1F + 0.9F;
                light(50 + (int) (170.0F * (v * 2.5F * scale)));
            }
            bind(CONV_OVER);
            MODEL.renderPart("piston");
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
    }
}
