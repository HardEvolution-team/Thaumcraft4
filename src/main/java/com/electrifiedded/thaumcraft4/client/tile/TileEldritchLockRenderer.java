package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.tiles.TileEldritchLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileEldritchLockRenderer: four rotating columns of cubes that peel away while the lock opens, plus a tunnel plane and the inserted tablet. */
public class TileEldritchLockRenderer extends TileEntitySpecialRenderer<TileEldritchLock> {
    private static final ResourceLocation CUBE = new ResourceLocation("thaumcraft4", "textures/models/eldritch_cube.png");
    private static final Cube MODEL = new Cube();
    private ItemStack tablet;

    static class Cube extends ModelBase {
        final ModelRenderer cube;

        Cube() {
            textureWidth = 64;
            textureHeight = 64;
            cube = new ModelRenderer(this, 0, 0);
            cube.addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);
            cube.setRotationPoint(0, 0, 0);
            cube.setTextureSize(64, 64);
            cube.mirror = true;
        }
    }

    @Override
    public void render(TileEldritchLock te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        float count = (mc.getRenderViewEntity() != null ? mc.getRenderViewEntity().ticksExisted : 0) + pt;
        EnumFacing dir = EnumFacing.byIndex(te.getFacing());
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableLighting();
        mc.getTextureManager().bindTexture(CUBE);
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        for (int u = 0; u < 4; u++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90 * u, dir.getXOffset(), dir.getYOffset(), dir.getZOffset());
            for (int a = 1; a < 5 - (te.count + u * 5) / 20; a++) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(0.0, 0.25F + 0.5F * a, 0.0);
                float w = MathHelper.sin((count + a * 10 + u * 20) / 20.0F) * 0.1F;
                if (a == 1 || a == 4) w = w / 2.0F + 0.2F;
                GlStateManager.scale(0.5 + w, 0.5, 0.5 + w);
                MODEL.cube.render(0.0625F);
                GlStateManager.popMatrix();
            }
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
        if (te.count >= 0) {
            if (tablet == null) tablet = new ItemStack(ConfigItems.itemEldritchObject, 1, 2);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 0.5F + dir.getXOffset() * 0.525F, y + 0.285F, z + 0.5F + dir.getZOffset() * 0.525F);
            switch (dir.getIndex()) {
                case 2 -> GlStateManager.rotate(180.0F, 0, 1, 0);
                case 4 -> GlStateManager.rotate(270.0F, 0, 1, 0);
                case 5 -> GlStateManager.rotate(90.0F, 0, 1, 0);
                default -> { }
            }
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            GlStateManager.enableLighting();
            mc.getRenderItem().renderItem(tablet, ItemCameraTransforms.TransformType.FIXED);
            GlStateManager.popMatrix();
        }
        EldritchTunnelPlanes tp = EldritchTunnelPlanes.I;
        tp.inrange = mc.getRenderViewEntity() != null && mc.getRenderViewEntity().getDistanceSq(te.getPos().getX() + 0.5, te.getPos().getY() + 0.5, te.getPos().getZ() + 0.5) < 512.0;
        GlStateManager.pushMatrix();
        GlStateManager.disableFog(); GlStateManager.disableCull();
        switch (dir.getIndex()) {
            case 2 -> tp.drawPlaneZNeg(x, y, z, pt, 3, 0.5F);
            case 3 -> tp.drawPlaneZPos(x, y, z, pt, 3, 0.5F);
            case 4 -> tp.drawPlaneXNeg(x, y, z, pt, 3, 0.5F);
            case 5 -> tp.drawPlaneXPos(x, y, z, pt, 3, 0.5F);
            default -> { }
        }
        GlStateManager.enableFog(); GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }
}
