package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.thaumcraft4.client.model.entity.ModelGolem;
import com.electrifiedded.thaumcraft4.client.model.entity.ModelGolemAccessories;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

/** TC4 RenderGolemBase: material skin, core + upgrade plates, decorations, damage cracks, carried item / bucket / rod, walk sway. */
public class RenderGolemBase extends RenderLiving<EntityGolemBase> {
    private static final String[] MAT = {"straw", "wood", "tallow", "clay", "flesh", "stone", "iron", "thaumium"};
    private static final ResourceLocation[] TEX = new ResourceLocation[MAT.length];
    static { for (int i = 0; i < MAT.length; i++) TEX[i] = new ResourceLocation("thaumcraft4", "textures/models/golem_" + MAT[i] + ".png"); }
    private static final ResourceLocation DECO = new ResourceLocation("thaumcraft4", "textures/models/golem_decoration.png");
    private static final ResourceLocation DAMAGE = new ResourceLocation("thaumcraft4", "textures/models/golem_damage.png");
    private static final ResourceLocation BUCKET_TEX = new ResourceLocation("thaumcraft4", "textures/models/bucket.png");
    private static LegacyObjModel bucket;

    public RenderGolemBase(RenderManager rm) {
        super(rm, new ModelGolem(false), 0.25F);
        ModelGolem dmg = new ModelGolem(false);
        dmg.pass = 2;
        ModelGolemAccessories acc = new ModelGolemAccessories(0.0F, 30.0F);
        addLayer(new Layer() { // core + upgrade plates (TC4 pass 0)
            @Override
            public void doRenderLayer(EntityGolemBase e, float ls, float lsa, float pt, float age, float yaw, float pitch, float sc) {
                String deco = e.getGolemDecoration();
                if (e.getCore() > -1) {
                    GlStateManager.pushMatrix();
                    GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.translate(0.0875F, -0.96F, 0.15F + (deco.contains("P") ? 0.03F : 0.0F));
                    GlStateManager.scale(0.175, 0.175, 0.175);
                    GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                    GolemFX.quad(GolemFX.icon(ConfigItems.itemGolemCore, e.getCore()));
                    GlStateManager.popMatrix();
                }
                int n = e.upgrades.length;
                float shift = 0.08F;
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                for (int a = 0; a < n; a++) {
                    if (e.getUpgrade(a) < 0) continue;
                    GlStateManager.pushMatrix();
                    GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.translate(-0.05F - shift * (n - 1) / 2.0F + shift * a, -1.106F, 0.099F);
                    GlStateManager.scale(0.1, 0.1, 0.1);
                    GolemFX.quad(GolemFX.icon(ConfigItems.itemGolemUpgrade, e.getUpgrade(a)));
                    GlStateManager.popMatrix();
                }
                GlStateManager.disableBlend();
            }
        });
        addLayer(new Layer() { // decorations (TC4 pass 1)
            @Override
            public void doRenderLayer(EntityGolemBase e, float ls, float lsa, float pt, float age, float yaw, float pitch, float sc) {
                if (e.getGolemDecoration().isEmpty() && !e.advanced) return;
                bindTexture(DECO);
                acc.setModelAttributes(getMainModel());
                acc.render(e, ls, lsa, age, yaw, pitch, sc);
            }
        });
        addLayer(new Layer() { // damage cracks (TC4 pass 2)
            @Override
            public void doRenderLayer(EntityGolemBase e, float ls, float lsa, float pt, float age, float yaw, float pitch, float sc) {
                float hp = e.getHealthPercentage();
                if (hp >= 1.0F) return;
                bindTexture(DAMAGE);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F - hp);
                dmg.setModelAttributes(getMainModel());
                dmg.render(e, ls, lsa, age, yaw, pitch, sc);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableBlend();
            }
        });
        addLayer(new Layer() { // carried items (TC4 renderEquippedItems)
            @Override
            public void doRenderLayer(EntityGolemBase e, float ls, float lsa, float pt, float age, float yaw, float pitch, float sc) {
                renderCarried(e, pt);
            }
        });
    }

    private abstract static class Layer implements LayerRenderer<EntityGolemBase> {
        @Override public boolean shouldCombineTextures() { return false; }
    }

    private void renderCarried(EntityGolemBase e, float pt) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack s = e.getCarriedForDisplay();
        if (e.getCore() == 11) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(5.0F + 90.0F * ((ModelGolem) mainModel).golemRightArm.rotateAngleX / (float) Math.PI, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(-0.26875F, 1.6F, -0.53F);
            GlStateManager.rotate(90.0F, 0.0F, -1.0F, 0.0F);
            GlStateManager.rotate(30.0F, 0.0F, 0.0F, -1.0F);
            GlStateManager.scale(0.66F, -0.66F, 0.66F);
            GlStateManager.translate(0.5F, 0.5F, 0.0F);
            mc.getItemRenderer().renderItem(e, new ItemStack(Items.FISHING_ROD), ItemCameraTransforms.TransformType.NONE);
            GlStateManager.popMatrix();
        }
        if (e.getCore() == 5) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.4, 0.4, 0.4);
            GlStateManager.translate(0.0F, 3.0F, -1.1F);
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            if (bucket == null) bucket = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/bucket.obj"));
            bindTexture(BUCKET_TEX);
            bucket.renderPart("Bucket");
            FluidStack fs = s == null ? null : FluidUtil.getFluidContained(s);
            if (fs != null) {
                GlStateManager.translate(0.0F, 0.0F, 1.0F);
                GlStateManager.scale(0.8, 0.8, 0.8);
                TextureAtlasSprite sp = mc.getTextureMapBlocks().getAtlasSprite(fs.getFluid().getStill(fs).toString());
                bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
                int c = fs.getFluid().getColor(fs);
                GlStateManager.color((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F, 1.0F);
                GlStateManager.translate(-0.5F, -0.5F, 0.0F);
                GolemFX.quad(new com.electrifiedded.archaiclib.v1710.client.ArchaicIcon(sp));
                GlStateManager.color(1, 1, 1, 1);
            }
            GlStateManager.popMatrix();
            return;
        }
        if (s == null || e.deathTime != 0) return;
        GlStateManager.pushMatrix();
        // carried in both hands in front of the chest (TC4: scale .4, translate 0,2.5,-1.25 in model units)
        GlStateManager.translate(0.0F, 1.0F, -0.5F);
        if (s.getItem() == ConfigItems.itemJarFilled && e.getCore() == 6) {
            double k = 0.5 + Math.min(64, e.getCarryLimit()) / 128.0;
            GlStateManager.scale(k, k, k);
        }
        boolean block = s.getItem() instanceof ItemBlock;
        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(block ? 0.5F : 0.6F, block ? 0.5F : 0.6F, block ? 0.5F : 0.6F);
        mc.getItemRenderer().renderItem(e, s, ItemCameraTransforms.TransformType.FIXED);
        GlStateManager.popMatrix();
    }

    @Override
    protected void applyRotations(EntityGolemBase e, float age, float yaw, float pt) {
        super.applyRotations(e, age, yaw, pt);
        if (e.limbSwingAmount >= 0.01) {
            float v5 = 13.0F;
            float v6 = e.limbSwing - e.limbSwingAmount * (1.0F - pt) + 6.0F;
            float v7 = (Math.abs(v6 % v5 - v5 * 0.5F) - v5 * 0.25F) / (v5 * 0.25F);
            GlStateManager.rotate(6.5F * v7, 0.0F, 0.0F, 1.0F);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityGolemBase e) {
        return TEX[Math.max(0, Math.min(TEX.length - 1, e.getGolemType().ordinal()))];
    }
}
