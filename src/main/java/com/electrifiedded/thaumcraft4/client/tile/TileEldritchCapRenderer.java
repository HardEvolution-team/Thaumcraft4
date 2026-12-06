package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.tiles.TileEldritchAltar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

/** TC4 TileEldritchCapRenderer: obelisk_cap.obj (altar texture on the altar, which also shows its inserted eyes). */
public class TileEldritchCapRenderer extends TileEntitySpecialRenderer<TileEntity> {
    private final ResourceLocation tex;
    private static final ResourceLocation TEX2 = new ResourceLocation("thaumcraft4", "textures/models/obelisk_cap_2.png");
    private ItemStack eye;

    public TileEldritchCapRenderer(String texture) { tex = new ResourceLocation("thaumcraft4", texture); }

    @Override
    public void render(TileEntity te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        ResourceLocation t = tex;
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        if (te.getWorld() != null) {
            int j = te.getWorld().getCombinedLight(te.getPos(), 0);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
            if (te.getWorld().provider.getDimension() == TC4Config.dimensionOuterId) t = TEX2;
        }
        GlStateManager.pushMatrix();
        mc.getTextureManager().bindTexture(t);
        GlStateManager.translate(x + 0.5, y, z + 0.5);
        GlStateManager.rotate(90.0F, -1, 0, 0);
        TileEldritchObeliskRenderer.CAP.renderPart("Cap");
        GlStateManager.popMatrix();
        if (te instanceof TileEldritchAltar altar && altar.getEyes() > 0) {
            if (eye == null) eye = new ItemStack(ConfigItems.itemEldritchObject, 1, 0);
            for (int a = 0; a < altar.getEyes(); a++) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(x + 0.5, y, z + 0.5);
                GlStateManager.rotate(a * 90, 0, 1, 0);
                GlStateManager.translate(0.46F, 0.2F, 0.0F);
                GlStateManager.rotate(90.0F, 0, 1, 0);
                GlStateManager.rotate(18.0F, -1, 0, 0);
                GlStateManager.scale(0.5F, 0.5F, 0.5F);
                GlStateManager.enableLighting();
                mc.getRenderItem().renderItem(eye, ItemCameraTransforms.TransformType.FIXED);
                GlStateManager.popMatrix();
            }
        }
        GlStateManager.popMatrix();
    }
}
