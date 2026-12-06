package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultist;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultistCleric;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultistKnight;
import com.electrifiedded.thaumcraft4.entities.monster.EntityEldritchGuardian;
import com.electrifiedded.thaumcraft4.world.dim.MazeHooks;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityCreature;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/** TC4 TileEldritchAltar: the ring altar; spawns cultists / guardians and opens the Outer Lands maze with 4 eyes. */
public class TileEldritchAltar extends TileThaumcraft {
    private boolean spawner = false;
    private boolean open = false;
    private boolean spawnedClerics = false;
    private byte spawnType = 0;
    private byte eyes = 0;
    private int counter = 0;

    @Override public void readCustomNBT(NBTTagCompound t) { setEyes(t.getByte("eyes")); setOpen(t.getBoolean("open")); }
    @Override public void writeCustomNBT(NBTTagCompound t) { t.setByte("eyes", getEyes()); t.setBoolean("open", isOpen()); }

    @Override
    public void readLegacyNBT(NBTTagCompound t) {
        super.readLegacyNBT(t);
        spawnedClerics = t.getBoolean("spawnedClerics");
        spawner = t.getBoolean("spawner");
        spawnType = t.getByte("spawntype");
    }

    @Override
    public void writeLegacyNBT(NBTTagCompound t) {
        super.writeLegacyNBT(t);
        t.setBoolean("spawnedClerics", spawnedClerics);
        t.setBoolean("spawner", spawner);
        t.setByte("spawntype", spawnType);
    }

    @Override public double getMaxRenderDistanceSquared() { return 9216.0; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1); }
    @Override public boolean isTicking() { return true; }

    public boolean isSpawner() { return spawner; }
    public void setSpawner(boolean s) { spawner = s; }
    public byte getSpawnType() { return spawnType; }
    public void setSpawnType(byte t) { spawnType = t; }
    public byte getEyes() { return eyes; }
    public void setEyes(byte e) { eyes = e; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean o) { open = o; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (!world.isRemote && isSpawner() && counter++ >= 80 && counter % 40 == 0) {
            if (spawnType == 0) {
                if (!spawnedClerics) spawnClerics(); else spawnGuards();
            } else if (spawnType == 1) spawnGuardian();
        }
    }

    private AxisAlignedBB around() {
        return new AxisAlignedBB(xCoord - 24, yCoord - 16, zCoord - 24, xCoord + 25, yCoord + 17, zCoord + 25);
    }

    private BlockPos randomSpot() {
        World w = world;
        return new BlockPos(xCoord + MathHelper.getInt(w.rand, 4, 10) * MathHelper.getInt(w.rand, -1, 1),
                yCoord + MathHelper.getInt(w.rand, 0, 3) * MathHelper.getInt(w.rand, -1, 1),
                zCoord + MathHelper.getInt(w.rand, 4, 10) * MathHelper.getInt(w.rand, -1, 1));
    }

    private void home(EntityCreature c, int r) { c.setHomePosAndDistance(new BlockPos(xCoord, yCoord, zCoord), r); }

    private void spawnGuards() {
        if (world.getEntitiesWithinAABB(EntityCultistCleric.class, around()).size() < 1) { setSpawner(false); return; }
        if (world.getEntitiesWithinAABB(EntityCultist.class, around()).size() < 8) {
            EntityCultistKnight eg = new EntityCultistKnight(world);
            BlockPos p = randomSpot();
            if (world.isSideSolid(p.down(), net.minecraft.util.EnumFacing.UP)) {
                eg.setPosition(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                if (world.getCollisionBoxes(eg, eg.getEntityBoundingBox()).isEmpty() && !world.containsAnyLiquid(eg.getEntityBoundingBox())) {
                    eg.onInitialSpawn(world.getDifficultyForLocation(p), null);
                    eg.spawnExplosionParticle();
                    home(eg, 16);
                    world.spawnEntity(eg);
                }
            }
        }
    }

    private void spawnGuardian() {
        EntityEldritchGuardian eg = new EntityEldritchGuardian(world);
        BlockPos p = randomSpot();
        if (world.isSideSolid(p.down(), net.minecraft.util.EnumFacing.UP)) {
            eg.setPosition(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            if (eg.getCanSpawnHere()) {
                eg.onInitialSpawn(world.getDifficultyForLocation(p), null);
                eg.spawnExplosionParticle();
                home(eg, 16);
                world.spawnEntity(eg);
            }
        }
    }

    private void spawnClerics() {
        int success = 0;
        int[][] d = {{-2, -2}, {-2, 2}, {2, -2}, {2, 2}};
        for (int[] o : d) {
            EntityCultistCleric cleric = new EntityCultistCleric(world);
            if (world.isSideSolid(new BlockPos(xCoord + o[0], yCoord - 1, zCoord + o[1]), net.minecraft.util.EnumFacing.UP)) {
                cleric.setPosition(xCoord + 0.5 + o[0], yCoord, zCoord + 0.5 + o[1]);
                if (world.getCollisionBoxes(cleric, cleric.getEntityBoundingBox()).isEmpty() && !world.containsAnyLiquid(cleric.getEntityBoundingBox())) {
                    home(cleric, 8);
                    cleric.onInitialSpawn(world.getDifficultyForLocation(getPos()), null);
                    cleric.spawnExplosionParticle();
                    if (world.spawnEntity(cleric)) { success++; cleric.setIsRitualist(true); }
                }
            }
        }
        if (success > 2) { spawnedClerics = true; markDirty(); }
    }

    /** TC4: 15..29 x 15..29 chunk maze (odd sizes); starts its generation thread unless mazes are in range. */
    public boolean checkForMaze() {
        int w = 15 + world.rand.nextInt(8) * 2, h = 15 + world.rand.nextInt(8) * 2;
        if (!MazeHooks.check.mazesInRange(xCoord >> 4, zCoord >> 4, w, h)) {
            MazeHooks.start.start(world, xCoord >> 4, zCoord >> 4, w, h, world.rand.nextLong());
            return false;
        }
        return true;
    }
}
