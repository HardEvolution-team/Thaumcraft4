package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.entities.monster.EntityEldritchCrab;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/** TC4 TileEldritchCrabSpawner (crusted opening, meta 9): breeds eldritch crabs while a player is within 16 blocks. */
public class TileEldritchCrabSpawner extends TileThaumcraft {
    public int count = 150;
    public int ticks = 0;
    int venting = 0;
    byte facing = 0;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (ticks == 0) ticks = world.rand.nextInt(500);
        ticks++;
        if (!world.isRemote) {
            count--;
            if (count < 0) {
                count = 50 + world.rand.nextInt(50);
            } else {
                if (count == 15 && isActivated() && !maxEntitiesReached()) {
                    world.addBlockEvent(getPos(), getBlockType(), 1, 0);
                    TC4Sounds.atEntityPos(world, getPos(), "block.fire.extinguish", 0.5F, 1.0F);
                }
                if (count <= 0 && isActivated() && !maxEntitiesReached()) {
                    count = 150 + world.rand.nextInt(100);
                    spawnCrab();
                    TC4Sounds.atEntityPos(world, getPos(), "gore", 0.5F, 1.0F);
                }
            }
        } else if (venting > 0) {
            venting--;
            for (int a = 0; a < 3; a++) drawVent();
        } else if (world.rand.nextInt(20) == 0) drawVent();
    }

    void drawVent() {
        EnumFacing dir = EnumFacing.byIndex(facing);
        float r = world.rand.nextFloat();
        world.spawnParticle(net.minecraft.util.EnumParticleTypes.SMOKE_NORMAL,
                xCoord + 0.5F + 0.15F - r * 0.3F + dir.getXOffset() / 2.1F,
                yCoord + 0.5F + 0.15F - world.rand.nextFloat() * 0.3F + dir.getYOffset() / 2.1F,
                zCoord + 0.5F + 0.15F - world.rand.nextFloat() * 0.3F + dir.getZOffset() / 2.1F,
                dir.getXOffset() / 3.0F, dir.getYOffset() / 3.0F, dir.getZOffset() / 3.0F);
    }

    @Override
    public boolean receiveClientEvent(int i, int j) {
        if (i == 1) { venting = 20; return true; }
        return super.receiveClientEvent(i, j);
    }

    private boolean maxEntitiesReached() {
        return world.getEntitiesWithinAABB(EntityEldritchCrab.class, new AxisAlignedBB(pos).grow(32.0)).size() > 5;
    }

    public boolean isActivated() { return world.getClosestPlayer(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, 16.0, false) != null; }

    private void spawnCrab() {
        EnumFacing dir = EnumFacing.byIndex(facing);
        EntityEldritchCrab crab = new EntityEldritchCrab(world);
        crab.setLocationAndAngles(xCoord + dir.getXOffset() + 0.5, yCoord + dir.getYOffset() + 0.5, zCoord + dir.getZOffset() + 0.5, 0.0F, 0.0F);
        crab.onInitialSpawn(world.getDifficultyForLocation(pos), null);
        crab.setHelm(false);
        crab.motionX = dir.getXOffset() * 0.2F;
        crab.motionY = dir.getYOffset() * 0.2F;
        crab.motionZ = dir.getZOffset() * 0.2F;
        world.spawnEntity(crab);
    }

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 2, yCoord + 2, zCoord + 2); }

    public byte getFacing() { return facing; }

    public void setFacing(byte face) {
        facing = face;
        world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
        markDirty();
    }

    @Override public void readCustomNBT(NBTTagCompound t) { facing = t.getByte("facing"); }
    @Override public void writeCustomNBT(NBTTagCompound t) { t.setByte("facing", facing); }
}
