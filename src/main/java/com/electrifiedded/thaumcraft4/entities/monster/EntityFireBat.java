package com.electrifiedded.thaumcraft4.entities.monster;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/**
 * TC4 EntityFireBat (also the summoned/devil/vampire/explosive bats of the Hellbat focus): hangs from ceilings, flies at
 * players, sets them on fire or explodes. The 1.7 "old AI" (entityToAttack/attackEntity) is kept in {@link #updateAITasks()}.
 */
public class EntityFireBat extends EntityMob {
    private static final DataParameter<Byte> FLAGS = EntityDataManager.createKey(EntityFireBat.class, DataSerializers.BYTE);

    private BlockPos currentFlightTarget;
    public EntityPlayer owner = null;
    public int damBonus = 0;
    protected Entity entityToAttack;
    private int attackTime;

    public EntityFireBat(World world) {
        super(world);
        moveHelper = new com.electrifiedded.thaumcraft4.entities.LegacyMove(this);
        setSize(0.5F, 0.9F);
        setIsBatHanging(true);
        isImmuneToFire = true;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(FLAGS, (byte) 0);
    }

    @SideOnly(Side.CLIENT) @Override public int getBrightnessForRender() { return 15728880; }
    @Override public float getBrightness() { return 1.0F; }
    @Override protected float getSoundVolume() { return 0.1F; }
    @Override protected float getSoundPitch() { return super.getSoundPitch() * 0.95F; }

    @Override @Nullable
    protected SoundEvent getAmbientSound() {
        return getIsBatHanging() && rand.nextInt(4) != 0 ? null : SoundEvents.ENTITY_BAT_AMBIENT;
    }

    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.ENTITY_BAT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_BAT_DEATH; }
    @Override public boolean canBePushed() { return false; }
    @Override protected void collideWithEntity(Entity e) {}

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(5.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
    }

    private boolean bit(int b) { return (dataManager.get(FLAGS) & (1 << b)) != 0; }

    private void bit(int b, boolean on) {
        byte v = dataManager.get(FLAGS);
        dataManager.set(FLAGS, (byte) (on ? v | (1 << b) : v & ~(1 << b)));
    }

    public boolean getIsBatHanging() { return bit(0); }
    public void setIsBatHanging(boolean b) { bit(0, b); }
    public boolean getIsSummoned() { return bit(1); }

    public void setIsSummoned(boolean b) {
        bit(1, b);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(b ? (getIsDevil() ? 3 : 2) + damBonus : 1.0);
    }

    public boolean getIsExplosive() { return bit(2); }
    public void setIsExplosive(boolean b) { bit(2, b); }
    public boolean getIsDevil() { return bit(3); }

    public void setIsDevil(boolean b) {
        bit(3, b);
        if (b) {
            getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(getIsSummoned() ? 3 + damBonus : 1.0);
            // TC4 read getIsDevil() in applyEntityAttributes (always false there): devil health applied when the flag is set
            getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(15.0);
            setHealth(getMaxHealth());
        }
    }

    public boolean getIsVampire() { return bit(4); }
    public void setIsVampire(boolean b) { bit(4, b); }

    @Override
    public void onLivingUpdate() {
        if (isWet()) attackEntityFrom(DamageSource.DROWN, 1.0F);
        super.onLivingUpdate();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (attackTime > 0) attackTime--;
        if (world.isRemote && getIsExplosive())
            world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, prevPosX + (rand.nextFloat() - rand.nextFloat()) * 0.1F,
                    prevPosY + height / 2.0F + (rand.nextFloat() - rand.nextFloat()) * 0.1F, prevPosZ + (rand.nextFloat() - rand.nextFloat()) * 0.1F, 0, 0, 0);
        if (getIsBatHanging()) {
            motionX = motionY = motionZ = 0.0;
            posY = MathHelper.floor(posY) + 1.0 - height;
        } else {
            motionY *= 0.6F;
        }
        if (world.isRemote && !getIsVampire()) {
            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, prevPosX + (rand.nextFloat() - rand.nextFloat()) * 0.2F,
                    prevPosY + height / 2.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F, prevPosZ + (rand.nextFloat() - rand.nextFloat()) * 0.2F, 0, 0, 0);
            world.spawnParticle(EnumParticleTypes.FLAME, prevPosX + (rand.nextFloat() - rand.nextFloat()) * 0.2F,
                    prevPosY + height / 2.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F, prevPosZ + (rand.nextFloat() - rand.nextFloat()) * 0.2F, 0, 0, 0);
        }
    }

    private boolean solidAbove() {
        BlockPos up = new BlockPos(MathHelper.floor(posX), (int) posY + 1, MathHelper.floor(posZ));
        IBlockState s = world.getBlockState(up);
        return s.isNormalCube();
    }

    /** 1.7 EntityCreature.updateEntityActionState (target lookup + attackEntity) followed by TC4's bat flight. */
    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (entityToAttack == null) {
            entityToAttack = findPlayerToAttack();
        } else if (entityToAttack.isEntityAlive()) {
            float dist = entityToAttack.getDistance(this);
            if (canEntityBeSeen(entityToAttack)) attackEntity(entityToAttack, dist);
        } else {
            entityToAttack = null;
        }

        if (getIsBatHanging()) {
            if (!solidAbove()) {
                setIsBatHanging(false);
                world.playEvent(null, 1025, new BlockPos(this), 0);
            } else {
                if (rand.nextInt(200) == 0) rotationYawHead = rand.nextInt(360);
                if (world.getClosestPlayerToEntity(this, 4.0) != null) {
                    setIsBatHanging(false);
                    world.playEvent(null, 1025, new BlockPos(this), 0);
                }
            }
        } else {
            if (entityToAttack == null) {
                if (getIsSummoned()) attackEntityFrom(DamageSource.GENERIC, 2.0F);
                if (currentFlightTarget != null && (!world.isAirBlock(currentFlightTarget) || currentFlightTarget.getY() < 1)) currentFlightTarget = null;
                if (currentFlightTarget == null || rand.nextInt(30) == 0
                        || currentFlightTarget.distanceSq((int) posX, (int) posY, (int) posZ) < 4.0F) {
                    currentFlightTarget = new BlockPos((int) posX + rand.nextInt(7) - rand.nextInt(7), (int) posY + rand.nextInt(6) - 2,
                            (int) posZ + rand.nextInt(7) - rand.nextInt(7));
                }
                fly(currentFlightTarget.getX() + 0.5 - posX, currentFlightTarget.getY() + 0.1 - posY, currentFlightTarget.getZ() + 0.5 - posZ);
                if (rand.nextInt(100) == 0 && solidAbove()) setIsBatHanging(true);
            } else {
                fly(entityToAttack.posX - posX, entityToAttack.posY + entityToAttack.getEyeHeight() * 0.66F - posY, entityToAttack.posZ - posZ);
            }
            if (entityToAttack instanceof EntityPlayer && ((EntityPlayer) entityToAttack).capabilities.disableDamage) entityToAttack = null;
        }
    }

    private void fly(double var1, double var3, double var5) {
        motionX += (Math.signum(var1) * 0.5 - motionX) * 0.1F;
        motionY += (Math.signum(var3) * 0.7F - motionY) * 0.1F;
        motionZ += (Math.signum(var5) * 0.5 - motionZ) * 0.1F;
        float var7 = (float) (Math.atan2(motionZ, motionX) * 180.0 / Math.PI) - 90.0F;
        float var8 = MathHelper.wrapDegrees(var7 - rotationYaw);
        moveForward = 0.5F;
        rotationYaw += var8;
    }

    @Override protected boolean canTriggerWalking() { return false; }
    @Override public void fall(float distance, float damageMultiplier) {}
    @Override protected void updateFallState(double y, boolean onGround, IBlockState state, BlockPos pos) {}
    @Override public boolean doesEntityNotTriggerPressurePlate() { return true; }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        if (!isEntityInvulnerable(src) && !src.isFireDamage() && !src.isExplosion()) {
            if (!world.isRemote && getIsBatHanging()) setIsBatHanging(false);
            return super.attackEntityFrom(src, amount);
        }
        return false;
    }

    protected void attackEntity(Entity target, float dist) {
        if (attackTime <= 0 && dist < Math.max(2.5F, target.width * 1.1F) && target.getEntityBoundingBox().maxY > getEntityBoundingBox().minY
                && target.getEntityBoundingBox().minY < getEntityBoundingBox().maxY) {
            if (getIsSummoned() && target instanceof EntityLivingBase) com.electrifiedded.thaumcraft4.entities.EntityUtils.setRecentlyHit((EntityLivingBase) target, 100);
            if (getIsVampire()) {
                if (owner != null && !owner.isPotionActive(MobEffects.REGENERATION)) owner.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 26, 1));
                heal(1.0F);
            }
            attackTime = 20;
            if ((getIsExplosive() || world.rand.nextInt(10) == 0) && !world.isRemote && !getIsDevil()) {
                target.hurtResistantTime = 0;
                world.newExplosion(this, posX, posY, posZ, 1.5F + (getIsExplosive() ? damBonus * 0.33F : 0.0F), false, false);
                setDead();
            } else if (!getIsVampire() && !world.rand.nextBoolean()) {
                target.setFire(getIsSummoned() ? 4 : 2);
            } else {
                double mx = target.motionX, my = target.motionY, mz = target.motionZ;
                attackEntityAsMob(target);
                target.isAirBorne = false;
                target.motionX = mx;
                target.motionY = my;
                target.motionZ = mz;
            }
            playSound(SoundEvents.ENTITY_BAT_HURT, 0.5F, 0.9F + world.rand.nextFloat() * 0.2F);
        }
    }

    protected Entity findPlayerToAttack() {
        return getIsSummoned() ? null : world.getNearestAttackablePlayer(this, 12.0, 12.0);
    }

    /** Hellbat focus: target an entity directly (TC4 set entityToAttack). */
    public void setEntityToAttack(Entity e) { entityToAttack = e; }
    public Entity getEntityToAttack() { return entityToAttack; }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        dataManager.set(FLAGS, nbt.getByte("BatFlags"));
        damBonus = nbt.getByte("damBonus");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("BatFlags", dataManager.get(FLAGS));
        nbt.setByte("damBonus", (byte) damBonus);
    }

    @Override
    public boolean getCanSpawnHere() {
        int light = world.getLightFromNeighbors(new BlockPos(posX, getEntityBoundingBox().minY, posZ));
        return light <= rand.nextInt(7) && super.getCanSpawnHere();
    }

    @Override protected boolean isValidLightLevel() { return true; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected Item getDropItem() { return getIsSummoned() ? null : Items.GUNPOWDER; }

    /** 1.7 speed of non-AI mobs */
    @Override public float getAIMoveSpeed() { return 0.1F; }
}
