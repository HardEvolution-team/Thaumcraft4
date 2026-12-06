package com.electrifiedded.thaumcraft4.crafting;

import com.electrifiedded.archaiclib.legacy.registry.LegacyRecipes;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;

/** 1.7 recipe registration used by the generated ConfigRecipes; recipes touching objects not ported yet (AIR) are skipped. */
public final class TC4Recipes {
    private TC4Recipes() {}

    private static boolean bad(ItemStack out, Object[] params) {
        if (ThaumcraftApi.missing(out)) return true;
        for (Object o : params) if (o instanceof Object[] a ? ThaumcraftApi.missing(a) : ThaumcraftApi.missing(o)) return true;
        return false;
    }

    public static IRecipe shaped(ItemStack out, Object... params) {
        return bad(out, params) ? null : LegacyRecipes.addRecipe(out, params);
    }

    public static IRecipe shapeless(ItemStack out, Object... params) {
        if (params.length == 1 && params[0] instanceof Object[] a) params = a;
        return bad(out, params) ? null : LegacyRecipes.addShapelessRecipe(out, params);
    }

    /** TC4 ShapelessNBTOreRecipe (NBT of the ingredient is kept for the matching) - plain ore recipe here. */
    public static IRecipe shapelessNbt(ItemStack out, Object... params) { return shapeless(out, params); }

    /** ((IEssentiaContainerItem) stack.getItem()).setAspects - skipped while the item is not ported (AIR) */
    public static void setEssentia(ItemStack s, com.electrifiedded.thaumcraft4.api.aspects.AspectList al) {
        if (s.getItem() instanceof com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem c) c.setAspects(s, al);
    }

    public static IRecipe add(ItemStack out, Object... params) { return shaped(out, params); }

    public static IRecipe add(IRecipe r) { return r == null ? null : LegacyRecipes.addRecipe(r); }

    public static void smelting(ItemStack in, ItemStack out, float xp) {
        if (ThaumcraftApi.missing(in) || ThaumcraftApi.missing(out)) return;
        FurnaceRecipes.instance().addSmeltingRecipe(in, out, xp);
    }

    public static void smelting(Block in, ItemStack out, float xp) {
        if (ThaumcraftApi.missing(in)) return;
        smelting(new ItemStack(in), out, xp);
    }
}
