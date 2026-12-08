package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.items.ItemBathSalts;
import com.electrifiedded.thaumcraft4.tiles.TileSpa;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** TC4 ContainerSpa: one bath salts slot; {@code enchantItem(1)} toggles mix mode. */
public class ContainerSpa extends Container {
    private final TileSpa spa;

    public ContainerSpa(InventoryPlayer inv, TileSpa te) {
        spa = te;
        addSlotToContainer(new Slot(te, 0, 65, 31) { @Override public boolean isItemValid(ItemStack s) { return s.getItem() instanceof ItemBathSalts; } });
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 142));
    }

    @Override public boolean enchantItem(EntityPlayer p, int button) { if (button == 1) spa.toggleMix(); return false; }
    @Override public boolean canInteractWith(EntityPlayer p) { return spa.isUsableByPlayer(p); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack s = slot.getStack();
            ret = s.copy();
            if (index == 0) { if (!mergeItemStack(s, 1, inventorySlots.size(), true)) return ItemStack.EMPTY; }
            else if (!spa.isItemValidForSlot(0, s) || !mergeItemStack(s, 0, 1, false)) return ItemStack.EMPTY;
            if (s.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
        }
        return ret;
    }
}
