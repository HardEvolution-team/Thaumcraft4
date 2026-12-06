package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

/** TC4 TileAlembic (metal device 1): collects essentia the alchemical furnace below pushes up; a tube takes it from the sides. */
public class TileAlembic extends TileThaumcraft implements IAspectContainer, IWandable, IEssentiaTransport {
    public Aspect aspect;
    public Aspect aspectFilter = null;
    public int amount = 0;
    public int maxAmount = 32;
    public int facing = 2;
    public boolean aboveAlembic = false;
    public boolean aboveFurnace = false;

    @Override public AspectList getAspects() { return aspect != null ? new AspectList().add(aspect, amount) : new AspectList(); }
    @Override public void setAspects(AspectList aspects) {}
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 1, pos.getZ() + 2); }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        facing = tag.getByte("facing");
        aspectFilter = Aspect.getAspect(tag.getString("AspectFilter"));
        aspect = Aspect.getAspect(tag.getString("aspect"));
        amount = tag.getShort("amount");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        if (aspect != null) tag.setString("aspect", aspect.getTag());
        if (aspectFilter != null) tag.setString("AspectFilter", aspectFilter.getTag());
        tag.setShort("amount", (short) amount);
        tag.setByte("facing", (byte) facing);
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public int addToContainer(Aspect tt, int am) {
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
        if (amount == 0 || aspect == null) { aspect = null; amount = 0; }
        if (aspect != null && amount >= am && tt == aspect) {
            amount -= am;
            if (amount <= 0) { aspect = null; amount = 0; }
            sync();
            return true;
        }
        return false;
    }

    @Override public boolean doesContainerContain(AspectList ot) { return amount > 0 && aspect != null && ot.getAmount(aspect) > 0; }
    @Override public boolean doesContainerContainAmount(Aspect tt, int am) { return amount >= am && tt == aspect; }
    @Override public int containerContains(Aspect tt) { return tt == aspect ? amount : 0; }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }

    /** what stands below: a furnace (stone device 0) or another alembic */
    public void getAppearance() {
        aboveAlembic = false;
        aboveFurnace = false;
        IBlockState below = world.getBlockState(pos.down());
        if (below.getBlock() == ConfigBlocks.blockStoneDevice && LegacyMetaBlock.meta(below) == 0) aboveFurnace = true;
        if (below.getBlock() == ConfigBlocks.blockMetalDevice && LegacyMetaBlock.meta(below) == 1) aboveAlembic = true;
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        super.onDataPacket(net, pkt);
        if (world != null) getAppearance();
    }

    @Override
    public void onLoad() { if (world != null && world.isRemote) getAppearance(); }

    @Override
    public int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        if (side <= 1) return 0;
        facing = side;
        player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
        sync();
        return 0;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wand, EntityPlayer player) { return wand; }
    @Override public void onUsingWandTick(ItemStack wand, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wand, World world, EntityPlayer player, int count) {}

    @Override public boolean isConnectable(EnumFacing face) { return face != EnumFacing.byIndex(facing) && face != EnumFacing.DOWN; }
    @Override public boolean canInputFrom(EnumFacing face) { return false; }
    @Override public boolean canOutputTo(EnumFacing face) { return face != EnumFacing.byIndex(facing) && face != EnumFacing.DOWN; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public Aspect getSuctionType(EnumFacing loc) { return null; }
    @Override public int getSuctionAmount(EnumFacing loc) { return 0; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return aspect; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return amount; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing face) { return canOutputTo(face) && takeFromContainer(aspect, amount) ? amount : 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing loc) { return 0; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public boolean renderExtendedTube() { return true; }
}
