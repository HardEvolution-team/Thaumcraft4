package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** TC4 ContainerFocalManipulator: one focus slot; {@code enchantItem(upgradeId)} starts the upgrade. */
public class ContainerFocalManipulator extends Container {
    private final TileFocalManipulator table;

    public ContainerFocalManipulator(InventoryPlayer inv, TileFocalManipulator te) {
        table = te;
        addSlotToContainer(new Slot(te, 0, 88, 60) {
            @Override public boolean isItemValid(ItemStack s) { return s.getItem() instanceof ItemFocusBasic; }
            @Override public int getSlotStackLimit() { return 1; }
        });
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 16 + j * 18, 151 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 16 + i * 18, 209));
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int button) {
        if (button >= 0 && !table.startCraft(button, p))
            com.electrifiedded.thaumcraft4.util.TC4Sounds.at(table.getWorld(), table.getPos().getX() + 0.5, table.getPos().getY() + 0.5, table.getPos().getZ() + 0.5, "craftfail", 0.33F, 1.0F);
        return false;
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return table.isUsableByPlayer(p); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack s = slot.getStack();
            ret = s.copy();
            if (index != 0) {
                if (s.getItem() instanceof ItemFocusBasic) { if (!mergeItemStack(s, 0, 1, false)) return ItemStack.EMPTY; }
                else if (index < 28) { if (!mergeItemStack(s, 28, 37, false)) return ItemStack.EMPTY; }
                else if (!mergeItemStack(s, 1, 28, false)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(s, 1, 37, true)) return ItemStack.EMPTY;
            if (s.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
            if (s.getCount() == ret.getCount()) return ItemStack.EMPTY;
            slot.onTake(p, s);
        }
        return ret;
    }
}
