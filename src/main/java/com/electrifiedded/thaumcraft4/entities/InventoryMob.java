package com.electrifiedded.thaumcraft4.entities;

import com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;

/** TC4 InventoryMob (golem filter slots / trunk storage). {@link #inventory} keeps 1.7 nulls; IInventory side returns EMPTY. */
public class InventoryMob implements IInventory {
    public ItemStack[] inventory;
    public Entity ent;
    public boolean inventoryChanged;
    public int slotCount;
    public int stacklimit = 64;

    public InventoryMob(Entity entity, int slots) {
        slotCount = slots;
        inventory = new ItemStack[slotCount];
        ent = entity;
    }

    public InventoryMob(Entity entity, int slots, int lim) {
        this(entity, slots);
        stacklimit = lim;
    }

    public int getInventorySlotContainItem(Item i) {
        for (int j = 0; j < inventory.length; j++) if (inventory[j] != null && inventory[j].getItem() == i) return j;
        return -1;
    }

    public int storeItemStack(ItemStack s) {
        for (int i = 0; i < inventory.length; i++) {
            ItemStack c = inventory[i];
            if (c != null && c.getItem() == s.getItem() && c.isStackable() && c.getCount() < c.getMaxStackSize()
                    && c.getCount() < getInventoryStackLimit() && (!c.getHasSubtypes() || c.getMetadata() == s.getMetadata())
                    && ItemStack.areItemStackTagsEqual(c, s)) return i;
        }
        return -1;
    }

    public int getFirstEmptyStack() {
        for (int i = 0; i < inventory.length; i++) if (inventory[i] == null) return i;
        return -1;
    }

    public int storePartialItemStack(ItemStack s) {
        int j = s.getCount();
        int k = storeItemStack(s);
        if (k < 0) k = getFirstEmptyStack();
        if (k < 0) return j;
        if (inventory[k] == null) {
            inventory[k] = s.copy();
            inventory[k].setCount(0);
        }
        int l = Math.min(j, inventory[k].getMaxStackSize() - inventory[k].getCount());
        l = Math.min(l, getInventoryStackLimit() - inventory[k].getCount());
        if (l <= 0) {
            if (inventory[k].getCount() == 0) inventory[k] = null;
            return j;
        }
        inventory[k].grow(l);
        return j - l;
    }

    public boolean addItemStackToInventory(ItemStack s) {
        if (s.isItemDamaged()) {
            int j = getFirstEmptyStack();
            if (j < 0) return false;
            inventory[j] = s.copy();
            s.setCount(0);
            return true;
        }
        int i;
        do {
            i = s.getCount();
            s.setCount(storePartialItemStack(s));
        } while (s.getCount() > 0 && s.getCount() < i);
        return s.getCount() < i;
    }

    @Override
    public ItemStack decrStackSize(int i, int j) {
        if (inventory[i] == null) return ItemStack.EMPTY;
        if (inventory[i].getCount() <= j) {
            ItemStack r = inventory[i];
            inventory[i] = null;
            return r;
        }
        ItemStack r = inventory[i].splitStack(j);
        if (inventory[i].getCount() == 0) inventory[i] = null;
        return r;
    }

    @Override
    public ItemStack removeStackFromSlot(int i) {
        ItemStack r = InventoryUtils.e(inventory[i]);
        inventory[i] = null;
        return r;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        if (i >= 0 && i < inventory.length) inventory[i] = InventoryUtils.n(s);
    }

    public NBTTagList writeToNBT(NBTTagList list) {
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null) {
                NBTTagCompound c = new NBTTagCompound();
                c.setByte("Slot", (byte) i);
                inventory[i].writeToNBT(c);
                list.appendTag(c);
            }
        }
        return list;
    }

    public void readFromNBT(NBTTagList list) {
        inventory = new ItemStack[slotCount];
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound c = list.getCompoundTagAt(i);
            int j = c.getByte("Slot") & 255;
            ItemStack s = new ItemStack(c);
            if (!s.isEmpty() && j < inventory.length) inventory[j] = s;
        }
    }

    @Override public int getSizeInventory() { return inventory.length; }
    @Override public boolean isEmpty() { return !hasSomething(); }
    @Override public ItemStack getStackInSlot(int i) { return i >= 0 && i < inventory.length ? InventoryUtils.e(inventory[i]) : ItemStack.EMPTY; }
    @Override public int getInventoryStackLimit() { return stacklimit; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return !ent.isDead && p.getDistanceSq(ent) <= 64.0; }
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return true; }
    @Override public String getName() { return "Inventory"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }
    @Override public void markDirty() { inventoryChanged = true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { for (int i = 0; i < inventory.length; i++) inventory[i] = null; }

    @Override
    public void openInventory(EntityPlayer p) {
        if (ent instanceof EntityTravelingTrunk) ((EntityTravelingTrunk) ent).setOpen(true);
    }

    @Override
    public void closeInventory(EntityPlayer p) {
        if (ent instanceof EntityTravelingTrunk) ((EntityTravelingTrunk) ent).setOpen(false);
    }

    public void dropAllItems() {
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null) {
                ent.entityDropItem(inventory[i], 0.0F);
                inventory[i] = null;
            }
        }
    }

    public boolean hasSomething() {
        for (int a = 0; a < slotCount && a < inventory.length; a++) if (inventory[a] != null) return true;
        return false;
    }

    public boolean allEmpty() { return !hasSomething(); }

    public int getAmountNeeded(ItemStack s) {
        int amt = 0;
        for (int a = 0; a < slotCount; a++) if (inventory[a] != null && inventory[a].isItemEqual(s)) amt += inventory[a].getCount();
        return amt;
    }

    public int getAmountNeededSmart(ItemStack s, boolean fuzzy) {
        int amt = 0;
        for (int a = 0; a < slotCount; a++) {
            ItemStack c = inventory[a];
            if (c == null) continue;
            if (fuzzy) {
                if (c.isItemEqual(s) || InventoryUtils.containsOreMatch(c, s)) amt += c.getCount();
            } else if (c.isItemEqual(s) && ItemStack.areItemStackTagsEqual(c, s)) {
                amt += c.getCount();
            }
        }
        return amt;
    }

    public ArrayList<ItemStack> getItemsNeeded(boolean fuzzy) {
        ArrayList<ItemStack> needed = new ArrayList<>();
        for (int a = 0; a < slotCount; a++) {
            ItemStack c = inventory[a];
            if (c == null) continue;
            int[] ids = fuzzy ? OreDictionary.getOreIDs(c) : new int[0];
            if (ids.length > 0) {
                for (ItemStack ore : OreDictionary.getOres(OreDictionary.getOreName(ids[0]))) needed.add(ore.copy());
            } else {
                needed.add(c.copy());
            }
        }
        return needed;
    }
}
