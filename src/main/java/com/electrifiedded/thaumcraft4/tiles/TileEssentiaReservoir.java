package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectSource;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

/** TC4 TileEssentiaReservoir: a 256-essentia store with one tube face (the wand turns the face), a source for the infusion altar etc. */
public class TileEssentiaReservoir extends TileThaumcraft implements IAspectSource, IWandable, IEssentiaTransport {
    public AspectList essentia = new AspectList();
    public int maxAmount = 256;
    public EnumFacing facing = EnumFacing.DOWN;
    int count = 0;
    float tr = 1.0F, tri = 0.0F, tg = 1.0F, tgi = 0.0F, tb = 1.0F, tbi = 0.0F;
    public float cr = 1.0F, cg = 1.0F, cb = 1.0F;
    public Aspect displayAspect = null;

    @Override public boolean isTicking() { return true; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        essentia.readFromNBT(tag);
        if (essentia.visSize() > maxAmount) essentia = new AspectList();
        facing = EnumFacing.byIndex(tag.getByte("face"));
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        essentia.writeToNBT(tag);
        tag.setByte("face", (byte) facing.getIndex());
    }

    private void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    @Override public AspectList getAspects() { return essentia; }
    @Override public void setAspects(AspectList aspects) { essentia = aspects.copy(); }

    @Override
    public int addToContainer(Aspect tt, int am) {
        if (am == 0) return am;
        int space = maxAmount - essentia.visSize();
        if (space >= am) { essentia.add(tt, am); am = 0; }
        else { essentia.add(tt, space); am -= space; }
        if (space > 0) sync();
        return am;
    }

    @Override
    public boolean takeFromContainer(Aspect tt, int am) {
        if (essentia.getAmount(tt) >= am) { essentia.remove(tt, am); sync(); return true; }
        return false;
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amt) { return essentia.getAmount(tag) >= amt; }

    @Override
    public boolean doesContainerContain(AspectList ot) {
        for (Aspect tt : ot.getAspects()) if (essentia.getAmount(tt) < ot.getAmount(tt)) return false;
        return true;
    }

    @Override public int containerContains(Aspect tag) { return essentia.getAmount(tag); }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }

    @Override public boolean isConnectable(EnumFacing f) { return f == facing; }
    @Override public boolean canInputFrom(EnumFacing f) { return f == facing; }
    @Override public boolean canOutputTo(EnumFacing f) { return f == facing; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 24; }
    @Override public Aspect getSuctionType(EnumFacing loc) { return null; }
    @Override public int getSuctionAmount(EnumFacing loc) { return essentia.visSize() < maxAmount ? 24 : 0; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return essentia.visSize() > 0 && loc == null ? essentia.getAspects()[0] : null; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return essentia.visSize(); }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing face) { return canOutputTo(face) && takeFromContainer(aspect, amount) ? amount : 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing face) { return canInputFrom(face) ? amount - addToContainer(aspect, amount) : 0; }

    @Override
    public void updateEntity() {
        count++;
        if (!world.isRemote && count % 5 == 0 && essentia.visSize() < maxAmount) fillReservoir();
        if (world.isRemote) {
            int vs = essentia.visSize();
            if (vs > 0) {
                if (world.rand.nextInt(500 - vs) == 0)
                    TC4Sounds.local(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, "creak", 1.0F, 1.4F + world.rand.nextFloat() * 0.2F);
                if (count % 20 == 0 && essentia.size() > 0) {
                    displayAspect = essentia.getAspects()[count / 20 % essentia.size()];
                    int c = displayAspect.getColor();
                    tr = (c >> 16 & 255) / 255.0F;
                    tg = (c >> 8 & 255) / 255.0F;
                    tb = (c & 255) / 255.0F;
                    tri = (cr - tr) / 20.0F;
                    tgi = (cg - tg) / 20.0F;
                    tbi = (cb - tb) / 20.0F;
                }
                if (displayAspect == null) {
                    tr = tg = tb = 1.0F;
                    tri = tgi = tbi = 0.0F;
                } else {
                    cr -= tri;
                    cg -= tgi;
                    cb -= tbi;
                }
            }
        }
    }

    void fillReservoir() {
        TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, facing);
        if (te == null) return;
        IEssentiaTransport ic = (IEssentiaTransport) te;
        EnumFacing opp = facing.getOpposite();
        if (!ic.canOutputTo(opp)) return;
        Aspect ta = null;
        if (ic.getEssentiaAmount(opp) > 0 && ic.getSuctionAmount(opp) < getSuctionAmount(facing) && getSuctionAmount(facing) >= ic.getMinimumSuction())
            ta = ic.getEssentiaType(opp);
        if (ta != null && ic.getSuctionAmount(opp) < getSuctionAmount(facing)) addToContainer(ta, ic.takeEssentia(ta, 1, opp));
    }

    @Override
    public int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        EnumFacing f = EnumFacing.byIndex(side);
        facing = player.isSneaking() ? f : f.getOpposite();
        player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
        sync();
        return 0;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wand, EntityPlayer player) { return wand; }
    @Override public void onUsingWandTick(ItemStack wand, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wand, World world, EntityPlayer player, int count) {}
}
