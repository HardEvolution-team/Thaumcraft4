package com.electrifiedded.thaumcraft4.entities.ai.combat;

import com.electrifiedded.thaumcraft4.entities.monster.EntityTaintCreeper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

/** TC4 AICreeperSwell for the tainted creeper. */
public class AICreeperSwell extends EntityAIBase {
    final EntityTaintCreeper creeper;
    EntityLivingBase target;

    public AICreeperSwell(EntityTaintCreeper c) {
        creeper = c;
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase t = creeper.getAttackTarget();
        return creeper.getCreeperState() > 0 || t != null && creeper.getDistanceSq(t) < 9.0;
    }

    @Override
    public void startExecuting() {
        creeper.getNavigator().clearPath();
        target = creeper.getAttackTarget();
    }

    @Override public void resetTask() { target = null; }

    @Override
    public void updateTask() {
        if (target == null || creeper.getDistanceSq(target) > 49.0 || !creeper.getEntitySenses().canSee(target)) creeper.setCreeperState(-1);
        else creeper.setCreeperState(1);
    }
}
