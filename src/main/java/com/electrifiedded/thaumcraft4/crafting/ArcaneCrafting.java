package com.electrifiedded.thaumcraft4.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.crafting.IArcaneRecipe;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/** TC4 ThaumcraftCraftingManager.findMatchingArcaneRecipe / ...Aspects. */
public class ArcaneCrafting {
    public static IArcaneRecipe find(IInventory awb, EntityPlayer player) {
        for (Object r : ThaumcraftApi.getCraftingRecipes())
            if (r instanceof IArcaneRecipe ar && ar.matches(awb, player.world, player)) return ar;
        return null;
    }

    public static ItemStack result(IInventory awb, EntityPlayer player) {
        IArcaneRecipe r = find(awb, player);
        return r == null ? ItemStack.EMPTY : r.getCraftingResult(awb);
    }

    public static AspectList aspects(IInventory awb, EntityPlayer player) {
        IArcaneRecipe r = find(awb, player);
        if (r == null) return new AspectList();
        return r.getAspects() != null ? r.getAspects() : r.getAspects(awb);
    }
}
