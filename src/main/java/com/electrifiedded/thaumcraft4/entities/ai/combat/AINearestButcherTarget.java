package com.electrifiedded.thaumcraft4.entities.ai.combat;

import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;

import java.util.Comparator;
import java.util.List;

/** TC4 AINearestButcherTarget: oldest valid animal, only while more than 2 of its kind are in range. */
public class AINearestButcherTarget extends EntityAITarget {
    final EntityGolemBase theGolem;
    EntityLivingBase target;
    final int targetChance;

    public AINearestButcherTarget(EntityGolemBase golem, int chance, boolean sight) {
        super(golem, sight, false);
        theGolem = golem;
        targetChance = chance;
        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        float d = theGolem.getRange();
        if (targetChance > 0 && taskOwner.getRNG().nextInt(targetChance) != 0) return false;
        List<EntityLivingBase> l = taskOwner.world.getEntitiesWithinAABB(EntityLivingBase.class, taskOwner.getEntityBoundingBox().grow(d, 4.0, d));
        l.sort(Comparator.comparingInt((EntityLivingBase e) -> e.ticksExisted).reversed());
        for (EntityLivingBase e : l) {
            if (!theGolem.isValidTarget(e)) continue;
            target = e;
            int count = 0;
            for (EntityLivingBase o : taskOwner.world.getEntitiesWithinAABB(e.getClass(), taskOwner.getEntityBoundingBox().grow(d, 4.0, d)))
                if (theGolem.isValidTarget(o)) count++;
            if (count > 2) return true;
        }
        return false;
    }

    @Override protected double getTargetDistance() { return theGolem.getRange(); }

    @Override
    public void startExecuting() {
        taskOwner.setAttackTarget(target);
        super.startExecuting();
    }
}
