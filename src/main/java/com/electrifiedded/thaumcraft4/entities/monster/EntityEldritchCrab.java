package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityEldritchCrab: leaps at and rides its target while clawing; a crimson helm (half health) slows it but adds armour. */
public class EntityEldritchCrab extends EntityMob {
    private static final DataParameter<Byte> FLAGS = EntityDataManager.createKey(EntityEldritchCrab.class, DataSerializers.BYTE);
    private int attackTime;

    public EntityEldritchCrab(World world) {
        super(world);
        setSize(0.8F, 0.6F);
        experienceValue = 6;
        if (getNavigator() instanceof PathNavigateGround) ((PathNavigateGround) getNavigator()).setBreakDoors(true);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAILeapAtTarget(this, 0.63F));
        tasks.addTask(3, new EntityAIAttackMelee(this, 1.0, false));
        tasks.addTask(7, new EntityAIWander(this, 0.8));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        if (EntityInhabitedZombie.cultistClass != null)
            targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityInhabitedZombie.cultistClass, true));
    }

    @Override public double getYOffset() { return isRiding() ? 0.5 : 0.0; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(FLAGS, (byte) 0);
    }

    @Override public boolean canPickUpLoot() { return false; }
    @Override public int getTotalArmorValue() { return hasHelm() ? 5 : 0; }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        setHelm(world.getDifficulty() == EnumDifficulty.HARD || rand.nextFloat() < 0.33F);
        if (data == null) {
            data = new EntitySpider.GroupData();
            if (world.getDifficulty() == EnumDifficulty.HARD && world.rand.nextFloat() < 0.1F * difficulty.getClampedAdditionalDifficulty())
                ((EntitySpider.GroupData) data).setRandomEffect(world.rand);
        }
        if (data instanceof EntitySpider.GroupData && ((EntitySpider.GroupData) data).effect != null)
            addPotionEffect(new PotionEffect(((EntitySpider.GroupData) data).effect, Integer.MAX_VALUE));
        return super.onInitialSpawn(difficulty, data);
    }

    public boolean hasHelm() { return (dataManager.get(FLAGS) & 1) != 0; }

    public void setHelm(boolean b) {
        byte v = dataManager.get(FLAGS);
        dataManager.set(FLAGS, (byte) (b ? v | 1 : v & ~1));
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(b ? 0.275 : 0.3);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (ticksExisted < 20) fallDistance = 0.0F;
        if (attackTime > 0) attackTime--;
        EntityLivingBase t = getAttackTarget();
        if (!world.isRemote && getRidingEntity() == null && t != null && !t.isBeingRidden() && !onGround && !hasHelm() && !t.isDead
                && posY - t.posY >= t.height / 2.0F && getDistanceSq(t) < 4.0) {
            startRiding(t, true);
        }
        if (!world.isRemote && getRidingEntity() != null && attackTime <= 0) {
            attackTime = 10 + rand.nextInt(10);
            attackEntityAsMob(getRidingEntity());
            if (getRidingEntity() != null && rand.nextFloat() < 0.2) dismountRidingEntity();
        }
    }

    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (recentlyHit && (rand.nextInt(3) == 0 || rand.nextInt(1 + looting) > 0)) dropItem(Items.ENDER_PEARL, 1);
    }

    @Override
    public boolean attackEntityAsMob(Entity e) {
        if (super.attackEntityAsMob(e)) {
            SoundEvent s = TC4Sounds.get("crabclaw");
            if (s != null) playSound(s, 1.0F, 0.9F + world.rand.nextFloat() * 0.2F);
            return true;
        }
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        boolean b = super.attackEntityFrom(source, damage);
        if (hasHelm() && getHealth() / getMaxHealth() <= 0.5F) {
            setHelm(false);
            ItemStack plate = new ItemStack(ResearchStacks.item("itemChestCultistPlate"));
            if (!plate.isEmpty()) renderBrokenItemStack(plate);
        }
        return b;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        dataManager.set(FLAGS, nbt.getByte("Flags"));
        if (!hasHelm()) getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("Flags", dataManager.get(FLAGS));
    }

    @Override public int getTalkInterval() { return 160; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("crabtalk"); }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.ENTITY_HOSTILE_HURT; }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("crabdeath"); }
    @Override protected void playStepSound(BlockPos pos, Block block) { playSound(SoundEvents.ENTITY_SPIDER_STEP, 0.15F, 1.0F); }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.ARTHROPOD; }

    @Override
    public boolean isPotionApplicable(PotionEffect e) {
        return e.getPotion() != MobEffects.POISON && super.isPotionApplicable(e);
    }

    @Override
    public boolean isOnSameTeam(Entity e) {
        return e instanceof EntityEldritchCrab || super.isOnSameTeam(e);
    }
}
