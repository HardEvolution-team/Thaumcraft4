package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.entities.golems.GolemUtils;
import com.electrifiedded.thaumcraft4.tiles.TileBanner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 TileBannerRenderer + ModelBanner. */
public class TileBannerRenderer extends TileEntitySpecialRenderer<TileBanner> {
    private static final ResourceLocation CULTIST = new ResourceLocation("thaumcraft4", "textures/models/banner_cultist.png");
    private static final ResourceLocation BLANK = new ResourceLocation("thaumcraft4", "textures/models/banner_blank.png");
    private static final Model MODEL = new Model();

    static class Model extends ModelBase {
        final ModelRenderer b1, b2, beam, banner, pole;

        Model() {
            textureWidth = 128;
            textureHeight = 64;
            b1 = part(0, 29, -5, -7.5F, -1.5F, 2, 3, 3, 0, 0, 0);
            b2 = part(0, 29, 3, -7.5F, -1.5F, 2, 3, 3, 0, 0, 0);
            beam = part(30, 0, -7, -7, -1, 14, 2, 2, 0, 0, 0);
            banner = part(0, 0, -7, 0, -0.5F, 14, 28, 1, 0, -5, 0);
            pole = part(62, 0, 0, 0, -1, 2, 31, 2, -1, -7, -2);
        }

        private ModelRenderer part(int u, int v, float x, float y, float z, int w, int h, int d, float px, float py, float pz) {
            ModelRenderer m = new ModelRenderer(this, u, v);
            m.addBox(x, y, z, w, h, d);
            m.setRotationPoint(px, py, pz);
            m.setTextureSize(128, 64);
            m.mirror = true;
            return m;
        }
    }

    @Override
    public void render(TileBanner b, double x, double y, double z, float pt, int destroyStage, float alpha) {
        draw(b, x, y, z, pt);
    }

    static void draw(TileBanner b, double x, double y, double z, float pt) {
        boolean hasWorld = b.getWorld() != null;
        long k = hasWorld ? b.getWorld().getTotalWorldTime() : 0L;
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        Minecraft.getMinecraft().getTextureManager().bindTexture(b.getAspect() == null && b.getColor() == -1 ? CULTIST : BLANK);
        GlStateManager.translate((float) x + 0.5F, (float) y + 1.5F, (float) z + 0.5F);
        GlStateManager.rotate(180.0F, 1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        if (hasWorld) {
            GlStateManager.rotate(180.0F, 0, 1, 0);
            GlStateManager.rotate(b.getFacing() * 360 / 16.0F, 0, 1, 0);
        }
        if (!b.getWall()) MODEL.pole.render(0.0625F);
        else GlStateManager.translate(0.0, 0.0, -0.4125);
        MODEL.beam.render(0.0625F);
        if (b.getColor() != -1) {
            int c = GolemUtils.colors[b.getColor() & 15];
            GlStateManager.color((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, 1.0F);
        }
        MODEL.b1.render(0.0625F);
        MODEL.b2.render(0.0625F);
        float f3 = hasWorld ? b.getPos().getX() * 7 + b.getPos().getY() * 9 + b.getPos().getZ() * 13 + (float) k + pt : 0;
        float rx = (0.005F + 0.005F * MathHelper.cos(f3 * (float) Math.PI * 0.02F)) * (float) Math.PI;
        MODEL.banner.rotateAngleX = rx;
        MODEL.banner.render(0.0625F);
        GlStateManager.color(1, 1, 1, 1);
        if (b.getAspect() != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 0.05001F);
            GlStateManager.scale(0.0375, 0.0375, 0.0375);
            GlStateManager.rotate(180.0F, 0, 1, 0);
            GlStateManager.rotate(-rx * (180.0F / (float) Math.PI) * 2.0F, 1, 0, 0);
            AspectRender.drawTag(-8, 4, b.getAspect(), 0.0F, 0, 0.0, 771, 0.75F, false);
            GlStateManager.popMatrix();
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    public static void renderItem(ItemStack item) {
        TileBanner t = new TileBanner();
        if (item.hasTagCompound()) {
            t.setColor(item.getTagCompound().hasKey("color") ? item.getTagCompound().getByte("color") : -1);
            String a = item.getTagCompound().getString("aspect");
            if (!a.isEmpty()) t.setAspect(com.electrifiedded.thaumcraft4.api.aspects.Aspect.getAspect(a));
        }
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.55F, 0.55F, 0.55F);
        GlStateManager.translate(-0.5F, -0.7F, -0.5F);
        draw(t, 0, 0, 0, 0);
        GlStateManager.popMatrix();
    }
}
