package com.electrifiedded.thaumcraft4.entities.ai.combat;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

/** TC4 AIAttackOnCollide: 1.7 melee task with an optional target class filter (taint animals pick their prey with it). */
public class AIAttackOnCollide extends EntityAIBase {
    final EntityCreature attacker;
    int attackTick;
    final double speedTowardsTarget;
    final boolean longMemory;
    Path entityPathEntity;
    Class<?> classTarget;
    private int delay;
    private double tx, ty, tz;
    private int failedPathFindingPenalty;

    public AIAttackOnCollide(EntityCreature attacker, Class<?> target, double speed, boolean longMemory) {
        this(attacker, speed, longMemory);
        this.classTarget = target;
    }

    public AIAttackOnCollide(EntityCreature attacker, double speed, boolean longMemory) {
        this.attacker = attacker;
        this.speedTowardsTarget = speed;
        this.longMemory = longMemory;
        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase t = attacker.getAttackTarget();
        if (t == null || !t.isEntityAlive()) return false;
        if (classTarget != null && !classTarget.isAssignableFrom(t.getClass())) return false;
        if (--delay <= 0) {
            entityPathEntity = attacker.getNavigator().getPathToEntityLiving(t);
            delay = 4 + attacker.getRNG().nextInt(7);
            return entityPathEntity != null;
        }
        return true;
    }

    @Override
    public boolean shouldContinueExecuting() {
        EntityLivingBase t = attacker.getAttackTarget();
        if (t == null || !t.isEntityAlive()) return false;
        return !longMemory ? !attacker.getNavigator().noPath() : attacker.isWithinHomeDistanceFromPosition(new BlockPos(t));
    }

    @Override
    public void startExecuting() {
        attacker.getNavigator().setPath(entityPathEntity, speedTowardsTarget);
        delay = 0;
    }

    @Override public void resetTask() { attacker.getNavigator().clearPath(); }

    @Override
    public void updateTask() {
        EntityLivingBase t = attacker.getAttackTarget();
        if (t == null) return;
        attacker.getLookHelper().setLookPositionWithEntity(t, 30.0F, 30.0F);
        double d0 = attacker.getDistanceSq(t.posX, t.getEntityBoundingBox().minY, t.posZ);
        double d1 = attacker.width * 2.0F * attacker.width * 2.0F + t.width;
        delay--;
        if (attackTick > 0) attackTick--;
        if ((longMemory || attacker.getEntitySenses().canSee(t)) && delay <= 0
                && (tx == 0.0 && ty == 0.0 && tz == 0.0 || t.getDistanceSq(tx, ty, tz) >= 1.0 || attacker.getRNG().nextFloat() < 0.05F)) {
            tx = t.posX;
            ty = t.getEntityBoundingBox().minY;
            tz = t.posZ;
            delay = failedPathFindingPenalty + 4 + attacker.getRNG().nextInt(7);
            Path p = attacker.getNavigator().getPath();
            if (p != null) {
                PathPoint fp = p.getFinalPathPoint();
                if (fp != null && t.getDistanceSq(fp.x, fp.y, fp.z) < 1.0) failedPathFindingPenalty = 0;
                else failedPathFindingPenalty += 10;
            } else {
                failedPathFindingPenalty += 10;
            }
            if (d0 > 1024.0) delay += 10;
            else if (d0 > 256.0) delay += 5;
            if (!attacker.getNavigator().tryMoveToEntityLiving(t, speedTowardsTarget)) delay += 15;
        }
        if (d0 <= d1 && attackTick <= 0) {
            attackTick = 10;
            if (!attacker.getHeldItemMainhand().isEmpty()) attacker.swingArm(EnumHand.MAIN_HAND);
            attacker.attackEntityAsMob(t);
        }
    }
}
