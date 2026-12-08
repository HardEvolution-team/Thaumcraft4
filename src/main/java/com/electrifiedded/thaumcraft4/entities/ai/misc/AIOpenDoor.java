package com.electrifiedded.thaumcraft4.entities.ai.misc;

import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;

/** TC4 AIOpenDoor: opens (and with closeDoor closes again) wooden doors and fence gates, gates swing away from the golem. */
public class AIOpenDoor extends AIDoorInteract {
    boolean closeDoor;
    int closeDoorTemporisation;

    public AIOpenDoor(EntityGolemBase golem, boolean close) {
        super(golem);
        closeDoor = close;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return closeDoor && closeDoorTemporisation > 0 && super.shouldContinueExecuting();
    }

    private void setGate(boolean open) {
        IBlockState s = theEntity.world.getBlockState(doorPos);
        if (!(s.getBlock() instanceof BlockFenceGate) || s.getValue(BlockFenceGate.OPEN) == open) return;
        if (open) {
            EnumFacing f = EnumFacing.fromAngle(theEntity.rotationYaw);
            if (s.getValue(BlockFenceGate.FACING) == f.getOpposite()) s = s.withProperty(BlockFenceGate.FACING, f);
        }
        theEntity.world.setBlockState(doorPos, s.withProperty(BlockFenceGate.OPEN, open), 10);
        theEntity.world.playEvent(null, open ? 1008 : 1014, doorPos, 0);
    }

    @Override
    public void startExecuting() {
        closeDoorTemporisation = 20;
        if (targetDoor instanceof BlockDoor) ((BlockDoor) targetDoor).toggleDoor(theEntity.world, doorPos, true);
        else setGate(true);
    }

    @Override
    public void resetTask() {
        if (!closeDoor) return;
        if (targetDoor instanceof BlockDoor) ((BlockDoor) targetDoor).toggleDoor(theEntity.world, doorPos, false);
        else setGate(false);
    }

    @Override
    public void updateTask() {
        closeDoorTemporisation--;
        super.updateTask();
    }
}
