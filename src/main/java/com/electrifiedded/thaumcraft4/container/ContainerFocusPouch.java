package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;

/** TC4 ContainerFocusPouch: 18 focus-only slots; the pouch held in the hand is locked while open. */
public class ContainerFocusPouch extends Container {
    private final World world;
    private final EntityPlayer player;
    private final ItemStack pouch;
    private final int blockSlot;
    public final InventoryBasic input = new InventoryBasic("container.focuspouch", false, ItemFocusPouch.SIZE) {
        @Override public int getInventoryStackLimit() { return 1; }
        @Override public boolean isItemValidForSlot(int i, ItemStack s) { return s.getItem() instanceof ItemFocusBasic; }
    };

    public ContainerFocusPouch(InventoryPlayer inv, World world) {
        this.world = world;
        this.player = inv.player;
        this.pouch = inv.getCurrentItem();
        this.blockSlot = inv.currentItem + 45;
        for (int a = 0; a < 18; a++) addSlotToContainer(new Slot(input, a, 37 + a % 6 * 18, 51 + a / 6 * 18) {
            @Override public boolean isItemValid(ItemStack s) { return s.getItem() instanceof ItemFocusBasic; }
            @Override public int getSlotStackLimit() { return 1; }
        });
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 151 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 209));
        if (!world.isRemote && pouch.getItem() instanceof ItemFocusPouch) {
            NonNullList<ItemStack> list = ItemFocusPouch.getInventory(pouch);
            for (int i = 0; i < list.size(); i++) input.setInventorySlotContents(i, list.get(i));
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        if (index == blockSlot) return ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;
        ItemStack in = slot.getStack(), copy = in.copy();
        if (!(in.getItem() instanceof ItemFocusBasic)) return ItemStack.EMPTY;
        if (index < 18 ? !mergeItemStack(in, 18, inventorySlots.size(), true) : !mergeItemStack(in, 0, 18, false)) return ItemStack.EMPTY;
        if (in.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
        return copy;
    }

    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType type, EntityPlayer p) {
        if (slotId == blockSlot) return ItemStack.EMPTY;
        if (type == ClickType.SWAP && dragType == p.inventory.currentItem) return ItemStack.EMPTY;
        return super.slotClick(slotId, dragType, type, p);
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return true; }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        if (world.isRemote) return;
        ItemStack held = p.inventory.getCurrentItem();
        NonNullList<ItemStack> list = NonNullList.withSize(ItemFocusPouch.SIZE, ItemStack.EMPTY);
        for (int i = 0; i < list.size(); i++) list.set(i, input.removeStackFromSlot(i));
        if (held.getItem() instanceof ItemFocusPouch) ItemFocusPouch.setInventory(held, list);
        else for (ItemStack s : list) if (!s.isEmpty()) p.dropItem(s, false);
        p.inventory.markDirty();
    }
}
