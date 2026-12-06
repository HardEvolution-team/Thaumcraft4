package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.tiles.TileCrystal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileEldritchCrystalRenderer: vcrystal.obj, crust base + translucent glowing crystal. */
public class TileEldritchCrystalRenderer extends TileEntitySpecialRenderer<TileCrystal> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/vcrystal.obj"));
    private static final ResourceLocation CRUST = new ResourceLocation("thaumcraft4", "textures/blocks/crust.png");
    private static final ResourceLocation CRYSTAL = new ResourceLocation("thaumcraft4", "textures/models/vcrystal.png");

    public static void renderCrystal(int orientation, int r, double x, double y, double z) {
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        switch (orientation) {
            case 0 -> GlStateManager.rotate(90.0F, 1, 0, 0);
            case 1 -> GlStateManager.rotate(-90.0F, 1, 0, 0);
            case 2 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(-90.0F, 0, 1, 0);
            case 5 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            default -> { }
        }
        GlStateManager.translate(0.0, 0.0, -0.5);
        GlStateManager.rotate(90.0F * r, 0, 0, 1);
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(CRUST);
        MODEL.renderPart("Base");
        EntityPlayer p = mc.player;
        float shade = MathHelper.sin((p != null ? p.ticksExisted : 0) / 6.0F) * 0.075F + 0.925F;
        int br = (int) (210.0F * shade);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, br % 65536, br / 65536);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 0.7F);
        mc.getTextureManager().bindTexture(CRYSTAL);
        MODEL.renderPart("Crystal");
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
    }

    @Override
    public void render(TileCrystal te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        renderCrystal(te.orientation, Math.floorMod(te.getWorld() == null ? 0 : te.hashCode(), 4), x, y, z);
    }
}
