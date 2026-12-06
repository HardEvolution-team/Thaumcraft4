package com.electrifiedded.thaumcraft4.api.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;

/** catalyst: ItemStack or List&lt;ItemStack&gt; (ore name resolved on construction). */
public class CrucibleRecipe {
    private final ItemStack recipeOutput;
    public Object catalyst;
    public AspectList aspects;
    public String key;
    public int hash;

    @SuppressWarnings("unchecked")
    public CrucibleRecipe(String researchKey, ItemStack result, Object cat, AspectList tags) {
        this.recipeOutput = result;
        this.aspects = tags;
        this.key = researchKey;
        this.catalyst = cat instanceof String ? OreDictionary.getOres((String) cat) : cat;
        StringBuilder hc = new StringBuilder(researchKey).append(result);
        for (Aspect tag : tags.getAspects()) hc.append(tag.getTag()).append(tags.getAmount(tag));
        if (cat instanceof ItemStack) hc.append(cat);
        else if (this.catalyst instanceof List) for (ItemStack is : (List<ItemStack>) this.catalyst) hc.append(is);
        this.hash = hc.toString().hashCode();
    }

    public boolean matches(AspectList itags, ItemStack cat) {
        if (!catalystMatches(cat)) return false;
        if (itags == null) return false;
        for (Aspect tag : this.aspects.getAspects()) if (itags.getAmount(tag) < this.aspects.getAmount(tag)) return false;
        return true;
    }

    @SuppressWarnings("unchecked")
    public boolean catalystMatches(ItemStack cat) {
        if (this.catalyst instanceof ItemStack) return ThaumcraftApiHelper.itemMatches((ItemStack) this.catalyst, cat, false);
        if (this.catalyst instanceof List && !((List<?>) this.catalyst).isEmpty())
            return ThaumcraftApiHelper.containsMatch(false, cat, (List<ItemStack>) this.catalyst);
        return false;
    }

    public AspectList removeMatching(AspectList itags) {
        AspectList temptags = new AspectList();
        temptags.aspects.putAll(itags.aspects);
        for (Aspect tag : this.aspects.getAspects()) temptags.remove(tag, this.aspects.getAmount(tag));
        return temptags;
    }

    public ItemStack getRecipeOutput() { return this.recipeOutput; }
}
