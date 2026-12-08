package com.electrifiedded.thaumcraft4.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.oredict.OreDictionary;

/**
 * TC4 lib.utils.InventoryUtils. Keeps the 1.7 convention of the golem code: "no stack" is {@code null}
 * (never ItemStack.EMPTY) on the TC4 side; {@link #slot}/{@link #setSlot} convert at the IInventory boundary.
 * Sides are 1.7 ints (0..5, -1 = none), same order as EnumFacing indices.
 */
public final class InventoryUtils {
    private InventoryUtils() {}

    public static ItemStack n(ItemStack s) { return s == null || s.isEmpty() ? null : s; }
    public static ItemStack e(ItemStack s) { return s == null ? ItemStack.EMPTY : s; }
    public static ItemStack slot(IInventory inv, int i) { return n(inv.getStackInSlot(i)); }
    public static void setSlot(IInventory inv, int i, ItemStack s) { inv.setInventorySlotContents(i, e(s)); }
    public static boolean stacksEqual(ItemStack a, ItemStack b) { return ItemStack.areItemStacksEqual(e(a), e(b)); }
    public static int size(ItemStack s) { return s == null ? 0 : s.getCount(); }

    private static EnumFacing face(int side) { return EnumFacing.byIndex(side); }

    private static int[] slots(IInventory inv, int side) {
        if (inv instanceof ISidedInventory && side > -1) return ((ISidedInventory) inv).getSlotsForFace(face(side));
        int[] a = new int[inv.getSizeInventory()];
        for (int i = 0; i < a.length; i++) a[i] = i;
        return a;
    }

    public static ItemStack placeItemStackIntoInventory(ItemStack stack, IInventory inventory, int side, boolean doit) {
        if (stack == null) return null;
        ItemStack r = insertStack(inventory, stack.copy(), side, doit);
        if (r != null && r.getCount() != 0) return r.copy();
        if (doit) inventory.markDirty();
        return null;
    }

    public static ItemStack insertStack(IInventory inventory, ItemStack stack1, int side, boolean doit) {
        if (inventory instanceof ISidedInventory && side > -1) {
            int[] aint = slots(inventory, side);
            for (int j = 0; j < aint.length && stack1 != null && stack1.getCount() > 0; j++) {
                ItemStack s = slot(inventory, aint[j]);
                if (s != null && s.isItemEqual(stack1)) stack1 = attemptInsertion(inventory, stack1, aint[j], side, doit);
            }
            for (int j = 0; j < aint.length && stack1 != null && stack1.getCount() > 0; j++)
                stack1 = attemptInsertion(inventory, stack1, aint[j], side, doit);
        } else {
            int k = inventory.getSizeInventory();
            for (int l = 0; l < k && stack1 != null && stack1.getCount() > 0; l++) {
                ItemStack s = slot(inventory, l);
                if (s != null && s.isItemEqual(stack1)) stack1 = attemptInsertion(inventory, stack1, l, side, doit);
            }
            if (stack1 != null && stack1.getCount() > 0) {
                TileEntityChest dc = inventory instanceof TileEntity ? getDoubleChest((TileEntity) inventory) : null;
                if (dc != null) for (int l = 0; l < dc.getSizeInventory() && stack1 != null && stack1.getCount() > 0; l++) {
                    ItemStack s = slot(dc, l);
                    if (s != null && s.isItemEqual(stack1)) stack1 = attemptInsertion(dc, stack1, l, side, doit);
                }
                for (int l = 0; l < k && stack1 != null && stack1.getCount() > 0; l++)
                    stack1 = attemptInsertion(inventory, stack1, l, side, doit);
                if (dc != null) for (int l = 0; l < dc.getSizeInventory() && stack1 != null && stack1.getCount() > 0; l++)
                    stack1 = attemptInsertion(dc, stack1, l, side, doit);
            }
        }
        return stack1 != null && stack1.getCount() == 0 ? null : stack1;
    }

    private static ItemStack attemptInsertion(IInventory inventory, ItemStack stack, int slot, int side, boolean doit) {
        ItemStack slotStack = slot(inventory, slot);
        if (canInsertItemToInventory(inventory, stack, slot, side)) {
            boolean flag = false;
            int lim = Math.min(inventory.getInventoryStackLimit(), stack.getMaxStackSize());
            if (slotStack == null) {
                if (lim < stack.getCount()) {
                    ItemStack in = stack.splitStack(lim);
                    if (doit) setSlot(inventory, slot, in);
                } else {
                    if (doit) setSlot(inventory, slot, stack);
                    stack = null;
                }
                flag = true;
            } else if (areItemStacksEqualStrict(slotStack, stack)) {
                int k = Math.min(inventory.getInventoryStackLimit() - slotStack.getCount(), stack.getMaxStackSize() - slotStack.getCount());
                int l = Math.max(0, Math.min(stack.getCount(), k));
                stack.shrink(l);
                if (doit) slotStack.grow(l);
                flag = l > 0;
            }
            if (flag && doit) {
                if (inventory instanceof TileEntityHopper) ((TileEntityHopper) inventory).setTransferCooldown(8);
                inventory.markDirty();
            }
        }
        return stack;
    }

    public static ItemStack getFirstItemInInventory(IInventory inventory, int size, int side, boolean doit) {
        ItemStack stack1 = null;
        for (int s : slots(inventory, side)) {
            ItemStack in = slot(inventory, s);
            if (stack1 == null && in != null) {
                stack1 = in.copy();
                stack1.setCount(size);
            }
            if (stack1 != null) stack1 = attemptExtraction(inventory, stack1, s, side, false, false, false, doit);
            if (stack1 != null) break;
        }
        if (stack1 != null && stack1.getCount() != 0) return stack1.copy();
        if (doit) inventory.markDirty();
        return null;
    }

    public static boolean inventoryContains(IInventory inventory, ItemStack stack, int side, boolean useOre, boolean ignoreDamage, boolean ignoreNBT) {
        return extractStack(inventory, stack, side, useOre, ignoreDamage, ignoreNBT, false) != null;
    }

    public static ItemStack extractStack(IInventory inventory, ItemStack stack1, int side, boolean useOre, boolean ignoreDamage, boolean ignoreNBT, boolean doit) {
        ItemStack outStack = null;
        for (int s : slots(inventory, side)) {
            if (stack1 == null || stack1.getCount() <= 0 || outStack != null) break;
            outStack = attemptExtraction(inventory, stack1, s, side, useOre, ignoreDamage, ignoreNBT, doit);
        }
        return outStack != null && outStack.getCount() != 0 ? outStack.copy() : null;
    }

    public static ItemStack attemptExtraction(IInventory inventory, ItemStack stack, int slot, int side, boolean useOre, boolean ignoreDamage, boolean ignoreNBT, boolean doit) {
        ItemStack slotStack = slot(inventory, slot);
        if (!canExtractItemFromInventory(inventory, slotStack, slot, side)) return null;
        if (!areItemStacksEqual(slotStack, stack, useOre, ignoreDamage, ignoreNBT)) return null;
        ItemStack outStack = slotStack.copy();
        outStack.setCount(stack.getCount());
        int k = stack.getCount() - slotStack.getCount();
        if (k >= 0) {
            outStack.shrink(k);
            if (doit) setSlot(inventory, slot, null);
        } else if (doit) {
            slotStack.shrink(outStack.getCount());
            setSlot(inventory, slot, slotStack);
        }
        if (doit) inventory.markDirty();
        return outStack;
    }

    public static boolean canInsertItemToInventory(IInventory inventory, ItemStack stack1, int slot, int side) {
        return stack1 != null && inventory.isItemValidForSlot(slot, stack1)
                && (!(inventory instanceof ISidedInventory) || side < 0 || ((ISidedInventory) inventory).canInsertItem(slot, stack1, face(side)));
    }

    public static boolean canExtractItemFromInventory(IInventory inventory, ItemStack stack1, int slot, int side) {
        return stack1 != null && (!(inventory instanceof ISidedInventory) || side < 0 || ((ISidedInventory) inventory).canExtractItem(slot, stack1, face(side)));
    }

    public static boolean areItemStacksEqualStrict(ItemStack a, ItemStack b) {
        return areItemStacksEqual(a, b, false, false, false);
    }

    public static boolean containsOreMatch(ItemStack a, ItemStack b) {
        for (int id : OreDictionary.getOreIDs(a))
            for (ItemStack ore : OreDictionary.getOres(OreDictionary.getOreName(id)))
                if (OreDictionary.itemMatches(ore, b, false)) return true;
        return false;
    }

    public static boolean areItemStacksEqual(ItemStack stack0, ItemStack stack1, boolean useOre, boolean ignoreDamage, boolean ignoreNBT) {
        stack0 = n(stack0);
        stack1 = n(stack1);
        if (stack0 == null || stack1 == null) return stack0 == stack1;
        if (useOre && containsOreMatch(stack0, stack1)) return true;
        boolean t1 = ignoreNBT || ItemStack.areItemStackTagsEqual(stack0, stack1);
        boolean t2 = stack0.getItemDamage() != stack1.getItemDamage();
        if (ignoreDamage && stack0.isItemStackDamageable() && stack1.isItemStackDamageable()) t2 = false;
        if (t2 && ignoreDamage && (stack0.getItemDamage() == OreDictionary.WILDCARD_VALUE || stack1.getItemDamage() == OreDictionary.WILDCARD_VALUE)) t2 = false;
        return stack0.getItem() == stack1.getItem() && !t2 && t1;
    }

    public static void dropItemsAtEntity(IInventory inventory, Entity entity) {
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack item = slot(inventory, i);
            if (item != null) {
                entity.world.spawnEntity(new EntityItem(entity.world, entity.posX, entity.posY + entity.getEyeHeight() / 2.0F, entity.posZ, item.copy()));
                setSlot(inventory, i, null);
            }
        }
    }

    public static TileEntityChest getDoubleChest(TileEntity tile) {
        if (tile instanceof TileEntityChest) {
            TileEntityChest c = (TileEntityChest) tile;
            c.checkForAdjacentChests();
            if (c.adjacentChestXNeg != null) return c.adjacentChestXNeg;
            if (c.adjacentChestXPos != null) return c.adjacentChestXPos;
            if (c.adjacentChestZNeg != null) return c.adjacentChestZNeg;
            if (c.adjacentChestZPos != null) return c.adjacentChestZPos;
        }
        return null;
    }
}
