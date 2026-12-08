package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.tiles.TileEldritchObelisk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/** TC4 TileEldritchObeliskRenderer: floating 3-high obelisk, 4 textured sides + 2 caps, with tunnel planes inside. */
public class TileEldritchObeliskRenderer extends TileEntitySpecialRenderer<TileEldritchObelisk> {
    static final LegacyObjModel CAP = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/obelisk_cap.obj"));
    private static final ResourceLocation SIDE = new ResourceLocation("thaumcraft4", "textures/models/obelisk_side.png");
    private static final ResourceLocation SIDE2 = new ResourceLocation("thaumcraft4", "textures/models/obelisk_side_2.png");
    private static final ResourceLocation CAPTEX = new ResourceLocation("thaumcraft4", "textures/models/obelisk_cap.png");
    private static final ResourceLocation CAPTEX2 = new ResourceLocation("thaumcraft4", "textures/models/obelisk_cap_2.png");

    @Override
    public void render(TileEldritchObelisk te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        float count = (mc.getRenderViewEntity() != null ? mc.getRenderViewEntity().ticksExisted : 0) + pt;
        float bob = MathHelper.sin(count / 10.0F) * 0.1F + 0.1F;
        boolean outer = te.getWorld() != null && te.getWorld().provider.getDimension() == TC4Config.dimensionOuterId;
        EldritchTunnelPlanes tp = EldritchTunnelPlanes.I;
        tp.inrange = mc.getRenderViewEntity() != null && mc.getRenderViewEntity().getDistanceSq(te.getPos().getX() + 0.5, te.getPos().getY() + 0.5, te.getPos().getZ() + 0.5) < 512.0;
        GlStateManager.pushMatrix();
        GlStateManager.disableFog(); GlStateManager.disableCull();
        tp.drawPlaneZNeg(x, y + 1.0 + bob, z, pt, 3, 0.01F);
        tp.drawPlaneZPos(x, y + 1.0 + bob, z, pt, 3, 0.99F);
        tp.drawPlaneXNeg(x, y + 1.0 + bob, z, pt, 3, 0.01F);
        tp.drawPlaneXPos(x, y + 1.0 + bob, z, pt, 3, 0.99F);
        GlStateManager.enableFog(); GlStateManager.enableCull();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.enableLighting();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        if (te.getWorld() != null) {
            int j = te.getWorld().getCombinedLight(te.getPos().up(5), 0);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
        }
        mc.getTextureManager().bindTexture(outer ? SIDE2 : SIDE);
        for (int a = 0; a < 4; a++) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 0.5, y + 1.0 + bob, z + 0.5);
            GlStateManager.rotate(a * 90, 0, 1, 0);
            GlStateManager.translate(0.0, 0.0, -0.5);
            Tessellator t = Tessellator.getInstance();
            BufferBuilder b = t.getBuffer();
            b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
            b.pos(-0.5, 3, 0).tex(0, 1).endVertex();
            b.pos(0.5, 3, 0).tex(1, 1).endVertex();
            b.pos(0.5, 0, 0).tex(1, 0).endVertex();
            b.pos(-0.5, 0, 0).tex(0, 0).endVertex();
            t.draw();
            GlStateManager.popMatrix();
        }
        mc.getTextureManager().bindTexture(outer ? CAPTEX2 : CAPTEX);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 1.0 + bob, z + 0.5);
        GlStateManager.rotate(90.0F, 1, 0, 0);
        CAP.renderPart("Cap");
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 4.0 + bob, z + 0.5);
        GlStateManager.rotate(90.0F, -1, 0, 0);
        CAP.renderPart("Cap");
        GlStateManager.popMatrix();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
