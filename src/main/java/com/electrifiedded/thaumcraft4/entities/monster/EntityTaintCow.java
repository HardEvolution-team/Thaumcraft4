package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.util.MobFX;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityTaintCow: cow turned hunter (40 hp) */
public class EntityTaintCow extends EntityMob implements ITaintedMob {
    public EntityTaintCow(World world) {
        super(world);
        setSize(0.9F, 1.3F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new AIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityVillager.class, 1.0, true));
        tasks.addTask(5, new EntityAIWander(this, 1.0));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        tasks.addTask(8, new AIAttackOnCollide(this, EntityAnimal.class, 1.0, false));
        targetTasks.addTask(0, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityVillager.class, false));
        targetTasks.addTask(8, new EntityAINearestAttackableTarget<>(this, EntityAnimal.class, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.27);
    }


    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote && ticksExisted < 5) for (int a = 0; a < 10; a++) MobFX.sploosh(this);
    }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_COW_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_COW_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_COW_HURT; }
    @Override protected void playStepSound(BlockPos pos, Block b) { playSound(SoundEvents.ENTITY_COW_STEP, 0.15F, 1.0F); }
    @Override protected float getSoundVolume() { return 0.4F; }
    @Override protected float getSoundPitch() { return 0.7F; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) { TaintMobs.drop(this, true); }
}
