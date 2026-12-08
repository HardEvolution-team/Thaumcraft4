package com.electrifiedded.thaumcraft4.entities.ai.combat;

import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;

/** TC4 AIHurtByTarget (guard golems strike back). */
public class AIHurtByTarget extends AITarget {
    boolean entityCallsForHelp;

    public AIHurtByTarget(EntityGolemBase owner, boolean callHelp) {
        super(owner, 16.0F, false);
        entityCallsForHelp = callHelp;
        setMutexBits(1);
    }

    @Override public boolean shouldExecute() { return isSuitableTarget(taskOwner.getRevengeTarget(), false); }
    @Override public boolean shouldContinueExecuting() { return taskOwner.getRevengeTarget() != null; }

    @Override
    public void startExecuting() {
        taskOwner.setAttackTarget(taskOwner.getRevengeTarget());
        if (entityCallsForHelp) {
            AxisAlignedBB bb = new AxisAlignedBB(taskOwner.posX, taskOwner.posY, taskOwner.posZ, taskOwner.posX + 1, taskOwner.posY + 1, taskOwner.posZ + 1).grow(targetDistance, 4.0, targetDistance);
            for (EntityLiving e : taskOwner.world.getEntitiesWithinAABB(taskOwner.getClass(), bb))
                if (e != taskOwner && e.getAttackTarget() == null) e.setAttackTarget(taskOwner.getRevengeTarget());
        }
        super.startExecuting();
    }

    @Override
    public void resetTask() {
        if (taskOwner.getAttackTarget() instanceof EntityPlayer && ((EntityPlayer) taskOwner.getAttackTarget()).capabilities.disableDamage) {
            taskOwner.setAttackTarget(null);
            super.resetTask();
        }
    }
}
