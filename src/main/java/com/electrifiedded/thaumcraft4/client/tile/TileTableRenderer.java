package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileTable;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;

/** TC4 TileTableRenderer + ModelTable (metas 0/1; the research-table half 6-13 is drawn by its main block). */
public class TileTableRenderer extends TileEntitySpecialRenderer<TileTable> {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/table.png");
    static final Model MODEL = new Model();

    static class Model extends ModelBase {
        final ModelRenderer top, leg1, leg2, crossbar;

        Model() {
            textureWidth = 64;
            textureHeight = 32;
            top = box(0, 0, 16, 4, 16, -8, 0, -8);
            leg1 = box(0, 20, 4, 8, 4, 2, 4, -2);
            leg2 = box(0, 20, 4, 8, 4, -6, 4, -2);
            crossbar = box(16, 20, 16, 4, 8, -8, 12, -4);
        }

        private ModelRenderer box(int u, int v, int w, int h, int d, float px, float py, float pz) {
            ModelRenderer m = new ModelRenderer(this, u, v);
            m.addBox(0, 0, 0, w, h, d);
            m.setRotationPoint(px, py, pz);
            m.setTextureSize(textureWidth, textureHeight);
            m.mirror = true;
            return m;
        }

        void renderAll() {
            top.render(0.0625F);
            leg1.render(0.0625F);
            leg2.render(0.0625F);
            crossbar.render(0.0625F);
        }
    }

    @Override
    public void render(TileTable te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        int md = te == null || te.getWorld() == null ? 0 : te.getBlockMetadata();
        if (md < 6) renderTable(x, y, z, md);
    }

    public static void renderTable(double x, double y, double z, int md) {
        GlStateManager.pushMatrix();
        net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.0F, (float) z + 0.5F);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        if (md == 1) GlStateManager.rotate(90.0F, 0, 1, 0);
        GlStateManager.color(1, 1, 1, 1);
        MODEL.renderAll();
        GlStateManager.popMatrix();
    }
}
