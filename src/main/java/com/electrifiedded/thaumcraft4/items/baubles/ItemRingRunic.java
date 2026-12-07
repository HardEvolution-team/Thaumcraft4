package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;

/** TC4 ItemRingRunic: 0 lesser (1), 1 runic (5), 2 charged (4, faster recharge), 3 regen (4, regeneration when broken). */
public class ItemRingRunic extends TC4Bauble {
    public ItemRingRunic() { super(new int[]{0, 1, 2, 3}, "runic_ring_lesser", "runic_ring", "runic_ring_charged", "runic_ring_regen"); }
    @Override public EnumRarity getRarity(ItemStack s) { return s.getMetadata() == 0 ? EnumRarity.UNCOMMON : EnumRarity.RARE; }
    @Override public BaubleType getBaubleType(ItemStack s) { return BaubleType.RING; }
    @Override public int getRunicCharge(ItemStack s) { return s.getMetadata() == 0 ? 1 : (s.getMetadata() == 1 ? 5 : 4); }
}
