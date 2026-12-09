package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.tiles.TileFluxScrubber;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileFluxScrubberRenderer: obelisk cap on the output face with a bobbing tip. */
public class TileFluxScrubberRenderer extends TileEntitySpecialRenderer<TileFluxScrubber> {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/fluxscrubber.png");

    @Override
    public void render(TileFluxScrubber te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        if (te.getWorld() != null) {
            int j = te.getWorld().getCombinedLight(te.getPos(), 0);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
        }
        orient(x, y, z, te.facing.getIndex());
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        TileEldritchObeliskRenderer.CAP.renderPart("Cap");
        float q = Minecraft.getMinecraft().getRenderViewEntity().ticksExisted + pt + te.count;
        float bob = MathHelper.sin(q / 8.0F) * 0.075F + 0.075F;
        GlStateManager.translate(0.0, 0.0, -bob);
        TileEldritchObeliskRenderer.CAP.renderPart("Tip");
        GlStateManager.popMatrix();
    }

    private static void orient(double x, double y, double z, int o) {
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        if (o == 0) GlStateManager.rotate(-90.0F, 1, 0, 0);
        else if (o == 1) GlStateManager.rotate(90.0F, 1, 0, 0);
        else if (o == 3) GlStateManager.rotate(180.0F, 0, 1, 0);
        else if (o == 4) GlStateManager.rotate(90.0F, 0, 1, 0);
        else if (o == 5) GlStateManager.rotate(-90.0F, 0, 1, 0);
        GlStateManager.translate(0.0, 0.0, -0.5);
    }
}
