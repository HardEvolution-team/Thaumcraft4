package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.items.ItemHandMirror;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** TC4 ContainerHandMirror: one slot; whatever lands in it is sent straight to the bound mirror. */
public class ContainerHandMirror extends Container {
    private final World world;
    private final EntityPlayer player;
    private final ItemStack mirror;
    public final IInventory input = new InventoryBasic("container.handmirror", false, 1) {
        @Override public void markDirty() { super.markDirty(); onCraftMatrixChanged(this); }
    };

    public ContainerHandMirror(InventoryPlayer inv, World world) {
        this.world = world;
        this.player = inv.player;
        this.mirror = inv.getCurrentItem();
        addSlotToContainer(new Slot(input, 0, 80, 24));
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 142));
    }

    @Override
    public void onCraftMatrixChanged(IInventory inv) {
        ItemStack in = input.getStackInSlot(0);
        if (in.isEmpty()) return;
        if (ItemStack.areItemStacksEqual(in, mirror)) { player.closeScreen(); return; }
        if (!world.isRemote && ItemHandMirror.transport(mirror, in, player, world)) {
            input.setInventorySlotContents(0, ItemStack.EMPTY);
            for (IContainerListener l : listeners) l.sendSlotContents(this, 0, ItemStack.EMPTY);
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack() || slot.getStack().getItem() instanceof ItemHandMirror) return ItemStack.EMPTY;
        ItemStack in = slot.getStack(), copy = in.copy();
        if (index == 0 ? !mergeItemStack(in, 1, inventorySlots.size(), true) : !mergeItemStack(in, 0, 1, false)) return ItemStack.EMPTY;
        if (in.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
        return copy;
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return true; }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        if (!world.isRemote) {
            ItemStack s = input.removeStackFromSlot(0);
            if (!s.isEmpty()) p.dropItem(s, false);
        }
    }
}
