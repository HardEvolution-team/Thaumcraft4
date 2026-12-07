package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/** TC4 ItemNodeRenderer: aura node / energized node items (blockAiry 0/5) as three crossed animated node quads. */
public class ItemNodeRenderer implements IItemRenderer {
    private static final AspectList ASPECTS = new AspectList().add(Aspect.AIR, 40).add(Aspect.FIRE, 40).add(Aspect.EARTH, 40).add(Aspect.WATER, 40);

    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return item.getMetadata() == 0 || item.getMetadata() == 5; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.scale(2.0, 2.0, 2.0);
        renderCrossed(ASPECTS, NodeType.NORMAL, null);
        GlStateManager.popMatrix();
    }

    /** the three crossed planes TC4 draws for node items / jarred nodes */
    public static void renderCrossed(AspectList aspects, NodeType type, NodeModifier mod) {
        renderItemNode(aspects, type, mod);
        GlStateManager.rotate(90.0F, 0, 1, 0);
        renderItemNode(aspects, type, mod);
        GlStateManager.rotate(90.0F, 1, 0, 0);
        renderItemNode(aspects, type, mod);
    }

    /** TC4 ItemNodeRenderer.renderItemNode */
    public static void renderItemNode(AspectList aspects, NodeType type, NodeModifier mod) {
        if (aspects == null || aspects.size() <= 0) return;
        Entity viewer = Minecraft.getMinecraft().getRenderViewEntity();
        int ticks = viewer != null ? viewer.ticksExisted : 0;
        float alpha = 0.5F;
        if (mod != null) {
            switch (mod) {
                case BRIGHT -> alpha *= 1.5F;
                case PALE -> alpha *= 0.66F;
                case FADING -> alpha *= MathHelper.sin(ticks / 3.0F) * 0.25F + 0.33F;
            }
        }
        GlStateManager.pushMatrix();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003921569F);
        GlStateManager.depthMask(false);
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 220.0F, 220.0F);
        long nt = System.nanoTime();
        float bscale = 0.25F;
        Minecraft.getMinecraft().getTextureManager().bindTexture(TileNodeRenderer.NODETEX);
        int frames = 32;
        int i = (int) ((nt / 40000000L + 1L) % frames);
        int count = 0;
        float scale, average = 0.0F;
        GlStateManager.enableBlend();
        for (Aspect aspect : aspects.getAspects()) {
            if (aspect.getBlend() == 771) alpha *= 1.5F;
            average += aspects.getAmount(aspect);
            GlStateManager.blendFunc(770, aspect.getBlend());
            scale = MathHelper.sin(ticks / (14.0F - count)) * bscale + bscale * 2.0F;
            scale = 0.2F + scale * (aspects.getAmount(aspect) / 50.0F);
            quadStrip(scale, alpha / aspects.size(), frames, 0, i, aspect.getColor());
            count++;
            if (aspect.getBlend() == 771) alpha /= 1.5F;
        }
        average /= aspects.size();
        scale = 0.1F + average / 150.0F;
        int strip = 1;
        switch (type == null ? NodeType.NORMAL : type) {
            case NORMAL -> GlStateManager.blendFunc(770, 1);
            case UNSTABLE -> { GlStateManager.blendFunc(770, 1); strip = 6; }
            case DARK -> { GlStateManager.blendFunc(770, 771); strip = 2; }
            case TAINTED -> { GlStateManager.blendFunc(770, 771); strip = 5; }
            case PURE -> { GlStateManager.blendFunc(770, 1); strip = 4; }
            case HUNGRY -> { scale *= 0.75F; GlStateManager.blendFunc(770, 1); strip = 3; }
        }
        quadStrip(scale, alpha, frames, strip, i, 0xFFFFFF);
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.depthMask(true);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.popMatrix();
    }

    /** TC4 UtilsFX.renderAnimatedQuadStrip: a flat quad in the XY plane showing one frame of the node sheet */
    private static void quadStrip(float scale, float alpha, int frames, int strip, int frame, int color) {
        float f2 = (float) frame / frames, f3 = (frame + 1.0F) / frames, f4 = (float) strip / frames, f5 = (strip + 1.0F) / frames;
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255, a = MathHelper.clamp((int) (alpha * 255.0F), 0, 255);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        buf.pos(-0.5 * scale, 0.5 * scale, 0).tex(f2, f5).color(r, g, b, a).endVertex();
        buf.pos(0.5 * scale, 0.5 * scale, 0).tex(f3, f5).color(r, g, b, a).endVertex();
        buf.pos(0.5 * scale, -0.5 * scale, 0).tex(f3, f4).color(r, g, b, a).endVertex();
        buf.pos(-0.5 * scale, -0.5 * scale, 0).tex(f2, f4).color(r, g, b, a).endVertex();
        t.draw();
    }
}
