package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.util.MobFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.Village;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityTaintVillager: keeps living in its village (home area, doors) but attacks players; can drop gold nuggets. */
public class EntityTaintVillager extends EntityMob implements ITaintedMob {
    private int randomTickDivider = 0;
    Village villageObj = null;

    public EntityTaintVillager(World world) {
        super(world);
        if (getNavigator() instanceof PathNavigateGround) {
            ((PathNavigateGround) getNavigator()).setBreakDoors(true);
            ((PathNavigateGround) getNavigator()).setEnterDoors(true);
        }
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIMoveIndoors(this));
        tasks.addTask(2, new AIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        tasks.addTask(3, new EntityAIRestrictOpenDoor(this));
        tasks.addTask(4, new EntityAIOpenDoor(this, true));
        tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0));
        tasks.addTask(6, new EntityAIMoveThroughVillage(this, 1.0, false));
        tasks.addTask(9, new EntityAIWatchClosest2(this, EntityPlayer.class, 3.0F, 1.0F));
        tasks.addTask(9, new EntityAIWatchClosest2(this, EntityVillager.class, 5.0F, 0.02F));
        tasks.addTask(9, new EntityAIWander(this, 1.0));
        tasks.addTask(10, new EntityAIWatchClosest(this, EntityLivingBase.class, 8.0F));
        targetTasks.addTask(0, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote && ticksExisted < 5) for (int a = 0; a < 10; a++) MobFX.sploosh(this);
    }

    @Override
    protected void updateAITasks() {
        if (--randomTickDivider <= 0) {
            BlockPos p = new BlockPos(this);
            world.getVillageCollection().addToVillagerPositionList(p);
            randomTickDivider = 70 + rand.nextInt(50);
            villageObj = world.getVillageCollection().getNearestVillage(p, 32);
            if (villageObj == null) detachHome();
            else setHomePosAndDistance(villageObj.getCenter(), (int) (villageObj.getVillageRadius() * 0.6F));
        }
        super.updateAITasks();
    }

    @Override protected boolean canDespawn() { return false; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        TaintMobs.drop(this, world.rand.nextInt(2) == 0);
        if (world.rand.nextInt(13) < 1 + looting) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 18), 1.5F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_VILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_VILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_VILLAGER_DEATH; }
    @Override protected float getSoundPitch() { return 0.7F; }

    @Override
    public void setRevengeTarget(@Nullable EntityLivingBase e) {
        super.setRevengeTarget(e);
        if (villageObj != null && e != null) villageObj.addOrRenewAgressor(e);
    }
}
