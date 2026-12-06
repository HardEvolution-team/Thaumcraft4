package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.tiles.TileTubeBuffer;
import com.electrifiedded.thaumcraft4.tiles.TileTubeOneway;
import com.electrifiedded.thaumcraft4.tiles.TileTubeValve;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/** TC4 TileTubeValveRenderer / TileTubeBufferRenderer / TileTubeOnewayRenderer: the valve wheel and the choke / one-way rings (ModelTubeValve = a 2x2x2 rod). */
public final class TileTubeRenderers {
    private TileTubeRenderers() {}

    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/valve.png");

    private static final ModelBase BASE = new ModelBase() {};
    private static final ModelRenderer ROD;

    static {
        BASE.textureWidth = 64;
        BASE.textureHeight = 32;
        ROD = new ModelRenderer(BASE, 0, 10);
        ROD.addBox(-1.0F, 2.0F, -1.0F, 2, 2, 2);
        ROD.setRotationPoint(0, 0, 0);
        ROD.setTextureSize(64, 32);
        ROD.mirror = true;
    }

    private static void orient(EnumFacing f) {
        if (f.getYOffset() == 0) GlStateManager.rotate(90.0F, 0, 1, 0);
        else {
            GlStateManager.rotate(90.0F, -1, 0, 0);
            GlStateManager.rotate(90.0F, f.getYOffset(), 0, 0);
        }
        GlStateManager.rotate(90.0F, f.getXOffset(), f.getYOffset(), f.getZOffset());
    }

    public static class Valve extends TileEntitySpecialRenderer<TileTubeValve> {
        @Override
        public void render(TileTubeValve v, double x, double y, double z, float pt, int destroyStage, float alpha) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
            orient(v.facing);
            GlStateManager.rotate((float) (-v.rotation * 1.5), 0, 1, 0);
            GlStateManager.translate(0.0, -(v.rotation / 360.0F) * 0.12F, 0.0);
            GlStateManager.color(1, 1, 1, 1);
            ROD.render(0.0625F);
            wheel();
            GlStateManager.popMatrix();
        }

        /** the 2D valve wheel (item-style quad, double sided) */
        private void wheel() {
            TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("thaumcraft4:blocks/pipe_valve");
            Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90.0F, 1, 0, 0);
            GlStateManager.disableCull();
            Tessellator t = Tessellator.getInstance();
            BufferBuilder bb = t.getBuffer();
            bb.begin(7, DefaultVertexFormats.POSITION_TEX);
            double h = 0.25;
            float u0 = sprite.getMinU(), u1 = sprite.getMaxU(), v0 = sprite.getMinV(), v1 = sprite.getMaxV();
            bb.pos(-h, h, 0).tex(u1, v0).endVertex();
            bb.pos(h, h, 0).tex(u0, v0).endVertex();
            bb.pos(h, -h, 0).tex(u0, v1).endVertex();
            bb.pos(-h, -h, 0).tex(u1, v1).endVertex();
            t.draw();
            GlStateManager.enableCull();
            GlStateManager.popMatrix();
        }
    }

    public static class Buffer extends TileEntitySpecialRenderer<TileTubeBuffer> {
        @Override
        public void render(TileTubeBuffer b, double x, double y, double z, float pt, int destroyStage, float alpha) {
            if (b.getWorld() == null) return;
            Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
            for (EnumFacing dir : EnumFacing.VALUES) {
                if (b.chokedSides[dir.getIndex()] == 0 || !b.openSides[dir.getIndex()]
                        || ThaumcraftApiHelper.getConnectableTile(b.getWorld(), b.getPos(), dir) == null) continue;
                GlStateManager.pushMatrix();
                GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
                orient(dir.getOpposite());
                GlStateManager.pushMatrix();
                if (b.chokedSides[dir.getIndex()] == 2) GlStateManager.color(1.0F, 0.3F, 0.3F);
                else GlStateManager.color(0.3F, 0.3F, 1.0F);
                GlStateManager.scale(1.2, 1.0, 1.2);
                GlStateManager.translate(0.0, -0.5, 0.0);
                ROD.render(0.0625F);
                GlStateManager.popMatrix();
                GlStateManager.popMatrix();
            }
            GlStateManager.color(1, 1, 1, 1);
        }
    }

    public static class Oneway extends TileEntitySpecialRenderer<TileTubeOneway> {
        @Override
        public void render(TileTubeOneway v, double x, double y, double z, float pt, int destroyStage, float alpha) {
            if (v.getWorld() != null && ThaumcraftApiHelper.getConnectableTile(v.getWorld(), v.getPos(), v.facing.getOpposite()) == null) return;
            Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
            orient(v.facing);
            GlStateManager.pushMatrix();
            GlStateManager.color(0.45F, 0.5F, 1.0F);
            GlStateManager.scale(1.1, 0.5, 1.1);
            GlStateManager.translate(0.0, -0.5, 0.0);
            ROD.render(0.0625F);
            GlStateManager.translate(0.0, -0.25, 0.0);
            ROD.render(0.0625F);
            GlStateManager.translate(0.0, -0.25, 0.0);
            ROD.render(0.0625F);
            GlStateManager.popMatrix();
            GlStateManager.popMatrix();
            GlStateManager.color(1, 1, 1, 1);
        }
    }
}
