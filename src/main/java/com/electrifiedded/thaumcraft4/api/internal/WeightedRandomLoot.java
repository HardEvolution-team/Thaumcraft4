package com.electrifiedded.thaumcraft4.api.internal;

import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;

import java.util.ArrayList;

/** TC4 api.internal.WeightedRandomLoot: loot bag / urn / crate tables (0 common, 1 uncommon, 2 rare). */
public class WeightedRandomLoot extends WeightedRandom.Item {
    public final ItemStack item;
    public static final ArrayList<WeightedRandomLoot> lootBagCommon = new ArrayList<>();
    public static final ArrayList<WeightedRandomLoot> lootBagUncommon = new ArrayList<>();
    public static final ArrayList<WeightedRandomLoot> lootBagRare = new ArrayList<>();

    public WeightedRandomLoot(ItemStack stack, int weight) {
        super(weight);
        this.item = stack;
    }
}
