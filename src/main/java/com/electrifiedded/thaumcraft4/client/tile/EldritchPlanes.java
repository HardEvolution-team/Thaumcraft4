package com.electrifiedded.thaumcraft4.client.tile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/**
 * The "end portal" tunnel look of TC4's eldritch planes (obelisk, locking mechanism, void). TC4 used 16 GL_EYE_LINEAR
 * texgen layers; this draws a handful of scrolling, rotating layers on the face instead (no parallax) — cheap and
 * with the same tunnel.png / particlefield.png textures.
 */
final class EldritchPlanes {
    private static final ResourceLocation TUNNEL = new ResourceLocation("thaumcraft4", "textures/misc/tunnel.png");
    private static final ResourceLocation FIELD = new ResourceLocation("thaumcraft4", "textures/misc/particlefield.png");
    private static final int LAYERS = 6;

    private EldritchPlanes() {}

    /**
     * @param face 0 down, 1 up, 2 north(-z), 3 south(+z), 4 west(-x), 5 east(+x): which side of the unit cube at (x,y,z)
     * @param h    height in blocks (the obelisk uses a 3-tall plane)
     * @param off  how far the plane sits inside the block (TC4: 0.99 for the obelisk planes)
     */
    static void draw(int face, double x, double y, double z, float h, float off) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.getRenderViewEntity() == null) return;
        boolean near = (x + 0.5) * (x + 0.5) + (y + 0.5) * (y + 0.5) + (z + 0.5) * (z + 0.5) < 1024.0;
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        float t = (System.currentTimeMillis() % 700000L) / 250000.0F;
        Random random = new Random(31100L);
        int layers = near ? LAYERS : 1;
        for (int i = 0; i < layers; i++) {
            float r, g, b, a = 1.0F;
            if (i == 0) {
                mc.getTextureManager().bindTexture(TUNNEL);
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                r = g = b = 1.0F; a = 0.9F;
            } else {
                mc.getTextureManager().bindTexture(FIELD);
                GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                float k = 1.0F / (LAYERS + 1 - i);
                r = (random.nextFloat() * 0.5F + 0.1F) * k * 3.0F;
                g = (random.nextFloat() * 0.5F + 0.4F) * k * 3.0F;
                b = (random.nextFloat() * 0.5F + 0.5F) * k * 3.0F;
            }
            float sc = i == 0 ? 0.5F : 0.35F + 0.12F * i;
            float ang = (i * i * 4321 + i * 9) * 2.0F;
            double ca = Math.cos(Math.toRadians(ang)), sa = Math.sin(Math.toRadians(ang));
            float sx = (i % 2 == 0 ? 1 : -1) * t * (0.4F + 0.2F * i), sy = t * (0.8F + 0.3F * i);
            Tessellator tess = Tessellator.getInstance();
            BufferBuilder bb = tess.getBuffer();
            bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
            double[][] c = corners(face, x, y, z, h, off);
            double[][] uv = {{0, 0}, {1, 0}, {1, h}, {0, h}};
            for (int v = 0; v < 4; v++) {
                double u0 = (uv[v][0] - 0.5) * sc, v0 = (uv[v][1] - 0.5) * sc;
                double u = 0.5 + u0 * ca - v0 * sa + sx, w = 0.5 + u0 * sa + v0 * ca + sy;
                bb.pos(c[v][0], c[v][1], c[v][2]).tex(u, w).color(r, g, b, a).endVertex();
            }
            tess.draw();
        }
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableFog();
        GlStateManager.enableLighting();
    }

    private static double[][] corners(int face, double x, double y, double z, float h, float off) {
        double o = off, i = 1 - off;
        return switch (face) {
            case 0 -> new double[][]{{x, y + o, z}, {x + 1, y + o, z}, {x + 1, y + o, z + h}, {x, y + o, z + h}};
            case 1 -> new double[][]{{x, y + i, z + h}, {x + 1, y + i, z + h}, {x + 1, y + i, z}, {x, y + i, z}};
            case 2 -> new double[][]{{x + 1, y, z + o}, {x, y, z + o}, {x, y + h, z + o}, {x + 1, y + h, z + o}};
            case 3 -> new double[][]{{x, y, z + i}, {x + 1, y, z + i}, {x + 1, y + h, z + i}, {x, y + h, z + i}};
            case 4 -> new double[][]{{x + o, y, z}, {x + o, y, z + 1}, {x + o, y + h, z + 1}, {x + o, y + h, z}};
            default -> new double[][]{{x + i, y, z + 1}, {x + i, y, z}, {x + i, y + h, z}, {x + i, y + h, z + 1}};
        };
    }
}
