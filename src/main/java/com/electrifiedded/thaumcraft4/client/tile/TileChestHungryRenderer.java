package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.tiles.TileChestHungry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 TileChestHungryRenderer (+ BlockChestHungryRenderer inventory form). */
public class TileChestHungryRenderer extends TileEntitySpecialRenderer<TileChestHungry> {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/chesthungry.png");
    private static final ModelChest MODEL = new ModelChest();

    @Override
    public void render(TileChestHungry chest, double x, double y, double z, float pt, int destroyStage, float alpha) {
        int o = chest.hasWorld() ? chest.orientation : 0;
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.translate((float) x, (float) y + 1.0F, (float) z + 1.0F);
        GlStateManager.scale(1.0F, -1.0F, -1.0F);
        GlStateManager.translate(0.5F, 0.5F, 0.5F);
        short rot = (short) (o == 2 ? 180 : o == 4 ? 90 : o == 5 ? -90 : 0);
        GlStateManager.rotate(rot, 0, 1, 0);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        float a = chest.prevLidAngle + (chest.lidAngle - chest.prevLidAngle) * pt;
        a = 1.0F - a;
        a = 1.0F - a * a * a;
        MODEL.chestLid.rotateAngleX = -(a * (float) Math.PI / 2.0F);
        MODEL.renderAll();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    public static class ItemRenderer implements IItemRenderer {
        private static TileChestHungry dummy;
        @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
        @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

        @Override
        public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
            if (dummy == null) dummy = new TileChestHungry();
            GlStateManager.pushMatrix();
            if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer<TileChestHungry> r =
                    net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.instance.getRenderer(dummy);
            if (r != null) r.render(dummy, 0, 0, 0, 0.0F, -1, 1.0F);
            GlStateManager.enableRescaleNormal();
            GlStateManager.popMatrix();
        }
    }
}
