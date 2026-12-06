package com.electrifiedded.thaumcraft4.entities.ai.pech;

import com.electrifiedded.thaumcraft4.entities.monster.EntityPech;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathPoint;

/** TC4 AIPechItemEntityGoto: walks to dropped items it wants (valuables / loot that fits) and picks them up. */
public class AIPechItemEntityGoto extends EntityAIBase {
    /** TC4 Config.golemDelay default */
    private static final int DELAY = 5;
    private final EntityPech pech;
    private Entity targetEntity;
    float maxTargetDistance = 16.0F;
    private int count;
    private int failedPathFindingPenalty;

    public AIPechItemEntityGoto(EntityPech pech) {
        this.pech = pech;
        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (pech.ticksExisted % DELAY > 0) return false;
        if (--count > 0) return false;
        double range = Double.MAX_VALUE;
        targetEntity = null;
        for (Entity e : pech.world.getEntitiesWithinAABBExcludingEntity(pech, pech.getEntityBoundingBox().grow(maxTargetDistance))) {
            if (e instanceof EntityItem && pech.canPickup(((EntityItem) e).getItem())) {
                String thrower = ((EntityItem) e).getThrower();
                if (thrower == null || !thrower.equals("PechDrop")) {
                    double d = e.getDistanceSq(pech.posX, pech.posY, pech.posZ);
                    if (d < range && d <= maxTargetDistance * maxTargetDistance) {
                        range = d;
                        targetEntity = e;
                    }
                }
            }
        }
        return targetEntity != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return targetEntity != null && targetEntity.isEntityAlive() && !pech.getNavigator().noPath()
                && targetEntity.getDistanceSq(pech) < maxTargetDistance * maxTargetDistance;
    }

    @Override public void resetTask() { targetEntity = null; }

    private double speed() { return pech.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue() * 1.5; }

    @Override
    public void startExecuting() {
        pech.getNavigator().setPath(pech.getNavigator().getPathToEntityLiving(targetEntity), speed());
        count = 0;
    }

    @Override
    public void updateTask() {
        pech.getLookHelper().setLookPositionWithEntity(targetEntity, 30.0F, 30.0F);
        if (pech.getEntitySenses().canSee(targetEntity) && --count <= 0) {
            count = failedPathFindingPenalty + 4 + pech.getRNG().nextInt(4);
            pech.getNavigator().tryMoveToEntityLiving(targetEntity, speed());
            if (pech.getNavigator().getPath() != null) {
                PathPoint fp = pech.getNavigator().getPath().getFinalPathPoint();
                if (fp != null && targetEntity.getDistanceSq(fp.x, fp.y, fp.z) < 1.0) failedPathFindingPenalty = 0;
                else failedPathFindingPenalty += 10;
            } else {
                failedPathFindingPenalty += 10;
            }
        }
        double distance = pech.getDistanceSq(targetEntity.posX, targetEntity.getEntityBoundingBox().minY, targetEntity.posZ);
        if (distance <= 1.5) {
            count = 0;
            EntityItem ei = (EntityItem) targetEntity;
            int am = ei.getItem().getCount();
            ItemStack is = pech.pickupItem(ei.getItem().copy());
            if (!is.isEmpty()) ei.setItem(is);
            else targetEntity.setDead();
            if (is.isEmpty() || is.getCount() != am)
                targetEntity.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2F,
                        ((targetEntity.world.rand.nextFloat() - targetEntity.world.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }
    }
}
