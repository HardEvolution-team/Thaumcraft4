package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import net.minecraft.item.ItemStack;

/** TC4 ItemAmuletRunic: 0 runic (8), 1 emergency (7, refills the shield once a minute when it breaks). */
public class ItemAmuletRunic extends TC4Bauble {
    public ItemAmuletRunic() { super(new int[]{0, 1}, "runic_amulet", "runic_amulet_emergency"); }
    @Override public BaubleType getBaubleType(ItemStack s) { return BaubleType.AMULET; }
    @Override public int getRunicCharge(ItemStack s) { return s.getMetadata() == 0 ? 8 : 7; }
}
