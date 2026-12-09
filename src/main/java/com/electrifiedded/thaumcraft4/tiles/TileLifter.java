package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/** TC4 TileLifter (Arcane Levitator): lifts entities in the column above it, range 10 per stacked lifter; redstone switches it off; sneaking slows the fall. */
public class TileLifter extends TileEntity implements ITickable {
    private int counter;
    public int rangeAbove;
    public boolean requiresUpdate = true;
    public boolean lastPowerState;

    @Override
    public void update() {
        counter++;
        if (requiresUpdate || counter % 100 == 0) {
            lastPowerState = gettingPower();
            requiresUpdate = false;
            int max = 10;
            for (int count = 1; world.getBlockState(pos.down(count)).getBlock() == ConfigBlocks.blockLifter && world.getRedstonePowerFromNeighbors(pos.down(count)) == 0; max += 10) count++;
            rangeAbove = 0;
            while (rangeAbove < max && !world.getBlockState(pos.up(1 + rangeAbove)).isOpaqueCube()) rangeAbove++;
        }
        if (rangeAbove > 0 && !gettingPower()) {
            List<Entity> targets = world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos.getX(), pos.getY() + 1, pos.getZ(), pos.getX() + 1, pos.getY() + 1 + rangeAbove, pos.getZ() + 1));
            for (Entity e : targets) {
                if (e instanceof EntityItem || e.canBePushed() || e instanceof AbstractHorse) {
                    if (e.isSneaking()) { if (e.motionY < 0.0) e.motionY *= 0.9F; }
                    else if (e.motionY < 0.35F) e.motionY += 0.1F;
                    e.fallDistance = 0.0F;
                    if (e instanceof EntityPlayer) e.velocityChanged = true;
                }
            }
        }
    }

    public boolean gettingPower() {
        return world.getRedstonePowerFromNeighbors(pos) > 0 || world.getRedstonePowerFromNeighbors(pos.up()) > 0;
    }
}
