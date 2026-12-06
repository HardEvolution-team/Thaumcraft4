package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.blocks.BlockCustomOreItem;
import com.electrifiedded.thaumcraft4.tiles.TileCrystal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import java.util.Random;

/** TC4 TileCrystalRenderer + ModelCrystal: six glowing tilted cubes, seeded by meta + position. */
public class TileCrystalRenderer extends TileEntitySpecialRenderer<TileCrystal> {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/crystal.png");
    private static final Model MODEL = new Model();

    static class Model extends ModelBase {
        final ModelRenderer crystal;

        Model() {
            textureWidth = 64;
            textureHeight = 32;
            crystal = new ModelRenderer(this, 0, 0);
            crystal.addBox(-16.0F, -16.0F, 0.0F, 16, 16, 16);
            crystal.setRotationPoint(0.0F, 32.0F, 0.0F);
            crystal.setTextureSize(64, 32);
            crystal.mirror = true;
            crystal.rotateAngleX = 0.7071F;
            crystal.rotateAngleZ = 0.7071F;
        }
    }

    private static void translateFromOrientation(double x, double y, double z, int o) {
        switch (o) {
            case 0 -> { GlStateManager.translate(x + 0.5, y + 1.3, z + 0.5); GlStateManager.rotate(180.0F, 1, 0, 0); }
            case 2 -> { GlStateManager.translate(x + 0.5, y + 0.5, z + 1.3); GlStateManager.rotate(-90.0F, 1, 0, 0); }
            case 3 -> { GlStateManager.translate(x + 0.5, y + 0.5, z - 0.3); GlStateManager.rotate(90.0F, 1, 0, 0); }
            case 4 -> { GlStateManager.translate(x + 1.3, y + 0.5, z + 0.5); GlStateManager.rotate(90.0F, 0, 0, 1); }
            case 5 -> { GlStateManager.translate(x - 0.3, y + 0.5, z + 0.5); GlStateManager.rotate(-90.0F, 0, 0, 1); }
            default -> GlStateManager.translate(x + 0.5, y - 0.3, z + 0.5);
        }
    }

    private static void drawCrystal(int ori, double x, double y, double z, float a1, float a2, Random rand, int color, float size) {
        EntityPlayer p = Minecraft.getMinecraft().player;
        int ticks = p != null ? p.ticksExisted : 0;
        float shade = MathHelper.sin((ticks + rand.nextInt(10)) / (5.0F + rand.nextFloat())) * 0.075F + 0.925F;
        float r = (color >> 16 & 255) / 220.0F, g = (color >> 8 & 255) / 220.0F, b = (color & 255) / 220.0F;
        GlStateManager.pushMatrix();
        GlStateManager.enableNormalize();
        GlStateManager.enableBlend();
        GlStateManager.enableRescaleNormal();
        GlStateManager.blendFunc(770, 771);
        translateFromOrientation(x, y, z, ori);
        GlStateManager.rotate(a1, 0, 1, 0);
        GlStateManager.rotate(a2, 1, 0, 0);
        GlStateManager.scale((0.15F + rand.nextFloat() * 0.075F) * size, (0.5F + rand.nextFloat() * 0.1F) * size,
                (0.15F + rand.nextFloat() * 0.05F) * size);
        int br = (int) (210.0F * shade);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, br % 65536, br / 65536);
        GlStateManager.color(r, g, b, 1.0F);
        MODEL.crystal.render(0.0625F);
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    /** Whole cluster; also used for the item (seed 0 position). */
    public static void renderCluster(int md, int orientation, long seed, double x, double y, double z) {
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        GlStateManager.pushMatrix();
        int color = md != 6 ? BlockCustomOreItem.colors[Math.min(md, 6) + 1] : BlockCustomOreItem.colors[5];
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        Random rand = new Random(seed);
        drawCrystal(orientation, x, y, z, (rand.nextFloat() - rand.nextFloat()) * 5.0F, (rand.nextFloat() - rand.nextFloat()) * 5.0F,
                rand, color, 1.1F);
        for (int a = 1; a < 6; a++) {
            if (md == 6) color = BlockCustomOreItem.colors[a == 5 ? 6 : a];
            int angle1 = rand.nextInt(36) + 72 * a;
            int angle2 = 15 + rand.nextInt(15);
            drawCrystal(orientation, x, y, z, angle1, angle2, rand, color, 0.8F);
        }
        GlStateManager.popMatrix();
        GlStateManager.disableBlend();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
    }

    @Override
    public void render(TileCrystal te, double x, double y, double z, float pt, int destroyStage, float alpha) {
        int md = LegacyMetaBlock.meta(te.getWorld(), te.getPos());
        // TC4 seed: new Random(meta + x + y * z) (int arithmetic)
        int s = md + te.getPos().getX() + te.getPos().getY() * te.getPos().getZ();
        renderCluster(md, te.orientation, s, x, y, z);
    }
}
