package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/** TC4 TileCentrifuge (essentia tube meta 2): sucks a compound essentia from below, splits it and pushes one of its two components up. */
public class TileCentrifuge extends TileThaumcraft implements IAspectContainer, IEssentiaTransport {
    public Aspect aspectOut = null;
    public Aspect aspectIn = null;
    public EnumFacing facing = EnumFacing.NORTH;
    int count = 0;
    int process = 0;
    float rotationSpeed = 0.0F;
    public float rotation = 0.0F;

    @Override public boolean isTicking() { return true; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        aspectIn = Aspect.getAspect(tag.getString("aspectIn"));
        aspectOut = Aspect.getAspect(tag.getString("aspectOut"));
        facing = EnumFacing.byIndex(tag.getInteger("facing"));
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        if (aspectIn != null) tag.setString("aspectIn", aspectIn.getTag());
        if (aspectOut != null) tag.setString("aspectOut", aspectOut.getTag());
        tag.setInteger("facing", facing.getIndex());
    }

    private void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    @Override public AspectList getAspects() { AspectList al = new AspectList(); if (aspectOut != null) al.add(aspectOut, 1); return al; }
    @Override public void setAspects(AspectList aspects) {}

    @Override
    public int addToContainer(Aspect tt, int am) {
        if (am > 0 && aspectOut == null) { aspectOut = tt; sync(); am--; }
        return am;
    }

    @Override
    public boolean takeFromContainer(Aspect tt, int am) {
        if (aspectOut != null && tt == aspectOut) { aspectOut = null; sync(); return true; }
        return false;
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amt) { return amt == 1 && tag == aspectOut; }
    @Override public boolean doesContainerContain(AspectList ot) { for (Aspect t : ot.getAspects()) if (t == aspectOut) return true; return false; }
    @Override public int containerContains(Aspect tag) { return tag == aspectOut ? 1 : 0; }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }

    @Override public boolean isConnectable(EnumFacing f) { return f == EnumFacing.UP || f == EnumFacing.DOWN; }
    @Override public boolean canInputFrom(EnumFacing f) { return f == EnumFacing.DOWN; }
    @Override public boolean canOutputTo(EnumFacing f) { return f == EnumFacing.UP; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public Aspect getSuctionType(EnumFacing f) { return null; }
    @Override public int getSuctionAmount(EnumFacing f) { return f == EnumFacing.DOWN ? (gettingPower() ? 0 : aspectIn == null ? 128 : 64) : 0; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return aspectOut; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return aspectOut != null ? 1 : 0; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing face) { return canOutputTo(face) && takeFromContainer(aspect, amount) ? amount : 0; }

    @Override
    public int addEssentia(Aspect aspect, int amount, EnumFacing face) {
        if (aspectIn == null && !aspect.isPrimal()) {
            aspectIn = aspect;
            process = 39;
            sync();
            return 1;
        }
        return 0;
    }

    public float rotationSpeedForRender() { return rotationSpeed; }

    public boolean gettingPower() { return world.isBlockPowered(pos); }

    @Override
    public void updateEntity() {
        if (!world.isRemote) {
            if (!gettingPower()) {
                if (aspectOut == null && aspectIn == null && ++count % 5 == 0) drawEssentia();
                if (process > 0) process--;
                if (aspectOut == null && aspectIn != null && process == 0) processEssentia();
            }
        } else {
            if (aspectIn != null && !gettingPower() && rotationSpeed < 20.0F) rotationSpeed += 2.0F;
            if ((aspectIn == null || gettingPower()) && rotationSpeed > 0.0F) rotationSpeed -= 0.5F;
            int pr = (int) rotation;
            rotation += rotationSpeed;
            if (rotation % 180.0F <= 20.0F && pr % 180 >= 160 && rotationSpeed > 0.0F)
                TC4Sounds.local(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, "pump", 1.0F, 1.0F);
        }
    }

    void processEssentia() {
        Aspect[] comps = aspectIn.getComponents();
        aspectOut = comps[world.rand.nextInt(2)];
        aspectIn = null;
        sync();
    }

    void drawEssentia() {
        TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, EnumFacing.DOWN);
        if (te == null) return;
        IEssentiaTransport ic = (IEssentiaTransport) te;
        if (!ic.canOutputTo(EnumFacing.UP)) return;
        Aspect ta = null;
        if (ic.getEssentiaAmount(EnumFacing.UP) > 0 && ic.getSuctionAmount(EnumFacing.UP) < getSuctionAmount(EnumFacing.DOWN)
                && getSuctionAmount(EnumFacing.DOWN) >= ic.getMinimumSuction()) ta = ic.getEssentiaType(EnumFacing.UP);
        if (ta != null && !ta.isPrimal() && ic.getSuctionAmount(EnumFacing.UP) < getSuctionAmount(EnumFacing.DOWN) && ic.takeEssentia(ta, 1, EnumFacing.UP) == 1) {
            aspectIn = ta;
            process = 39;
            sync();
        }
    }

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1, pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1); }
}
