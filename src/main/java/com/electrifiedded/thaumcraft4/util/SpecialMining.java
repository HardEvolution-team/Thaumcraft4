package com.electrifiedded.thaumcraft4.util;

import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** TC4 Utils.addSpecialMiningResult / findSpecialMiningResult: ore drops become native clusters when mined with an elemental pickaxe / primal crusher / dowsing focus / bore. */
public final class SpecialMining {
    private SpecialMining() {}

    private record Key(Item item, int meta) {}
    private static final Map<Key, ItemStack> RESULT = new HashMap<>();
    private static final Map<Key, Float> CHANCE = new HashMap<>();

    public static void add(ItemStack in, ItemStack out, float chance) {
        Key k = new Key(in.getItem(), in.getMetadata());
        RESULT.put(k, out);
        CHANCE.put(k, chance);
    }

    public static ItemStack find(ItemStack is, float chance, Random rand) {
        ItemStack dropped = is.copy();
        float r = rand.nextFloat();
        Key k = new Key(is.getItem(), is.getMetadata());
        if (RESULT.containsKey(k) && r <= chance * CHANCE.get(k)) {
            dropped = RESULT.get(k).copy();
            dropped.setCount(dropped.getCount() * is.getCount());
        }
        return dropped;
    }

    /** TC4 Config.initMisc + initModCompatibility (call in postInit, when all ore dictionary entries exist) */
    public static void init() {
        add(new ItemStack(Blocks.IRON_ORE), new ItemStack(ConfigItems.itemNugget, 1, 16), 1.0F);
        add(new ItemStack(Blocks.GOLD_ORE), new ItemStack(ConfigItems.itemNugget, 1, 31), 0.9F);
        if (ConfigBlocks.blockCustomOre != null) add(new ItemStack(ConfigBlocks.blockCustomOre, 1, 0), new ItemStack(ConfigItems.itemNugget, 1, 21), 0.9F);
        String[][] mods = {{"oreCopper", "17"}, {"oreTin", "18"}, {"oreSilver", "19"}, {"oreLead", "20"}};
        for (String[] m : mods)
            for (ItemStack is : OreDictionary.getOres(m[0])) {
                if (is.getMetadata() == OreDictionary.WILDCARD_VALUE) continue;
                add(is, new ItemStack(ConfigItems.itemNugget, 1, Integer.parseInt(m[1])), 1.0F);
            }
    }
}
