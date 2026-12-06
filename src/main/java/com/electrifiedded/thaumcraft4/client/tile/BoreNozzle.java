package com.electrifiedded.thaumcraft4.client.tile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/** TC4 ModelBoreBase.renderNozzle: the short pipe stub machines (alembic, ...) show towards a connected non-tube transport. */
public final class BoreNozzle {
    private BoreNozzle() {}
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/Bore.png");
    private static final ModelBase BASE = new ModelBase() {};
    private static final ModelRenderer N1, N2;

    static {
        BASE.textureWidth = 128;
        BASE.textureHeight = 64;
        N1 = new ModelRenderer(BASE, 106, 42);
        N1.addBox(2.5F, -2.0F, -2.0F, 5, 4, 4);
        N1.setRotationPoint(0, 8, 0);
        N1.setTextureSize(128, 64);
        N1.mirror = true;
        N2 = new ModelRenderer(BASE, 106, 51);
        N2.addBox(7.0F, -2.5F, -2.5F, 1, 5, 5);
        N2.setRotationPoint(0, 8, 0);
        N2.setTextureSize(128, 64);
        N2.mirror = true;
    }

    public static void render(double x, double y, double z, EnumFacing dir) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GlStateManager.color(1, 1, 1, 1);
        switch (dir.getIndex()) {
            case 0 -> { GlStateManager.translate(-0.5F, 0.5F, 0.0F); GlStateManager.rotate(90.0F, 0, 0, -1); }
            case 1 -> { GlStateManager.translate(0.5F, 0.5F, 0.0F); GlStateManager.rotate(90.0F, 0, 0, 1); }
            case 2 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            case 3 -> GlStateManager.rotate(270.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            default -> {}
        }
        N1.render(0.0625F);
        N2.render(0.0625F);
        GlStateManager.popMatrix();
    }
}
