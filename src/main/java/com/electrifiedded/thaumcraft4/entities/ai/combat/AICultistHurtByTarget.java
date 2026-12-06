package com.electrifiedded.thaumcraft4.entities.ai.combat;

import com.electrifiedded.thaumcraft4.entities.monster.EntityCultist;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultistCleric;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.util.math.AxisAlignedBB;

/** TC4 AICultistHurtByTarget: revenge + rally nearby cultists (ritualist clerics join 1 in 3). */
public class AICultistHurtByTarget extends EntityAITarget {
    final boolean callsForHelp;
    private int revengeTimerOld;

    public AICultistHurtByTarget(EntityCreature c, boolean help) {
        super(c, false);
        callsForHelp = help;
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return taskOwner.getRevengeTimer() != revengeTimerOld && isSuitableTarget(taskOwner.getRevengeTarget(), false);
    }

    @Override
    public void startExecuting() {
        taskOwner.setAttackTarget(taskOwner.getRevengeTarget());
        revengeTimerOld = taskOwner.getRevengeTimer();
        if (callsForHelp) {
            double d0 = getTargetDistance();
            AxisAlignedBB bb = new AxisAlignedBB(taskOwner.posX, taskOwner.posY, taskOwner.posZ, taskOwner.posX + 1.0, taskOwner.posY + 1.0,
                    taskOwner.posZ + 1.0).grow(d0, 10.0, d0);
            for (EntityCultist c : taskOwner.world.getEntitiesWithinAABB(EntityCultist.class, bb)) {
                if (c == taskOwner || c.getAttackTarget() != null || c.isOnSameTeam(taskOwner.getRevengeTarget())) continue;
                if (!(c instanceof EntityCultistCleric) || !((EntityCultistCleric) c).getIsRitualist()) {
                    c.setAttackTarget(taskOwner.getRevengeTarget());
                } else if (taskOwner.world.rand.nextInt(3) == 0) {
                    ((EntityCultistCleric) c).setIsRitualist(false);
                    c.setAttackTarget(taskOwner.getRevengeTarget());
                }
            }
        }
        super.startExecuting();
    }
}
