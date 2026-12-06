package com.electrifiedded.thaumcraft4.enchantment;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBook;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.function.Predicate;

/**
 * TC4 enchantments: Haste (boots, +speed) and Repair (IRepairable gear, mends with vis). Registry names
 * thaumcraft4:haste / thaumcraft4:repair, names enchantment.haste/repair from the original lang.
 * (Frugal/Potency/Wand Fortune classes exist in 4.2.3.5 but are never registered: foci use focus upgrades.)
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class TC4Enchantments {
    public static Enchantment HASTE, REPAIR;
    /** extra items accepting Haste (TC4: the Thaumostatic Harness, stage 10) */
    public static Predicate<ItemStack> hasteExtra = s -> false;

    private TC4Enchantments() {}

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Enchantment> e) {
        HASTE = new Enchantment(Enchantment.Rarity.RARE, EnumEnchantmentType.ARMOR_FEET, new EntityEquipmentSlot[]{EntityEquipmentSlot.FEET}) {
            @Override public int getMinEnchantability(int l) { return 15 + (l - 1) * 9; }
            @Override public int getMaxEnchantability(int l) { return super.getMinEnchantability(l) + 50; }
            @Override public int getMaxLevel() { return 3; }
            @Override public boolean canApply(ItemStack s) {
                return s.getItem() instanceof ItemArmor && ((ItemArmor) s.getItem()).armorType == EntityEquipmentSlot.FEET
                        || hasteExtra.test(s) || s.getItem() instanceof ItemBook;
            }
            @Override public boolean canApplyAtEnchantingTable(ItemStack s) { return canApply(s); }
        };
        HASTE.setName("haste").setRegistryName(Reference.MOD_ID, "haste");
        REPAIR = new Enchantment(Enchantment.Rarity.RARE, EnumEnchantmentType.ALL, EntityEquipmentSlot.values()) {
            @Override public int getMinEnchantability(int l) { return 20 + (l - 1) * 10; }
            @Override public int getMaxEnchantability(int l) { return super.getMinEnchantability(l) + 50; }
            @Override public int getMaxLevel() { return 2; }
            @Override public boolean canApply(ItemStack s) {
                return s.isItemStackDamageable() && s.getItem() instanceof IRepairable || s.getItem() instanceof ItemBook;
            }
            @Override public boolean canApplyAtEnchantingTable(ItemStack s) { return canApply(s); }
            @Override protected boolean canApplyTogether(Enchantment o) { return super.canApplyTogether(o) && o != Enchantments.UNBREAKING; }
        };
        REPAIR.setName("repair").setRegistryName(Reference.MOD_ID, "repair");
        e.getRegistry().registerAll(HASTE, REPAIR);
    }
}
