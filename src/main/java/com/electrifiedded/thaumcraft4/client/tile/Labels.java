package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

/** the paper label with an aspect icon (TC4 UtilsFX.renderQuadCenteredFromTexture(label.png) + drawTag) */
public final class Labels {
    private Labels() {}
    private static final ResourceLocation LABEL = new ResourceLocation("thaumcraft4", "textures/models/label.png");

    /** current matrix = block centre column at the machine's base; drawn at (0, y, z) facing -z */
    public static void drawLabel(float y, float z, Aspect aspect) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, y, z);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(LABEL);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX);
        double h = 0.135;
        bb.pos(-h, h, 0).tex(1, 0).endVertex();
        bb.pos(h, h, 0).tex(0, 0).endVertex();
        bb.pos(h, -h, 0).tex(0, 1).endVertex();
        bb.pos(-h, -h, 0).tex(1, 1).endVertex();
        t.draw();
        GlStateManager.translate(0.0F, 0.0F, -0.001F);
        GlStateManager.rotate(180.0F, 0, 1, 0);
        GlStateManager.scale(0.013, -0.013, 0.013);
        AspectRender.drawTag(-8, -8, aspect, 0, false);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
