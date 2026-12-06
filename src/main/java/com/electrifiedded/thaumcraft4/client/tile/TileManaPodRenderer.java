package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.tiles.TileManaPod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileManaPodRenderer + ModelManaPod: growing pod (grey-green tinted to its aspect), glowing core from stage 3. */
public class TileManaPodRenderer extends TileEntitySpecialRenderer<TileManaPod> {
    private static final ResourceLocation POD0 = new ResourceLocation("thaumcraft4", "textures/models/manapod_0.png");
    private static final ResourceLocation POD2 = new ResourceLocation("thaumcraft4", "textures/models/manapod_2.png");
    private final Model model = new Model();

    static class Model extends ModelBase {
        final ModelRenderer pod0, pod2;

        Model() {
            textureWidth = 32;
            textureHeight = 32;
            pod0 = new ModelRenderer(this, 0, 0);
            pod0.addBox(-2.0F, 0.0F, -2.0F, 4, 5, 4);
            pod0.mirror = true;
            pod2 = new ModelRenderer(this, 0, 0);
            pod2.addBox(-3.5F, 0.0F, -3.5F, 7, 9, 7);
            pod2.mirror = true;
        }
    }

    @Override
    public void render(TileManaPod pod, double x, double y, double z, float pt, int destroyStage, float alpha) {
        int meta = pod.getWorld() == null ? 5 : LegacyMetaBlock.meta(pod.getWorld(), pod.getPos());
        if (meta <= 1) return;
        Aspect aspect = pod.aspect != null ? pod.aspect : Aspect.PLANT;
        float br = 0.14509805F, bg = 0.6156863F, bb = 0.45882353F;
        float fr = br, fg = bg, fb = bb;
        if (pod.aspect != null) {
            int c = aspect.getColor();
            float ar = (c >> 16 & 255) / 255.0F, ag = (c >> 8 & 255) / 255.0F, ab = (c & 255) / 255.0F;
            if (meta == 7) {
                fr = ar; fg = ag; fb = ab;
            } else {
                float m = meta - 2;
                fr = (br + ar * m) / (m + 1.0F);
                fg = (bg + ag * m) / (m + 1.0F);
                fb = (bb + ab * m) / (m + 1.0F);
            }
        }
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.enableRescaleNormal();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.translate(x + 0.5, y + 0.75, z + 0.5);
        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
        if (meta > 2) {
            EntityPlayer p = Minecraft.getMinecraft().player;
            int ticks = p != null ? p.ticksExisted : 0;
            float scale = MathHelper.sin((ticks + pod.hashCode() % 100) / 8.0F) * 0.1F + 0.9F;
            float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
            GlStateManager.pushMatrix();
            int j = meta * 10 + (int) (150.0F * scale);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
            GlStateManager.translate(0.0, 0.1, 0.0);
            double s = 0.125 * meta * scale;
            GlStateManager.scale(s, s, s);
            GlStateManager.color(1, 1, 1, 1);
            bindTexture(POD0);
            model.pod0.render(0.0625F);
            GlStateManager.popMatrix();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        }
        double s = 0.15 * meta;
        GlStateManager.scale(s, s, s);
        GlStateManager.color(fr, fg, fb, 0.9F);
        bindTexture(POD2);
        model.pod2.render(0.0625F);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
