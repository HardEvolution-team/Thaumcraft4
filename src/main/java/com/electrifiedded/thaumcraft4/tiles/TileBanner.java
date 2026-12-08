package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 TileBanner (wooden device meta 8): facing 0..15 (wall: 0/4/8/12), dye colour (-1 = cultist banner), optional aspect emblem. */
public class TileBanner extends TileThaumcraft {
    private byte facing = 0;
    private byte color = -1;
    private Aspect aspect = null;
    private boolean onWall = false;

    @Override public boolean isTicking() { return false; }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos, pos.add(1, 2, 1)); }

    public byte getFacing() { return facing; }
    public void setFacing(byte f) { facing = f; markDirty(); }
    public boolean getWall() { return onWall; }
    public void setWall(boolean b) { onWall = b; markDirty(); }
    public Aspect getAspect() { return aspect; }
    public void setAspect(Aspect a) { aspect = a; }
    public byte getColor() { return color; }
    public void setColor(byte c) { color = c; }

    @Override
    public void readCustomNBT(NBTTagCompound t) {
        facing = t.getByte("facing");
        color = t.getByte("color");
        String as = t.getString("aspect");
        aspect = as.length() > 0 ? Aspect.getAspect(as) : null;
        onWall = t.getBoolean("wall");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound t) {
        t.setByte("facing", facing);
        t.setByte("color", color);
        t.setString("aspect", aspect == null ? "" : aspect.getTag());
        t.setBoolean("wall", onWall);
    }
}
