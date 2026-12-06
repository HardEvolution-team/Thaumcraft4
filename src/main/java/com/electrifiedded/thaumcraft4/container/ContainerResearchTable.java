package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.tiles.TileResearchTable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** TC4 ContainerResearchTable: tools + notes slots, player inventory below the 255x255 GUI; button 5 = duplicate. */
public class ContainerResearchTable extends Container {
    public final TileResearchTable tileEntity;

    public ContainerResearchTable(InventoryPlayer inv, TileResearchTable te) {
        this.tileEntity = te;
        addSlotToContainer(new Slot(te, 0, 14, 10) {
            @Override public boolean isItemValid(ItemStack s) { return te.isItemValidForSlot(0, s); }
        });
        addSlotToContainer(new Slot(te, 1, 70, 10) {
            @Override public boolean isItemValid(ItemStack s) { return te.isItemValidForSlot(1, s); }
        });
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 48 + j * 18, 175 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 48 + i * 18, 233));
    }

    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        if (button == 1) return true;
        if (button == 5) {
            tileEntity.duplicate(player);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack in = slot.getStack();
            stack = in.copy();
            if (index < 2) {
                if (!mergeItemStack(in, 2, inventorySlots.size(), true)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(in, 0, 2, false)) return ItemStack.EMPTY;
            if (in.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return stack;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) { return tileEntity.isUsableByPlayer(player); }
}
