package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.client.model.entity.ModelEldritchGuardian;
import com.electrifiedded.thaumcraft4.client.model.entity.ModelWatcher;
import com.electrifiedded.thaumcraft4.client.tile.TileNodeRenderer;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.monster.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;

import java.util.Random;

/** Stage 12.3 renders: cultists, eldritch guardian, mind spider, watcher. */
public final class RenderEldritchMobs {
    private RenderEldritchMobs() {}

    static ResourceLocation tex(String n) { return RenderTaintMobs.tex(n); }

    /** TC4 RenderCultist: biped; ritual clerics bob and are tied to their altar by a floaty line. */
    public static class Cultist extends RenderBiped<EntityCultist> {
        private static final ResourceLocation SKIN = tex("cultist");

        public Cultist(RenderManager rm) { super(rm, new ModelBiped(), 0.5F); addLayer(armorLayer(this)); }
        static net.minecraft.client.renderer.entity.layers.LayerBipedArmor armorLayer(RenderBiped<?> r) {
            return new net.minecraft.client.renderer.entity.layers.LayerBipedArmor(r) {
                @Override protected void initArmor() {
                    modelLeggings = new ModelBiped(0.5F);
                    modelArmor = new ModelBiped(1.0F);
                }
            };
        }


        @Override protected ResourceLocation getEntityTexture(EntityCultist e) { return SKIN; }

        @Override
        public void doRender(EntityCultist e, double x, double y, double z, float yaw, float pt) {
            boolean rit = e instanceof EntityCultistCleric && ((EntityCultistCleric) e).getIsRitualist();
            float bob = 0.0F;
            GlStateManager.pushMatrix();
            if (rit) {
                float c = e.ticksExisted + pt + new Random(e.getEntityId()).nextInt(1000);
                bob = MathHelper.sin(c / 9.0F) * 0.1F + 0.21F;
                GlStateManager.translate(0.0, bob, 0.0);
            }
            super.doRender(e, x, y, z, yaw, pt);
            if (rit) {
                net.minecraft.util.math.BlockPos h = e.getHomePosition();
                double ex = e.posX, ey = e.posY + e.getEyeHeight() * 1.2F, ez = e.posZ;
                TileNodeRenderer.drawFloatyLine(x, y + e.getEyeHeight() * 1.2F, z, h.getX() + 0.5 - ex, h.getY() + 1.5 - bob - ey, h.getZ() + 0.5 - ez,
                        ex, ey, ez, 1114129, -0.03F, Math.min(e.ticksExisted, 10) / 10.0F, 0.25F);
            }
            GlStateManager.popMatrix();
        }
    }

    /** TC4 RenderEldritchGuardian: translucent (fades in with proximity outside the Outer Lands). */
    public static class Guardian extends RenderLiving<EntityEldritchGuardian> {
        private static final ResourceLocation SKIN = tex("eldritch_guardian");

        public Guardian(RenderManager rm) { super(rm, new ModelEldritchGuardian(), 0.5F); }

        @Override protected ResourceLocation getEntityTexture(EntityEldritchGuardian e) { return SKIN; }

        @Override
        public void doRender(EntityEldritchGuardian g, double x, double y, double z, float yaw, float pt) {
            float base = 1.0F;
            Entity v = Minecraft.getMinecraft().getRenderViewEntity();
            if (v != null && g.world.provider.getDimension() != TC4Config.dimensionOuterId) {
                float d6 = g.world.getDifficulty() == EnumDifficulty.HARD ? 576.0F : 1024.0F, d7 = 256.0F;
                double d8 = g.getDistanceSq(v.posX, v.posY, v.posZ);
                base = d8 < 256.0 ? 0.6F : (float) (1.0 - Math.min((double) (d6 - d7), d8 - d7) / (d6 - d7)) * 0.6F;
            }
            GlStateManager.enableBlend();
            GlStateManager.alphaFunc(516, 0.003921569F);
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color(1.0F, 1.0F, 1.0F, base);
            super.doRender(g, x, y, z, yaw, pt);
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
        }
    }

    public static class Leader extends RenderBiped<com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistLeader> {
        private static final ResourceLocation SKIN = tex("cultist");
        public Leader(RenderManager rm) { super(rm, new ModelBiped(), 0.5F); addLayer(Cultist.armorLayer(this)); }
        @Override protected ResourceLocation getEntityTexture(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistLeader e) { return SKIN; }
    }

    /** TC4 RenderEldritchGolem: model scaled 2.15 */
    public static class Golem extends RenderLiving<com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchGolem> {
        private static final ResourceLocation SKIN = tex("eldritch_golem");
        public Golem(RenderManager rm) { super(rm, new com.electrifiedded.thaumcraft4.client.model.entity.ModelEldritchGolem(), 0.5F); }
        @Override protected ResourceLocation getEntityTexture(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchGolem e) { return SKIN; }
        @Override protected void preRenderCallback(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchGolem e, float pt) { GlStateManager.scale(2.15F, 2.15F, 2.15F); }
    }

    /** TC4 renders the Warden with the guardian model, 1.5x and its own skin */
    public static class Warden extends RenderLiving<com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchWarden> {
        private static final ResourceLocation SKIN = tex("eldritch_warden");
        public Warden(RenderManager rm) { super(rm, new ModelEldritchGuardian(), 0.6F); }
        @Override protected ResourceLocation getEntityTexture(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchWarden e) { return SKIN; }
        @Override protected void preRenderCallback(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityEldritchWarden e, float pt) { GlStateManager.scale(1.5F, 1.5F, 1.5F); }
    }

    /** TC4 RenderCultistPortal: camera-facing animated 16-frame quad */
    public static class Portal extends net.minecraft.client.renderer.entity.Render<com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistPortal> {
        private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/misc/cultist_portal.png");
        public Portal(RenderManager rm) { super(rm); }
        @Override protected ResourceLocation getEntityTexture(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistPortal e) { return TEX; }
        @Override
        public void doRender(com.electrifiedded.thaumcraft4.entities.monster.boss.EntityCultistPortal p, double x, double y, double z, float yaw, float pt) {
            float scaley = 1.5F;
            int e = (int) Math.min(50.0F, p.ticksExisted + pt);
            if (p.hurtTime > 0) { double d = Math.sin(p.hurtTime * 72 * Math.PI / 180.0); scaley -= d / 4.0; e += 6.0 * d; }
            if (p.pulse > 0) { double d = Math.sin(p.pulse * 36 * Math.PI / 180.0); scaley += d / 4.0; e += 12.0 * d; }
            float scale = e / 50.0F * 1.3F;
            float m = (1.0F - p.getHealth() / p.getMaxHealth()) / 3.0F;
            float bob = net.minecraft.util.math.MathHelper.sin(p.ticksExisted / (5.0F - 12.0F * m)) * m + m;
            float bob2 = net.minecraft.util.math.MathHelper.sin(p.ticksExisted / (6.0F - 15.0F * m)) * m + m;
            float alpha = 1.0F - bob;
            scaley -= bob / 4.0F;
            scale -= bob2 / 3.0F;
            bindEntityTexture(p);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y + p.height / 2.0F, z);
            GlStateManager.rotate(-renderManager.playerViewY, 0, 1, 0);
            GlStateManager.rotate(renderManager.playerViewX, 1, 0, 0);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.color(1, 1, 1, alpha);
            net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            int frame = 15 - (int) (System.nanoTime() / 50000000L % 16);
            float v0 = frame / 16.0F, v1 = v0 + 0.0625F;
            net.minecraft.client.renderer.BufferBuilder bb = net.minecraft.client.renderer.Tessellator.getInstance().getBuffer();
            bb.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
            bb.pos(-scale, -scaley, 0).tex(v1, 0).endVertex();
            bb.pos(-scale, scaley, 0).tex(v1, 1).endVertex();
            bb.pos(scale, scaley, 0).tex(v0, 1).endVertex();
            bb.pos(scale, -scaley, 0).tex(v0, 0).endVertex();
            net.minecraft.client.renderer.Tessellator.getInstance().draw();
            GlStateManager.enableCull();
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }

    /** TC4 RenderMindSpider: faint, only the viewer (or everyone if no viewer) sees it. */
    public static class MindSpider extends RenderLiving<EntityMindSpider> {
        private static final ResourceLocation SKIN = tex("taint_spider");

        public MindSpider(RenderManager rm) { super(rm, new ModelSpider(), 0.0F); }

        @Override protected ResourceLocation getEntityTexture(EntityMindSpider e) { return SKIN; }
        @Override protected float getDeathMaxRotation(EntityMindSpider e) { return 180.0F; }
        @Override protected void preRenderCallback(EntityMindSpider e, float pt) { GlStateManager.scale(0.3F, 0.3F, 0.3F); }

        @Override
        public void doRender(EntityMindSpider e, double x, double y, double z, float yaw, float pt) {
            String v = e.getViewer();
            if (v.isEmpty() || v.equals(Minecraft.getMinecraft().player.getName())) super.doRender(e, x, y, z, yaw, pt);
        }

        @Override
        protected void renderModel(EntityMindSpider e, float ls, float la, float age, float yaw, float pitch, float scale) {
            bindEntityTexture(e);
            GlStateManager.pushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, Math.min(0.1F, e.ticksExisted / 100.0F));
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.alphaFunc(516, 0.003921569F);
            mainModel.render(e, ls, la, age, yaw, pitch, scale);
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
        }
    }

    /** TC4 RenderWatcher: guardian-model eye with a purple-to-white beam to its target. */
    public static class Watcher extends RenderLiving<EntityWatcher> {
        private static final ResourceLocation SKIN = tex("watcher");
        private static final ResourceLocation BEAM = tex("watcher_beam");

        public Watcher(RenderManager rm) { super(rm, new ModelWatcher(), 0.5F); }

        @Override protected ResourceLocation getEntityTexture(EntityWatcher e) { return SKIN; }

        private Vec3d pos(EntityLivingBase e, double yo, float pt) {
            return new Vec3d(e.lastTickPosX + (e.posX - e.lastTickPosX) * pt, yo + e.lastTickPosY + (e.posY - e.lastTickPosY) * pt,
                    e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt);
        }

        @Override
        public void doRender(EntityWatcher w, double x, double y, double z, float yaw, float pt) {
            super.doRender(w, x, y, z, yaw, pt);
            EntityLivingBase t = w.getTargetedEntity();
            if (t == null) return;
            float prog = w.getBeamProgress(pt);
            bindTexture(BEAM);
            net.minecraft.client.renderer.GlStateManager.glTexParameteri(3553, 10242, 10497);
            net.minecraft.client.renderer.GlStateManager.glTexParameteri(3553, 10243, 10497);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 1);
            float time = (float) w.world.getTotalWorldTime() + pt;
            float scroll = time * 0.5F % 1.0F;
            float eye = w.getEyeHeight();
            GlStateManager.pushMatrix();
            GlStateManager.translate((float) x, (float) y + eye, (float) z);
            Vec3d d = pos(t, t.height * 0.5, pt).subtract(pos(w, eye, pt));
            double len = d.length() + 1.0;
            d = d.normalize();
            float f7 = (float) Math.acos(d.y), f8 = (float) Math.atan2(d.z, d.x);
            GlStateManager.rotate(((float) (Math.PI / 2) + -f8) * (180.0F / (float) Math.PI), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(f7 * (180.0F / (float) Math.PI), 1.0F, 0.0F, 0.0F);
            double ang = time * 0.05 * -1.5;
            float f9 = prog * prog;
            int cr = 64 + (int) (f9 * 240.0F), cg = 32 + (int) (f9 * 192.0F), cb = 128 - (int) (f9 * 64.0F);
            double r1 = 0.2, r2 = r1 * 1.41;
            double d7 = Math.cos(ang + Math.PI * 0.75) * r2, d8 = Math.sin(ang + Math.PI * 0.75) * r2;
            double d9 = Math.cos(ang + Math.PI / 4) * r2, d10 = Math.sin(ang + Math.PI / 4) * r2;
            double d11 = Math.cos(ang + Math.PI * 1.25) * r2, d12 = Math.sin(ang + Math.PI * 1.25) * r2;
            double d13 = Math.cos(ang + Math.PI * 1.75) * r2, d14 = Math.sin(ang + Math.PI * 1.75) * r2;
            double d15 = Math.cos(ang + Math.PI) * r1, d16 = Math.sin(ang + Math.PI) * r1;
            double d17 = Math.cos(ang) * r1, d18 = Math.sin(ang) * r1;
            double d19 = Math.cos(ang + Math.PI / 2) * r1, d20 = Math.sin(ang + Math.PI / 2) * r1;
            double d21 = Math.cos(ang + Math.PI * 1.5) * r1, d22 = Math.sin(ang + Math.PI * 1.5) * r1;
            double u0 = 0.0, u1 = 0.4999, v0 = -1.0F + scroll, v1 = len * (0.5 / r1) + v0;
            BufferBuilder bb = Tessellator.getInstance().getBuffer();
            bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            quad(bb, d15, d16, d17, d18, len, u0, u1, v0, v1, cr, cg, cb);
            quad(bb, d19, d20, d21, d22, len, u0, u1, v0, v1, cr, cg, cb);
            double dv = w.ticksExisted % 2 == 0 ? 0.5 : 0.0;
            bb.pos(d7, len, d8).tex(0.5, dv + 0.5).color(cr, cg, cb, 255).endVertex();
            bb.pos(d9, len, d10).tex(1.0, dv + 0.5).color(cr, cg, cb, 255).endVertex();
            bb.pos(d13, len, d14).tex(1.0, dv).color(cr, cg, cb, 255).endVertex();
            bb.pos(d11, len, d12).tex(0.5, dv).color(cr, cg, cb, 255).endVertex();
            Tessellator.getInstance().draw();
            GlStateManager.popMatrix();
            GlStateManager.disableBlend();
            GlStateManager.enableCull();
            GlStateManager.enableLighting();
        }

        private static void quad(BufferBuilder bb, double a, double b, double c, double d, double len, double u0, double u1, double v0, double v1, int r, int g, int bl) {
            bb.pos(a, len, b).tex(u1, v1).color(r, g, bl, 255).endVertex();
            bb.pos(a, 0.0, b).tex(u1, v0).color(r, g, bl, 255).endVertex();
            bb.pos(c, 0.0, d).tex(u0, v0).color(r, g, bl, 255).endVertex();
            bb.pos(c, len, d).tex(u0, v1).color(r, g, bl, 255).endVertex();
        }
    }
}
