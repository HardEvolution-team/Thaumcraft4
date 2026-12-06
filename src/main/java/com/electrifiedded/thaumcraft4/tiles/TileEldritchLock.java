package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.dim.MazeHooks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

/** TC4 TileEldritchLock: locking mechanism of the Outer Lands key room; a runed tablet starts a 100-tick countdown, then the boss room is built. */
public class TileEldritchLock extends TileThaumcraft {
    public int count = -1;
    byte facing = 0;

    @Override public boolean isTicking() { return true; }
    @Override public double getMaxRenderDistanceSquared() { return 9216.0; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(xCoord - 2.25, yCoord - 2.25, zCoord - 2.25, xCoord + 3.25, yCoord + 3.25, zCoord + 3.25); }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (count != -1) {
            count++;
            if (count % 5 == 0) TC4Sounds.atEntityPos(world, getPos(), "pump", 1.0F, 1.0F);
            if (count > 100) doBossSpawn();
        }
    }

    private void doBossSpawn() {
        TC4Sounds.atEntityPos(world, getPos(), "ice", 1.0F, 1.0F);
        if (!world.isRemote) {
            MazeHooks.boss.spawn(world, xCoord, yCoord, zCoord);
            for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int c = -2; c <= 2; c++) {
                BlockPos q = pos.add(a, b, c);
                if (world.getBlockState(q).getBlock() == com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockAiry) { com.electrifiedded.thaumcraft4.network.MsgBlockSparkle.send(world, q, 4194368); world.setBlockToAir(q); }
            }
            world.setBlockToAir(getPos());
        }
    }

    public byte getFacing() { return facing; }

    public void setFacing(byte face) {
        facing = face;
        world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
        markDirty();
    }

    @Override public void readCustomNBT(NBTTagCompound t) { facing = t.getByte("facing"); count = t.getShort("count"); }
    @Override public void writeCustomNBT(NBTTagCompound t) { t.setByte("facing", facing); t.setShort("count", (short) count); }
}
