package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileJarBrain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileJarRenderer.renderBrain: the brain bobs and turns towards the player, floating in green brine (ModelJar.Brine). */
public class TileJarBrainRenderer extends TileEntitySpecialRenderer<TileJarBrain> {
    private static final ResourceLocation BRAIN = new ResourceLocation("thaumcraft4", "textures/models/brain2.png");
    private static final ResourceLocation BRINE_TEX = new ResourceLocation("thaumcraft4", "textures/models/jarbrine.png");
    private static final ModelBrain MODEL = new ModelBrain();
    private static final Brine BRINE = new Brine();

    private static class Brine extends ModelBase {
        final ModelRenderer box;
        Brine() {
            textureWidth = 64;
            textureHeight = 32;
            box = new ModelRenderer(this, 0, 0);
            box.addBox(-4, -11, -4, 8, 10, 8);
            box.mirror = true;
        }
    }

    @Override
    public void render(TileJarBrain te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        renderBrain(te, x, y, z, pt);
    }

    public static void renderBrain(TileJarBrain te, double x, double y, double z, float pt) {
        Entity v = Minecraft.getMinecraft().getRenderViewEntity();
        float bob = MathHelper.sin((v != null ? v.ticksExisted : 0) / 14.0F) * 0.03F + 0.03F;
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        GlStateManager.translate(x + 0.5, y + 0.01, z + 0.5);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, -0.8F + bob, 0.0F);
        float f2 = te.rota - te.rotb;
        while (f2 >= 3.141593F) f2 -= 6.283185F;
        while (f2 < -3.141593F) f2 += 6.283185F;
        float f3 = te.rotb + f2 * pt;
        GlStateManager.rotate(f3 * 180.0F / 3.141593F, 0, 1, 0);
        GlStateManager.rotate(-90.0F, 0, 1, 0);
        Minecraft.getMinecraft().getTextureManager().bindTexture(BRAIN);
        GlStateManager.scale(0.4F, 0.4F, 0.4F);
        MODEL.render();
        GlStateManager.popMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(BRINE_TEX);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        BRINE.box.render(0.0625F);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }
}
