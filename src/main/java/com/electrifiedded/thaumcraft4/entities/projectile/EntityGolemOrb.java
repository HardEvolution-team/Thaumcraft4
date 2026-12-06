package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** TC4 EntityGolemOrb: homing energy orb (golem core / cultist cleric); red = cleric variant, stronger and longer lived. */
public class EntityGolemOrb extends EntityThrowable implements IEntityAdditionalSpawnData {
    public EntityLivingBase target;
    public boolean red = false;

    public EntityGolemOrb(World world) { super(world); }

    public EntityGolemOrb(World world, EntityLivingBase thrower, EntityLivingBase t, boolean r) {
        super(world, thrower);
        target = t;
        red = r;
    }

    @Override protected float getGravityVelocity() { return 0.0F; }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeInt(target != null ? target.getEntityId() : -1);
        data.writeBoolean(red);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        int id = data.readInt();
        Entity e = id >= 0 ? world.getEntityByID(id) : null;
        if (e instanceof EntityLivingBase) target = (EntityLivingBase) e;
        red = data.readBoolean();
    }

    @Override
    protected void onImpact(RayTraceResult mop) {
        if (!world.isRemote && getThrower() != null && mop.typeOfHit == RayTraceResult.Type.ENTITY && mop.entityHit != getThrower()) {
            IAttributeInstance a = getThrower().getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
            float dmg = a != null ? (float) a.getAttributeValue() : 4.0F;
            mop.entityHit.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, getThrower()), dmg * (red ? 1.0F : 0.6F));
        } else if (mop.typeOfHit == RayTraceResult.Type.ENTITY && mop.entityHit == getThrower()) {
            return;
        }
        TC4Sounds.local(world, posX, posY, posZ, "shock", 1.0F, 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
        MobFX.burst(world, posX, posY, posZ, 1.0F);
        if (!world.isRemote) setDead();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (ticksExisted > (red ? 240 : 160)) setDead();
        if (target != null) {
            double d = getDistanceSq(target);
            double dx = target.posX - posX, dy = target.getEntityBoundingBox().minY + target.height * 0.6 - posY, dz = target.posZ - posZ;
            dx /= d;
            dy /= d;
            dz /= d;
            motionX = MathHelper.clamp(motionX + dx * 0.2, -0.25, 0.25);
            motionY = MathHelper.clamp(motionY + dy * 0.2, -0.25, 0.25);
            motionZ = MathHelper.clamp(motionZ + dz * 0.2, -0.25, 0.25);
        }
        if (world.isRemote) MobFX.wisp(world, posX, posY, posZ, red ? 1.0F : 0.4F, red ? 0.2F : 0.8F, red ? 0.2F : 1.0F);
    }

    @Override public boolean canBeCollidedWith() { return true; }
    @Override public float getCollisionBorderSize() { return 1.0F; }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable(source)) return false;
        markVelocityChanged();
        if (source.getTrueSource() == null) return false;
        Vec3d v = source.getTrueSource().getLookVec();
        motionX = v.x * 0.9;
        motionY = v.y * 0.9;
        motionZ = v.z * 0.9;
        TC4Sounds.atEntity(this, "zap", 1.0F, 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
        return true;
    }
}
