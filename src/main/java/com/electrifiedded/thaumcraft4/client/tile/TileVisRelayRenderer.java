package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.api.visnet.TileVisNode;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.tiles.TileVisRelay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/** TC4 TileVisRelayRenderer: vis_relay.obj (base ring, floating ring, glowing crystal tinted by the attunement) + a beam to the parent. */
public class TileVisRelayRenderer extends TileEntitySpecialRenderer<TileVisRelay> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/vis_relay.obj"));
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/vis_relay.png");

    public static void renderRelay(int facing, int color, boolean linked, float pt, boolean pedestalOnly, double x, double y, double z) {
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        int ticks = Minecraft.getMinecraft().player == null ? 0 : Minecraft.getMinecraft().player.ticksExisted;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        switch (facing) {
            case 0 -> GlStateManager.rotate(-90.0F, 1, 0, 0);
            case 1 -> GlStateManager.rotate(90.0F, 1, 0, 0);
            case 3 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            case 5 -> GlStateManager.rotate(-90.0F, 0, 1, 0);
            default -> { }
        }
        GlStateManager.rotate(180.0F, 1, 0, 0);
        GlStateManager.rotate(45.0F, 0, 0, 1);
        GlStateManager.color(1, 1, 1, 1);
        bind(TEX);
        if (!pedestalOnly) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.75, 0.75, 0.75);
            GlStateManager.translate(0.0, 0.0, -0.16);
            MODEL.renderPart("RingBase");
            GlStateManager.popMatrix();
        } else {
            GlStateManager.translate(0, 0, 0.5);
        }
        MODEL.renderPart("RingFloat");
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        if (color >= 0) {
            int c = TileVisRelay.colors[color];
            GlStateManager.color((c >> 16 & 255) / 200.0F, (c >> 8 & 255) / 200.0F, (c & 255) / 200.0F);
        }
        float scale = MathHelper.sin((ticks + pt) / 2.0F) * 0.05F + 0.95F;
        int j = (linked ? 50 : 0) + (int) (150.0F * scale);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
        MODEL.renderPart("Crystal");
        GlStateManager.disableBlend();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.popMatrix();
    }

    private static void bind(ResourceLocation r) { Minecraft.getMinecraft().getTextureManager().bindTexture(r); }

    @Override
    public void render(TileVisRelay tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        boolean linked = VisNetHandler.isNodeValid(tile.getParent());
        renderRelay(tile.getWorld() == null ? 1 : tile.orientation, tile.color, linked, pt, false, x, y, z);
        if (linked) drawBeam(tile, tile.getParent().get(), x, y, z);
    }

    /** TC4 beamPower: a glowing line from the parent to this relay (pulses brighten it) */
    static void drawBeam(TileVisRelay tile, TileVisNode parent, double x, double y, double z) {
        double dx = parent.getPos().getX() - tile.getPos().getX(), dy = parent.getPos().getY() - tile.getPos().getY(), dz = parent.getPos().getZ() - tile.getPos().getZ();
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        GlStateManager.glLineWidth(tile.pulse > 0 ? 4.0F : 2.0F);
        GlStateManager.color(tile.pRed, tile.pGreen, tile.pBlue, tile.pulse > 0 ? 0.9F : 0.5F);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex3d(x + 0.5, y + 0.5, z + 0.5);
        GL11.glVertex3d(x + 0.5 + dx, y + 0.5 + dy, z + 0.5 + dz);
        GL11.glEnd();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }
}
