package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;

/** TC4 TilePedestal: one item (stack limit 1) displayed above the block; hoppers/pipes may insert into an empty one and take it out. */
public class TilePedestal extends TileThaumcraft implements IInventory {
    private ItemStack stack = ItemStack.EMPTY;
    private String customName;
    private final InvWrapper handler = new InvWrapper(this);

    @Override public boolean isTicking() { return false; }

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos, pos.add(1, 2, 1)); }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        stack = ItemStack.EMPTY;
        net.minecraft.nbt.NBTTagList l = tag.getTagList("Items", 10);
        for (int i = 0; i < l.tagCount(); i++) {
            NBTTagCompound t = l.getCompoundTagAt(i);
            if (t.getByte("Slot") == 0) stack = new ItemStack(t);
        }
        if (tag.hasKey("CustomName")) customName = tag.getString("CustomName");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        net.minecraft.nbt.NBTTagList l = new net.minecraft.nbt.NBTTagList();
        if (!stack.isEmpty()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setByte("Slot", (byte) 0);
            stack.writeToNBT(t);
            l.appendTag(t);
        }
        tag.setTag("Items", l);
        if (customName != null && !customName.isEmpty()) tag.setString("CustomName", customName);
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    /** TC4 InventoryUtils.dropItems: spill the item at the pedestal */
    public void dropContents() {
        if (stack.isEmpty() || world.isRemote) return;
        InventoryHelper.spawnItemStack(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack);
        stack = ItemStack.EMPTY;
        sync();
    }

    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return stack.isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return i == 0 ? stack : ItemStack.EMPTY; }

    @Override
    public ItemStack decrStackSize(int i, int n) {
        if (i != 0 || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack r = stack.splitStack(n);
        if (stack.isEmpty()) stack = ItemStack.EMPTY;
        sync();
        return r;
    }

    @Override
    public ItemStack removeStackFromSlot(int i) {
        ItemStack r = stack;
        stack = ItemStack.EMPTY;
        return r;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        stack = s;
        if (s.getCount() > getInventoryStackLimit()) s.setCount(getInventoryStackLimit());
        sync();
    }

    /** TC4 setInventorySlotContentsFromInfusion: the infusion result may exceed the stack limit */
    public void setFromInfusion(ItemStack s) {
        stack = s;
        sync();
    }

    @Override public int getInventoryStackLimit() { return 1; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer p) {
        return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { stack = ItemStack.EMPTY; }
    @Override public String getName() { return customName != null && !customName.isEmpty() ? customName : "container.pedestal"; }
    @Override public boolean hasCustomName() { return customName != null && !customName.isEmpty(); }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }
    public void setGuiDisplayName(String n) { customName = n; }

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, f);
    }

    @SuppressWarnings("unchecked")
    @Nullable @Override
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? (T) handler : super.getCapability(cap, f);
    }

    /** TC4 block events 11 (item ejected by an unstable infusion) and 12 (infusion finished): sparkles */
    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id == 11 || id == 12) {
            if (world.isRemote) MsgBlockSparkle.clientSparkle(world, pos.up(), id == 11 ? 12583104 : -9999);
            return true;
        }
        return super.receiveClientEvent(id, param);
    }
}
