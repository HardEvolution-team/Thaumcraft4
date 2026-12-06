package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.tiles.TileAlembic;
import com.electrifiedded.thaumcraft4.tiles.TileTube;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/** TC4 TileAlembicRenderer: alembic.obj (legs / tube / pot / panel by what is below), the label, and a bore nozzle towards connected non-tube machines. */
public class TileAlembicRenderer extends TileEntitySpecialRenderer<TileAlembic> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/alembic.obj"));
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/alembic.png");

    @Override
    public void render(TileAlembic tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GlStateManager.pushMatrix();
        GlStateManager.rotate(90.0F, -1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        if (tile.getWorld() != null) {
            switch (tile.facing) {
                case 2 -> GlStateManager.rotate(270.0F, 0, 0, 1);
                case 3 -> GlStateManager.rotate(90.0F, 0, 0, 1);
                case 5 -> GlStateManager.rotate(180.0F, 0, 0, 1);
                default -> {}
            }
            if (tile.aboveFurnace) { MODEL.renderPart("TubeMain"); MODEL.renderPart("Legs"); }
            else if (tile.aboveAlembic) { MODEL.renderPart("TubeMain"); MODEL.renderPart("TubeSmall"); }
            else MODEL.renderPart("Legs");
        } else {
            GlStateManager.translate(0.0F, 0.0F, -0.4F);
            MODEL.renderPart("Legs");
        }
        MODEL.renderPart("Pot");
        MODEL.renderPart("Panel");
        GlStateManager.popMatrix();
        if (tile.aspectFilter != null) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90.0F, 0, 1, 0);
            switch (tile.facing) {
                case 2 -> GlStateManager.rotate(270.0F, 0, 1, 0);
                case 3 -> GlStateManager.rotate(90.0F, 0, 1, 0);
                case 5 -> GlStateManager.rotate(180.0F, 0, 1, 0);
                default -> {}
            }
            Labels.drawLabel(0.468F, -0.409F, tile.aspectFilter);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
        if (tile.getWorld() != null) {
            for (EnumFacing dir : EnumFacing.VALUES) {
                if (!tile.canOutputTo(dir)) continue;
                TileEntity te = ThaumcraftApiHelper.getConnectableTile(tile.getWorld(), tile.getPos(), dir);
                if (te instanceof IEssentiaTransport && !(te instanceof TileTube)) BoreNozzle.render(x, y, z, dir);
            }
        }
    }
}
