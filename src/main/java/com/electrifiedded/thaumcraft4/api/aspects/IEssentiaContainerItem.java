package com.electrifiedded.thaumcraft4.api.aspects;

import net.minecraft.item.ItemStack;

/** Item that carries essentia in its NBT (phials, crystals, jars as items). */
public interface IEssentiaContainerItem {
    AspectList getAspects(ItemStack stack);

    void setAspects(ItemStack stack, AspectList aspects);
}
