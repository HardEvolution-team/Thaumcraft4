package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBobber;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 RenderGolemBobber: vanilla float sprite + line to the fisher golem's hand. */
public class RenderGolemBobber extends Render<EntityGolemBobber> {
    private static final ResourceLocation TEX = new ResourceLocation("textures/particle/particles.png");

    public RenderGolemBobber(RenderManager rm) { super(rm); }

    @Override
    public void doRender(EntityGolemBobber b, double x, double y, double z, float yaw, float pt) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        bindEntityTexture(b);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        float u0 = 8 / 128.0F, u1 = 16 / 128.0F, v0 = 16 / 128.0F, v1 = 24 / 128.0F;
        GlStateManager.rotate(180.0F - renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((renderManager.options.thirdPersonView == 2 ? -1 : 1) * -renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        bb.pos(-0.5, -0.5, 0).tex(u0, v1).normal(0, 1, 0).endVertex();
        bb.pos(0.5, -0.5, 0).tex(u1, v1).normal(0, 1, 0).endVertex();
        bb.pos(0.5, 0.5, 0).tex(u1, v0).normal(0, 1, 0).endVertex();
        bb.pos(-0.5, 0.5, 0).tex(u0, v0).normal(0, 1, 0).endVertex();
        t.draw();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        EntityGolemBase f = b.fisher;
        if (f != null) {
            float yo = (f.prevRenderYawOffset + (f.renderYawOffset - f.prevRenderYawOffset) * pt) * (float) Math.PI / 180.0F;
            double s = MathHelper.sin(yo), c = MathHelper.cos(yo);
            double hx = f.prevPosX + (f.posX - f.prevPosX) * pt - c * 0.25 - s * 0.7;
            double hy = f.prevPosY + f.getEyeHeight() + (f.posY - f.prevPosY) * pt - 0.4;
            double hz = f.prevPosZ + (f.posZ - f.prevPosZ) * pt - s * 0.25 + c * 0.7;
            double bx = b.prevPosX + (b.posX - b.prevPosX) * pt, by = b.prevPosY + (b.posY - b.prevPosY) * pt + 0.25, bz = b.prevPosZ + (b.posZ - b.prevPosZ) * pt;
            double dx = hx - bx, dy = hy - by, dz = hz - bz;
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            bb.begin(3, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i <= 16; i++) {
                float k = i / 16.0F;
                bb.pos(x + dx * k, y + dy * (k * k + k) * 0.5 + 0.25, z + dz * k).color(0, 0, 0, 255).endVertex();
            }
            t.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
        }
        super.doRender(b, x, y, z, yaw, pt);
    }

    @Override protected ResourceLocation getEntityTexture(EntityGolemBobber e) { return TEX; }
}
