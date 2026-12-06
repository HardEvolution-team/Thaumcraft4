package com.electrifiedded.thaumcraft4.util;

import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * TC4 Thaumcraft.proxy mob FX (burst, wispFX, slimeJumpFX, splooshFX, taintsplosionFX, tentacleAriseFX, swarm...) as
 * vanilla particles. Safe to call from common code: does nothing on the server. TC4 sprite FX -> stage 14.3.
 */
public final class MobFX {
    private MobFX() {}

    private static final int SLIME = Item.getIdFromItem(Items.SLIME_BALL);

    /** TC4 FXBurst: a flash where a wisp appears/dies. */
    public static void burst(World w, double x, double y, double z, float size) {
        if (!w.isRemote) return;
        for (int i = 0; i < 12; i++)
            w.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK, x, y, z, w.rand.nextGaussian() * 0.08 * size, w.rand.nextGaussian() * 0.08 * size,
                    w.rand.nextGaussian() * 0.08 * size);
    }

    /** TC4 FXWisp with an RGB colour: a coloured mote (REDSTONE dust takes the colour as its speed). */
    public static void wisp(World w, double x, double y, double z, float r, float g, float b) {
        if (!w.isRemote) return;
        w.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, Math.max(r, 0.001F), g, b);
    }

    /** TC4 slimeJumpFX: purple slime bits around a jumping thaumic slime. */
    public static void slimeJump(Entity e, int i) {
        World w = e.world;
        if (!w.isRemote) return;
        float f = w.rand.nextFloat() * (float) Math.PI * 2.0F;
        float f1 = w.rand.nextFloat() * 0.5F + 0.5F;
        w.spawnParticle(EnumParticleTypes.ITEM_CRACK, e.posX + MathHelper.sin(f) * i * 0.5F * f1,
                (e.getEntityBoundingBox().minY + e.getEntityBoundingBox().maxY) / 2.0, e.posZ + MathHelper.cos(f) * i * 0.5F * f1, 0, 0, 0, SLIME);
    }

    /** TC4 splooshFX(Entity): slime splash around a taint creature. */
    public static void sploosh(Entity e) {
        World w = e.world;
        if (!w.isRemote) return;
        float f = w.rand.nextFloat() * (float) Math.PI * 2.0F;
        float f1 = w.rand.nextFloat() * 0.5F + 0.5F;
        w.spawnParticle(EnumParticleTypes.ITEM_CRACK, e.posX + MathHelper.sin(f) * f1, e.posY + w.rand.nextFloat() * e.height,
                e.posZ + MathHelper.cos(f) * f1, 0, 0, 0, SLIME);
    }

    /** TC4 splooshFX(world, x, y, z) */
    public static void sploosh(World w, int x, int y, int z) {
        if (!w.isRemote) return;
        float f = w.rand.nextFloat() * (float) Math.PI * 2.0F;
        float f1 = w.rand.nextFloat() * 0.5F + 0.5F;
        w.spawnParticle(EnumParticleTypes.ITEM_CRACK, x + MathHelper.sin(f) * f1 + 0.5, y + w.rand.nextFloat(), z + MathHelper.cos(f) * f1 + 0.5,
                0, 0, 0, SLIME);
    }

    /** TC4 taintsplosionFX: a taint creature bursting. */
    public static void taintsplosion(Entity e) {
        World w = e.world;
        if (!w.isRemote) return;
        w.spawnParticle(EnumParticleTypes.ITEM_CRACK, e.posX, e.posY + w.rand.nextFloat() * e.height, e.posZ,
                w.rand.nextGaussian() * 0.1, w.rand.nextFloat() * 0.2, w.rand.nextGaussian() * 0.1, SLIME);
    }

    /** TC4 tentacleAriseFX: ground bits and block dust around a rising taintacle. */
    public static void tentacleArise(Entity e) {
        World w = e.world;
        if (!w.isRemote) return;
        for (int j = 0; j < 2.0F * e.height; j++) {
            float f = w.rand.nextFloat() * (float) Math.PI * e.height;
            float f1 = w.rand.nextFloat() * 0.5F + 0.5F;
            w.spawnParticle(EnumParticleTypes.ITEM_CRACK, e.posX + MathHelper.sin(f) * e.height * 0.25F * f1, e.posY,
                    e.posZ + MathHelper.cos(f) * e.height * 0.25F * f1, 0, 0.1, 0, SLIME);
        }
    }

    /** TC4 swarmParticleFX: one swarm mote near the swarm. */
    public static void swarm(World w, Entity e) {
        if (!w.isRemote) return;
        w.spawnParticle(EnumParticleTypes.REDSTONE, e.posX + (w.rand.nextFloat() - w.rand.nextFloat()) * 2.0F,
                e.posY + (w.rand.nextFloat() - w.rand.nextFloat()) * 2.0F, e.posZ + (w.rand.nextFloat() - w.rand.nextFloat()) * 2.0F,
                0.8F + w.rand.nextFloat() * 0.2F, w.rand.nextFloat() * 0.4F, 1.0F - w.rand.nextFloat() * 0.2F);
    }

    /** vanilla particle with gaussian speed in the entity box (TC4 mobs' "happyVillager"/"angryVillager"/"explode") */
    public static void around(Entity e, EnumParticleTypes type, int n, double yOff) {
        World w = e.world;
        if (!w.isRemote) return;
        for (int i = 0; i < n; i++)
            w.spawnParticle(type, e.posX + w.rand.nextFloat() * e.width * 2.0F - e.width, e.posY + yOff + w.rand.nextFloat() * e.height,
                    e.posZ + w.rand.nextFloat() * e.width * 2.0F - e.width, w.rand.nextGaussian() * 0.02, w.rand.nextGaussian() * 0.02,
                    w.rand.nextGaussian() * 0.02);
    }
}
