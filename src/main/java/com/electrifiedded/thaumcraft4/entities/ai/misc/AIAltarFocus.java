package com.electrifiedded.thaumcraft4.entities.ai.misc;

import com.electrifiedded.thaumcraft4.entities.monster.EntityCultistCleric;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

/** TC4 AIAltarFocus: a ritualist cleric stays chanting at its eldritch altar until moved away or the altar is gone. */
public class AIAltarFocus extends EntityAIBase {
    private final EntityCultistCleric entity;

    public AIAltarFocus(EntityCultistCleric c) {
        entity = c;
        setMutexBits(7);
    }

    @Override public boolean shouldExecute() { return entity.getIsRitualist() && entity.hasHome(); }
    @Override public boolean shouldContinueExecuting() { return shouldExecute(); }

    @Override
    public void updateTask() {
        BlockPos h = entity.getHomePosition();
        if (!entity.hasHome() || entity.ticksExisted % 40 != 0) return;
        net.minecraft.block.Block altar = ResearchStacks.block("blockEldritch");
        if (h.distanceSq((int) entity.posX, (int) entity.posY, (int) entity.posZ) > 16.0
                || altar != Blocks.AIR && entity.world.getBlockState(h).getBlock() != altar)
            entity.setIsRitualist(false);
    }
}
