package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileEldritchPortal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** TC4 TileEldritchPortalRenderer: a camera-facing animated (16 frames) portal sprite (texture is already magenta; TC4's tessellator colour was white) that grows open. */
public class TileEldritchPortalRenderer extends TileEntitySpecialRenderer<TileEldritchPortal> {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/misc/eldritch_portal.png");

    @Override
    public void render(TileEldritchPortal te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        if (te.getWorld() == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        float c = Math.min(30.0F, te.opencount + pt), e = Math.min(5.0F, te.opencount + pt);
        float scale = e / 5.0F, scaley = c / 30.0F;
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        float yaw = mc.getRenderManager().playerViewY, pitch = mc.getRenderManager().playerViewX;
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        GlStateManager.rotate(-yaw, 0, 1, 0);
        GlStateManager.rotate(pitch, 1, 0, 0);
        int frame = (int) (System.nanoTime() / 50000000L) % 16;
        float f2 = frame / 16.0F, f3 = f2 + 0.0625F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        b.pos(-1 * scale, -1 * scaley, 0).tex(f2, 1).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        b.pos(1 * scale, -1 * scaley, 0).tex(f3, 1).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        b.pos(1 * scale, 1 * scaley, 0).tex(f3, 0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        b.pos(-1 * scale, 1 * scaley, 0).tex(f2, 0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        t.draw();
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}
