package com.electrifiedded.thaumcraft4.api.crafting;

import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IArcaneRecipe {
    boolean matches(IInventory inv, World world, EntityPlayer player);
    ItemStack getCraftingResult(IInventory inv);
    int getRecipeSize();
    ItemStack getRecipeOutput();
    AspectList getAspects();
    AspectList getAspects(IInventory inv);
    String getResearch();
}
