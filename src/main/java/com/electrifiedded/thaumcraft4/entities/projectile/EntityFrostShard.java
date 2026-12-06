package com.electrifiedded.thaumcraft4.entities.projectile;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** TC4 EntityFrostShard: bouncing ice shard of the frost focus; slows what it hits, shatters after {@link #bounceLimit} bounces. */
public class EntityFrostShard extends EntityThrowable implements IEntityAdditionalSpawnData {
    private static final DataParameter<Float> DAMAGE = EntityDataManager.createKey(EntityFrostShard.class, DataSerializers.FLOAT);
    private static final DataParameter<Byte> FROST = EntityDataManager.createKey(EntityFrostShard.class, DataSerializers.BYTE);
    public double bounce = 0.5;
    public int bounceLimit = 3;
    public boolean fragile = false;

    public EntityFrostShard(World world) { super(world); }

    public EntityFrostShard(World world, EntityLivingBase thrower, float scatter) {
        super(world, thrower);
        shoot(thrower, thrower.rotationPitch, thrower.rotationYaw, 0.0F, 1.5F, scatter);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(DAMAGE, 0.0F);
        dataManager.register(FROST, (byte) 0);
    }

    public void setDamage(float d) { dataManager.set(DAMAGE, d); setSize(0.15F + d * 0.15F, 0.15F + d * 0.15F); }
    public float getDamage() { return dataManager.get(DAMAGE); }
    public void setFrosty(int f) { dataManager.set(FROST, (byte) f); }
    public int getFrosty() { return dataManager.get(FROST); }

    @Override protected float getGravityVelocity() { return fragile ? 0.015F : 0.05F; }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeDouble(bounce);
        data.writeInt(bounceLimit);
        data.writeBoolean(fragile);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        bounce = data.readDouble();
        bounceLimit = data.readInt();
        fragile = data.readBoolean();
    }

    private void crack(IBlockState state, int n) {
        if (world.isRemote)
            for (int a = 0; a < n; a++)
                world.spawnParticle(EnumParticleTypes.BLOCK_CRACK, posX, posY, posZ, 4.0 * (rand.nextFloat() - 0.5), 0.5, (rand.nextFloat() - 0.5) * 4.0,
                        net.minecraft.block.Block.getStateId(state));
    }

    private void iceSound() {
        world.playSound(null, posX, posY, posZ, Blocks.ICE.getSoundType().getBreakSound(), SoundCategory.NEUTRAL, 0.3F, 1.2F / (rand.nextFloat() * 0.2F + 0.9F));
    }

    @Override
    protected void onImpact(RayTraceResult mop) {
        IBlockState ice = Blocks.PACKED_ICE.getDefaultState();
        if (mop.entityHit != null) {
            int ox = MathHelper.floor(posX) - MathHelper.floor(mop.entityHit.posX);
            int oy = MathHelper.floor(posY) - MathHelper.floor(mop.entityHit.posY);
            int oz = MathHelper.floor(posZ) - MathHelper.floor(mop.entityHit.posZ);
            if (oz != 0) motionZ *= -1.0;
            if (ox != 0) motionX *= -1.0;
            if (oy != 0) motionY *= -0.9;
            motionX *= 0.66;
            motionY *= 0.66;
            motionZ *= 0.66;
            crack(ice, (int) getDamage());
        } else if (mop.typeOfHit == RayTraceResult.Type.BLOCK) {
            EnumFacing dir = mop.sideHit;
            if (dir.getZOffset() != 0) motionZ *= -1.0;
            if (dir.getXOffset() != 0) motionX *= -1.0;
            if (dir.getYOffset() != 0) motionY *= -0.9;
            IBlockState hit = world.getBlockState(mop.getBlockPos());
            world.playSound(null, posX, posY, posZ, hit.getBlock().getSoundType(hit, world, mop.getBlockPos(), this).getStepSound(), SoundCategory.NEUTRAL, 0.3F, 1.2F / (rand.nextFloat() * 0.2F + 0.9F));
            crack(hit, (int) getDamage());
        }
        motionX *= bounce;
        motionY *= bounce;
        motionZ *= bounce;
        float len = MathHelper.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
        if (len > 0) {
            posX -= motionX / len * 0.05F;
            posY -= motionY / len * 0.05F;
            posZ -= motionZ / len * 0.05F;
        }
        velocityChanged = true;
        if (!world.isRemote && mop.entityHit != null) {
            double mx = mop.entityHit.motionX, my = mop.entityHit.motionY, mz = mop.entityHit.motionZ;
            mop.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), getDamage());
            if (mop.entityHit instanceof EntityLivingBase && getFrosty() > 0)
                ((EntityLivingBase) mop.entityHit).addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 200, getFrosty() - 1));
            if (fragile) {
                mop.entityHit.hurtResistantTime = 0;
                setDead();
                iceSound();
                mop.entityHit.motionX = mx + (mop.entityHit.motionX - mx) / 10.0;
                mop.entityHit.motionY = my + (mop.entityHit.motionY - my) / 10.0;
                mop.entityHit.motionZ = mz + (mop.entityHit.motionZ - mz) / 10.0;
            }
        }
        if (bounceLimit-- <= 0) {
            setDead();
            iceSound();
            crack(ice, (int) (8.0F * getDamage()));
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote && getFrosty() > 0) {
            float s = getDamage() / 10.0F;
            for (int a = 0; a < getFrosty(); a++)
                world.spawnParticle(EnumParticleTypes.SNOW_SHOVEL, posX - s + rand.nextFloat() * (s * 2.0F), posY - s + rand.nextFloat() * (s * 2.0F),
                        posZ - s + rand.nextFloat() * (s * 2.0F), 0, 0.005, 0);
        }
        float h = MathHelper.sqrt(motionX * motionX + motionZ * motionZ);
        rotationYaw = (float) (Math.atan2(motionX, motionZ) * 180.0 / Math.PI);
        rotationPitch = (float) (Math.atan2(motionY, h) * 180.0 / Math.PI);
        while (rotationPitch - prevRotationPitch < -180.0F) prevRotationPitch -= 360.0F;
        while (rotationPitch - prevRotationPitch >= 180.0F) prevRotationPitch += 360.0F;
        while (rotationYaw - prevRotationYaw < -180.0F) prevRotationYaw -= 360.0F;
        while (rotationYaw - prevRotationYaw >= 180.0F) prevRotationYaw += 360.0F;
        rotationPitch = prevRotationPitch + (rotationPitch - prevRotationPitch) * 0.2F;
        rotationYaw = prevRotationYaw + (rotationYaw - prevRotationYaw) * 0.2F;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setFloat("damage", getDamage());
        nbt.setBoolean("fragile", fragile);
        nbt.setInteger("frost", getFrosty());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        setDamage(nbt.getFloat("damage"));
        fragile = nbt.getBoolean("fragile");
        setFrosty(nbt.getInteger("frost"));
    }

    @Override protected boolean canTriggerWalking() { return false; }
}
