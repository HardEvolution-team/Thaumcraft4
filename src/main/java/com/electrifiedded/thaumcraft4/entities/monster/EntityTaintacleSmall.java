package com.electrifiedded.thaumcraft4.entities.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** TC4 EntityTaintacleSmall ("Taint Tendril"): summoned under a target by a taintacle, withers after 10 s. */
public class EntityTaintacleSmall extends EntityTaintacle {
    int lifetime = 200;

    public EntityTaintacleSmall(World world) {
        super(world);
        setSize(0.22F, 1.0F);
        experienceValue = 0;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(8.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (lifetime-- <= 0) damageEntity(DamageSource.MAGIC, 10.0F);
    }

    @Override public boolean getCanSpawnHere() { return false; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {}
}
