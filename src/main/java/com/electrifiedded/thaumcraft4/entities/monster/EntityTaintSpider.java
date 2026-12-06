package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityTaintSpider ("Tainted Crawler"): tiny spider born from taint, always hostile. */
public class EntityTaintSpider extends EntitySpider implements ITaintedMob {
    public EntityTaintSpider(World world) {
        super(world);
        setSize(0.4F, 0.3F);
        experienceValue = 2;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(5.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0);
    }

    @Override protected float getSoundPitch() { return 0.7F; }

    /** TC4 hunted players at any light level (its findPlayerToAttack override): no daylight check like the vanilla spider AI. */
    @Override
    protected void initEntityAI() {
        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(3, new EntityAILeapAtTarget(this, 0.4F));
        tasks.addTask(4, new AIAttackOnCollide(this, 1.0, true));
        tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.8));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) { TaintMobs.drop(this, world.rand.nextInt(6) == 0); }
}
