package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.tiles.TileEssentiaCrystalizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileEssentiaCrystalizerRenderer: crystalizer.obj + four spinning, aspect-tinted glowing crystals. */
public class TileEssentiaCrystalizerRenderer extends TileEntitySpecialRenderer<TileEssentiaCrystalizer> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/crystalizer.obj"));
    private static final LegacyObjModel CRYSTAL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/vis_relay.obj"));

    @Override
    public void render(TileEssentiaCrystalizer tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        int ticks = Minecraft.getMinecraft().player.ticksExisted;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        switch (tile.facing.getIndex()) {
            case 0 -> GlStateManager.rotate(-90.0F, 1, 0, 0);
            case 1 -> GlStateManager.rotate(90.0F, 1, 0, 0);
            case 3 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            case 5 -> GlStateManager.rotate(-90.0F, 0, 1, 0);
            default -> {}
        }
        GlStateManager.translate(0.0, 0.0, -0.5);
        GlStateManager.color(1, 1, 1, 1);
        bindTexture(new ResourceLocation("thaumcraft4", "textures/models/crystalizer.png"));
        MODEL.renderAll();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        bindTexture(new ResourceLocation("thaumcraft4", "textures/models/vis_relay.png"));
        GlStateManager.color(tile.cr, tile.cg, tile.cb);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        for (int q = 0; q < 4; q++) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.75, 0.75, 0.75);
            float glow = MathHelper.sin((ticks + pt + q * 10) / 2.0F) * 0.05F + 0.95F;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 50 + (int) (150.0F * glow), 0);
            GlStateManager.rotate(90 * q, 0, 0, 1);
            GlStateManager.translate(0.34, 0.0, 1.2125);
            GlStateManager.rotate(tile.spin + tile.spinInc * pt, 0, 0, 1);
            CRYSTAL.renderPart("Crystal");
            GlStateManager.popMatrix();
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }
}
