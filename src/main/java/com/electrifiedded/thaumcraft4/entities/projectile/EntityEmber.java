package com.electrifiedded.thaumcraft4.entities.projectile;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** TC4 EntityEmber: short-lived fire bolt of the fire focus (damage, extra burn time "firey", range "duration"). */
public class EntityEmber extends EntityThrowable implements IEntityAdditionalSpawnData {
    public int duration = 20;
    public int firey = 0;
    public float damage = 1.0F;

    public EntityEmber(World world) { super(world); }

    public EntityEmber(World world, EntityLivingBase thrower, float scatter) {
        super(world, thrower);
        shoot(thrower, thrower.rotationPitch, thrower.rotationYaw, 0.0F, 1.0F, scatter);
    }

    @Override protected float getGravityVelocity() { return 0.0F; }

    @Override
    public void onUpdate() {
        if (ticksExisted > duration) setDead();
        double d = duration <= 20 ? 0.95 : 0.975;
        motionX *= d;
        motionY *= d;
        motionZ *= d;
        if (onGround) {
            motionX *= 0.66;
            motionY *= 0.66;
            motionZ *= 0.66;
        }
        super.onUpdate();
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeByte(duration); }
    @Override public void readSpawnData(ByteBuf data) { duration = data.readByte(); }

    @Override
    protected void onImpact(RayTraceResult mop) {
        if (!world.isRemote) {
            if (mop.entityHit != null) {
                if (!mop.entityHit.isImmuneToFire() && mop.entityHit.attackEntityFrom(new EntityDamageSourceIndirect("fireball", this, getThrower()).setFireDamage(), damage))
                    mop.entityHit.setFire(3 + firey);
            } else if (mop.typeOfHit == RayTraceResult.Type.BLOCK && rand.nextFloat() < 0.025F * firey) {
                BlockPos p = mop.getBlockPos().offset(mop.sideHit);
                if (world.isAirBlock(p)) world.setBlockState(p, Blocks.FIRE.getDefaultState());
            }
        }
        setDead();
    }

    @Override protected boolean canTriggerWalking() { return false; }
    @Override public boolean canBeCollidedWith() { return false; }
    @Override public boolean attackEntityFrom(DamageSource source, float amount) { return false; }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setFloat("damage", damage);
        nbt.setInteger("firey", firey);
        nbt.setInteger("duration", duration);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        damage = nbt.getFloat("damage");
        firey = nbt.getInteger("firey");
        duration = nbt.getInteger("duration");
    }
}
