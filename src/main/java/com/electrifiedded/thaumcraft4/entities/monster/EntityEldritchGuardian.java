package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.entities.IEldritchMob;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AILongRangeAttack;
import com.electrifiedded.thaumcraft4.entities.projectile.EntityEldritchOrb;
import com.electrifiedded.thaumcraft4.items.ItemWispEssence;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityEldritchGuardian: tall eldritch warden; orbs, a warp-giving screech, absorption shield in the Outer Lands. */
public class EntityEldritchGuardian extends EntityMob implements IRangedAttackMob, IEldritchMob, com.electrifiedded.thaumcraft4.entities.IArmLift {
    public float armLiftL = 0.0F;
    public float armLiftR = 0.0F;
    private boolean lastBlast = false;

    public EntityEldritchGuardian(World world) {
        super(world);
        if (getNavigator() instanceof PathNavigateGround) ((PathNavigateGround) getNavigator()).setBreakDoors(true);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new AILongRangeAttack(this, 8.0, 1.0, 20, 40, 24.0F));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityLivingBase.class, 1.0, false));
        tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 0.8));
        tasks.addTask(7, new EntityAIWander(this, 1.0));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityCultist.class, true));
        setSize(0.8F, 2.25F);
        experienceValue = 20;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(50.0);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(40.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.28);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0);
    }

    @Override public float armLiftL() { return armLiftL; }
    @Override public float armLiftR() { return armLiftR; }
    @Override public boolean glowingHood() { return false; }
    @Override public int getTotalArmorValue() { return 4; }
    @Override public boolean canPickUpLoot() { return false; }
    @Override public float getEyeHeight() { return 2.1F; }
    @Override public int getTalkInterval() { return 500; }
    @Override protected float getSoundVolume() { return 1.5F; }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEAD; }
    @Override protected boolean canDespawn() { return !hasHome(); }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("egidle"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("egdeath"); }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (source.isMagicDamage()) damage /= 2.0F;
        return super.attackEntityFrom(source, damage);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote) {
            if (armLiftL > 0.0F) armLiftL -= 0.05F;
            if (armLiftR > 0.0F) armLiftR -= 0.05F;
            MobFX.wisp(world, posX + (rand.nextFloat() - rand.nextFloat()) * 0.2F, posY + 0.22 * height, posZ + (rand.nextFloat() - rand.nextFloat()) * 0.2F,
                    0.4F, 0.1F, 0.6F);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity e) {
        boolean flag = super.attackEntityAsMob(e);
        if (flag) {
            int i = world.getDifficulty().getId();
            if (getHeldItemMainhand().isEmpty() && isBurning() && rand.nextFloat() < i * 0.3F) e.setFire(2 * i);
        }
        return flag;
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (rand.nextBoolean()) dropEssence(Aspect.UNDEAD);
        if (rand.nextBoolean()) dropEssence(Aspect.ELDRITCH);
    }

    private void dropEssence(Aspect a) {
        ItemStack ess = new ItemStack(ConfigItems.itemWispEssence);
        ((ItemWispEssence) ess.getItem()).setAspects(ess, new AspectList().add(a, 2));
        entityDropItem(ess, 1.0F);
    }

    @Override
    protected void dropLoot(boolean recentlyHit, int looting, DamageSource src) {
        super.dropLoot(recentlyHit, looting, src);
        if (recentlyHit && rand.nextInt(200) - looting < 5) {
            net.minecraft.item.Item eo = ResearchStacks.item("itemEldritchObject");
            if (eo != net.minecraft.init.Items.AIR) entityDropItem(new ItemStack(eo, 1, 0), 1.0F);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        if (hasHome() && getMaximumHomeDistance() > 0.0F) {
            nbt.setInteger("HomeD", (int) getMaximumHomeDistance());
            nbt.setInteger("HomeX", getHomePosition().getX());
            nbt.setInteger("HomeY", getHomePosition().getY());
            nbt.setInteger("HomeZ", getHomePosition().getZ());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        if (nbt.hasKey("HomeD"))
            setHomePosAndDistance(new BlockPos(nbt.getInteger("HomeX"), nbt.getInteger("HomeY"), nbt.getInteger("HomeZ")), nbt.getInteger("HomeD"));
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(difficulty, data);
        if (world.provider.getDimension() == TC4Config.dimensionOuterId)
            setAbsorptionAmount(getAbsorptionAmount() + (int) getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() / 2);
        return data;
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (world.provider.getDimension() == TC4Config.dimensionOuterId && hurtResistantTime <= 0 && ticksExisted % 25 == 0) {
            int bh = (int) getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() / 2;
            if (getAbsorptionAmount() < bh) setAbsorptionAmount(getAbsorptionAmount() + 1.0F);
        }
    }

    @Override
    public void handleStatusUpdate(byte b) {
        if (b == 15) armLiftL = 0.5F;
        else if (b == 16) armLiftR = 0.5F;
        else if (b == 17) { armLiftL = 0.9F; armLiftR = 0.9F; }
        else if (b == 18) {
            for (int i = 0; i < 40; i++) MobFX.wisp(world, posX + (rand.nextFloat() - 0.5) * 2, posY + 1.6 + (rand.nextFloat() - 0.5), posZ + (rand.nextFloat() - 0.5) * 2, 0.6F, 0.1F, 0.8F);
        } else super.handleStatusUpdate(b);
    }

    @Override
    public boolean getCanSpawnHere() {
        return world.getEntitiesWithinAABB(EntityEldritchGuardian.class, new net.minecraft.util.math.AxisAlignedBB(posX, posY, posZ, posX + 1, posY + 1, posZ + 1).grow(32.0, 16.0, 32.0)).isEmpty()
                && super.getCanSpawnHere();
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float f) {
        if (rand.nextFloat() > 0.1F) {
            EntityEldritchOrb blast = new EntityEldritchOrb(world, this);
            lastBlast = !lastBlast;
            world.setEntityState(this, (byte) (lastBlast ? 16 : 15));
            int rr = lastBlast ? 90 : 180;
            double xx = MathHelper.cos((rotationYaw + rr) % 360.0F / 180.0F * (float) Math.PI) * 0.5F;
            double yy = 0.057777777 * height;
            double zz = MathHelper.sin((rotationYaw + rr) % 360.0F / 180.0F * (float) Math.PI) * 0.5F;
            blast.setPosition(blast.posX - xx, blast.posY - yy, blast.posZ - zz);
            double d0 = target.posX + target.motionX - posX;
            double d1 = target.posY - posY - target.height / 2.0F;
            double d2 = target.posZ + target.motionZ - posZ;
            blast.shoot(d0, d1, d2, 1.0F, 2.0F);
            TC4Sounds.atEntity(this, "egattack", 2.0F, 1.0F + rand.nextFloat() * 0.1F);
            world.spawnEntity(blast);
        } else if (canEntityBeSeen(target)) {
            world.setEntityState(this, (byte) 18);
            target.addPotionEffect(new PotionEffect(MobEffects.WITHER, 400, 0));
            if (target instanceof EntityPlayer) ThaumcraftApiHelper.addWarpToPlayer((EntityPlayer) target, 1 + world.rand.nextInt(3), true);
            TC4Sounds.atEntity(this, "egscreech", 3.0F, 1.0F + rand.nextFloat() * 0.1F);
        }
    }

    @Override public void setSwingingArms(boolean swing) {}

    @Override
    public boolean isOnSameTeam(Entity e) { return e instanceof IEldritchMob || super.isOnSameTeam(e); }
}
