package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 TileArcaneWorkbenchRenderer + ModelArcaneWorkbench: worktable with the wand lying on top. */
public class TileArcaneWorkbenchRenderer extends TileEntitySpecialRenderer<TileArcaneWorkbench> {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/worktable.png");
    static final Model MODEL = new Model();

    static class Model extends ModelBase {
        final ModelRenderer[] parts;

        Model() {
            textureWidth = 128;
            textureHeight = 64;
            parts = new ModelRenderer[]{
                    box(0, 0, 16, 8, 16, -8, 0, -8), box(0, 32, 16, 4, 16, -8, 12, -8),
                    box(72, 0, 4, 4, 4, 3, 8, -7), box(72, 0, 4, 4, 4, -7, 8, 3),
                    box(72, 0, 4, 4, 4, 3, 8, 3), box(72, 0, 4, 4, 4, -7, 8, -7)};
        }

        private ModelRenderer box(int u, int v, int w, int h, int d, float px, float py, float pz) {
            ModelRenderer m = new ModelRenderer(this, u, v);
            m.addBox(0, 0, 0, w, h, d);
            m.setRotationPoint(px, py, pz);
            m.setTextureSize(textureWidth, textureHeight);
            m.mirror = true;
            return m;
        }

        void renderAll() { for (ModelRenderer m : parts) m.render(0.0625F); }
    }

    public static void renderTable(double x, double y, double z) { renderTable(x, y, z, TEX); }

    public static void renderTable(double x, double y, double z, ResourceLocation tex) {
        GlStateManager.pushMatrix();
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.0F, (float) z + 0.5F);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        MODEL.renderAll();
        GlStateManager.popMatrix();
    }

    @Override
    public void render(TileArcaneWorkbench te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        renderTable(x, y, z);
        ItemStack wand = te.getStackInSlot(10);
        if (te.getWorld() != null && wand.getItem() instanceof ItemWandCasting) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x + 0.65F, (float) y + 1.0625F, (float) z + 0.25F);
            GlStateManager.rotate(90.0F, 1, 0, 0);
            GlStateManager.rotate(20.0F, 0, 0, 1);
            ItemStack is = wand.copy();
            is.setCount(1);
            renderInFrame(is);
            GlStateManager.popMatrix();
        }
    }

    /** 1.7: EntityItem in frame -> RenderItem bob 0.1, Forge renderEntityItem (non-3D) scale 0.5, IItemRenderer ENTITY */
    static void renderInFrame(ItemStack is) {
        com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer r =
                com.electrifiedded.archaiclib.v1710.client.renderer.ArchaicTEISR.rendererFor(is, com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer.ItemRenderType.ENTITY);
        if (r != null) {
            GlStateManager.translate(0.0F, 0.1F, 0.0F);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(net.minecraft.client.renderer.texture.TextureMap.LOCATION_BLOCKS_TEXTURE);
            r.renderItem(com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer.ItemRenderType.ENTITY, is, null, null);
        } else {
            Minecraft.getMinecraft().getRenderItem().renderItem(is, ItemCameraTransforms.TransformType.FIXED);
        }
    }
}
