package com.electrifiedded.thaumcraft4.entities.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * TC4 EntityWatcher: a floating guardian-like eye. Flies about, locks its gaze on the nearest living thing and after
 * 80 ticks of an unbroken line of sight deals magic + mob damage. Thorns damage to melee attackers while not gazing.
 */
public class EntityWatcher extends EntityMob {
    private static final DataParameter<Boolean> GAZING = EntityDataManager.createKey(EntityWatcher.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> TARGET_ID = EntityDataManager.createKey(EntityWatcher.class, DataSerializers.VARINT);
    public float spikeAnimation, lastSpikeAnimation, spikeSpeed, tailAnimation, lastTailAnimation;
    private int clientBeamTicks;
    private EntityLivingBase clientTarget;
    private final FloatWander wander;

    public EntityWatcher(World world) {
        super(world);
        experienceValue = 10;
        setSize(0.85F, 0.85F);
        isImmuneToFire = true;
        setNoGravity(true);
        moveHelper = new FlyMoveHelper(this);
        tasks.addTask(4, new AIGaze());
        tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0));
        tasks.addTask(7, wander = new FloatWander());
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(9, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAINearestAttackableTarget<>(this, EntityLivingBase.class, 10, true, false, e -> true));
        lastTailAnimation = tailAnimation = rand.nextFloat();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.5);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0);
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(GAZING, false);
        dataManager.register(TARGET_ID, 0);
    }

    public boolean isGazing() { return dataManager.get(GAZING); }
    private void setGazing(boolean b) { dataManager.set(GAZING, b); }
    public int getAttackDuration() { return 80; }
    public boolean hasTargetedEntity() { return dataManager.get(TARGET_ID) != 0; }

    @Nullable
    public EntityLivingBase getTargetedEntity() {
        if (!hasTargetedEntity()) return null;
        if (world.isRemote) {
            if (clientTarget != null) return clientTarget;
            Entity e = world.getEntityByID(dataManager.get(TARGET_ID));
            if (e instanceof EntityLivingBase) return clientTarget = (EntityLivingBase) e;
            return null;
        }
        return getAttackTarget();
    }

    @Override
    public void notifyDataManagerChange(net.minecraft.network.datasync.DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (key == TARGET_ID) { clientBeamTicks = 0; clientTarget = null; }
    }

    public float getSpikeAnim(float pt) { return lastSpikeAnimation + (spikeAnimation - lastSpikeAnimation) * pt; }
    public float getTailAnim(float pt) { return lastTailAnimation + (tailAnimation - lastTailAnimation) * pt; }

    public float getBeamProgress(float pt) { return (clientBeamTicks + pt) / getAttackDuration(); }

    @Override public int getTalkInterval() { return 160; }
    @Override protected boolean canTriggerWalking() { return false; }
    @Override public float getEyeHeight() { return height * 0.5F; }
    @Override protected boolean isValidLightLevel() { return true; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_GUARDIAN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_GUARDIAN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_GUARDIAN_DEATH; }
    @Override public int getVerticalFaceSpeed() { return 180; }

    @Override
    public float getBlockPathWeight(net.minecraft.util.math.BlockPos pos) {
        return world.isAirBlock(pos) ? 10.0F : super.getBlockPathWeight(pos);
    }

    @Override
    public void onLivingUpdate() {
        if (world.isRemote) {
            lastTailAnimation = tailAnimation;
            if (isGazing()) {
                if (spikeSpeed < 0.5F) spikeSpeed = 4.0F; else spikeSpeed += (0.5F - spikeSpeed) * 0.1F;
            } else spikeSpeed += (0.125F - spikeSpeed) * 0.2F;
            tailAnimation += spikeSpeed;
            lastSpikeAnimation = spikeAnimation;
            spikeAnimation += ((isGazing() ? 0.0F : 1.0F) - spikeAnimation) * (isGazing() ? 0.25F : 0.06F);
            if (isGazing()) {
                Vec3d v = getLook(0.0F);
                for (int i = 0; i < 2; i++)
                    world.spawnParticle(EnumParticleTypes.WATER_BUBBLE, posX + (rand.nextDouble() - 0.5) * width - v.x * 1.5,
                            posY + rand.nextDouble() * height - v.y * 1.5, posZ + (rand.nextDouble() - 0.5) * width - v.z * 1.5, 0, 0, 0);
            }
            if (hasTargetedEntity()) {
                if (clientBeamTicks < getAttackDuration()) clientBeamTicks++;
                EntityLivingBase t = getTargetedEntity();
                if (t != null) {
                    getLookHelper().setLookPositionWithEntity(t, 90.0F, 90.0F);
                    getLookHelper().onUpdateLook();
                    double prog = getBeamProgress(0.0F);
                    double dx = t.posX - posX, dy = t.posY + t.height * 0.5F - (posY + getEyeHeight()), dz = t.posZ - posZ;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    dx /= dist; dy /= dist; dz /= dist;
                    double d = rand.nextDouble();
                    while (d < dist) {
                        d += 1.8 - prog + rand.nextDouble() * (1.7 - prog);
                        world.spawnParticle(EnumParticleTypes.WATER_BUBBLE, posX + dx * d, posY + dy * d + getEyeHeight(), posZ + dz * d, 0, 0, 0);
                    }
                }
            }
        }
        if (hasTargetedEntity()) rotationYaw = rotationYawHead;
        super.onLivingUpdate();
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!isGazing() && !source.isMagicDamage() && source.getImmediateSource() instanceof EntityLivingBase) {
            EntityLivingBase a = (EntityLivingBase) source.getImmediateSource();
            if (!source.isExplosion()) {
                a.attackEntityFrom(DamageSource.causeThornsDamage(this), 2.0F);
                a.playSound(SoundEvents.ENCHANT_THORNS_HIT, 0.5F, 1.0F);
            }
        }
        wander.setWander();
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        moveRelative(strafe, vertical, forward, 0.1F);
        move(net.minecraft.entity.MoverType.SELF, motionX, motionY, motionZ);
        motionX *= 0.9F;
        motionY *= 0.9F;
        motionZ *= 0.9F;
    }

    @Override public void fall(float distance, float damageMultiplier) {}

    private class AIGaze extends EntityAIBase {
        private int tick;

        AIGaze() { setMutexBits(3); }

        @Override public boolean shouldExecute() { EntityLivingBase t = getAttackTarget(); return t != null && t.isEntityAlive(); }
        @Override public boolean shouldContinueExecuting() { return super.shouldContinueExecuting() && getDistanceSq(getAttackTarget()) > 9.0; }

        @Override
        public void startExecuting() {
            tick = -10;
            getNavigator().clearPath();
            getLookHelper().setLookPositionWithEntity(getAttackTarget(), 90.0F, 90.0F);
            isAirBorne = true;
        }

        @Override
        public void resetTask() {
            dataManager.set(TARGET_ID, 0);
            setAttackTarget(null);
            wander.setWander();
        }

        @Override
        public void updateTask() {
            EntityLivingBase t = getAttackTarget();
            if (t == null) return;
            getNavigator().clearPath();
            getLookHelper().setLookPositionWithEntity(t, 90.0F, 90.0F);
            if (!canEntityBeSeen(t)) { setAttackTarget(null); return; }
            tick++;
            if (tick == 0) {
                dataManager.set(TARGET_ID, t.getEntityId());
                world.setEntityState(EntityWatcher.this, (byte) 21);
            } else if (tick >= getAttackDuration()) {
                float f = 1.0F;
                if (world.getDifficulty() == EnumDifficulty.HARD) f += 2.0F;
                t.attackEntityFrom(DamageSource.causeIndirectMagicDamage(EntityWatcher.this, EntityWatcher.this), f);
                t.attackEntityFrom(DamageSource.causeMobDamage(EntityWatcher.this), (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
                setAttackTarget(null);
            }
            super.updateTask();
        }
    }

    /** TC4 AIWander: drift to a random point nearby, in the air. */
    private class FloatWander extends EntityAIBase {
        private int cooldown;
        private boolean force;
        private double tx, ty, tz;

        FloatWander() { setMutexBits(3); }

        void setWander() { force = true; }

        @Override
        public boolean shouldExecute() {
            if (getAttackTarget() != null) return false;
            if (!force && (cooldown-- > 0 || rand.nextInt(10) != 0)) return false;
            force = false;
            cooldown = 20;
            tx = posX + (rand.nextFloat() * 2 - 1) * 8;
            ty = posY + (rand.nextFloat() * 2 - 1) * 3;
            tz = posZ + (rand.nextFloat() * 2 - 1) * 8;
            if (ty < 1) ty = posY;
            return true;
        }

        @Override public void startExecuting() { moveHelper.setMoveTo(tx, ty, tz, 1.0); }
        @Override public boolean shouldContinueExecuting() { return getAttackTarget() == null && getDistanceSq(tx, ty, tz) > 2.0 && !collided; }
        @Override public void resetTask() { setGazing(false); }
    }

    private static class FlyMoveHelper extends EntityMoveHelper {
        private final EntityWatcher w;

        FlyMoveHelper(EntityWatcher w) { super(w); this.w = w; }

        @Override
        public void onUpdateMoveHelper() {
            if (action == Action.MOVE_TO) {
                double d0 = posX - w.posX, d1 = posY - w.posY, d2 = posZ - w.posZ;
                double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                if (d3 < 0.5) { action = Action.WAIT; w.setGazing(false); return; }
                d1 /= d3;
                float yaw = (float) (MathHelper.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
                w.rotationYaw = limitAngle(w.rotationYaw, yaw, 30.0F);
                w.renderYawOffset = w.rotationYaw;
                float speed = (float) (this.speed * w.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue());
                w.setAIMoveSpeed(w.getAIMoveSpeed() + (speed - w.getAIMoveSpeed()) * 0.125F);
                double bob = Math.sin((w.ticksExisted + w.getEntityId()) * 0.5) * 0.05;
                double cos = Math.cos(w.rotationYaw * Math.PI / 180.0), sin = Math.sin(w.rotationYaw * Math.PI / 180.0);
                w.motionX += bob * cos;
                w.motionZ += bob * sin;
                bob = Math.sin((w.ticksExisted + w.getEntityId()) * 0.75) * 0.05;
                w.motionY += bob * (sin + cos) * 0.25;
                w.motionY += w.getAIMoveSpeed() * d1 * 0.1;
                w.setGazing(true);
            } else {
                w.setAIMoveSpeed(0.0F);
                w.setGazing(false);
            }
        }
    }
}
