package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 TileBellows (wooden device meta 0): animation on the client, speeds up the vanilla furnace it faces; redstone stops it. */
public class TileBellows extends TileThaumcraft {
    public float inflation = 1.0F;
    private boolean direction = false;
    private boolean firstrun = true;
    /** the face the nozzle looks at (1.7 ForgeDirection ordinal = EnumFacing index) */
    public byte orientation = 0;
    public boolean onVanillaFurnace = false;
    public int delay = 0;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        if (world.isRemote) {
            if (gettingPower()) return;
            if (firstrun) inflation = 0.35F + world.rand.nextFloat() * 0.55F;
            firstrun = false;
            if (inflation > 0.35F && !direction) inflation -= 0.075F;
            if (inflation <= 0.35F && !direction) direction = true;
            if (inflation < 1.0F && direction) inflation += 0.025F;
            if (inflation >= 1.0F && direction) {
                direction = false;
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.ENTITY_GHAST_SHOOT, SoundCategory.BLOCKS,
                        0.01F, 0.5F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F, false);
            }
        } else if (onVanillaFurnace && !gettingPower()) {
            if (++delay >= 2) {
                delay = 0;
                EnumFacing dir = EnumFacing.byIndex(orientation);
                if (dir.getAxis().isHorizontal() && world.getTileEntity(pos.offset(dir)) instanceof TileEntityFurnace tf) {
                    int cook = tf.getField(2);
                    if (cook > 0 && cook < 199) tf.setField(2, cook + 1);
                }
            }
        }
    }

    public boolean gettingPower() { return world.isBlockPowered(pos); }

    /** TC4 TileBellows.getBellows: unpowered bellows next to {@code pos} whose nozzle faces it. */
    public static int getBellows(World world, BlockPos pos, EnumFacing... dirs) {
        int n = 0;
        for (EnumFacing d : dirs) {
            BlockPos p = pos.offset(d);
            TileEntity t = world.getTileEntity(p);
            if (t instanceof TileBellows b && b.orientation == d.getOpposite().getIndex() && !world.isBlockPowered(p)) n++;
        }
        return n;
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        orientation = tag.getByte("orientation");
        onVanillaFurnace = tag.getBoolean("onVanillaFurnace");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setByte("orientation", orientation);
        tag.setBoolean("onVanillaFurnace", onVanillaFurnace);
    }
}
