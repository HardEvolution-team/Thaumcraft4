package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusExcavation;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneBore;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

/** TC4 ContainerArcaneBore: focus of Excavation + pickaxe. */
public class ContainerArcaneBore extends Container {
    private final TileArcaneBore bore;

    public ContainerArcaneBore(InventoryPlayer inv, TileArcaneBore te) {
        bore = te;
        addSlotToContainer(new Slot(te, 0, 26, 18) { @Override public boolean isItemValid(ItemStack s) { return s.getItem() instanceof ItemFocusExcavation; } });
        addSlotToContainer(new Slot(te, 1, 74, 18) { @Override public boolean isItemValid(ItemStack s) { return s.getItem() instanceof ItemPickaxe; } });
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 59 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 117));
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return bore.isUsableByPlayer(p); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack s = slot.getStack();
            ret = s.copy();
            if (index <= 1) { if (!mergeItemStack(s, 2, inventorySlots.size(), true)) return ItemStack.EMPTY; }
            else if (s.getItem() instanceof ItemFocusExcavation) { if (!mergeItemStack(s, 0, 1, false)) return ItemStack.EMPTY; }
            else if (s.getItem() instanceof ItemPickaxe) { if (!mergeItemStack(s, 1, 2, false)) return ItemStack.EMPTY; }
            else return ItemStack.EMPTY;
            if (s.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
            if (s.getCount() == ret.getCount()) return ItemStack.EMPTY;
        }
        return ret;
    }
}
