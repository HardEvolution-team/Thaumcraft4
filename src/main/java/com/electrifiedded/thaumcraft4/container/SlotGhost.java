package com.electrifiedded.thaumcraft4.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;

/** TC4 SlotGhost: filter slot, holds a copy (never takes the player's stack). */
public class SlotGhost extends Slot {
    int limit = 256;

    public SlotGhost(IInventory inv, int index, int x, int y, int limit) {
        super(inv, index, x, y);
        this.limit = limit;
    }

    public SlotGhost(IInventory inv, int index, int x, int y) {
        super(inv, index, x, y);
    }

    @Override public int getSlotStackLimit() { return limit; }
    @Override public boolean canTakeStack(EntityPlayer p) { return false; }
}
