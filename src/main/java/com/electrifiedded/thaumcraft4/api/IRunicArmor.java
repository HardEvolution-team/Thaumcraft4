package com.electrifiedded.thaumcraft4.api;

import net.minecraft.item.ItemStack;

/** TC4 IRunicArmor: armor that can carry runic shielding (stage 10.3). */
public interface IRunicArmor {
    int getRunicCharge(ItemStack stack);
}
