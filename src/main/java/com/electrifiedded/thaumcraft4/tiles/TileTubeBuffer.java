package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.util.Bellows;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.TubeHit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

/** TC4 TileTubeBuffer (Essentia Buffer): stores up to 8 essentia, sides can be shut (wand) or choked (sneak-wand: slow / closed output). */
public class TileTubeBuffer extends TileThaumcraft implements IAspectContainer, IEssentiaTransport, IWandable {
    public AspectList aspects = new AspectList();
    public final int MAXAMOUNT = 8;
    public boolean[] openSides = {true, true, true, true, true, true};
    public byte[] chokedSides = {0, 0, 0, 0, 0, 0};
    int count = 0;
    int bellows = -1;

    @Override public boolean isTicking() { return true; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        aspects.readFromNBT(tag);
        byte[] sides = tag.getByteArray("open");
        if (sides.length == 6) for (int a = 0; a < 6; a++) openSides[a] = sides[a] == 1;
        chokedSides = tag.getByteArray("choke");
        if (chokedSides.length < 6) chokedSides = new byte[]{0, 0, 0, 0, 0, 0};
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        aspects.writeToNBT(tag);
        byte[] sides = new byte[6];
        for (int a = 0; a < 6; a++) sides[a] = (byte) (openSides[a] ? 1 : 0);
        tag.setByteArray("open", sides);
        tag.setByteArray("choke", chokedSides);
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos, pos.add(1, 1, 1)); }

    @Override public AspectList getAspects() { return aspects; }
    @Override public void setAspects(AspectList aspects) {}

    @Override
    public int addToContainer(Aspect tt, int am) {
        if (am != 1) return am;
        if (aspects.visSize() < 8) {
            aspects.add(tt, am);
            sync();
            return 0;
        }
        return am;
    }

    @Override
    public boolean takeFromContainer(Aspect tt, int am) {
        if (aspects.getAmount(tt) >= am) {
            aspects.remove(tt, am);
            sync();
            return true;
        }
        return false;
    }

    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amt) { return aspects.getAmount(tag) >= amt; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return aspects.getAmount(tag); }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }

    @Override public boolean isConnectable(EnumFacing face) { return face != null && openSides[face.getIndex()]; }
    @Override public boolean canInputFrom(EnumFacing face) { return face != null && openSides[face.getIndex()]; }
    @Override public boolean canOutputTo(EnumFacing face) { return face != null && openSides[face.getIndex()]; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public Aspect getSuctionType(EnumFacing loc) { return null; }

    @Override
    public int getSuctionAmount(EnumFacing loc) {
        int c = loc == null ? 0 : chokedSides[loc.getIndex()];
        return c == 2 ? 0 : bellows > 0 && c != 1 ? bellows * 32 : 1;
    }

    @Override
    public Aspect getEssentiaType(EnumFacing loc) {
        return aspects.size() > 0 ? aspects.getAspects()[world.rand.nextInt(aspects.getAspects().length)] : null;
    }

    @Override public int getEssentiaAmount(EnumFacing loc) { return aspects.visSize(); }

    @Override
    public int takeEssentia(Aspect aspect, int amount, EnumFacing face) {
        if (!canOutputTo(face)) return 0;
        int suction = 0;
        TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, face);
        if (te != null) suction = ((IEssentiaTransport) te).getSuctionAmount(face.getOpposite());
        for (EnumFacing dir : EnumFacing.VALUES) {
            if (canOutputTo(dir) && dir != face) {
                te = ThaumcraftApiHelper.getConnectableTile(world, pos, dir);
                if (te != null) {
                    IEssentiaTransport ic = (IEssentiaTransport) te;
                    int sa = ic.getSuctionAmount(dir.getOpposite());
                    Aspect su = ic.getSuctionType(dir.getOpposite());
                    if ((su == aspect || su == null) && suction < sa && getSuctionAmount(dir) < sa) return 0;
                }
            }
        }
        if (amount > aspects.getAmount(aspect)) amount = aspects.getAmount(aspect);
        return takeFromContainer(aspect, amount) ? amount : 0;
    }

    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing face) { return canInputFrom(face) ? amount - addToContainer(aspect, amount) : 0; }

    @Override
    public void updateEntity() {
        count++;
        if (bellows < 0 || count % 20 == 0) getBellows();
        if (!world.isRemote && count % 5 == 0 && aspects.visSize() < 8) fillBuffer();
    }

    void fillBuffer() {
        for (EnumFacing dir : EnumFacing.VALUES) {
            TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, dir);
            if (te == null) continue;
            IEssentiaTransport ic = (IEssentiaTransport) te;
            if (ic.getEssentiaAmount(dir.getOpposite()) > 0 && ic.getSuctionAmount(dir.getOpposite()) < getSuctionAmount(dir)
                    && getSuctionAmount(dir) >= ic.getMinimumSuction()) {
                Aspect ta = ic.getEssentiaType(dir.getOpposite());
                addToContainer(ta, ic.takeEssentia(ta, 1, dir.getOpposite()));
                return;
            }
        }
    }

    public void getBellows() { bellows = Bellows.count(world, pos, EnumFacing.VALUES); }

    @Override
    public int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        int hit = TubeHit.subHit(world, player, pos, i -> canConnectSide(EnumFacing.byIndex(i)));
        if (hit < 0 || hit >= 6) return 0;
        player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
        if (player.isSneaking()) {
            if (!world.isRemote) {
                TC4Sounds.atEntityPos(world, pos, "squeek", 0.6F, 1.1F + world.rand.nextFloat() * 0.2F);
                if (++chokedSides[hit] > 2) chokedSides[hit] = 0;
                sync();
            }
        } else {
            if (!world.isRemote) TC4Sounds.atEntityPos(world, pos, "tool", 0.5F, 0.9F + world.rand.nextFloat() * 0.2F);
            openSides[hit] = !openSides[hit];
            EnumFacing dir = EnumFacing.byIndex(hit);
            TileEntity tile = world.getTileEntity(pos.offset(dir));
            if (tile instanceof TileTube t) { t.openSides[dir.getOpposite().getIndex()] = openSides[hit]; t.sync(); }
            if (tile instanceof TileTubeBuffer b) { b.openSides[dir.getOpposite().getIndex()] = openSides[hit]; b.sync(); }
            sync();
        }
        return 0;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wand, EntityPlayer player) { return wand; }
    @Override public void onUsingWandTick(ItemStack wand, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wand, World world, EntityPlayer player, int count) {}

    public boolean canConnectSide(EnumFacing side) { return world.getTileEntity(pos.offset(side)) instanceof IEssentiaTransport; }
}
