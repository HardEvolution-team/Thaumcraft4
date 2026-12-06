package com.electrifiedded.thaumcraft4.client.entity;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import java.util.Random;

/** TC4 RenderEldritchOrb: a spiky star of translucent triangles (the sprite core is the particle FX of stage 14.3). */
public class RenderEldritchOrb extends Render<Entity> {
    public RenderEldritchOrb(RenderManager rm) { super(rm); }

    @Override
    public void doRender(Entity e, double x, double y, double z, float yaw, float pt) {
        Random random = new Random(e.getEntityId());
        float f1 = e.ticksExisted / 80.0F;
        GlStateManager.pushMatrix();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.disableTexture2D();
        GlStateManager.shadeModel(7425);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        GlStateManager.disableAlpha();
        GlStateManager.enableCull();
        GlStateManager.depthMask(false);
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        float grow = Math.min(e.ticksExisted, 10) / 10.0F;
        for (int i = 0; i < 12; i++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(random.nextFloat() * 360.0F, 1, 0, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 1, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 0, 1);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 1, 0, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 1, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F + f1 * 360.0F, 0, 0, 1);
            float fa = (random.nextFloat() * 20.0F + 5.0F) / (30.0F / grow);
            float f4 = (random.nextFloat() * 2.0F + 1.0F) / (30.0F / grow);
            bb.begin(6, DefaultVertexFormats.POSITION_COLOR);
            bb.pos(0, 0, 0).color(255, 255, 255, 255).endVertex();
            bb.pos(-0.866 * f4, fa, -0.5F * f4).color(150, 60, 220, 0).endVertex();
            bb.pos(0.866 * f4, fa, -0.5F * f4).color(150, 60, 220, 0).endVertex();
            bb.pos(0.0, fa, 1.0F * f4).color(150, 60, 220, 0).endVertex();
            bb.pos(-0.866 * f4, fa, -0.5F * f4).color(150, 60, 220, 0).endVertex();
            Tessellator.getInstance().draw();
            GlStateManager.popMatrix();
        }
        GlStateManager.depthMask(true);
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.shadeModel(7424);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();
    }

    @Override protected ResourceLocation getEntityTexture(Entity e) { return null; }
}
