package com.electrifiedded.thaumcraft4.api.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

/** output: ItemStack, or Object[]{nbtKey, NBTBase} (TC4 NBT-setting infusion). */
public class InfusionRecipe {
    protected AspectList aspects;
    protected String research;
    private final ItemStack[] components;
    private final ItemStack recipeInput;
    protected Object recipeOutput;
    protected int instability;

    public InfusionRecipe(String research, Object output, int inst, AspectList aspects2, ItemStack input, ItemStack[] recipe) {
        this.research = research;
        this.recipeOutput = output;
        this.recipeInput = input;
        this.aspects = aspects2;
        this.components = recipe;
        this.instability = inst;
    }

    public boolean matches(List<ItemStack> input, ItemStack central, World world, EntityPlayer player) {
        if (ThaumcraftApiHelper.isEmpty(this.getRecipeInput())) return false;
        if (this.research.length() > 0 && !ThaumcraftApiHelper.isResearchComplete(player, this.research)) return false;
        ItemStack i2 = central.copy();
        if (this.getRecipeInput().getMetadata() == OreDictionary.WILDCARD_VALUE) i2.setItemDamage(OreDictionary.WILDCARD_VALUE);
        if (!areItemStacksEqual(i2, this.getRecipeInput(), true)) return false;
        ArrayList<ItemStack> ii = new ArrayList<>();
        for (ItemStack is : input) ii.add(is.copy());
        for (ItemStack comp : this.getComponents()) {
            boolean b = false;
            for (int a = 0; a < ii.size(); a++) {
                i2 = ii.get(a).copy();
                if (comp.getMetadata() == OreDictionary.WILDCARD_VALUE) i2.setItemDamage(OreDictionary.WILDCARD_VALUE);
                if (areItemStacksEqual(i2, comp, true)) { ii.remove(a); b = true; break; }
            }
            if (!b) return false;
        }
        return ii.isEmpty();
    }

    public static boolean areItemStacksEqual(ItemStack stack0, ItemStack stack1, boolean fuzzy) {
        boolean e0 = ThaumcraftApiHelper.isEmpty(stack0), e1 = ThaumcraftApiHelper.isEmpty(stack1);
        if (e0 || e1) return e0 && e1;
        if (!ThaumcraftApiHelper.areItemStackTagsEqualForCrafting(stack0, stack1)) return false;
        if (fuzzy && ThaumcraftApiHelper.oreFuzzyMatch(stack0, stack1)) return true;
        boolean damage = stack0.getMetadata() == stack1.getMetadata() || stack1.getMetadata() == OreDictionary.WILDCARD_VALUE;
        return stack0.getItem() == stack1.getItem() && damage && stack0.getCount() <= stack0.getMaxStackSize();
    }

    public Object getRecipeOutput() { return this.getRecipeOutput(this.getRecipeInput()); }
    public AspectList getAspects() { return this.getAspects(this.getRecipeInput()); }
    public int getInstability() { return this.getInstability(this.getRecipeInput()); }
    public String getResearch() { return this.research; }
    public ItemStack getRecipeInput() { return this.recipeInput; }
    public ItemStack[] getComponents() { return this.components; }
    public Object getRecipeOutput(ItemStack input) { return this.recipeOutput; }
    public AspectList getAspects(ItemStack input) { return this.aspects; }
    public int getInstability(ItemStack input) { return this.instability; }
}
