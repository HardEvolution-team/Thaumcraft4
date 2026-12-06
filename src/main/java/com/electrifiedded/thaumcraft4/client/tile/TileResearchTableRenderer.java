package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.api.IScribeTools;
import com.electrifiedded.thaumcraft4.research.ResearchNoteData;
import com.electrifiedded.thaumcraft4.research.ResearchNotes;
import com.electrifiedded.thaumcraft4.tiles.TileResearchTable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 TileResearchTableRenderer + ModelResearchTable: double table, inkwell + quill with tools, parchment stack, tinted scroll with notes. */
public class TileResearchTableRenderer extends TileEntitySpecialRenderer<TileResearchTable> {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/restable.png");
    static final ResourceLocation TEX2 = new ResourceLocation("thaumcraft4", "textures/models/restable2.png");
    static final ResourceLocation PARCHMENT = new ResourceLocation("thaumcraft4", "textures/misc/parchment.png");
    static final ResourceLocation QUILL = new ResourceLocation("thaumcraft4", "textures/blocks/tablequill.png");
    static final Model MODEL = new Model();

    static class Model extends ModelBase {
        final ModelRenderer top, leg1, leg2, leg3, leg4, crossbar, inkwell, scrollTube, scrollRibbon;

        Model() {
            textureWidth = 128;
            textureHeight = 64;
            top = box(0, 0, 0, 0, 0, 32, 4, 16, -8, 0, -8);
            leg1 = box(0, 24, 0, 0, 0, 4, 12, 4, -6, 4, -6);
            leg2 = box(0, 24, 0, 0, 0, 4, 12, 4, -6, 4, 2);
            leg3 = box(0, 24, 0, 0, 0, 4, 12, 4, 18, 4, -6);
            leg4 = box(0, 24, 0, 0, 0, 4, 12, 4, 18, 4, 2);
            crossbar = box(24, 24, 0, 0, 0, 24, 4, 4, -4, 10, -2);
            inkwell = box(0, 44, 0, 0, 0, 3, 2, 3, -6, -2, 3);
            scrollTube = box(0, 0, -21, -0.5F, -8, 8, 2, 2, -2, -2, 2);
            scrollTube.rotateAngleY = 10.0F;
            scrollRibbon = box(0, 4, -15.1F, -0.275F, -6.75F, 1, 2, 2, -2, -2, 2);
            scrollRibbon.rotateAngleY = 10.0F;
        }

        private ModelRenderer box(int u, int v, float ox, float oy, float oz, int w, int h, int d, float px, float py, float pz) {
            ModelRenderer m = new ModelRenderer(this, u, v);
            m.addBox(ox, oy, oz, w, h, d);
            m.setRotationPoint(px, py, pz);
            m.setTextureSize(textureWidth, textureHeight);
            m.mirror = true;
            return m;
        }

        void renderAll() {
            for (ModelRenderer m : new ModelRenderer[]{top, leg1, leg2, leg3, leg4, crossbar}) m.render(0.0625F);
        }

        void renderInkwell() {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            inkwell.render(0.0625F);
            GlStateManager.disableBlend();
        }

        void renderScroll(int color) {
            GlStateManager.pushMatrix();
            scrollTube.render(0.0625F);
            GlStateManager.color((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
            GlStateManager.scale(1.2F, 1.2F, 1.2F);
            scrollRibbon.render(0.0625F);
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public void render(TileResearchTable te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        int md = te.getWorld() == null ? 0 : te.getBlockMetadata();
        renderTable(md, te.getStackInSlot(0), te.getStackInSlot(1), x, y, z);
    }

    public static void renderTable(int md, ItemStack tools, ItemStack notes, double x, double y, double z) {
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.0F, (float) z + 0.5F);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        switch (md) {
            case 2 -> GlStateManager.rotate(270.0F, 0, 1, 0);
            case 3 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            default -> { }
        }
        MODEL.renderAll();
        if (!tools.isEmpty() && tools.getItem() instanceof IScribeTools) {
            MODEL.renderInkwell();
            GlStateManager.pushMatrix();
            GlStateManager.rotate(-90.0F, 0, 1, 0);
            GlStateManager.rotate(180.0F, 1, 0, 0);
            GlStateManager.translate(-0.17F, 0.1F, -0.15F);
            GlStateManager.rotate(15.0F, 0, 1, 0);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            mc.getTextureManager().bindTexture(QUILL);
            renderFlat(0.025F);
            GlStateManager.popMatrix();
        }
        for (int a = 0; a < 6; a++) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.1F, -0.01F - a * 0.015F, 0.35F);
            GlStateManager.rotate(90.0F, -1, 0, 0);
            GlStateManager.rotate(15 + a % 3 * 2, 0, 0, 1);
            GlStateManager.scale(0.5F, 0.6F, 0.6F);
            mc.getTextureManager().bindTexture(PARCHMENT);
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            quad(0, 0, 1, 1, 0, -1);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
        if (ResearchNotes.isNotes(notes)) {
            mc.getTextureManager().bindTexture(TEX2);
            ResearchNoteData rd = ResearchNotes.getData(notes);
            MODEL.renderScroll(rd != null ? rd.color : 0x999999);
        }
        GlStateManager.popMatrix();
    }

    private static void quad(double x0, double y0, double x1, double y1, double z, float nz) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        b.pos(x0, y1, z).tex(0, 1).normal(0, 0, nz).endVertex();
        b.pos(x1, y1, z).tex(1, 1).normal(0, 0, nz).endVertex();
        b.pos(x1, y0, z).tex(1, 0).normal(0, 0, nz).endVertex();
        b.pos(x0, y0, z).tex(0, 0).normal(0, 0, nz).endVertex();
        t.draw();
    }

    /** ItemRenderer.renderItemIn2D for a whole texture: front + back faces (edges are not visible at this size). */
    private static void renderFlat(float depth) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        GlStateManager.enableRescaleNormal();
        b.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        b.pos(0, 0, 0).tex(1, 1).normal(0, 0, 1).endVertex();
        b.pos(1, 0, 0).tex(0, 1).normal(0, 0, 1).endVertex();
        b.pos(1, 1, 0).tex(0, 0).normal(0, 0, 1).endVertex();
        b.pos(0, 1, 0).tex(1, 0).normal(0, 0, 1).endVertex();
        b.pos(0, 1, -depth).tex(1, 0).normal(0, 0, -1).endVertex();
        b.pos(1, 1, -depth).tex(0, 0).normal(0, 0, -1).endVertex();
        b.pos(1, 0, -depth).tex(0, 1).normal(0, 0, -1).endVertex();
        b.pos(0, 0, -depth).tex(1, 1).normal(0, 0, -1).endVertex();
        t.draw();
    }
}
