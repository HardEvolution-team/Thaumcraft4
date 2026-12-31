package com.electrifiedded.thaumcraft4.client.fx;

import com.electrifiedded.thaumcraft4.Reference;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * TC4 ParticleEngine + the stage-14.3 particles (FXVisSparkle, FXEssentiaTrail, FXBlockRunes, FXBoreParticles) on the original particles.png sheet.
 * Self-contained pool (ticked on ClientTickEvent, drawn in RenderWorldLastEvent, additive blend, capped) so it does not depend on the vanilla ParticleManager.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Side.CLIENT)
public final class TC4Fx {
    public static final ResourceLocation PARTICLES = new ResourceLocation(Reference.MOD_ID, "textures/misc/particles.png");
    public static final ResourceLocation PARTICLES2 = new ResourceLocation(Reference.MOD_ID, "textures/misc/particles2.png");
    private static final int CAP = 1500;
    private static final List<P> LIST = new ArrayList<>();
    private static World lastWorld;

    private TC4Fx() {}

    public static abstract class P {
        public final World world;
        public double x, y, z, px, py, pz, mx, my, mz, tx, ty, tz;
        public int age, max = 20;
        public float r = 1, g = 1, b = 1, a = 0.5F, scale = 1, gravity;
        public boolean dead, noClip = true;
        protected final Random rand;

        public P(World w, double x, double y, double z) {
            world = w;
            rand = w.rand;
            this.x = px = x;
            this.y = py = y;
            this.z = pz = z;
        }

        public abstract void tick();

        /** 0 = particles.png billboards, 1 = block atlas billboards, 2 = custom (own GL), 3 = particles2.png billboards */
        public int layer() { return 0; }

        public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {}

        public void custom(float pt, double ix, double iy, double iz) {}

        protected void move() {
            if (!noClip) {
                BlockPos bp = new BlockPos(x, y, z);
                if (world.getBlockState(bp).isFullCube()) { my += 0.02; }
            }
            x += mx; y += my; z += mz;
        }

        protected void aim(double speed, double clamp, double nearScale, double nearDist) {
            double dx = tx - x, dy = ty - y, dz = tz - z;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < 1.0E-4) return;
            double s = speed;
            if (d < nearDist) { scale *= (float) nearScale; }
            mx += dx / d * s; my += dy / d * s; mz += dz / d * s;
            mx = MathHelper.clamp(mx, -clamp, clamp); my = MathHelper.clamp(my, -clamp, clamp); mz = MathHelper.clamp(mz, -clamp, clamp);
        }

        protected double dist() {
            double dx = tx - x, dy = ty - y, dz = tz - z;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

        protected void sprite(BufferBuilder bb, float u0, float v0, float u1, float v1, float size, float pt, float rx, float rz, float ryz, float rxy, float rxz,
                              double ix, double iy, double iz, float alpha) {
            float fx = (float) (px + (x - px) * pt - ix), fy = (float) (py + (y - py) * pt - iy), fz = (float) (pz + (z - pz) * pt - iz);
            bb.pos(fx - rx * size - rxy * size, fy - rz * size, fz - ryz * size - rxz * size).tex(u1, v1).color(r, g, b, alpha).endVertex();
            bb.pos(fx - rx * size + rxy * size, fy + rz * size, fz - ryz * size + rxz * size).tex(u1, v0).color(r, g, b, alpha).endVertex();
            bb.pos(fx + rx * size + rxy * size, fy + rz * size, fz + ryz * size + rxz * size).tex(u0, v0).color(r, g, b, alpha).endVertex();
            bb.pos(fx + rx * size - rxy * size, fy - rz * size, fz + ryz * size - rxz * size).tex(u0, v1).color(r, g, b, alpha).endVertex();
        }
    }

    public static void add(P p) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity v = mc.getRenderViewEntity();
        if (v != null && v.getDistanceSq(p.x, p.y, p.z) > (mc.gameSettings.fancyGraphics ? 64 * 64 : 32 * 32)) return;
        synchronized (LIST) {
            if (LIST.size() >= CAP) LIST.remove(0);
            LIST.add(p);
        }
    }

    /** vanilla ParticleManager particleSetting: 0 all, 1 decreased, 2 minimal */
    public static int count(int base) {
        int s = Minecraft.getMinecraft().gameSettings.particleSetting;
        return s == 2 ? 0 : s == 1 ? base : base * 2;
    }

    private static final class SourceFx {
        final BlockPos start, end;
        final int color;
        int ticks = 15;
        SourceFx(BlockPos start, BlockPos end, int color) { this.start = start; this.end = end; this.color = color; }
    }

    private static final java.util.HashMap<String, SourceFx> SOURCES = new java.util.HashMap<>();
    private static int tickCount;

    /** TC4 PacketFXEssentiaSource: a stream of essentia trails from the drained container (end) to the consumer (start) for 15 ticks. */
    public static void essentiaSource(BlockPos consumer, BlockPos source, int color) {
        String key = consumer + ":" + source + ":" + color;
        SourceFx f = SOURCES.get(key);
        if (f != null) f.ticks = 15; else SOURCES.put(key, new SourceFx(consumer, source, color));
    }

    private static void tickSources(World w) {
        tickCount++;
        for (Iterator<SourceFx> it = SOURCES.values().iterator(); it.hasNext(); ) {
            SourceFx fx = it.next();
            if (fx.ticks <= 0 || w == null) { it.remove(); continue; }
            int mod = w.getTileEntity(fx.start) instanceof com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix ? -1 : 0;
            if (fx.ticks > 5) essentiaTrail(w, fx.end.getX(), fx.end.getY(), fx.end.getZ(), fx.start.getX(), fx.start.getY() + mod, fx.start.getZ(), tickCount, fx.color, 1.0F);
            else essentiaTrail(w, fx.end.getX(), fx.end.getY(), fx.end.getZ(), fx.start.getX(), fx.start.getY() + mod, fx.start.getZ(), tickCount - (5 - fx.ticks), fx.color, fx.ticks * fx.ticks / 25.0F);
            fx.ticks--;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        World w = Minecraft.getMinecraft().world;
        if (!Minecraft.getMinecraft().isGamePaused()) tickSources(w);
        synchronized (LIST) {
            if (w != lastWorld) { LIST.clear(); lastWorld = w; }
            for (Iterator<P> it = LIST.iterator(); it.hasNext(); ) {
                P p = it.next();
                p.px = p.x; p.py = p.y; p.pz = p.z;
                p.tick();
                if (p.dead) it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void render(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity view = mc.getRenderViewEntity();
        if (view == null) return;
        synchronized (LIST) {
            if (LIST.isEmpty()) return;
            float pt = e.getPartialTicks();
            double ix = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt, iy = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt,
                    iz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;
            // names are those of Particle.renderParticle's parameters, which vanilla fills from differently named getters
            float rx = ActiveRenderInfo.getRotationX(), rz = ActiveRenderInfo.getRotationXZ(), ryz = ActiveRenderInfo.getRotationZ(),
                    rxy = ActiveRenderInfo.getRotationYZ(), rxz = ActiveRenderInfo.getRotationXY();
            GlStateManager.pushMatrix();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003921569F);
            GlStateManager.color(1, 1, 1, 1);
            for (int layer = 0; layer < 4; layer++) {
                boolean any = false;
                for (P p : LIST) if (p.layer() == layer) { any = true; break; }
                if (!any) continue;
                if (layer == 2) {
                    GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                    for (P p : LIST) if (p.layer() == 2) p.custom(pt, ix, iy, iz);
                    continue;
                }
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, layer == 1 ? GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA : GlStateManager.DestFactor.ONE);
                mc.getTextureManager().bindTexture(layer == 0 ? PARTICLES : layer == 3 ? PARTICLES2 : TextureMap.LOCATION_BLOCKS_TEXTURE);
                BufferBuilder bb = Tessellator.getInstance().getBuffer();
                bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
                for (P p : LIST) if (p.layer() == layer) p.quad(bb, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz);
                Tessellator.getInstance().draw();
            }
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            GlStateManager.enableCull();
            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
        }
    }

    // ---- particles ----

    /** FXVisSparkle: green sparkle homing from the drained node to the drainer (vis network drain). */
    public static void visSparkle(World w, double x, double y, double z, double tx, double ty, double tz, int color) {
        P p = new P(w, x, y, z) {
            float sizeMod = 45 + rand.nextInt(15);
            @Override public void tick() {
                if (age++ >= max) { dead = true; return; }
                move();
                mx *= 0.985; my *= 0.985; mz *= 0.985;
                double d = dist();
                if (d < 2.0) scale *= 0.95F;
                if (d < 0.2) max = age;
                if (age < 10) scale = age / sizeMod;
                aim(0.1, 0.1, 1.0, 0);
            }
            @Override public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {
                float bob = MathHelper.sin(age / 3.0F) * 0.3F + 6.0F;
                float u0 = (age % 16) / 16.0F, v0 = 0.5F;
                sprite(bb, u0, v0, u0 + 0.0624375F, v0 + 0.0624375F, 0.1F * scale * bob, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz, 0.5F);
            }
        };
        p.tx = tx; p.ty = ty; p.tz = tz; p.max = 1000; p.scale = 0;
        p.mx = (float) w.rand.nextGaussian() * 0.01F; p.my = (float) w.rand.nextGaussian() * 0.01F; p.mz = (float) w.rand.nextGaussian() * 0.01F;
        java.awt.Color c = new java.awt.Color(color);
        p.r = c.getRed() / 255.0F; p.g = c.getGreen() / 255.0F; p.b = c.getBlue() / 255.0F;
        add(p);
    }

    /** FXEssentiaTrail: coloured wisp rising/curving from a source container to the consumer. */
    public static void essentiaTrail(World w, int x, int y, int z, int x2, int y2, int z2, int count, int color, float scale) {
        P p = new P(w, x + 0.5, y + 0.5, z + 0.5) {
            @Override public void tick() {
                if (age++ >= max) { dead = true; return; }
                my += 0.01 * gravity;
                move();
                mx *= 0.985; my *= 0.985; mz *= 0.985;
                mx = MathHelper.clamp(mx, -0.05, 0.05); my = MathHelper.clamp(my, -0.05, 0.05); mz = MathHelper.clamp(mz, -0.05, 0.05);
                double d = dist();
                if (d < 2.0) this.scale *= 0.98F;
                if (this.scale < 0.2F || d < 1.0E-4) { dead = true; return; }
                double f = 0.01 / Math.min(1.0, d);
                mx += (tx - x) / d * f; my += (ty - y) / d * f; mz += (tz - z) / d * f;
            }
            @Override public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {
                float s = MathHelper.sin((age - count) / 5.0F) * 0.25F + 1.0F;
                sprite(bb, 0.5625F, 0.0625F, 0.625F, 0.125F, 0.1F * this.scale * s, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz, 0.5F);
            }
        };
        p.tx = x2 + 0.5; p.ty = y2 + 0.5; p.tz = z2 + 0.5;
        p.scale = (MathHelper.sin(count / 2.0F) * 0.1F + 1.0F) * scale;
        double dx = p.tx - p.x, dy = p.ty - p.y, dz = p.tz - p.z;
        int base = Math.max(1, (int) (Math.sqrt(dx * dx + dy * dy + dz * dz) * 30.0F));
        p.max = base / 2 + w.rand.nextInt(base);
        p.mx = MathHelper.sin(count / 4.0F) * 0.015F + w.rand.nextGaussian() * 0.002F;
        p.my = 0.1F + MathHelper.sin(count / 3.0F) * 0.01F;
        p.mz = MathHelper.sin(count / 2.0F) * 0.015F + w.rand.nextGaussian() * 0.002F;
        java.awt.Color c = new java.awt.Color(color);
        float mr = c.getRed() / 255.0F * 0.2F, mg = c.getGreen() / 255.0F * 0.2F, mb = c.getBlue() / 255.0F * 0.2F;
        p.r = c.getRed() / 255.0F - mr + w.rand.nextFloat() * mr;
        p.g = c.getGreen() / 255.0F - mg + w.rand.nextFloat() * mg;
        p.b = c.getBlue() / 255.0F - mb + w.rand.nextFloat() * mb;
        p.gravity = 0.2F;
        add(p);
    }

    /** FXBlockRunes: a glowing rune that fades in/out over a block (thaumometer scan). */
    public static void blockRunes(World w, double x, double y, double z, float r, float g, float b, int dur, float grav) {
        final float rotation = w.rand.nextInt(4) * 90;
        final int runeIndex = (int) (Math.random() * 16.0 + 224.0);
        final double ofx = w.rand.nextFloat() * 0.2, ofy = -0.3 + w.rand.nextFloat() * 0.6;
        P p = new P(w, x + 0.5, y + 0.5, z + 0.5) {
            float alpha;
            @Override public void tick() {
                float th = max / 5.0F;
                alpha = age <= th ? age / th : (float) (max - age) / max;
                if (age++ >= max) dead = true;
                my -= 0.04 * gravity;
                x += mx; y += my; z += mz;
            }
            @Override public int layer() { return 2; }
            @Override public void custom(float pt, double ix, double iy, double iz) {
                Minecraft.getMinecraft().getTextureManager().bindTexture(PARTICLES);
                GlStateManager.pushMatrix();
                GlStateManager.translate((float) (px + (x - px) * pt - ix), (float) (py + (y - py) * pt - iy), (float) (pz + (z - pz) * pt - iz));
                GlStateManager.rotate(rotation, 0, 1, 0);
                GlStateManager.rotate(90, 0, 0, 1);
                GlStateManager.translate(ofx, ofy, -0.51);
                float u0 = runeIndex % 16 / 16.0F, v0 = 0.375F, s = 0.3F * scale;
                BufferBuilder bb = Tessellator.getInstance().getBuffer();
                bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
                bb.pos(-0.5 * s, 0.5 * s, 0).tex(u0 + 0.0624375F, v0 + 0.0624375F).color(r, g, b, alpha / 2.0F).endVertex();
                bb.pos(0.5 * s, 0.5 * s, 0).tex(u0 + 0.0624375F, v0).color(r, g, b, alpha / 2.0F).endVertex();
                bb.pos(0.5 * s, -0.5 * s, 0).tex(u0, v0).color(r, g, b, alpha / 2.0F).endVertex();
                bb.pos(-0.5 * s, -0.5 * s, 0).tex(u0, v0 + 0.0624375F).color(r, g, b, alpha / 2.0F).endVertex();
                Tessellator.getInstance().draw();
                GlStateManager.popMatrix();
            }
        };
        p.r = r == 0.0F ? 1.0F : r; p.g = g; p.b = b;
        p.max = 3 * dur;
        p.gravity = grav;
        p.scale = (float) (1.0 + w.rand.nextGaussian() * 0.1F);
        add(p);
    }

    /** FXBoreParticles: a piece of the block's own texture pulled into the hungry node. */
    public static void blockBit(World w, double x, double y, double z, double tx, double ty, double tz, IBlockState state, BlockPos colour) {
        TextureAtlasSprite spr = Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(state);
        P p = new P(w, x, y, z) {
            final float ju = w.rand.nextFloat() * 3.0F, jv = w.rand.nextFloat() * 3.0F;
            @Override public void tick() {
                int fx = MathHelper.floor(x), fy = MathHelper.floor(y), fz = MathHelper.floor(z);
                if (age++ < max && (fx != MathHelper.floor(tx) || fy != MathHelper.floor(ty) || fz != MathHelper.floor(tz))) {
                    x += mx; y += my; z += mz;
                    mx *= 0.985; my *= 0.985; mz *= 0.985;
                    double d = dist();
                    double f = 0.3;
                    if (d < 4.0) { scale *= 0.9F; f = 0.6; }
                    aim(f, 0.35, 1.0, 0);
                } else dead = true;
            }
            @Override public int layer() { return 1; }
            @Override public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {
                float u0 = spr.getInterpolatedU(ju / 4.0F * 16.0F), u1 = spr.getInterpolatedU((ju + 1.0F) / 4.0F * 16.0F);
                float v0 = spr.getInterpolatedV(jv / 4.0F * 16.0F), v1 = spr.getInterpolatedV((jv + 1.0F) / 4.0F * 16.0F);
                sprite(bb, u0, v0, u1, v1, 0.1F * scale, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz, 1.0F);
            }
        };
        p.tx = tx; p.ty = ty; p.tz = tz;
        p.scale = w.rand.nextFloat() * 0.3F + 0.4F;
        double dx = tx - x, dy = ty - y, dz = tz - z;
        int base = Math.max(1, (int) (Math.sqrt(dx * dx + dy * dy + dz * dz) * 3.0F));
        p.max = base / 2 + w.rand.nextInt(base);
        p.mx = (float) w.rand.nextGaussian() * 0.01F; p.my = (float) w.rand.nextGaussian() * 0.01F; p.mz = (float) w.rand.nextGaussian() * 0.01F;
        int col = Minecraft.getMinecraft().getBlockColors().colorMultiplier(state, w, colour, 0);
        float m = 0.6F;
        p.r = m * ((col >> 16 & 255) / 255.0F); p.g = m * ((col >> 8 & 255) / 255.0F); p.b = m * ((col & 255) / 255.0F);
        if (col == -1) { p.r = p.g = p.b = m; }
        add(p);
    }
}
