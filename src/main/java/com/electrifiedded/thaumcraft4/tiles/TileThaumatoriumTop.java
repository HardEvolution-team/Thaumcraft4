package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;

/** TC4 TileThaumatoriumTop (metal device 11): the upper half; forwards everything to the thaumatorium below, turns into a plain block 9 when it is gone. */
public class TileThaumatoriumTop extends TileThaumcraft implements IAspectContainer, IEssentiaTransport, ISidedInventory {
    public TileThaumatorium thaumatorium = null;

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        if (thaumatorium == null && !world.isRemote) {
            TileEntity t = world.getTileEntity(pos.down());
            if (t instanceof TileThaumatorium th) {
                thaumatorium = th;
                markDirty();
            } else world.setBlockState(pos, LegacyMetaBlock.state(ConfigBlocks.blockMetalDevice, 9), 3);
        } else if (thaumatorium == null && world.getTileEntity(pos.down()) instanceof TileThaumatorium th) thaumatorium = th;
    }

    @Override public int addToContainer(Aspect tt, int am) { return thaumatorium == null ? am : thaumatorium.addToContainer(tt, am); }
    @Override public boolean takeFromContainer(Aspect tt, int am) { return thaumatorium != null && thaumatorium.takeFromContainer(tt, am); }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tt, int am) { return thaumatorium != null && thaumatorium.doesContainerContainAmount(tt, am); }
    @Override public int containerContains(Aspect tt) { return thaumatorium == null ? 0 : thaumatorium.containerContains(tt); }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }
    @Override public boolean isConnectable(EnumFacing f) { return thaumatorium != null && thaumatorium.isConnectable(f); }
    @Override public boolean canInputFrom(EnumFacing f) { return thaumatorium != null && thaumatorium.canInputFrom(f); }
    @Override public boolean canOutputTo(EnumFacing f) { return false; }
    @Override public void setSuction(Aspect aspect, int amount) { if (thaumatorium != null) thaumatorium.setSuction(aspect, amount); }
    @Override public Aspect getSuctionType(EnumFacing loc) { return thaumatorium == null ? null : thaumatorium.getSuctionType(loc); }
    @Override public int getSuctionAmount(EnumFacing loc) { return thaumatorium == null ? 0 : thaumatorium.getSuctionAmount(loc); }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return null; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return 0; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing face) { return thaumatorium == null ? 0 : thaumatorium.takeEssentia(aspect, amount, face); }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing face) { return thaumatorium == null ? 0 : thaumatorium.addEssentia(aspect, amount, face); }
    @Override public int getMinimumSuction() { return 0; }
    @Override public boolean renderExtendedTube() { return false; }
    @Override public AspectList getAspects() { return thaumatorium == null ? null : thaumatorium.essentia; }
    @Override public void setAspects(AspectList aspects) { if (thaumatorium != null) thaumatorium.setAspects(aspects); }

    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return thaumatorium == null || thaumatorium.isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return thaumatorium == null ? ItemStack.EMPTY : thaumatorium.getStackInSlot(i); }
    @Override public ItemStack decrStackSize(int i, int n) { return thaumatorium == null ? ItemStack.EMPTY : thaumatorium.decrStackSize(i, n); }
    @Override public ItemStack removeStackFromSlot(int i) { return thaumatorium == null ? ItemStack.EMPTY : thaumatorium.removeStackFromSlot(i); }
    @Override public void setInventorySlotContents(int i, ItemStack s) { if (thaumatorium != null) thaumatorium.setInventorySlotContents(i, s); }
    @Override public String getName() { return "container.thaumatorium"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentTranslation(getName()); }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() {}
    @Override public int[] getSlotsForFace(EnumFacing f) { return new int[]{0}; }
    @Override public boolean canInsertItem(int i, ItemStack s, EnumFacing f) { return true; }
    @Override public boolean canExtractItem(int i, ItemStack s, EnumFacing f) { return true; }

    @Override public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) { return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, f); }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) new InvWrapper(this);
        return super.getCapability(cap, f);
    }
}
