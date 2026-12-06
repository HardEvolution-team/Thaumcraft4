package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileCentrifuge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;

/** TC4 TileCentrifugeRenderer / ModelCentrifuge: two fixed end caps and a spinning crossbar. */
public class TileCentrifugeRenderer extends TileEntitySpecialRenderer<TileCentrifuge> {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/centrifuge.png");
    private static final ModelBase BASE = new ModelBase() {};
    private static final ModelRenderer TOP, BOTTOM, CROSSBAR, D1, D2, CORE;

    private static ModelRenderer box(int u, int v, float x, float y, float z, int w, int h, int d) {
        ModelRenderer m = new ModelRenderer(BASE, u, v);
        m.addBox(x, y, z, w, h, d);
        m.setRotationPoint(0, 0, 0);
        m.setTextureSize(64, 32);
        m.mirror = true;
        return m;
    }

    static {
        BASE.textureWidth = 64;
        BASE.textureHeight = 32;
        CROSSBAR = box(16, 0, -4, -1, -1, 8, 2, 2);
        D1 = box(0, 16, 4, -3, -2, 4, 6, 4);
        D2 = box(0, 16, -8, -3, -2, 4, 6, 4);
        CORE = box(0, 0, -1.5F, -4, -1.5F, 3, 8, 3);
        TOP = box(20, 16, -4, -8, -4, 8, 4, 8);
        BOTTOM = box(20, 16, -4, 4, -4, 8, 4, 8);
    }

    @Override
    public void render(TileCentrifuge cf, double x, double y, double z, float pt, int destroyStage, float alpha) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        GlStateManager.color(1, 1, 1, 1);
        TOP.render(0.0625F);
        BOTTOM.render(0.0625F);
        GlStateManager.rotate(cf.rotation + cf.rotationSpeedForRender() * pt, 0, 1, 0);
        CROSSBAR.render(0.0625F);
        D1.render(0.0625F);
        D2.render(0.0625F);
        CORE.render(0.0625F);
        GlStateManager.popMatrix();
    }
}
