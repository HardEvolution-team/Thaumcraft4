package com.electrifiedded.thaumcraft4.entities.ai.pech;

import com.electrifiedded.thaumcraft4.entities.monster.EntityPech;
import net.minecraft.entity.ai.EntityAIBase;

/** TC4 AIPechTradePlayer: a tamed pech stands still while its trade GUI is open. */
public class AIPechTradePlayer extends EntityAIBase {
    private final EntityPech pech;

    public AIPechTradePlayer(EntityPech pech) {
        this.pech = pech;
        setMutexBits(5);
    }

    @Override
    public boolean shouldExecute() {
        if (!pech.isEntityAlive() || pech.isInWater() || !pech.isTamed() || !pech.onGround) return false;
        return !pech.velocityChanged && pech.trading;
    }

    @Override public void startExecuting() { pech.getNavigator().clearPath(); }
    @Override public void resetTask() { pech.trading = false; }
}
