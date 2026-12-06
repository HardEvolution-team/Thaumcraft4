package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.util.MobFX;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityTaintChicken: flapping, leaping tainted chicken (drops more goo than tendrils). Wing fields as vanilla chicken. */
public class EntityTaintChicken extends EntityMob implements ITaintedMob {
    public float wingRotation, destPos, oFlapSpeed, oFlap, wingRotDelta = 1.0F;

    public EntityTaintChicken(World world) {
        super(world);
        setSize(0.5F, 0.8F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new AIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        tasks.addTask(2, new EntityAILeapAtTarget(this, 0.3F));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityVillager.class, 1.0, true));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityAnimal.class, 1.0, true));
        tasks.addTask(3, new EntityAIWander(this, 1.0));
        tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        tasks.addTask(5, new EntityAILookIdle(this));
        targetTasks.addTask(0, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityVillager.class, false));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityAnimal.class, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(8.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.4);
    }

    @Override protected boolean canDespawn() { return false; }
    @Override public int getTotalArmorValue() { return 2; }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        oFlap = wingRotation;
        oFlapSpeed = destPos;
        destPos = (float) (destPos + (onGround ? -1 : 4) * 0.3);
        destPos = Math.max(0.0F, Math.min(1.0F, destPos));
        if (!onGround && wingRotDelta < 1.0F) wingRotDelta = 1.0F;
        wingRotDelta = (float) (wingRotDelta * 0.9);
        if (!onGround && motionY < 0.0) motionY *= 0.9;
        wingRotation += wingRotDelta * 2.0F;
        if (world.isRemote && ticksExisted < 5) for (int a = 0; a < 10; a++) MobFX.sploosh(this);
    }

    @Override public void fall(float distance, float mult) {}
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_CHICKEN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_CHICKEN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_CHICKEN_HURT; }
    @Override protected float getSoundPitch() { return 0.7F; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new net.minecraft.item.ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemResource, 1, world.rand.nextInt(4) == 0 ? 11 : 12),
                height / 2.0F);
    }
}
