package com.electrifiedded.thaumcraft4.entities;

import com.electrifiedded.thaumcraft4.entities.monster.EntityPech;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;

/** TC4 InventoryPech: slot 0 = offering, 1-4 = what the pech gives back. */
public class InventoryPech extends InventoryBasic {
    private final EntityPech pech;
    private final Container handler;

    public InventoryPech(EntityPech pech, Container handler) {
        super("entity.Pech.name", false, 5);
        this.pech = pech;
        this.handler = handler;
    }

    @Override public boolean isUsableByPlayer(EntityPlayer p) { return pech.isTamed(); }
    @Override public boolean isItemValidForSlot(int slot, ItemStack s) { return slot == 0; }

    @Override
    public void markDirty() {
        super.markDirty();
        handler.onCraftMatrixChanged(this);
    }
}
