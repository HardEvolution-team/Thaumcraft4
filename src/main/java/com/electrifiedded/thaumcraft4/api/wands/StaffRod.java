package com.electrifiedded.thaumcraft4.api.wands;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 StaffRod: tag gets "_staff", texture stays the wand rod's. */
public class StaffRod extends WandRod {
    boolean runes = false;

    public StaffRod(String tag, int capacity, ItemStack item, int craftCost, IWandRodOnUpdate onUpdate, ResourceLocation texture) {
        super(tag + "_staff", capacity, item, craftCost, onUpdate,
                texture != null ? texture : new ResourceLocation("thaumcraft4", "textures/models/wand_rod_" + tag + ".png"));
    }

    public StaffRod(String tag, int capacity, ItemStack item, int craftCost) { this(tag, capacity, item, craftCost, null, null); }
    public StaffRod(String tag, int capacity, ItemStack item, int craftCost, IWandRodOnUpdate onUpdate) { this(tag, capacity, item, craftCost, onUpdate, null); }
    public StaffRod(String tag, int capacity, ItemStack item, int craftCost, ResourceLocation texture) { this(tag, capacity, item, craftCost, null, texture); }

    public boolean hasRunes() { return runes; }
    public void setRunes(boolean hasRunes) { this.runes = hasRunes; }
}
