package com.electrifiedded.thaumcraft4.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * TC4 ContainerGhostSlots: clicks on {@link SlotGhost}s edit a filter copy (left = set/+1... as TC4: left places the
 * carried stack size, right places 1; empty hand: left -1, right +1; shift: left clears, right +16; middle clears).
 * All other slots behave like vanilla.
 */
public abstract class ContainerGhostSlots extends Container {
    @Override
    public ItemStack slotClick(int id, int button, ClickType type, EntityPlayer player) {
        Slot slot = id >= 0 && id < inventorySlots.size() ? inventorySlots.get(id) : null;
        if (!(slot instanceof SlotGhost)) return super.slotClick(id, button, type, player);
        ItemStack held = player.inventory.getItemStack();
        ItemStack cur = slot.getStack();
        int lim = slot.getSlotStackLimit();
        if (type == ClickType.QUICK_MOVE) {
            if (!cur.isEmpty()) {
                if (button == 0) slot.putStack(ItemStack.EMPTY);
                else cur.setCount(Math.min(lim, cur.getCount() + 16));
            }
        } else if (type == ClickType.CLONE) {
            slot.putStack(ItemStack.EMPTY);
        } else if (type == ClickType.PICKUP) {
            if (!held.isEmpty()) {
                if (!slot.isItemValid(held)) return ItemStack.EMPTY;
                int n = Math.min(lim, button == 0 ? held.getCount() : 1);
                if (!cur.isEmpty() && cur.isItemEqual(held) && ItemStack.areItemStackTagsEqual(cur, held)) {
                    cur.setCount(Math.min(lim, Math.min(held.getMaxStackSize(), cur.getCount() + n)));
                } else {
                    ItemStack c = held.copy();
                    c.setCount(n);
                    slot.putStack(c);
                }
            } else if (!cur.isEmpty()) {
                int n = cur.getCount() + (button == 0 ? -1 : 1);
                if (n <= 0) slot.putStack(ItemStack.EMPTY);
                else cur.setCount(Math.min(lim, n));
            }
        } else {
            return ItemStack.EMPTY;
        }
        slot.onSlotChanged();
        detectAndSendChanges();
        return ItemStack.EMPTY;
    }
}
