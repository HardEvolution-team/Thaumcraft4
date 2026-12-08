package com.electrifiedded.thaumcraft4.entities.ai.combat;

import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** TC4 AIAvoidCreeperSwell: golems flee (with a hop) from a creeper that is about to explode. */
public class AIAvoidCreeperSwell extends EntityAIBase {
    private final EntityGolemBase theGolem;
    private float farSpeed, nearSpeed;
    private Entity closest;
    private Path path;
    private Vec3d targetBlock;

    public AIAvoidCreeperSwell(EntityGolemBase golem) {
        theGolem = golem;
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (farSpeed == 0.0F) {
            farSpeed = theGolem.getAIMoveSpeed() * 1.125F;
            nearSpeed = theGolem.getAIMoveSpeed() * 1.25F;
        }
        List<EntityCreeper> l = theGolem.world.getEntitiesWithinAABB(EntityCreeper.class, theGolem.getEntityBoundingBox().grow(5.0, 3.0, 5.0));
        if (l.isEmpty() || l.get(0).getCreeperState() != 1) return false;
        closest = l.get(0);
        if (!theGolem.getEntitySenses().canSee(closest)) return false;
        Vec3d v = RandomPositionGenerator.findRandomTargetBlockAwayFrom(theGolem, 16, 7, new Vec3d(closest.posX, closest.posY, closest.posZ));
        if (v == null || closest.getDistanceSq(v.x, v.y, v.z) < closest.getDistanceSq(theGolem)) return false;
        path = theGolem.getNavigator().getPathToXYZ(v.x, v.y, v.z);
        targetBlock = v;
        return path != null && path.getFinalPathPoint() != null && path.getFinalPathPoint().x == net.minecraft.util.math.MathHelper.floor(v.x) && path.getFinalPathPoint().z == net.minecraft.util.math.MathHelper.floor(v.z);
    }

    @Override public boolean shouldContinueExecuting() { return !theGolem.getNavigator().noPath(); }

    @Override
    public void startExecuting() {
        double dx = targetBlock.x + 0.5 - theGolem.posX, dz = targetBlock.z + 0.5 - theGolem.posZ;
        float d = MathHelper.sqrt(dx * dx + dz * dz);
        if (d > 0) {
            theGolem.motionX += dx / d * 0.8F + theGolem.motionX * 0.2F;
            theGolem.motionZ += dz / d * 0.8F + theGolem.motionZ * 0.2F;
        }
        theGolem.motionY = 0.3;
        theGolem.getNavigator().setPath(path, nearSpeed);
    }

    @Override public void resetTask() { closest = null; }

    @Override
    public void updateTask() {
        theGolem.getNavigator().setSpeed(closest != null && theGolem.getDistanceSq(closest) < 49.0 ? nearSpeed : farSpeed);
    }
}
