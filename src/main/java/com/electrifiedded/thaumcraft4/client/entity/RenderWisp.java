package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.entities.monster.EntityWisp;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;

/** TC4 RenderWisp: an animated aspect-tinted billboard (wisp.png, 4x4 frames) plus a pulsing white core (particles.png row 5). */
public class RenderWisp extends Render<EntityWisp> {
    private static final ResourceLocation WISP = new ResourceLocation("thaumcraft4", "textures/misc/wisp.png");
    public static final ResourceLocation PARTICLES = new ResourceLocation("thaumcraft4", "textures/misc/particles.png");

    public RenderWisp(RenderManager rm) {
        super(rm);
        shadowSize = 0.0F;
    }

    /** camera-facing quad of half-size s at (x,y,z) */
    public static void billboard(BufferBuilder b, float x, float y, float z, float s, float u0, float u1, float v0, float v1,
                                 float r, float g, float bl, float a) {
        float f1 = ActiveRenderInfo.getRotationX(), f2 = ActiveRenderInfo.getRotationXZ(), f3 = ActiveRenderInfo.getRotationZ(),
                f4 = ActiveRenderInfo.getRotationYZ(), f5 = ActiveRenderInfo.getRotationXY();
        b.pos(x - f1 * s - f4 * s, y - f2 * s, z - f3 * s - f5 * s).tex(u1, v1).color(r, g, bl, a).lightmap(240, 240).endVertex();
        b.pos(x - f1 * s + f4 * s, y + f2 * s, z - f3 * s + f5 * s).tex(u1, v0).color(r, g, bl, a).lightmap(240, 240).endVertex();
        b.pos(x + f1 * s + f4 * s, y + f2 * s, z + f3 * s + f5 * s).tex(u0, v0).color(r, g, bl, a).lightmap(240, 240).endVertex();
        b.pos(x + f1 * s - f4 * s, y - f2 * s, z + f3 * s - f5 * s).tex(u0, v1).color(r, g, bl, a).lightmap(240, 240).endVertex();
    }

    @Override
    public void doRender(EntityWisp e, double x, double y, double z, float yaw, float pt) {
        if (e.getHealth() <= 0.0F) return;
        Color color = new Color(0);
        Aspect a = Aspect.getAspect(e.getType());
        if (a != null) color = new Color(a.getColor());
        float fx = (float) x, fy = (float) y + 0.45F, fz = (float) z;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        GlStateManager.pushMatrix();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        GlStateManager.disableLighting();
        bindTexture(WISP);
        int i = e.ticksExisted % 16;
        float u0 = (i % 4) / 4.0F, u1 = (i % 4 + 0.99F) / 4.0F, v0 = (i / 4) / 4.0F, v1 = (i / 4 + 0.99F) / 4.0F;
        b.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
        if (e.hurtTime > 0) billboard(b, fx, fy, fz, 1.0F, u0, u1, v0, v1, 1.0F, color.getGreen() / 300.0F, color.getBlue() / 300.0F, 1.0F);
        else billboard(b, fx, fy, fz, 1.0F, u0, u1, v0, v1, color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F);
        t.draw();
        GlStateManager.alphaFunc(516, 0.003921569F);
        bindTexture(PARTICLES);
        int qq = e.ticksExisted % 16;
        float s = 0.4F + MathHelper.sin((e.ticksExisted + pt) / 10.0F) * 0.1F;
        b.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
        billboard(b, fx, fy, fz, s, qq / 16.0F, (qq + 1) / 16.0F, 5.0F / 16.0F, 6.0F / 16.0F, 1, 1, 1, 1);
        t.draw();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableLighting();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    @Override protected ResourceLocation getEntityTexture(EntityWisp e) { return WISP; }
}
