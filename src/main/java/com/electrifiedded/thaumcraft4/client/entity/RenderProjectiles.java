package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.blocks.BlockCustomOreItem;
import com.electrifiedded.thaumcraft4.entities.EntityAspectOrb;
import com.electrifiedded.thaumcraft4.entities.projectile.*;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;
import java.util.Random;

/** Stage 12.6 projectile renders: TC4 particle-sheet billboards, the frost shard OBJ, arrows with a primal glow. */
public final class RenderProjectiles {
    private RenderProjectiles() {}

    static final ResourceLocation PARTICLES = new ResourceLocation("thaumcraft4", "textures/misc/particles.png");
    static final ResourceLocation PARTICLES2 = new ResourceLocation("thaumcraft4", "textures/misc/particles2.png");

    /** a camera-facing sprite from a particle sheet: cell (u0,v0)-(u1,v1), square of half-size s, blend dst factor */
    static void sprite(Entity e, double x, double y, double z, ResourceLocation tex, float u0, float u1, float v0, float v1, float s,
                       float r, float g, float b, float a, int dstBlend) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.blendFunc(770, dstBlend);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
        bb.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
        RenderWisp.billboard(bb, 0, 0, 0, s, u0, u1, v0, v1, r, g, b, a);
        t.draw();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    public abstract static class Sprite<T extends Entity> extends Render<T> {
        protected Sprite(RenderManager rm) { super(rm); shadowSize = 0.0F; }
        @Override protected ResourceLocation getEntityTexture(T e) { return null; }
    }

    /** TC4 RenderAspectOrb: row-8 spinning sprite tinted by the aspect, shrinking with age */
    public static class AspectOrb extends Sprite<EntityAspectOrb> {
        public AspectOrb(RenderManager rm) { super(rm); }

        @Override
        public void doRender(EntityAspectOrb o, double x, double y, double z, float yaw, float pt) {
            int i = (int) (System.nanoTime() / 25000000L % 16L);
            Color c = o.getAspect() != null ? new Color(o.getAspect().getColor()) : Color.WHITE;
            float s = (0.1F + 0.3F * ((float) (o.orbMaxAge - o.orbAge) / o.orbMaxAge)) * 0.5F;
            sprite(o, x, y, z, PARTICLES, i / 16.0F, (i + 1) / 16.0F, 0.5F, 0.5625F, s * 2, c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, 0.5F,
                    o.getAspect() != null ? o.getAspect().getBlend() : 1);
        }
    }

    /** TC4 RenderEmber: growing fire sprite (row 9) */
    public static class Ember extends Sprite<EntityEmber> {
        public Ember(RenderManager rm) { super(rm); }

        @Override
        public void doRender(EntityEmber e, double x, double y, double z, float yaw, float pt) {
            int p = (int) (8.0F * ((float) e.ticksExisted / e.duration));
            float u = (7 + p) / 16.0F;
            float fc = (float) e.ticksExisted / e.duration;
            sprite(e, x, y, z, PARTICLES, u, u + 0.0625F, 0.5625F, 0.625F, (0.25F + fc) * 0.5F, 1, 1, 1, 0.9F, 1);
        }
    }

    /** TC4 RenderExplosiveOrb: row-13 sprite of particles2.png */
    public static class ExplosiveOrb extends Sprite<EntityExplosiveOrb> {
        public ExplosiveOrb(RenderManager rm) { super(rm); }

        @Override
        public void doRender(EntityExplosiveOrb e, double x, double y, double z, float yaw, float pt) {
            float u = e.ticksExisted % 4 / 16.0F;
            sprite(e, x, y, z, PARTICLES2, u, u + 0.0625F, 0.8125F, 0.875F, 0.35F, 1, 1, 1, 0.8F, 771);
        }
    }

    /** TC4 RenderElectricOrb: pulsing lightning orb (shock orb; golem orb red variant) */
    public static class ElectricOrb extends Sprite<Entity> {
        public ElectricOrb(RenderManager rm) { super(rm); }

        @Override
        public void doRender(Entity e, double x, double y, double z, float yaw, float pt) {
            float u = (1 + e.ticksExisted % 6) / 8.0F;
            float v = e instanceof EntityGolemOrb && ((EntityGolemOrb) e).red ? 0.75F : 0.875F;
            float bob = MathHelper.sin(e.ticksExisted / 5.0F) * 0.2F + 0.2F;
            sprite(e, x, y, z, PARTICLES, u, u + 0.125F, v, v + 0.125F, 0.5F * (1.0F + bob), 1, 1, 1, 0.8F, 1);
        }
    }

    /** TC4 RenderEldritchOrb-like sprite core is in RenderEldritchOrb; primal orb = star + particle core */
    public static class PrimalOrb extends Sprite<EntityPrimalOrb> {
        private final RenderEldritchOrb star;

        public PrimalOrb(RenderManager rm) { super(rm); star = new RenderEldritchOrb(rm); }

        @Override
        public void doRender(EntityPrimalOrb e, double x, double y, double z, float yaw, float pt) {
            star.doRender(e, x, y, z, yaw, pt);
            float u = e.ticksExisted % 13 / 16.0F;
            sprite(e, x, y, z, PARTICLES, u, u + 0.0624375F, 0.125F, 0.1875F, 0.25F, 1, 1, 1, 0.8F, 1);
        }
    }

    /** TC4 RenderFrostShard: the orb.obj crystal, randomly squashed per entity */
    public static class FrostShard extends Sprite<EntityFrostShard> {
        private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/orb.obj"));
        private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/blocks/frostshard.png");

        public FrostShard(RenderManager rm) { super(rm); }

        @Override
        public void doRender(EntityFrostShard s, double x, double y, double z, float yaw, float pt) {
            bindTexture(TEX);
            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.translate((float) x, (float) y, (float) z);
            Random rnd = new Random(s.getEntityId());
            GlStateManager.rotate(s.prevRotationYaw + (s.rotationYaw - s.prevRotationYaw) * pt, 0, 1, 0);
            GlStateManager.rotate(s.prevRotationPitch + (s.rotationPitch - s.prevRotationPitch) * pt, 0, 0, 1);
            float base = s.getDamage() * 0.1F;
            GlStateManager.scale(base + rnd.nextFloat() * 0.1F, base + rnd.nextFloat() * 0.1F, base + rnd.nextFloat() * 0.1F);
            MODEL.renderAll();
            GlStateManager.disableBlend();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
        }
    }

    /** vanilla arrow model + a primal-coloured wisp glow (TC4 RenderPrimalArrow) */
    public static class PrimalArrow extends RenderArrow<EntityPrimalArrow> {
        private static final ResourceLocation ARROW = new ResourceLocation("textures/entity/arrow.png");
        private static final ResourceLocation WISP = new ResourceLocation("thaumcraft4", "textures/misc/wisp.png");

        public PrimalArrow(RenderManager rm) { super(rm); }

        @Override protected ResourceLocation getEntityTexture(EntityPrimalArrow e) { return ARROW; }

        @Override
        public void doRender(EntityPrimalArrow a, double x, double y, double z, float yaw, float pt) {
            super.doRender(a, x, y, z, yaw, pt);
            Color c = new Color(BlockCustomOreItem.colors[Math.min(a.type + 1, BlockCustomOreItem.colors.length - 1)]);
            int i = a.ticksExisted % 16;
            float alpha = a.arrowShake > 0 ? 0.5F : 1.0F;
            sprite(a, x, y, z, WISP, (i % 4) / 4.0F, (i % 4 + 0.99F) / 4.0F, (i / 4) / 4.0F, (i / 4 + 0.99F) / 4.0F, 0.5F,
                    c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, alpha, a.type < 5 ? 1 : 771);
        }
    }

    /** TC4 RenderDart: vanilla arrow texture */
    public static class Dart extends RenderArrow<EntityDart> {
        private static final ResourceLocation ARROW = new ResourceLocation("textures/entity/arrow.png");
        public Dart(RenderManager rm) { super(rm); }
        @Override protected ResourceLocation getEntityTexture(EntityDart e) { return ARROW; }
    }
}
