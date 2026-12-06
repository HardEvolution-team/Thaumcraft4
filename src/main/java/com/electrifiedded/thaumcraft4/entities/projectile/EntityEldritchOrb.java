package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.util.MobFX;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import java.util.List;

/** TC4 EntityEldritchOrb: eldritch guardian blast; area magic damage to non-undead + weakness. */
public class EntityEldritchOrb extends EntityThrowable {
    public EntityEldritchOrb(World world) { super(world); }

    public EntityEldritchOrb(World world, EntityLivingBase thrower) { super(world, thrower); }

    @Override protected float getGravityVelocity() { return 0.0F; }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (ticksExisted > 100) setDead();
        if (world.isRemote) MobFX.wisp(world, posX, posY, posZ, 0.5F, 0.1F, 0.7F);
    }

    @Override
    public void handleStatusUpdate(byte b) {
        if (b == 16) {
            if (world.isRemote) {
                for (int a = 0; a < 30; a++)
                    MobFX.wisp(world, posX + (rand.nextFloat() - rand.nextFloat()) * 0.3, posY + (rand.nextFloat() - rand.nextFloat()) * 0.3,
                            posZ + (rand.nextFloat() - rand.nextFloat()) * 0.3, 0.5F, 0.1F, 0.7F);
            }
        } else super.handleStatusUpdate(b);
    }

    @Override
    protected void onImpact(RayTraceResult mop) {
        if (world.isRemote || getThrower() == null) return;
        List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(getThrower(), getEntityBoundingBox().grow(2.0));
        for (Entity e : list) {
            if (e instanceof EntityLivingBase && ((EntityLivingBase) e).getCreatureAttribute() != EnumCreatureAttribute.UNDEAD) {
                ((EntityLivingBase) e).attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, getThrower()),
                        (float) getThrower().getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue() * 0.666F);
                ((EntityLivingBase) e).addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 160, 0));
            }
        }
        world.playSound(null, posX, posY, posZ, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.HOSTILE, 0.5F, 2.6F + (rand.nextFloat() - rand.nextFloat()) * 0.8F);
        ticksExisted = 100;
        world.setEntityState(this, (byte) 16);
    }
}
