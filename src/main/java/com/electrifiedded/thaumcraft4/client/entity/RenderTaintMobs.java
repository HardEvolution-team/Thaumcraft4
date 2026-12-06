package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.client.model.entity.*;
import com.electrifiedded.thaumcraft4.entities.monster.*;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 taint creature renders (RenderTaintChicken/Cow/Pig/Sheep/Creeper/Villager/Spider/acle/Spore/SporeSwarmer/Swarm). */
public final class RenderTaintMobs {
    private RenderTaintMobs() {}

    static ResourceLocation tex(String n) { return new ResourceLocation("thaumcraft4", "textures/models/" + n + ".png"); }

    /** plain model + one TC4 texture */
    public static class Simple<T extends EntityLiving> extends RenderLiving<T> {
        final ResourceLocation rl;
        public Simple(RenderManager rm, ModelBase m, float shadow, String t) { super(rm, m, shadow); rl = tex(t); }
        @Override protected ResourceLocation getEntityTexture(T e) { return rl; }
    }

    public static class Chicken extends Simple<EntityTaintChicken> {
        public Chicken(RenderManager rm) { super(rm, new ModelChicken(), 0.3F, "chicken"); }
        @Override
        protected float handleRotationFloat(EntityTaintChicken e, float pt) {
            float f = e.oFlap + (e.wingRotation - e.oFlap) * pt;
            float f1 = e.oFlapSpeed + (e.destPos - e.oFlapSpeed) * pt;
            return (MathHelper.sin(f) + 1.0F) * f1;
        }
    }

    public static class Sheep extends Simple<EntityTaintSheep> {
        public Sheep(RenderManager rm) {
            super(rm, new ModelTaintSheep2(), 0.7F, "sheep");
            ModelTaintSheep1 fur = new ModelTaintSheep1();
            ResourceLocation furTex = tex("sheep_fur");
            addLayer(new LayerRenderer<EntityTaintSheep>() {
                @Override
                public void doRenderLayer(EntityTaintSheep e, float ls, float la, float pt, float age, float yaw, float pitch, float sc) {
                    if (e.getSheared() || e.isInvisible()) return;
                    bindTexture(furTex);
                    fur.setModelAttributes(getMainModel());
                    fur.setLivingAnimations(e, ls, la, pt);
                    fur.render(e, ls, la, age, yaw, pitch, sc);
                }
                @Override public boolean shouldCombineTextures() { return true; }
            });
        }
    }

    public static class Creeper extends Simple<EntityTaintCreeper> {
        public Creeper(RenderManager rm) { super(rm, new ModelCreeper(), 0.5F, "creeper"); }
        @Override
        protected void preRenderCallback(EntityTaintCreeper e, float pt) {
            float f = e.getCreeperFlashIntensity(pt);
            float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
            f = MathHelper.clamp(f, 0.0F, 1.0F);
            f *= f;
            f *= f;
            GlStateManager.scale((1.0F + f * 0.4F) * f1, (1.0F + f * 0.1F) / f1, (1.0F + f * 0.4F) * f1);
        }
        @Override
        protected int getColorMultiplier(EntityTaintCreeper e, float light, float pt) {
            float f = e.getCreeperFlashIntensity(pt);
            if ((int) (f * 10.0F) % 2 == 0) return 0;
            int a = MathHelper.clamp((int) (f * 0.2F * 255.0F), 0, 255);
            return a << 24 | 0xFFFFFF;
        }
    }

    public static class Villager extends Simple<EntityTaintVillager> {
        public Villager(RenderManager rm) { super(rm, new ModelVillager(0.0F), 0.5F, "villager"); }
        @Override protected void preRenderCallback(EntityTaintVillager e, float pt) { GlStateManager.scale(0.9375F, 0.9375F, 0.9375F); }
    }

    public static class Spider extends Simple<EntityTaintSpider> {
        public Spider(RenderManager rm) {
            super(rm, new ModelSpider(), 0.5F, "taint_spider");
            ResourceLocation eyes = tex("taint_spider_eyes");
            addLayer(new LayerRenderer<EntityTaintSpider>() {
                @Override
                public void doRenderLayer(EntityTaintSpider e, float ls, float la, float pt, float age, float yaw, float pitch, float sc) {
                    bindTexture(eyes);
                    GlStateManager.enableBlend();
                    GlStateManager.disableAlpha();
                    GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                    GlStateManager.depthMask(!e.isInvisible());
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 61680.0F, 0.0F);
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    getMainModel().render(e, ls, la, age, yaw, pitch, sc);
                    setLightmap(e);
                    GlStateManager.depthMask(true);
                    GlStateManager.disableBlend();
                    GlStateManager.enableAlpha();
                }
                @Override public boolean shouldCombineTextures() { return false; }
            });
        }
        @Override protected float getDeathMaxRotation(EntityTaintSpider e) { return 180.0F; }
        @Override protected void preRenderCallback(EntityTaintSpider e, float pt) { GlStateManager.scale(0.4F, 0.5F, 0.4F); }
    }

    public static class Taintacle extends Simple<EntityTaintacle> {
        public Taintacle(RenderManager rm, float shadow, int length) { super(rm, new ModelTaintacle(length), shadow, "taintacle"); }
    }

    public static class Spore extends Simple<EntityTaintSpore> {
        public Spore(RenderManager rm) { super(rm, new ModelTaintSpore(), 0.25F, "taint_spore"); }
        @Override
        protected void preRenderCallback(EntityTaintSpore s, float pt) {
            float f1 = s.displaySize;
            if (s.displaySize < s.getSporeSize()) f1 += 0.02F * pt;
            float f3 = -0.12F;
            float pulse = 0.025F * MathHelper.sin(s.ticksExisted * 0.075F);
            GlStateManager.scale(f3 * f1 - pulse, f3 * f1 + pulse, f3 * f1 - pulse);
        }
        @Override protected float getDeathMaxRotation(EntityTaintSpore e) { return 0.0F; }
    }

    public static class Swarmer extends Simple<EntityTaintSporeSwarmer> {
        public Swarmer(RenderManager rm) { super(rm, new ModelTaintSporeSwarmer(), 0.25F, "taint_spore"); }
        @Override protected float getDeathMaxRotation(EntityTaintSporeSwarmer e) { return 0.0F; }
    }
}
