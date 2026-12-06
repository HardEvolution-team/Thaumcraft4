package com.electrifiedded.thaumcraft4.entities.ai.combat;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIAttackRanged;

/** TC4 AILongRangeAttack: ranged attack that only starts beyond a minimum distance. */
public class AILongRangeAttack extends EntityAIAttackRanged {
    private final EntityLiving wielder;
    final double minDistance;

    public AILongRangeAttack(IRangedAttackMob mob, double min, double speed, int minInterval, int maxInterval, float range) {
        super(mob, speed, minInterval, maxInterval, range);
        minDistance = min;
        wielder = (EntityLiving) mob;
    }

    @Override
    public boolean shouldExecute() {
        if (!super.shouldExecute()) return false;
        EntityLivingBase t = wielder.getAttackTarget();
        if (t == null) return false;
        if (t.isDead) {
            wielder.setAttackTarget(null);
            return false;
        }
        return wielder.getDistanceSq(t.posX, t.getEntityBoundingBox().minY, t.posZ) >= minDistance * minDistance;
    }
}
