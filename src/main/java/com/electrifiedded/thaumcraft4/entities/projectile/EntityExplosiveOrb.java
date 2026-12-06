package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.util.MobFX;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** TC4 EntityExplosiveOrb: slow floaty fireball-like orb that explodes with {@link #strength}; deflectable. */
public class EntityExplosiveOrb extends EntityThrowable {
    public float strength = 1.0F;
    public boolean onFire = false;

    public EntityExplosiveOrb(World world) { super(world); }
    public EntityExplosiveOrb(World world, EntityLivingBase thrower) { super(world, thrower); }

    @Override protected float getGravityVelocity() { return 0.01F; }

    @Override
    protected void onImpact(RayTraceResult mop) {
        if (!world.isRemote) {
            if (mop.entityHit != null) mop.entityHit.attackEntityFrom(causeFireballDamage(this, getThrower()), strength * 1.5F);
            world.newExplosion(null, posX, posY, posZ, strength, onFire, false);
        }
        setDead();
    }

    public static DamageSource causeFireballDamage(EntityExplosiveOrb orb, Entity owner) {
        return owner == null ? new EntityDamageSourceIndirect("onFire", orb, orb).setFireDamage().setProjectile()
                : new EntityDamageSourceIndirect("fireball", orb, owner).setFireDamage().setProjectile();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote)
            MobFX.wisp(world, prevPosX + (rand.nextFloat() - rand.nextFloat()) * 0.3, prevPosY + (rand.nextFloat() - rand.nextFloat()) * 0.3,
                    prevPosZ + (rand.nextFloat() - rand.nextFloat()) * 0.3, 1.0F, 0.5F, 0.1F);
        if (ticksExisted > 500) setDead();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable(source)) return false;
        markVelocityChanged();
        if (source.getTrueSource() != null) {
            Vec3d v = source.getTrueSource().getLookVec();
            motionX = v.x * 0.9;
            motionY = v.y * 0.9;
            motionZ = v.z * 0.9;
            return true;
        }
        return false;
    }
}
