package com.electrifiedded.thaumcraft4.client;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

import java.text.DecimalFormat;

/** TC4 UtilsFX.drawTag: tinted aspect icon + small outlined amount at the bottom right. */
public final class AspectRender {
    private static final DecimalFormat FMT = new DecimalFormat("#######.##");

    private AspectRender() {}

    public static void quad(double x, double y, double w, double h) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(x, y + h, 0).tex(0, 1).endVertex();
        b.pos(x + w, y + h, 0).tex(1, 1).endVertex();
        b.pos(x + w, y, 0).tex(1, 0).endVertex();
        b.pos(x, y, 0).tex(0, 0).endVertex();
        t.draw();
    }

    public static void drawTag(int x, int y, Aspect aspect, float amount, boolean outline) {
        Minecraft mc = Minecraft.getMinecraft();
        int c = aspect.getColor();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.alphaFunc(516, 0.003921569F);
        mc.getTextureManager().bindTexture(aspect.getImage());
        GlStateManager.color((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, 1.0F);
        quad(x, y, 16, 16);
        GlStateManager.color(1, 1, 1, 1);
        if (amount > 0) {
            FontRenderer fr = mc.fontRenderer;
            String am = FMT.format(amount);
            int sw = fr.getStringWidth(am);
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            if (outline) {
                for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++)
                    if ((a == 0 || b == 0) && (a != 0 || b != 0)) fr.drawString(am, a + 32 - sw + x * 2, b + 32 - fr.FONT_HEIGHT + y * 2, 0);
            }
            fr.drawString(am, 32 - sw + x * 2, 32 - fr.FONT_HEIGHT + y * 2, 0xFFFFFF);
            GlStateManager.popMatrix();
        }
        GlStateManager.alphaFunc(516, 0.1F);
    }

    public static final net.minecraft.util.ResourceLocation PARTICLES = new net.minecraft.util.ResourceLocation("thaumcraft4", "textures/misc/particles.png");

    /**
     * Full TC4 UtilsFX.drawTag: blend mode, alpha, black-and-white (unknown/placed hex) and the animated bonus spark with
     * its count (research table bonus aspects).
     */
    public static void drawTag(double x, double y, Aspect aspect, float amount, int bonus, double z, int blend, float alpha, boolean bw) {
        if (aspect == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        int c = aspect.getColor();
        float r = (c >> 16 & 255) / 255.0F, g = (c >> 8 & 255) / 255.0F, b = (c & 255) / 255.0F;
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.alphaFunc(516, 0.003921569F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, blend);
        mc.getTextureManager().bindTexture(aspect.getImage());
        if (!bw) GlStateManager.color(r, g, b, alpha);
        else GlStateManager.color(0.1F, 0.1F, 0.1F, alpha * 0.8F);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX);
        bb.pos(x, y + 16, z).tex(0, 1).endVertex();
        bb.pos(x + 16, y + 16, z).tex(1, 1).endVertex();
        bb.pos(x + 16, y, z).tex(1, 0).endVertex();
        bb.pos(x, y, z).tex(0, 0).endVertex();
        t.draw();
        GlStateManager.color(1, 1, 1, 1);
        FontRenderer fr = mc.fontRenderer;
        if (amount > 0) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            String am = FMT.format(amount);
            int sw = fr.getStringWidth(am);
            if (blend > 1) for (int a = -1; a <= 1; a++) for (int e = -1; e <= 1; e++)
                if ((a == 0 || e == 0) && (a != 0 || e != 0)) fr.drawString(am, a + 32 - sw + (int) x * 2, e + 32 - fr.FONT_HEIGHT + (int) y * 2, 0);
            fr.drawString(am, 32 - sw + (int) x * 2, 32 - fr.FONT_HEIGHT + (int) y * 2, 0xFFFFFF);
            GlStateManager.popMatrix();
        }
        if (bonus > 0) {
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            mc.getTextureManager().bindTexture(PARTICLES);
            GlStateManager.color(1, 1, 1, 1);
            int px = 16 * (mc.player.ticksExisted % 16);
            float f = 0.00390625F;
            bb.begin(7, DefaultVertexFormats.POSITION_TEX);
            double qx = (int) x - 4, qy = (int) y - 4;
            bb.pos(qx, qy + 16, z).tex(px * f, (80 + 16) * f).endVertex();
            bb.pos(qx + 16, qy + 16, z).tex((px + 16) * f, (80 + 16) * f).endVertex();
            bb.pos(qx + 16, qy, z).tex((px + 16) * f, 80 * f).endVertex();
            bb.pos(qx, qy, z).tex(px * f, 80 * f).endVertex();
            t.draw();
            if (bonus > 1) {
                GlStateManager.scale(0.5F, 0.5F, 0.5F);
                String am = "" + bonus;
                int sw = fr.getStringWidth(am) / 2;
                if (blend > 1) for (int a = -1; a <= 1; a++) for (int e = -1; e <= 1; e++)
                    if ((a == 0 || e == 0) && (a != 0 || e != 0)) fr.drawString(am, 8 - sw + a + (int) x * 2, 15 + e - fr.FONT_HEIGHT + (int) y * 2, 0);
                fr.drawString(am, 8 - sw + (int) x * 2, 15 - fr.FONT_HEIGHT + (int) y * 2, 0xFFFFFF);
            }
            GlStateManager.popMatrix();
        }
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.popMatrix();
    }
}
