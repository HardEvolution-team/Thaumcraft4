package com.electrifiedded.thaumcraft4.entities;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityMoveHelper;

/**
 * For TC4 mobs on the 1.7 "old AI" (isAIEnabled false) that steer with moveForward/moveStrafing themselves:
 * 1.12 runs the move helper after updateAITasks and would zero moveForward, so it is replaced by a no-op.
 * Pair with getAIMoveSpeed() = 0.1F (1.7 speed for non-AI mobs).
 */
public class LegacyMove extends EntityMoveHelper {
    public LegacyMove(EntityLiving e) {
        super(e);
    }

    @Override
    public void onUpdateMoveHelper() {
    }
}
