package com.electrifiedded.thaumcraft4.container;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidUtil;

/** TC4 SlotGhostFluid: liquid golem filter, accepts filled fluid containers only. */
public class SlotGhostFluid extends SlotGhost {
    public SlotGhostFluid(IInventory inv, int index, int x, int y) {
        super(inv, index, x, y);
    }

    @Override public int getSlotStackLimit() { return 1; }
    @Override public boolean isItemValid(ItemStack s) { return FluidUtil.getFluidContained(s) != null; }
}
