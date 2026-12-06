package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;

/** TC4 TileInfusionPillarRenderer: pillar.obj, rotated by the corner (orientation 2-5). */
public class TileInfusionPillarRenderer extends TileEntitySpecialRenderer<TileInfusionPillar> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/pillar.obj"));
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/pillar.png");

    @Override
    public void render(TileInfusionPillar t, double x, double y, double z, float pt, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GlStateManager.rotate(90.0F, -1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        if (t.orientation == 3) GlStateManager.rotate(90.0F, 0, 0, 1);
        else if (t.orientation == 4) GlStateManager.rotate(270.0F, 0, 0, 1);
        else if (t.orientation == 5) GlStateManager.rotate(180.0F, 0, 0, 1);
        MODEL.renderAll();
        GlStateManager.popMatrix();
    }
}
