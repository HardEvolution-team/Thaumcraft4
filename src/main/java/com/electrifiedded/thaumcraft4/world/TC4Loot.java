package com.electrifiedded.thaumcraft4.world;

import com.electrifiedded.archaiclib.legacy.world.LegacyChestGenHooks;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.WeightedRandom;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 Config.initLoot + Utils.generateLoot/genGear: loot bag, urn and crate tables, and TC4 items in vanilla chests.
 * Items of later stages are looked up by their TC4 registry name and skipped while they do not exist yet (re-run on
 * every postInit, so each stage's items join the tables as soon as they are ported).
 */
public final class TC4Loot {
    private TC4Loot() {}

    private static Item tc(String name) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(Reference.MOD_ID, name.toLowerCase(java.util.Locale.ROOT)));
    }

    private static ItemStack tc(String name, int count, int meta) {
        Item i = tc(name);
        return i == null ? ItemStack.EMPTY : new ItemStack(i, count, meta);
    }

    /** TC4 Config.initLoot (postInit). Vis amulets get random vis once 10.4 ports ItemAmuletVis. */
    public static void init() {
        ThaumcraftApi.addLootBagItem(tc("ItemResource", 1, 18), 2500, 0);
        ThaumcraftApi.addLootBagItem(tc("ItemResource", 2, 18), 2250, 1);
        ThaumcraftApi.addLootBagItem(tc("ItemResource", 3, 18), 2000, 2);
        ThaumcraftApi.addLootBagItem(tc("ItemEldritchObject", 1, 3), 1, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.NETHER_STAR), 1, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.DIAMOND), 10, 0);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.DIAMOND), 50, 1, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.EMERALD), 15, 0);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.EMERALD), 75, 1, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.GOLD_INGOT), 100, 0, 1, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.ENDER_PEARL), 100, 0, 1, 2);
        ThaumcraftApi.addLootBagItem(tc("ItemResource", 1, 9), 25, 0, 1, 2);
        for (int a = 0; a <= 2; a++) ThaumcraftApi.addLootBagItem(tc("ItemBaubleBlanks", 1, a), 10, 0);
        for (int a = 3; a <= 8; a++) {
            ThaumcraftApi.addLootBagItem(tc("ItemBaubleBlanks", 1, a), 5, 1);
            ThaumcraftApi.addLootBagItem(tc("ItemBaubleBlanks", 1, a), 7, 2);
        }
        ItemStack amulet = tc("ItemAmuletVis", 1, 0);
        ThaumcraftApi.addLootBagItem(amulet, 6, 1, 2);
        ThaumcraftApi.addLootBagItem(tc("ItemRingRunic", 1, 0), 5, 1, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.EXPERIENCE_BOTTLE), 5, 0);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.EXPERIENCE_BOTTLE), 10, 1);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.EXPERIENCE_BOTTLE), 20, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.GOLDEN_APPLE, 1, 1), 1, 0);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.GOLDEN_APPLE, 1, 1), 2, 1);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.GOLDEN_APPLE, 1, 1), 3, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.GOLDEN_APPLE, 1, 0), 3, 0);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.GOLDEN_APPLE, 1, 0), 6, 1);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.GOLDEN_APPLE, 1, 0), 9, 2);
        ThaumcraftApi.addLootBagItem(new ItemStack(Items.BOOK), 10, 0, 1, 2);
        // TC4: every drinkable/splash potion damage with effects; weight 1 normal, 2 strong (II), 3 extended
        for (PotionType pt : ForgeRegistries.POTION_TYPES.getValuesCollection()) {
            if (pt.getEffects().isEmpty() || !"minecraft".equals(pt.getRegistryName().getNamespace())) continue;
            String n = pt.getRegistryName().getPath();
            int w = n.startsWith("long_") ? 3 : n.startsWith("strong_") ? 2 : 1;
            ThaumcraftApi.addLootBagItem(PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), pt), w, 0, 1, 2);
            ThaumcraftApi.addLootBagItem(PotionUtils.addPotionToItemStack(new ItemStack(Items.SPLASH_POTION), pt), w, 0, 1, 2);
        }

        String[] all = {"dungeonChest", "pyramidJungleChest", "pyramidDesertyChest", "mineshaftCorridor", "strongholdCorridor",
                "strongholdCrossing", "strongholdLibrary"};
        ItemStack[] common = {tc("ItemLootBag", 1, 0), tc("ItemResource", 1, 2), tc("ItemResource", 1, 6)};
        ItemStack[] uncommon = {tc("ItemLootBag", 1, 1), tc("ItemBaubleBlanks", 1, 0), tc("ItemBaubleBlanks", 1, 1),
                tc("ItemBaubleBlanks", 1, 2), tc("ItemResource", 1, 9)};
        List<ItemStack> rare = new ArrayList<>(List.of(tc("ItemLootBag", 1, 2), tc("ItemThaumonomicon", 1, 0),
                tc("ItemSwordThaumium", 1, 0), tc("ItemPickThaumium", 1, 0), tc("ItemAxeThaumium", 1, 0),
                tc("ItemHoeThaumium", 1, 0), tc("ItemRingRunic", 1, 0), amulet));
        for (int a = 3; a <= 8; a++) rare.add(tc("ItemBaubleBlanks", 1, a));
        for (String c : all) {
            boolean small = c.startsWith("mineshaft") || c.startsWith("stronghold");
            for (ItemStack is : common) if (!is.isEmpty()) LegacyChestGenHooks.addItem(c, is, 1, 3, small ? 4 : 5);
            for (ItemStack is : uncommon) if (!is.isEmpty()) LegacyChestGenHooks.addItem(c, is, 1, 2, small ? 3 : 4);
            for (ItemStack is : rare) if (!is.isEmpty()) LegacyChestGenHooks.addItem(c, is, 1, 1, 1);
        }
        ItemStack fragment = tc("ItemResource", 1, 9);
        if (!fragment.isEmpty()) LegacyChestGenHooks.addItem("strongholdLibrary", fragment, 3, 6, 20);
        ItemStack thaumium = tc("ItemResource", 1, 2);
        if (!thaumium.isEmpty()) LegacyChestGenHooks.addItem("villageBlacksmith", thaumium, 1, 3, 10);
    }

    /** TC4 Utils.generateLoot. */
    public static ItemStack generateLoot(int rarity, Random rand) {
        ItemStack is;
        if (rarity > 0 && rand.nextFloat() < 0.025F * rarity) {
            is = genGear(rarity, rand);
            if (is.isEmpty()) is = generateLoot(rarity, rand);
        } else {
            List<WeightedRandomLoot> l = rarity == 1 ? WeightedRandomLoot.lootBagUncommon
                    : rarity == 2 ? WeightedRandomLoot.lootBagRare : WeightedRandomLoot.lootBagCommon;
            if (l.isEmpty()) return ItemStack.EMPTY;
            is = WeightedRandom.getRandomItem(rand, l).item;
        }
        is = is.copy();
        if (is.getItem() == Items.BOOK) is = EnchantmentHelper.addRandomEnchantment(rand, is, (int) (5.0F + rarity * 0.75F * rand.nextInt(18)), false);
        return is;
    }

    private static ItemStack genGear(int rarity, Random rand) {
        int quality = rand.nextInt(2);
        if (rand.nextFloat() < 0.2F) quality++;
        if (rand.nextFloat() < 0.15F) quality++;
        if (rand.nextFloat() < 0.1F) quality++;
        if (rand.nextFloat() < 0.095F) quality++;
        if (rand.nextFloat() < 0.095F) quality++;
        Item item = getGearItemForSlot(rand.nextInt(5), quality);
        if (item == null) return ItemStack.EMPTY;
        ItemStack is = new ItemStack(item, 1, rand.nextInt(1 + item.getMaxDamage() / 6));
        if (rand.nextInt(4) < rarity) is = EnchantmentHelper.addRandomEnchantment(rand, is, (int) (5.0F + rarity * 0.75F * rand.nextInt(18)), false);
        return is;
    }

    private static final Object[][] GEAR = {
            {Items.IRON_AXE, Items.IRON_SWORD, Items.GOLDEN_AXE, Items.GOLDEN_SWORD, "ItemSwordThaumium", Items.DIAMOND_SWORD, "ItemSwordVoid"},
            {Items.LEATHER_BOOTS, Items.GOLDEN_BOOTS, Items.CHAINMAIL_BOOTS, Items.IRON_BOOTS, "ItemBootsThaumium", Items.DIAMOND_BOOTS, "ItemBootsVoid"},
            {Items.LEATHER_LEGGINGS, Items.GOLDEN_LEGGINGS, Items.CHAINMAIL_LEGGINGS, Items.IRON_LEGGINGS, "ItemLeggingsThaumium", Items.DIAMOND_LEGGINGS, "ItemLeggingsVoid"},
            {Items.LEATHER_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, Items.IRON_CHESTPLATE, "ItemChestplateThaumium", Items.DIAMOND_CHESTPLATE, "ItemChestplateVoid"},
            {Items.LEATHER_HELMET, Items.GOLDEN_HELMET, Items.CHAINMAIL_HELMET, Items.IRON_HELMET, "ItemHelmetThaumium", Items.DIAMOND_HELMET, "ItemHelmetVoid"},
    };

    /**
     * TC4 getGearItemForSlot. The 1.7 switch has no breaks: quality 7 in slot 4 falls through to slot 3 etc. and
     * finally returns null from slot 0 — kept. A TC4 item that is not ported yet also gives null (caller re-rolls).
     */
    private static Item getGearItemForSlot(int slot, int quality) {
        if (quality < 0 || quality > 6 || slot < 0 || slot > 4) return null;
        Object o = GEAR[slot][quality];
        return o instanceof Item i ? i : tc((String) o);
    }
}
