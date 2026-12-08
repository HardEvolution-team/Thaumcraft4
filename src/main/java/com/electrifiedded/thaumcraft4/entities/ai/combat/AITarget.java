package com.electrifiedded.thaumcraft4.entities.ai.combat;

import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.MathHelper;

/** TC4 AITarget (golem target base: owner never targeted, home range check). */
public abstract class AITarget extends EntityAIBase {
    protected EntityGolemBase taskOwner;
    protected float targetDistance;
    protected boolean shouldCheckSight;
    private final boolean nearbyOnly;
    private int targetSearchStatus, targetSearchDelay, targetUnseenTicks;

    public AITarget(EntityGolemBase owner, float dist, boolean sight) { this(owner, dist, sight, false); }

    public AITarget(EntityGolemBase owner, float dist, boolean sight, boolean nearby) {
        taskOwner = owner;
        targetDistance = dist;
        shouldCheckSight = sight;
        nearbyOnly = nearby;
    }

    @Override
    public boolean shouldContinueExecuting() {
        EntityLivingBase t = taskOwner.getAttackTarget();
        if (t == null || !t.isEntityAlive() || taskOwner.getDistanceSq(t) > targetDistance * targetDistance) return false;
        if (shouldCheckSight) {
            if (taskOwner.getEntitySenses().canSee(t)) targetUnseenTicks = 0;
            else if (++targetUnseenTicks > 60) return false;
        }
        return true;
    }

    @Override
    public void startExecuting() {
        targetSearchStatus = targetSearchDelay = targetUnseenTicks = 0;
    }

    @Override
    public void resetTask() { taskOwner.setAttackTarget(null); }

    protected boolean isSuitableTarget(EntityLivingBase e, boolean allowInvulnerable) {
        if (e == null || e == taskOwner || !e.isEntityAlive() || !taskOwner.canAttackClass(e.getClass())) return false;
        if (e instanceof EntityPlayer && !allowInvulnerable && ((EntityPlayer) e).capabilities.disableDamage) return false;
        if (e instanceof EntityPlayer && e.getName().equals(taskOwner.getOwnerName())) return false;
        if (!taskOwner.isWithinHomeDistance(MathHelper.floor(e.posX), MathHelper.floor(e.posY), MathHelper.floor(e.posZ))) return false;
        if (shouldCheckSight && !taskOwner.getEntitySenses().canSee(e)) return false;
        if (nearbyOnly) {
            if (--targetSearchDelay <= 0) targetSearchStatus = 0;
            if (targetSearchStatus == 0) targetSearchStatus = canEasilyReach(e) ? 1 : 2;
            if (targetSearchStatus == 2) return false;
        }
        return true;
    }

    private boolean canEasilyReach(EntityLivingBase e) {
        targetSearchDelay = 10 + taskOwner.getRNG().nextInt(5);
        Path p = taskOwner.getNavigator().getPathToEntityLiving(e);
        PathPoint pp = p == null ? null : p.getFinalPathPoint();
        if (pp == null) return false;
        int dx = pp.x - MathHelper.floor(e.posX), dz = pp.z - MathHelper.floor(e.posZ);
        return dx * dx + dz * dz <= 2.25;
    }
}
