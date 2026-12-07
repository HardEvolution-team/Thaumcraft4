package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import net.minecraft.item.ItemStack;

/** TC4 ItemGirdleRunic: 0 runic (10), 1 kinetic (9, explodes when the shield breaks). */
public class ItemGirdleRunic extends TC4Bauble {
    public ItemGirdleRunic() { super(new int[]{0, 1}, "runic_girdle", "runic_girdle_kinetic"); }
    @Override public BaubleType getBaubleType(ItemStack s) { return BaubleType.BELT; }
    @Override public int getRunicCharge(ItemStack s) { return s.getMetadata() == 0 ? 10 : 9; }
}
