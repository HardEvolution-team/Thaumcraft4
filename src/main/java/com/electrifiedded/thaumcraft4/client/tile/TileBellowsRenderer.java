package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileBellows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileBellowsRenderer + ModelBellows. */
public class TileBellowsRenderer extends TileEntitySpecialRenderer<TileBellows> {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/bellows.png");
    static final Model MODEL = new Model();

    static class Model extends ModelBase {
        final ModelRenderer bottom, middle, top, bag, nozzle;

        Model() {
            textureWidth = 128;
            textureHeight = 64;
            bottom = part(0, 0, 128, 64, -6, 0, -6, 12, 2, 12, 0, 22, 0);
            middle = part(0, 0, 128, 64, -6, -1, -6, 12, 2, 12, 0, 16, 0);
            top = part(0, 0, 128, 64, -6, 0, -6, 12, 2, 12, 0, 8, 0);
            bag = part(48, 0, 64, 32, -10, -12.03333F, -10, 20, 24, 20, 0, 16, 0);
            nozzle = part(0, 36, 128, 64, -2, -2, 0, 4, 4, 2, 0, 16, 6);
        }

        private ModelRenderer part(int u, int v, int tw, int th, float x, float y, float z, int w, int h, int d, float px, float py, float pz) {
            ModelRenderer m = new ModelRenderer(this, u, v);
            m.addBox(x, y, z, w, h, d);
            m.setRotationPoint(px, py, pz);
            m.setTextureSize(tw, th);
            m.mirror = true;
            return m;
        }
    }

    private static void translateFromOrientation(double x, double y, double z, int orientation) {
        GlStateManager.translate((float) x + 0.5F, (float) y - 0.5F, (float) z + 0.5F);
        switch (orientation) {
            case 0 -> { GlStateManager.translate(0.0F, 1.0F, -1.0F); GlStateManager.rotate(90.0F, 1, 0, 0); }
            case 1 -> { GlStateManager.translate(0.0F, 1.0F, 1.0F); GlStateManager.rotate(270.0F, 1, 0, 0); }
            case 2 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(270.0F, 0, 1, 0);
            case 5 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            default -> {}
        }
    }

    /** @param orientation 1.7 side index; scale = inflation 0..1 */
    public static void renderBellows(double x, double y, double z, int orientation, float scale) {
        float tscale = 0.125F + scale * 0.875F;
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        translateFromOrientation(x, y, z, orientation);
        GlStateManager.translate(0.0F, 1.0F, 0.0F);
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.5F, (scale + 0.1F) / 2.0F, 0.5F);
        MODEL.bag.setRotationPoint(0.0F, 0.5F, 0.0F);
        MODEL.bag.render(0.0625F);
        GlStateManager.popMatrix();
        GlStateManager.translate(0.0F, -1.0F, 0.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, -tscale / 2.0F + 0.5F, 0.0F);
        MODEL.top.render(0.0625F);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, tscale / 2.0F - 0.5F, 0.0F);
        MODEL.bottom.render(0.0625F);
        GlStateManager.popMatrix();
        MODEL.middle.render(0.0625F);
        MODEL.nozzle.render(0.0625F);
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    @Override
    public void render(TileBellows te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        renderBellows(x, y, z, te.orientation, te.inflation);
    }

    /** the inventory/hand model: pumping with the player's tick, nozzle to the north */
    public static void renderItem() {
        float scale = MathHelper.sin(Minecraft.getMinecraft().player.ticksExisted / 8.0F) * 0.3F + 0.7F;
        renderBellows(0, 0, 0, 2, scale);
    }
}
