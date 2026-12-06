package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

/** TC4 TileArcaneWorkbench/TileMagicWorkbench: slots 0-8 crafting grid, 9 result (not saved), 10 wand. */
public class TileArcaneWorkbench extends TileThaumcraft implements IInventory {
    public NonNullList<ItemStack> contents = NonNullList.withSize(11, ItemStack.EMPTY);
    public Container eventHandler;

    @Override public boolean isTicking() { return false; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        contents = NonNullList.withSize(11, ItemStack.EMPTY);
        NBTTagList inv = tag.getTagList("Inventory", 10);
        for (int i = 0; i < inv.tagCount(); i++) {
            NBTTagCompound t = inv.getCompoundTagAt(i);
            int slot = t.getByte("Slot") & 255;
            if (slot < contents.size() && slot != 9) contents.set(slot, new ItemStack(t));
        }
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        NBTTagList inv = new NBTTagList();
        for (int i = 0; i < contents.size(); i++) {
            if (i == 9 || contents.get(i).isEmpty()) continue;
            NBTTagCompound t = new NBTTagCompound();
            t.setByte("Slot", (byte) i);
            contents.get(i).writeToNBT(t);
            inv.appendTag(t);
        }
        tag.setTag("Inventory", inv);
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    private void changed() {
        sync();
        if (eventHandler != null) eventHandler.onCraftMatrixChanged(this);
    }

    @Override public int getSizeInventory() { return 11; }
    @Override public boolean isEmpty() { for (ItemStack s : contents) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getStackInSlot(int i) { return i >= 0 && i < 11 ? contents.get(i) : ItemStack.EMPTY; }

    @Override
    public ItemStack decrStackSize(int i, int n) {
        ItemStack r = ItemStackHelper.getAndSplit(contents, i, n);
        if (!r.isEmpty()) changed();
        return r;
    }

    @Override
    public ItemStack removeStackFromSlot(int i) {
        ItemStack r = ItemStackHelper.getAndRemove(contents, i);
        if (!r.isEmpty()) sync();
        return r;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        contents.set(i, s);
        changed();
    }

    /** TC4 setInventorySlotContentsSoftly: no events (result slot recalculation) */
    public void setSoftly(int i, ItemStack s) { contents.set(i, s); }

    @Override public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer p) {
        return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}

    @Override
    public boolean isItemValidForSlot(int i, ItemStack s) {
        if (i == 9) return false;
        if (i != 10 || s.isEmpty()) return true;
        return s.getItem() instanceof ItemWandCasting w && !w.isStaff(s);
    }

    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { contents.clear(); }
    @Override public String getName() { return "container.arcaneworkbench"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString("Arcane Workbench"); }

    @Override
    public boolean shouldRefresh(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.state.IBlockState oldState, net.minecraft.block.state.IBlockState newState) {
        return com.electrifiedded.thaumcraft4.blocks.BlockTable.tileChanges(oldState, newState);
    }
}
