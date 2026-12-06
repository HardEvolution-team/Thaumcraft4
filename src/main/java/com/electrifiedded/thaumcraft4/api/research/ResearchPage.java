package com.electrifiedded.thaumcraft4.api.research;

import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.IArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionEnchantmentRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;

import java.util.List;

public class ResearchPage {
    public PageType type = PageType.TEXT;
    public String text = null;
    public String research = null;
    public ResourceLocation image = null;
    public AspectList aspects = null;
    public Object recipe = null;
    public ItemStack recipeOutput = null;

    public ResearchPage(String text) { this.type = PageType.TEXT; this.text = text; }
    public ResearchPage(String research, String text) { this.type = PageType.TEXT_CONCEALED; this.research = research; this.text = text; }
    public ResearchPage(IRecipe recipe) { this.type = PageType.NORMAL_CRAFTING; this.recipe = recipe; this.recipeOutput = recipe == null ? ItemStack.EMPTY : recipe.getRecipeOutput(); }
    public ResearchPage(IRecipe[] recipe) { this.type = PageType.NORMAL_CRAFTING; this.recipe = recipe; }
    public ResearchPage(IArcaneRecipe[] recipe) { this.type = PageType.ARCANE_CRAFTING; this.recipe = recipe; }
    public ResearchPage(CrucibleRecipe[] recipe) { this.type = PageType.CRUCIBLE_CRAFTING; this.recipe = recipe; }
    public ResearchPage(InfusionRecipe[] recipe) { this.type = PageType.INFUSION_CRAFTING; this.recipe = recipe; }
    public ResearchPage(List<?> recipe) { this.type = PageType.COMPOUND_CRAFTING; this.recipe = recipe; }
    public ResearchPage(IArcaneRecipe recipe) { this.type = PageType.ARCANE_CRAFTING; this.recipe = recipe; this.recipeOutput = recipe == null ? ItemStack.EMPTY : recipe.getRecipeOutput(); }
    public ResearchPage(CrucibleRecipe recipe) { this.type = PageType.CRUCIBLE_CRAFTING; this.recipe = recipe; this.recipeOutput = recipe == null ? ItemStack.EMPTY : recipe.getRecipeOutput(); }

    public ResearchPage(ItemStack input) {
        this.type = PageType.SMELTING;
        this.recipe = input;
        this.recipeOutput = FurnaceRecipes.instance().getSmeltingResult(input);
    }

    public ResearchPage(InfusionRecipe recipe) {
        this.type = PageType.INFUSION_CRAFTING;
        this.recipe = recipe;
        this.recipeOutput = recipe == null ? ItemStack.EMPTY : recipe.getRecipeOutput() instanceof ItemStack ? (ItemStack) recipe.getRecipeOutput() : recipe.getRecipeInput();
    }

    public ResearchPage(InfusionEnchantmentRecipe recipe) { this.type = PageType.INFUSION_ENCHANTMENT; this.recipe = recipe; }
    public ResearchPage(ResourceLocation image, String caption) { this.type = PageType.IMAGE; this.image = image; this.text = caption; }
    /** True if the page carries no recipe yet (recipes not ported / disabled): the book skips such pages. */
    public boolean isMissingRecipe() {
        switch (type) {
            case TEXT: case TEXT_CONCEALED: case IMAGE: case ASPECTS: return false;
            default:
                if (recipe == null) return true;
                if (recipe instanceof Object[]) { for (Object o : (Object[]) recipe) if (o != null) return false; return true; }
                if (recipe instanceof List) { for (Object o : (List<?>) recipe) if (o != null) return false; return true; }
                return false;
        }
    }

    public ResearchPage(AspectList as) { this.type = PageType.ASPECTS; this.aspects = as; }

    @SuppressWarnings("deprecation")
    public String getTranslatedText() {
        if (this.text == null) return "";
        String ret = I18n.translateToLocal(this.text);
        return ret.isEmpty() ? this.text : ret;
    }

    public enum PageType {
        TEXT, TEXT_CONCEALED, IMAGE, CRUCIBLE_CRAFTING, ARCANE_CRAFTING, ASPECTS, NORMAL_CRAFTING,
        INFUSION_CRAFTING, COMPOUND_CRAFTING, INFUSION_ENCHANTMENT, SMELTING
    }
}
