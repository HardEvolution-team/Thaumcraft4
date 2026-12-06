package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.tiles.TileThaumatorium;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 TileThaumatoriumRenderer: thaumatorium.obj turned to its facing + the selected recipe output floating in front. */
public class TileThaumatoriumRenderer extends TileEntitySpecialRenderer<TileThaumatorium> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/thaumatorium.obj"));
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/thaumatorium.png");

    @Override
    public void render(TileThaumatorium tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GlStateManager.rotate(90.0F, -1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        if (tile.getWorld() != null) {
            switch (tile.facing.getIndex()) {
                case 2 -> GlStateManager.rotate(270.0F, 0, 0, 1);
                case 3 -> GlStateManager.rotate(90.0F, 0, 0, 1);
                case 5 -> GlStateManager.rotate(180.0F, 0, 0, 1);
                default -> {}
            }
        }
        MODEL.renderAll();
        GlStateManager.popMatrix();
        if (tile.getWorld() != null && !tile.recipeHash.isEmpty()) {
            int ticks = Minecraft.getMinecraft().player.ticksExisted;
            CrucibleRecipe recipe = ThaumcraftApi.getCrucibleRecipeFromHash(tile.recipeHash.get(ticks / 40 % tile.recipeHash.size()));
            if (recipe == null) return;
            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x + 0.5F + tile.facing.getXOffset() / 1.99F, (float) y + 1.325F, (float) z + 0.5F + tile.facing.getZOffset() / 1.99F);
            switch (tile.facing.getIndex()) {
                case 2 -> GlStateManager.rotate(180.0F, 0, 1, 0);
                case 4 -> GlStateManager.rotate(270.0F, 0, 1, 0);
                case 5 -> GlStateManager.rotate(90.0F, 0, 1, 0);
                default -> {}
            }
            GlStateManager.scale(0.75, 0.75, 0.75);
            ItemStack is = recipe.getRecipeOutput().copy();
            is.setCount(1);
            RenderHelper.enableStandardItemLighting();
            Minecraft.getMinecraft().getRenderItem().renderItem(is, ItemCameraTransforms.TransformType.FIXED);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
        }
    }
}
