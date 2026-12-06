package com.electrifiedded.thaumcraft4.api.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class InfusionEnchantmentRecipe {
    public AspectList aspects;
    public String research;
    public ItemStack[] components;
    public Enchantment enchantment;
    public int recipeXP;
    public int instability;

    public InfusionEnchantmentRecipe(String research, Enchantment input, int inst, AspectList aspects2, ItemStack[] recipe) {
        this.research = research;
        this.enchantment = input;
        this.aspects = aspects2;
        this.components = recipe;
        this.instability = inst;
        this.recipeXP = Math.max(1, input.getMinEnchantability(1) / 3);
    }

    /** TC4 Item.isItemTool: max stack 1 and damageable. */
    private static boolean isItemTool(ItemStack s) { return s.getMaxStackSize() == 1 && s.isItemStackDamageable(); }

    public boolean matches(List<ItemStack> input, ItemStack central, World world, EntityPlayer player) {
        if (this.research.length() > 0 && !ThaumcraftApiHelper.isResearchComplete(player, this.research)) return false;
        if (!this.enchantment.canApply(central) || !isItemTool(central)) return false;
        Map<Enchantment, Integer> map1 = EnchantmentHelper.getEnchantments(central);
        for (Map.Entry<Enchantment, Integer> e : map1.entrySet()) {
            Enchantment ench = e.getKey();
            if (ench == this.enchantment && e.getValue() >= ench.getMaxLevel()) return false;
            if (ench != this.enchantment && !this.enchantment.isCompatibleWith(ench)) return false;
        }
        ArrayList<ItemStack> ii = new ArrayList<>();
        for (ItemStack is : input) ii.add(is.copy());
        for (ItemStack comp : this.components) {
            boolean b = false;
            for (int a = 0; a < ii.size(); a++) {
                ItemStack i2 = ii.get(a).copy();
                if (comp.getMetadata() == OreDictionary.WILDCARD_VALUE) i2.setItemDamage(OreDictionary.WILDCARD_VALUE);
                if (this.areItemStacksEqual(i2, comp, true)) { ii.remove(a); b = true; break; }
            }
            if (!b) return false;
        }
        return ii.isEmpty();
    }

    protected boolean areItemStacksEqual(ItemStack stack0, ItemStack stack1, boolean fuzzy) {
        boolean e0 = ThaumcraftApiHelper.isEmpty(stack0), e1 = ThaumcraftApiHelper.isEmpty(stack1);
        if (e0 || e1) return e0 && e1;
        if (!ThaumcraftApiHelper.areItemStackTagsEqualForCrafting(stack0, stack1)) return false;
        if (fuzzy && ThaumcraftApiHelper.oreFuzzyMatch(stack0, stack1)) return true;
        return stack0.getItem() == stack1.getItem() && stack0.getMetadata() == stack1.getMetadata()
            && stack0.getCount() <= stack0.getMaxStackSize();
    }

    public Enchantment getEnchantment() { return this.enchantment; }
    public AspectList getAspects() { return this.aspects; }
    public String getResearch() { return this.research; }

    public int calcInstability(ItemStack recipeInput) {
        int i = 0;
        for (int lvl : EnchantmentHelper.getEnchantments(recipeInput).values()) i += lvl;
        return i / 2 + this.instability;
    }

    public int calcXP(ItemStack recipeInput) {
        return this.recipeXP * (1 + EnchantmentHelper.getEnchantmentLevel(this.enchantment, recipeInput));
    }

    public float getEssentiaMod(ItemStack recipeInput) {
        float mod = EnchantmentHelper.getEnchantmentLevel(this.enchantment, recipeInput);
        for (Map.Entry<Enchantment, Integer> e : EnchantmentHelper.getEnchantments(recipeInput).entrySet())
            if (e.getKey() != this.enchantment) mod += e.getValue() * 0.1F;
        return mod;
    }
}
