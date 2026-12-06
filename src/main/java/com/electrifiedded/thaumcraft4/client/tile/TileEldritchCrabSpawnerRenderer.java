package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.tiles.TileEldritchCrabSpawner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;

/** TC4 TileEldritchCrabSpawnerRenderer: the crab vent mounted on its facing side. */
public class TileEldritchCrabSpawnerRenderer extends TileEntitySpecialRenderer<TileEldritchCrabSpawner> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/crabvent.obj"));
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/crabvent.png");

    @Override
    public void render(TileEldritchCrabSpawner te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        switch (te.getFacing()) {
            case 0 -> GlStateManager.rotate(90.0F, 1, 0, 0);
            case 1 -> GlStateManager.rotate(-90.0F, 1, 0, 0);
            case 2 -> GlStateManager.rotate(180.0F, 0, 1, 0);
            case 4 -> GlStateManager.rotate(-90.0F, 0, 1, 0);
            case 5 -> GlStateManager.rotate(90.0F, 0, 1, 0);
            default -> { }
        }
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        MODEL.renderAll();
        GlStateManager.popMatrix();
    }
}
