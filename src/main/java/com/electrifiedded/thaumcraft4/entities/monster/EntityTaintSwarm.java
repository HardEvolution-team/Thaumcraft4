package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntityUtils;
import com.electrifiedded.thaumcraft4.entities.LegacyMove;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** TC4 EntityTaintSwarm: flying cloud that stays over the taint lands, stings with weakness. 1.7 old AI in updateAITasks. */
public class EntityTaintSwarm extends EntityMob implements ITaintedMob {
    private static final DataParameter<Byte> FLAGS = EntityDataManager.createKey(EntityTaintSwarm.class, DataSerializers.BYTE);
    private BlockPos currentFlightTarget;
    public int damBonus = 0;
    protected Entity entityToAttack;
    private int attackTime;

    public EntityTaintSwarm(World world) {
        super(world);
        moveHelper = new LegacyMove(this);
        setSize(2.0F, 2.0F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(FLAGS, (byte) 0);
    }

    @SideOnly(Side.CLIENT) @Override public int getBrightnessForRender() { return 15728880; }
    @Override protected boolean canDespawn() { return true; }
    @Override public float getBrightness() { return 1.0F; }
    @Override protected float getSoundVolume() { return 0.1F; }
    @Override @Nullable protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return TC4Sounds.get("swarmattack"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("swarmattack"); }
    @Override public boolean canBePushed() { return false; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2 + damBonus);
    }

    public boolean getIsSummoned() { return (dataManager.get(FLAGS) & 2) != 0; }

    public void setIsSummoned(boolean b) {
        byte v = dataManager.get(FLAGS);
        dataManager.set(FLAGS, (byte) (b ? v | 2 : v & ~3));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (attackTime > 0) attackTime--;
        motionY *= 0.6F;
        if (world.isRemote) for (int i = 0; i < 3; i++) MobFX.swarm(world, this);
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (entityToAttack == null) {
            entityToAttack = findPlayerToAttack();
        } else if (entityToAttack.isEntityAlive()) {
            if (canEntityBeSeen(entityToAttack)) attackEntity(entityToAttack, entityToAttack.getDistance(this));
        } else {
            entityToAttack = null;
        }
        if (entityToAttack == null) {
            if (getIsSummoned()) attackEntityFrom(DamageSource.GENERIC, 5.0F);
            if (currentFlightTarget != null && (!world.isAirBlock(currentFlightTarget) || currentFlightTarget.getY() < 1
                    || currentFlightTarget.getY() > world.getHeight(currentFlightTarget).getY() + 8
                    || world.getBiome(currentFlightTarget) != TC4Biomes.biomeTaint))
                currentFlightTarget = null;
            if (currentFlightTarget == null || rand.nextInt(30) == 0 || currentFlightTarget.distanceSq((int) posX, (int) posY, (int) posZ) < 4.0F)
                currentFlightTarget = new BlockPos((int) posX + rand.nextInt(7) - rand.nextInt(7), (int) posY + rand.nextInt(6) - 2,
                        (int) posZ + rand.nextInt(7) - rand.nextInt(7));
            fly(currentFlightTarget.getX() + 0.5 - posX, currentFlightTarget.getY() + 0.1 - posY, currentFlightTarget.getZ() + 0.5 - posZ, 0.015);
        } else {
            fly(entityToAttack.posX - posX, entityToAttack.posY + entityToAttack.getEyeHeight() - posY, entityToAttack.posZ - posZ, 0.025);
        }
        if (entityToAttack instanceof EntityPlayer && ((EntityPlayer) entityToAttack).capabilities.disableDamage) entityToAttack = null;
    }

    private void fly(double dx, double dy, double dz, double h) {
        motionX += (Math.signum(dx) * 0.5 - motionX) * h;
        motionY += (Math.signum(dy) * 0.7F - motionY) * 0.1F;
        motionZ += (Math.signum(dz) * 0.5 - motionZ) * h;
        float var7 = (float) (Math.atan2(motionZ, motionX) * 180.0 / Math.PI) - 90.0F;
        moveForward = 0.1F;
        rotationYaw += MathHelper.wrapDegrees(var7 - rotationYaw);
    }

    @Override protected boolean canTriggerWalking() { return false; }
    @Override public void fall(float d, float m) {}
    @Override protected void updateFallState(double y, boolean onGround, IBlockState state, BlockPos pos) {}
    @Override public boolean doesEntityNotTriggerPressurePlate() { return true; }

    protected void attackEntity(Entity target, float dist) {
        if (attackTime <= 0 && dist < 3.0F && target.getEntityBoundingBox().maxY > getEntityBoundingBox().minY
                && target.getEntityBoundingBox().minY < getEntityBoundingBox().maxY) {
            if (getIsSummoned() && target instanceof EntityLivingBase) EntityUtils.setRecentlyHit((EntityLivingBase) target, 100);
            attackTime = 10 + rand.nextInt(5);
            double mx = target.motionX, my = target.motionY, mz = target.motionZ;
            if (attackEntityAsMob(target) && !world.isRemote && target instanceof EntityLivingBase)
                ((EntityLivingBase) target).addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 100, 0));
            target.isAirBorne = false;
            target.motionX = mx;
            target.motionY = my;
            target.motionZ = mz;
            TC4Sounds.atEntity(this, "swarmattack", 0.3F, 0.9F + world.rand.nextFloat() * 0.2F);
        }
    }

    protected Entity findPlayerToAttack() {
        return getIsSummoned() ? null : world.getNearestAttackablePlayer(this, 12.0, 12.0);
    }

    public void setEntityToAttack(Entity e) { entityToAttack = e; }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        dataManager.set(FLAGS, nbt.getByte("Flags"));
        damBonus = nbt.getByte("damBonus");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("Flags", dataManager.get(FLAGS));
        nbt.setByte("damBonus", (byte) damBonus);
    }

    @Override
    public boolean getCanSpawnHere() {
        int light = world.getLightFromNeighbors(new BlockPos(posX, getEntityBoundingBox().minY, posZ));
        return light <= rand.nextInt(7) && super.getCanSpawnHere();
    }

    @Override protected boolean isValidLightLevel() { return true; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (world.rand.nextBoolean()) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 11), height / 2.0F);
    }

    @Override public float getAIMoveSpeed() { return 0.1F; }
}
