package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import javax.annotation.Nullable;

/**
 * TC4 TileDeconstructionTable (blockTable meta 14): breaks one item every 40 ticks; with a chance of (primal vis / 80)
 * it leaves a primal aspect floating over the table, which the player clicks in the GUI to add to their aspect pool.
 */
public class TileDeconstructionTable extends TileThaumcraft implements ISidedInventory {
    private static final int[] SIDES = {0};
    public Aspect aspect;
    public int breaktime;
    private NonNullList<ItemStack> stacks = NonNullList.withSize(1, ItemStack.EMPTY);
    private String customName;

    @Override public boolean isTicking() { return true; }

    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return stacks.get(0).isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return stacks.get(i); }

    @Override
    public ItemStack decrStackSize(int i, int n) {
        ItemStack r = ItemStackHelper.getAndSplit(stacks, i, n);
        if (!r.isEmpty()) markDirty();
        return r;
    }

    @Override public ItemStack removeStackFromSlot(int i) { return ItemStackHelper.getAndRemove(stacks, i); }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        stacks.set(i, s);
        if (s.getCount() > getInventoryStackLimit()) s.setCount(getInventoryStackLimit());
        markDirty();
    }

    @Override public String getName() { return hasCustomName() ? customName : "container.decontable"; }
    @Override public boolean hasCustomName() { return customName != null && !customName.isEmpty(); }
    @Override public ITextComponent getDisplayName() { return hasCustomName() ? new TextComponentString(customName) : new TextComponentTranslation(getName()); }
    public void setGuiDisplayName(String n) { customName = n; }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { stacks.clear(); }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack s) {
        AspectList al = AspectGenerator.getAspects(s);
        return al != null && al.size() > 0;
    }

    @Override public int[] getSlotsForFace(EnumFacing f) { return f != EnumFacing.UP ? SIDES : new int[0]; }
    @Override public boolean canInsertItem(int i, ItemStack s, EnumFacing f) { return f != EnumFacing.UP && isItemValidForSlot(i, s); }
    @Override public boolean canExtractItem(int i, ItemStack s, EnumFacing f) { return true; }

    private final SidedInvWrapper handler = new SidedInvWrapper(this, EnumFacing.NORTH);

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) {
        return (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && f != EnumFacing.UP) || super.hasCapability(cap, f);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && f != EnumFacing.UP) return (T) handler;
        return super.getCapability(cap, f);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        aspect = tag.hasKey("Aspect") ? Aspect.getAspect(tag.getString("Aspect")) : null;
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        if (aspect != null) tag.setString("Aspect", aspect.getTag());
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stacks = NonNullList.withSize(1, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, stacks);
        if (tag.hasKey("CustomName")) customName = tag.getString("CustomName");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        ItemStackHelper.saveAllItems(tag, stacks);
        if (hasCustomName()) tag.setString("CustomName", customName);
        return tag;
    }

    @Override
    public void updateEntity() {
        if (world == null || world.isRemote) return;
        boolean dirty = false;
        if (breaktime == 0 && canBreak()) {
            breaktime = 40;
            dirty = true;
        }
        if (breaktime > 0 && canBreak()) {
            breaktime--;
            if (breaktime == 0) {
                breakItem();
                dirty = true;
            }
        } else {
            breaktime = 0;
        }
        if (dirty) {
            IBlockState st = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, st, st, 3);
            markDirty();
        }
    }

    private boolean canBreak() {
        if (stacks.get(0).isEmpty() || aspect != null) return false;
        AspectList al = AspectGenerator.getAspects(stacks.get(0));
        return al != null && al.size() != 0;
    }

    public void breakItem() {
        if (!canBreak()) return;
        AspectList primals = AspectMath.reduceToPrimals(AspectGenerator.getAspects(stacks.get(0)).copy());
        Aspect[] found = primals.getAspects();
        if (found.length > 0 && world.rand.nextInt(80) < primals.visSize()) aspect = found[world.rand.nextInt(found.length)];
        stacks.get(0).shrink(1);
        if (stacks.get(0).getCount() <= 0) stacks.set(0, ItemStack.EMPTY);
    }

    @SuppressWarnings("unused")
    public int getBreakTimeScaled(int n) { return breaktime * n / 40; }
}
