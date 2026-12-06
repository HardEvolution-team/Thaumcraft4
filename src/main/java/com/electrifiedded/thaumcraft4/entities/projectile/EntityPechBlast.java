package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.entities.monster.EntityPech;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** TC4 EntityPechBlast: thaumaturge pech / pech focus bolt; poison, slowness or weakness (all three with nightshade). */
public class EntityPechBlast extends EntityThrowable {
    int strength = 0;
    int duration = 0;
    boolean nightshade = false;

    public EntityPechBlast(World world) {
        super(world);
    }

    public EntityPechBlast(World world, EntityLivingBase thrower, int strength, int duration, boolean nightshade) {
        super(world, thrower);
        this.strength = strength;
        this.nightshade = nightshade;
        this.duration = duration;
    }

    public EntityPechBlast(World world, double x, double y, double z, int strength, int duration, boolean nightshade) {
        super(world, x, y, z);
        this.strength = strength;
        this.nightshade = nightshade;
        this.duration = duration;
    }

    @Override protected float getGravityVelocity() { return 0.025F; }

    @Override
    public void onUpdate() {
        if (world.isRemote) {
            for (int a = 0; a < 3; a++) {
                world.spawnParticle(EnumParticleTypes.SPELL_WITCH, posX + (rand.nextFloat() - rand.nextFloat()) * 0.2F,
                        posY + (rand.nextFloat() - rand.nextFloat()) * 0.2F, posZ + (rand.nextFloat() - rand.nextFloat()) * 0.2F, 0, 0, 0);
                world.spawnParticle(EnumParticleTypes.REDSTONE, (posX + prevPosX) / 2.0 + (rand.nextFloat() - rand.nextFloat()) * 0.2F,
                        (posY + prevPosY) / 2.0 + (rand.nextFloat() - rand.nextFloat()) * 0.2F, (posZ + prevPosZ) / 2.0 + (rand.nextFloat() - rand.nextFloat()) * 0.2F,
                        0.4, 0.1, 0.8);
            }
        }
        super.onUpdate();
        if (ticksExisted > 500) setDead();
    }

    @Override
    protected void onImpact(RayTraceResult mop) {
        if (world.isRemote) {
            for (int a = 0; a < 18; a++)
                world.spawnParticle(EnumParticleTypes.SPELL_WITCH, posX, posY, posZ, (rand.nextFloat() - rand.nextFloat()) * 0.3F,
                        (rand.nextFloat() - rand.nextFloat()) * 0.3F, (rand.nextFloat() - rand.nextFloat()) * 0.3F);
            return;
        }
        for (Entity e : world.getEntitiesWithinAABBExcludingEntity(getThrower(), getEntityBoundingBox().grow(2.0))) {
            if (e instanceof EntityPech || !(e instanceof EntityLivingBase) || e == this) continue;
            EntityLivingBase l = (EntityLivingBase) e;
            l.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), strength + 2);
            int t = 100 + duration * 40;
            if (nightshade) {
                l.addPotionEffect(new PotionEffect(MobEffects.POISON, t, strength));
                l.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, t, strength + 1));
                l.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, t, strength));
            } else {
                switch (rand.nextInt(3)) {
                    case 0 -> l.addPotionEffect(new PotionEffect(MobEffects.POISON, t, strength));
                    case 1 -> l.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, t, strength + 1));
                    default -> l.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, t, strength));
                }
            }
        }
        setDead();
    }
}
