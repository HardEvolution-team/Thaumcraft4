package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectSource;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;

/** TC4 TileJarFillable (Warded Jar): holds 64 of one aspect (optionally locked by a label), pulls essentia from a tube above it. */
public class TileJarFillable extends TileJar implements IAspectSource, IEssentiaTransport {
    public Aspect aspect = null;
    public Aspect aspectFilter = null;
    public int amount = 0;
    public int maxAmount = 64;
    /** side the label is on (2-5) */
    public int facing = 2;
    public boolean forgeLiquid = false;
    public int lid = 0;
    protected int count = 0;

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        aspect = Aspect.getAspect(tag.getString("Aspect"));
        aspectFilter = Aspect.getAspect(tag.getString("AspectFilter"));
        amount = tag.getShort("Amount");
        facing = tag.getByte("facing");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        if (aspect != null) tag.setString("Aspect", aspect.getTag());
        if (aspectFilter != null) tag.setString("AspectFilter", aspectFilter.getTag());
        tag.setShort("Amount", (short) amount);
        tag.setByte("facing", (byte) facing);
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public AspectList getAspects() {
        AspectList al = new AspectList();
        if (aspect != null && amount > 0) al.add(aspect, amount);
        return al;
    }

    @Override public void setAspects(AspectList aspects) {}

    @Override
    public int addToContainer(Aspect tt, int am) {
        if (am == 0) return am;
        if (amount < maxAmount && tt == aspect || amount == 0) {
            aspect = tt;
            int added = Math.min(am, maxAmount - amount);
            amount += added;
            am -= added;
        }
        sync();
        return am;
    }

    @Override
    public boolean takeFromContainer(Aspect tt, int am) {
        if (amount >= am && tt == aspect) {
            amount -= am;
            if (amount <= 0) {
                aspect = null;
                amount = 0;
            }
            sync();
            return true;
        }
        return false;
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amt) { return amount >= amt && tag == aspect; }

    @Override
    public boolean doesContainerContain(AspectList ot) {
        for (Aspect tt : ot.getAspects()) if (amount > 0 && tt == aspect) return true;
        return false;
    }

    @Override public int containerContains(Aspect tag) { return 0; }
    @Override public boolean doesContainerAccept(Aspect tag) { return aspectFilter == null || tag.equals(aspectFilter); }

    @Override public boolean isConnectable(EnumFacing face) { return face == EnumFacing.UP; }
    @Override public boolean canInputFrom(EnumFacing face) { return face == EnumFacing.UP; }
    @Override public boolean canOutputTo(EnumFacing face) { return face == EnumFacing.UP; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return true; }
    @Override public int getMinimumSuction() { return aspectFilter != null ? 64 : 32; }
    @Override public Aspect getSuctionType(EnumFacing loc) { return aspectFilter != null ? aspectFilter : aspect; }
    @Override public int getSuctionAmount(EnumFacing loc) { return amount < maxAmount ? (aspectFilter != null ? 64 : 32) : 0; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return aspect; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return amount; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing face) { return canOutputTo(face) && takeFromContainer(aspect, amount) ? amount : 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing face) { return canInputFrom(face) ? amount - addToContainer(aspect, amount) : 0; }

    @Override
    public void updateEntity() {
        if (!world.isRemote && ++count % 5 == 0 && amount < maxAmount) fillJar();
    }

    /** pulls one essentia from the tube above when its suction beats the tube's */
    protected void fillJar() {
        TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, EnumFacing.UP);
        if (te == null) return;
        IEssentiaTransport ic = (IEssentiaTransport) te;
        if (!ic.canOutputTo(EnumFacing.DOWN)) return;
        Aspect ta = null;
        if (aspectFilter != null) ta = aspectFilter;
        else if (aspect != null && amount > 0) ta = aspect;
        else if (ic.getEssentiaAmount(EnumFacing.DOWN) > 0 && ic.getSuctionAmount(EnumFacing.DOWN) < getSuctionAmount(EnumFacing.UP)
                && getSuctionAmount(EnumFacing.UP) >= ic.getMinimumSuction()) ta = ic.getEssentiaType(EnumFacing.DOWN);
        if (ta != null && ic.getSuctionAmount(EnumFacing.DOWN) < getSuctionAmount(EnumFacing.UP))
            addToContainer(ta, ic.takeEssentia(ta, 1, EnumFacing.DOWN));
    }
}
