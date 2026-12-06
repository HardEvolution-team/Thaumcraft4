package com.electrifiedded.thaumcraft4.client.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/** TC4 RenderSpecialItem: rotating light rays (dragon-death style) + the normal item render. */
public class RenderSpecialItem extends RenderEntityItem {
    public RenderSpecialItem(RenderManager rm) {
        super(rm, Minecraft.getMinecraft().getRenderItem());
        shadowSize = 0.15F;
        shadowOpaque = 0.75F;
    }

    @Override
    public void doRender(EntityItem e, double x, double y, double z, float yaw, float pt) {
        int age = e.getAge();
        float bob = MathHelper.sin((age + pt) / 10.0F + e.hoverStart) * 0.1F + 0.1F;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y + bob + 0.15F, (float) z);
        int q = Minecraft.getMinecraft().gameSettings.fancyGraphics ? 10 : 5;
        RenderHelper.disableStandardItemLighting();
        float f1 = age / 500.0F;
        Random random = new Random(245L);
        GlStateManager.disableTexture2D();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GlStateManager.disableAlpha();
        GlStateManager.enableCull();
        GlStateManager.depthMask(false);
        GlStateManager.pushMatrix();
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        float grow = Math.min(age, 10) / 10.0F;
        for (int i = 0; i < q; i++) {
            GlStateManager.rotate(random.nextFloat() * 360.0F, 1, 0, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 1, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 0, 1);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 1, 0, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F, 0, 1, 0);
            GlStateManager.rotate(random.nextFloat() * 360.0F + f1 * 360.0F, 0, 0, 1);
            float fa = (random.nextFloat() * 20.0F + 5.0F) / 30.0F * grow;
            float f4 = (random.nextFloat() * 2.0F + 1.0F) / 30.0F * grow;
            b.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
            b.pos(0, 0, 0).color(255, 255, 255, 255).endVertex();
            b.pos(-0.866 * f4, fa, -0.5F * f4).color(255, 0, 255, 0).endVertex();
            b.pos(0.866 * f4, fa, -0.5F * f4).color(255, 0, 255, 0).endVertex();
            b.pos(0, fa, f4).color(255, 0, 255, 0).endVertex();
            b.pos(-0.866 * f4, fa, -0.5F * f4).color(255, 0, 255, 0).endVertex();
            t.draw();
        }
        GlStateManager.popMatrix();
        GlStateManager.depthMask(true);
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();
        super.doRender(e, x, y, z, yaw, pt);
    }
}
