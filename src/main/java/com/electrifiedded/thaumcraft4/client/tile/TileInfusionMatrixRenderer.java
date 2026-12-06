package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import java.util.Random;

/** TC4 TileRunicMatrixRenderer (type 0): eight little runic cubes that spin faster and shake with the instability, a violet overlay when active, a spiky halo while crafting. */
public class TileInfusionMatrixRenderer extends TileEntitySpecialRenderer<TileInfusionMatrix> {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/infuser.png");

    private static class Cube extends ModelBase {
        final ModelRenderer cube;
        Cube(int shift) {
            textureWidth = 64;
            textureHeight = 64;
            cube = new ModelRenderer(this, 0, shift);
            cube.addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);
            cube.setRotationPoint(0, 0, 0);
            cube.setTextureSize(64, 64);
            cube.mirror = true;
        }
        void render() { cube.render(0.0625F); }
    }

    private final Cube model = new Cube(0), over = new Cube(32);

    @Override
    public void render(TileInfusionMatrix is, double x, double y, double z, float pt, int destroyStage, float alpha) {
        renderMatrix(is, x, y, z, pt);
    }

    /** also used for the inventory item (tile == null) */
    public void renderMatrix(TileInfusionMatrix is, double x, double y, double z, float pt) {
        boolean live = is != null && is.getWorld() != null;
        float startUp = live ? is.startUp : 0, ticks = (Minecraft.getMinecraft().getRenderViewEntity() == null ? 0 : Minecraft.getMinecraft().getRenderViewEntity().ticksExisted) + pt;
        boolean active = live && is.active;
        GlStateManager.pushMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
        if (live) {
            GlStateManager.rotate(ticks % 360.0F * startUp, 0, 1, 0);
            GlStateManager.rotate(35.0F * startUp, 1, 0, 0);
            GlStateManager.rotate(45.0F * startUp, 0, 0, 1);
        }
        float instability = live ? Math.min(6.0F, 1.0F + is.instability * 0.66F * (Math.min(is.craftCount, 50) / 50.0F)) : 1.0F;
        GlStateManager.color(1, 1, 1, 1);
        for (int pass = 0; pass < (active ? 2 : 1); pass++) {
            if (pass == 1) {
                GlStateManager.alphaFunc(516, 0.003921569F);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 1);
            }
            for (int a = 0; a < 2; a++)
                for (int b = 0; b < 2; b++)
                    for (int c = 0; c < 2; c++) {
                        float b1 = 0, b2 = 0, b3 = 0;
                        if (active) {
                            b1 = MathHelper.sin((ticks + a * 10) / (15.0F - instability / 2.0F)) * 0.01F * startUp * instability;
                            b2 = MathHelper.sin((ticks + b * 10) / (14.0F - instability / 2.0F)) * 0.01F * startUp * instability;
                            b3 = MathHelper.sin((ticks + c * 10) / (13.0F - instability / 2.0F)) * 0.01F * startUp * instability;
                        }
                        GlStateManager.pushMatrix();
                        GlStateManager.translate(b1 + (a == 0 ? -1 : 1) * 0.25F, b2 + (b == 0 ? -1 : 1) * 0.25F, b3 + (c == 0 ? -1 : 1) * 0.25F);
                        if (a > 0) GlStateManager.rotate(90.0F, a, 0, 0);
                        if (b > 0) GlStateManager.rotate(90.0F, 0, b, 0);
                        if (c > 0) GlStateManager.rotate(90.0F, 0, 0, c);
                        GlStateManager.scale(0.45, 0.45, 0.45);
                        if (pass == 0) {
                            model.render();
                        } else {
                            float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
                            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
                            GlStateManager.color(0.8F, 0.1F, 1.0F, (MathHelper.sin((ticks + a * 2 + b * 3 + c * 4) / 4.0F) * 0.1F + 0.2F) * startUp);
                            over.render();
                            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
                        }
                        GlStateManager.popMatrix();
                    }
            if (pass == 1) {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.color(1, 1, 1, 1);
            }
        }
        GlStateManager.popMatrix();
        if (live && is.crafting) drawHalo(x, y, z, is.craftCount);
    }

    private void drawHalo(double x, double y, double z, int count) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        int q = Minecraft.getMinecraft().gameSettings.fancyGraphics ? 20 : 10;
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder bb = tess.getBuffer();
        RenderHelper.disableStandardItemLighting();
        float f1 = count / 500.0F;
        Random random = new Random(245L);
        GlStateManager.disableTexture2D();
        GlStateManager.shadeModel(7425);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        GlStateManager.disableAlpha();
        GlStateManager.enableCull();
        GlStateManager.depthMask(false);
        GlStateManager.pushMatrix();
        for (int i = 0; i < q; i++) {
            GlStateManager.rotate(random.nextFloat() * 360.0F, 1, 0, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 1, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 0, 1);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 1, 0, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 1, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F + f1 * 360.0F, 0, 0, 1);
            float fa = (random.nextFloat() * 20.0F + 5.0F) / (20.0F / (Math.min(count, 50) / 50.0F));
            float f4 = (random.nextFloat() * 2.0F + 1.0F) / (20.0F / (Math.min(count, 50) / 50.0F));
            bb.begin(6, DefaultVertexFormats.POSITION_COLOR);
            bb.pos(0, 0, 0).color(255, 255, 255, 255).endVertex();
            bb.pos(-0.866 * f4, fa, -0.5F * f4).color(203, 0, 255, 0).endVertex();
            bb.pos(0.866 * f4, fa, -0.5F * f4).color(203, 0, 255, 0).endVertex();
            bb.pos(0.0, fa, 1.0F * f4).color(203, 0, 255, 0).endVertex();
            bb.pos(-0.866 * f4, fa, -0.5F * f4).color(203, 0, 255, 0).endVertex();
            tess.draw();
        }
        GlStateManager.popMatrix();
        GlStateManager.depthMask(true);
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.shadeModel(7424);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.popMatrix();
    }
}
