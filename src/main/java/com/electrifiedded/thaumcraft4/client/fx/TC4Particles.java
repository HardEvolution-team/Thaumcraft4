package com.electrifiedded.thaumcraft4.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * TC4 client/fx/particles FXWisp / FXSparkle / FXSpark / FXBurst on the shared {@link TC4Fx} pool: the colour "types" 0-7 of the
 * originals (purple, yellow, blue, green, red, dark, white, orange/teal), motes drifting to a target, twinkles, sparks and the node-texture burst.
 */
public final class TC4Particles {
    private TC4Particles() {}

    private static final ResourceLocation NODES = new ResourceLocation("thaumcraft4", "textures/misc/nodes.png");

    /** colour of FXWisp/FXSparkle type (wisp 7 = orange, sparkle 7 = teal) */
    private static float[] typeColor(World w, int type, boolean sparkle) {
        java.util.Random r = w.rand;
        return switch (type) {
            case 0 -> new float[]{0.75F + r.nextFloat() * 0.25F, 0.25F + r.nextFloat() * 0.25F, 0.75F + r.nextFloat() * 0.25F};
            case 1 -> new float[]{0.5F + r.nextFloat() * 0.3F, 0.5F + r.nextFloat() * 0.3F, 0.2F};
            case 2 -> new float[]{0.2F, 0.2F, 0.7F + r.nextFloat() * 0.3F};
            case 3 -> new float[]{0.2F, 0.7F + r.nextFloat() * 0.3F, 0.2F};
            case 4 -> new float[]{0.7F + r.nextFloat() * 0.3F, 0.2F, 0.2F};
            case 5 -> new float[]{r.nextFloat() * 0.1F, r.nextFloat() * 0.1F, r.nextFloat() * 0.1F};
            case 6 -> new float[]{0.8F + r.nextFloat() * 0.2F, 0.8F + r.nextFloat() * 0.2F, 0.8F + r.nextFloat() * 0.2F};
            case 7 -> sparkle ? new float[]{0.2F, 0.5F + r.nextFloat() * 0.3F, 0.6F + r.nextFloat() * 0.3F}
                    : new float[]{0.7F + r.nextFloat() * 0.3F, 0.5F + r.nextFloat() * 0.2F, 0.3F + r.nextFloat() * 0.1F};
            default -> new float[]{1, 1, 1};
        };
    }

    /** FXWisp: a soft glow mote that fades in and out (or shrinks); optionally drifting to (tx,ty,tz) over its life or homing on an entity. */
    public static void wisp(World w, double x, double y, double z, float size, float r, float g, float b, double tx, double ty, double tz, boolean hasTarget,
                            Entity target, int blend, boolean shrink, float gravity) {
        if (TC4Fx.count(1) == 0) return;
        final float base = 0.5F * size;
        TC4Fx.P p = new TC4Fx.P(w, x, y, z) {
            @Override public void tick() {
                if (age++ >= max) { dead = true; return; }
                my -= 0.04 * gravity;
                x += mx; y += my; z += mz;
                if (this.tx != Double.MAX_VALUE && target != null) {
                    mx *= 0.985; my *= 0.985; mz *= 0.985;
                    double dx = target.posX - x, dy = target.posY + target.height / 2.0F - y, dz = target.posZ - z;
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (d < 0.3) { dead = true; return; }
                    mx = MathHelper.clamp(mx + dx / d * 0.2, -0.2, 0.2); my = MathHelper.clamp(my + dy / d * 0.2, -0.2, 0.2); mz = MathHelper.clamp(mz + dz / d * 0.2, -0.2, 0.2);
                } else { mx *= 0.98; my *= 0.98; mz *= 0.98; }
            }
            @Override public int layer() { return blend == 1 ? 0 : 1; }
            @Override public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {
                float agescale = shrink ? (float) (max - age) / max : (float) age / (max / 2.0F);
                if (!shrink && agescale > 1.0F) agescale = 2.0F - agescale;
                float s = base * agescale;
                // the glow is the bottom-left 32x32 cell of particles.png
                sprite(bb, 0.0F, 0.875F, 0.125F, 1.0F, s, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz, 0.5F);
            }
        };
        p.r = r == 0.0F ? 1.0F : r; p.g = g; p.b = b;
        p.gravity = gravity;
        p.max = (int) (36.0 / (Math.random() * 0.3 + 0.7));
        if (hasTarget) {
            p.mx = (tx - x) / p.max; p.my = (ty - y) / p.max; p.mz = (tz - z) / p.max;
        }
        if (target == null) p.tx = Double.MAX_VALUE;
        TC4Fx.add(p);
    }

    /** proxy.wispFX(world, x, y, z, size, r, g, b) */
    public static void wisp(World w, double x, double y, double z, float size, float r, float g, float b) {
        wisp(w, x, y, z, size, r, g, b, 0, 0, 0, false, null, 1, false, 0.0F);
    }

    /** proxy.wispFX2(world, x, y, z, size, type, shrink, clip, gravity) */
    public static void wisp(World w, double x, double y, double z, float size, int type, boolean shrink, float gravity) {
        float[] c = typeColor(w, type, false);
        wisp(w, x, y, z, size, c[0], c[1], c[2], 0, 0, 0, false, null, type == 5 ? 771 : 1, shrink, gravity);
    }

    /** proxy.wispFX3(world, x, y, z, tx, ty, tz, size, type, shrink, gravity) */
    public static void wisp(World w, double x, double y, double z, double tx, double ty, double tz, float size, int type, boolean shrink, float gravity) {
        float[] c = typeColor(w, type, false);
        wisp(w, x, y, z, size, c[0], c[1], c[2], tx, ty, tz, true, null, type == 5 ? 771 : 1, shrink, gravity);
    }

    /** proxy.wispFX4(world, x, y, z, entity, type, shrink, gravity): a mote flying into the entity */
    public static void wispToEntity(World w, double x, double y, double z, Entity target, int type, boolean shrink, float gravity) {
        float[] c = typeColor(w, type, false);
        wisp(w, x, y, z, 0.4F, c[0], c[1], c[2], 0, 0, 0, false, target, type == 5 ? 771 : 1, shrink, gravity);
    }

    /** FXSparkle: a 4-frame twinkle (particles.png row 2). type = colour 0-7, mult = ticks per frame. */
    public static void sparkle(World w, double x, double y, double z, double tx, double ty, double tz, boolean hasTarget, float size, int type, int mult, float gravity) {
        if (TC4Fx.count(1) == 0) return;
        float[] c = typeColor(w, type, true);
        final int multiplier = mult;
        TC4Fx.P p = new TC4Fx.P(w, x, y, z) {
            @Override public void tick() {
                if (age++ >= max) { dead = true; return; }
                my -= 0.04 * gravity;
                x += mx; y += my; z += mz;
            }
            @Override public int layer() { return type == 5 ? 1 : 0; }
            @Override public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {
                int part = 16 + age / multiplier;
                float u0 = part % 4 / 16.0F, v0 = 0.25F;
                float s = 0.1F * size * (float) (max - age + 1) / max;
                sprite(bb, u0, v0, u0 + 0.0624375F, v0 + 0.0624375F, s, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz, 1.0F);
            }
        };
        p.r = c[0]; p.g = c[1]; p.b = c[2];
        p.gravity = gravity;
        p.max = 3 * mult;
        if (hasTarget) { p.mx = (tx - x) / p.max; p.my = (ty - y) / p.max; p.mz = (tz - z) / p.max; }
        TC4Fx.add(p);
    }

    /** proxy.sparkle(x, y, z, size, color(0-7), gravity) */
    public static void sparkle(World w, double x, double y, double z, float size, int type, float gravity) {
        sparkle(w, x, y, z, 0, 0, 0, false, size, type, 2, gravity);
    }

    /** FXSparkle with an explicit colour (proxy.blockSparkle) */
    public static void sparkleRgb(World w, double x, double y, double z, float size, float r, float g, float b) {
        if (TC4Fx.count(1) == 0) return;
        TC4Fx.P p = new TC4Fx.P(w, x, y, z) {
            @Override public void tick() { if (age++ >= max) dead = true; }
            @Override public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {
                int part = 16 + age / 2;
                float u0 = part % 4 / 16.0F, v0 = 0.25F;
                sprite(bb, u0, v0, u0 + 0.0624375F, v0 + 0.0624375F, 0.1F * scale * (float) (max - age + 1) / max, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz, 1.0F);
            }
        };
        p.r = r == 0.0F ? 1.0F : r; p.g = g; p.b = b; p.scale = size; p.max = 6;
        TC4Fx.add(p);
    }

    /** FXSpark: a quick electric flash (particles2.png, 8x8 cells, 3 animations of 8 frames). */
    public static void spark(World w, double x, double y, double z, float size, float r, float g, float b, float a) {
        if (TC4Fx.count(1) == 0) return;
        final int row = w.rand.nextInt(3) * 8;
        final boolean flip = w.rand.nextBoolean();
        TC4Fx.P p = new TC4Fx.P(w, x, y, z) {
            @Override public void tick() { if (age++ >= max) dead = true; }
            @Override public int layer() { return 3; }
            @Override public void quad(BufferBuilder bb, float pt, float rx, float rz, float ryz, float rxy, float rxz, double ix, double iy, double iz) {
                int part = row + (int) ((float) age / max * 7.0F);
                float u0 = part % 8 / 8.0F, u1 = u0 + 0.125F, v0 = part / 8 / 8.0F, v1 = v0 + 0.125F;
                if (flip) { float t = u0; u0 = u1; u1 = t; }
                sprite(bb, u0, v0, u1, v1, scale, pt, rx, rz, ryz, rxy, rxz, ix, iy, iz, a);
            }
        };
        p.r = r; p.g = g; p.b = b; p.a = a;
        p.scale = size;
        p.max = 5 + w.rand.nextInt(5);
        TC4Fx.add(p);
    }

    /** FXBurst: the animated node-texture flash (nodes.png, 32 frames) where a wisp/node pops. */
    public static void burst(World w, double x, double y, double z, float size) {
        if (TC4Fx.count(1) == 0) return;
        TC4Fx.P p = new TC4Fx.P(w, x, y, z) {
            @Override public void tick() { if (age++ >= max) dead = true; }
            @Override public int layer() { return 2; }
            @Override public void custom(float pt, double ix, double iy, double iz) {
                Minecraft mc = Minecraft.getMinecraft();
                mc.getTextureManager().bindTexture(NODES);
                float u0 = age % 32 / 32.0F, u1 = u0 + 0.03125F, v0 = 0.96875F, v1 = 1.0F;
                float fx = (float) (x - ix), fy = (float) (y - iy), fz = (float) (z - iz);
                float s = scale;
                float rx = net.minecraft.client.renderer.ActiveRenderInfo.getRotationX(), rz = net.minecraft.client.renderer.ActiveRenderInfo.getRotationZ(),
                        ryz = net.minecraft.client.renderer.ActiveRenderInfo.getRotationYZ(), rxy = net.minecraft.client.renderer.ActiveRenderInfo.getRotationXY(),
                        rxz = net.minecraft.client.renderer.ActiveRenderInfo.getRotationXZ();
                BufferBuilder bb = Tessellator.getInstance().getBuffer();
                bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
                bb.pos(fx - rx * s - rxy * s, fy - rz * s, fz - ryz * s - rxz * s).tex(u1, v1).color(1, 1, 1, 0.75F).endVertex();
                bb.pos(fx - rx * s + rxy * s, fy + rz * s, fz - ryz * s + rxz * s).tex(u1, v0).color(1, 1, 1, 0.75F).endVertex();
                bb.pos(fx + rx * s + rxy * s, fy + rz * s, fz + ryz * s + rxz * s).tex(u0, v0).color(1, 1, 1, 0.75F).endVertex();
                bb.pos(fx + rx * s - rxy * s, fy - rz * s, fz + ryz * s - rxz * s).tex(u0, v1).color(1, 1, 1, 0.75F).endVertex();
                Tessellator.getInstance().draw();
            }
        };
        p.scale = size;
        p.max = 31;
        TC4Fx.add(p);
    }
}
