package com.electrifiedded.thaumcraft4.entities.ai.misc;

import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/** TC4 AIDoorInteract: like vanilla, but wooden doors AND fence gates on the golem's path. */
public abstract class AIDoorInteract extends EntityAIBase {
    protected EntityGolemBase theEntity;
    protected BlockPos doorPos = BlockPos.ORIGIN;
    protected Block targetDoor;
    boolean hasStoppedDoorInteraction;
    float entityPositionX, entityPositionZ;
    int count = 0;

    public AIDoorInteract(EntityGolemBase golem) {
        theEntity = golem;
    }

    @Override
    public boolean shouldExecute() {
        if (!theEntity.collidedHorizontally) return false;
        Path p = theEntity.getNavigator().getPath();
        if (p == null || p.isFinished()) return false;
        for (int i = 0; i < Math.min(p.getCurrentPathIndex() + 2, p.getCurrentPathLength()); i++) {
            PathPoint pp = p.getPathPointFromIndex(i);
            doorPos = new BlockPos(pp.x, pp.y, pp.z);
            if (theEntity.getDistanceSq(doorPos.getX(), theEntity.posY, doorPos.getZ()) <= 2.25) {
                targetDoor = findUsableDoor(doorPos);
                if (targetDoor != null) {
                    count = 200;
                    return true;
                }
            }
        }
        doorPos = new BlockPos(MathHelper.floor(theEntity.posX), MathHelper.floor(theEntity.posY), MathHelper.floor(theEntity.posZ));
        targetDoor = findUsableDoor(doorPos);
        if (targetDoor != null) count = 200;
        return targetDoor != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return count > 0 && !hasStoppedDoorInteraction;
    }

    @Override
    public void startExecuting() {
        count = 100;
        hasStoppedDoorInteraction = false;
        entityPositionX = (float) (doorPos.getX() + 0.5F - theEntity.posX);
        entityPositionZ = (float) (doorPos.getZ() + 0.5F - theEntity.posZ);
    }

    @Override
    public void updateTask() {
        count--;
        float dx = (float) (doorPos.getX() + 0.5F - theEntity.posX);
        float dz = (float) (doorPos.getZ() + 0.5F - theEntity.posZ);
        if (entityPositionX * dx + entityPositionZ * dz < 0.0F) hasStoppedDoorInteraction = true;
    }

    private Block findUsableDoor(BlockPos pos) {
        Block b = theEntity.world.getBlockState(pos).getBlock();
        if (b instanceof BlockDoor && theEntity.world.getBlockState(pos).getMaterial() == Material.WOOD) return b;
        return b instanceof BlockFenceGate ? b : null;
    }
}
