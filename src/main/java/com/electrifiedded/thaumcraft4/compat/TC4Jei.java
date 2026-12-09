package com.electrifiedded.thaumcraft4.compat;

import com.electrifiedded.archaiclib.jei.ArchaicJei;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.ShapedArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.ShapelessArcaneRecipe;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 7.5: JEI/HEI categories for the Thaumcraft 4 recipe types (through ArchaicJei grid categories): arcane workbench, crucible, infusion altar. Safe without JEI. */
public final class TC4Jei {
    private TC4Jei() {}

    /** a TC4 recipe ingredient (ItemStack, ore name, list of stacks) as the list of alternatives */
    static List<ItemStack> alts(Object o) {
        List<ItemStack> out = new ArrayList<>();
        if (o instanceof ItemStack s) {
            if (!s.isEmpty()) out.add(s.copy());
        } else if (o instanceof String name) {
            for (ItemStack s : OreDictionary.getOres(name)) out.add(s.copy());
        } else if (o instanceof List<?> l) {
            for (Object e : l) out.addAll(alts(e));
        } else if (o instanceof net.minecraft.item.Item i) {
            out.add(new ItemStack(i));
        } else if (o instanceof net.minecraft.block.Block b) {
            out.add(new ItemStack(b));
        }
        return out;
    }

    /** "Ignis 5, Aer 3" for the recipe footer */
    static String fmt(AspectList l) {
        if (l == null) return "";
        StringBuilder sb = new StringBuilder();
        for (Aspect a : l.getAspectsSorted()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(a.getName()).append(' ').append(l.getAmount(a));
        }
        return sb.toString();
    }

    private static ItemStack device(net.minecraft.block.Block b, int meta) { return b == null ? ItemStack.EMPTY : new ItemStack(b, 1, meta); }

    private static List<ArchaicJei.GridRecipe> arcane() {
        List<ArchaicJei.GridRecipe> out = new ArrayList<>();
        for (Object o : ThaumcraftApi.getCraftingRecipes()) {
            if (o instanceof ShapedArcaneRecipe r && r.output != null && !r.output.isEmpty()) {
                List<List<ItemStack>> in = new ArrayList<>();
                for (Object i : r.input) in.add(alts(i));
                out.add(new ArchaicJei.GridRecipe(r.width, r.height, in, r.output.copy(), false).footer(I18n.format("jei.thaumcraft4.vis", fmt(r.aspects))));
            } else if (o instanceof ShapelessArcaneRecipe r && !r.getRecipeOutput().isEmpty()) {
                List<List<ItemStack>> in = new ArrayList<>();
                for (Object i : r.getInput()) in.add(alts(i));
                out.add(new ArchaicJei.GridRecipe(0, 0, in, r.getRecipeOutput().copy(), true).footer(I18n.format("jei.thaumcraft4.vis", fmt(r.getAspects()))));
            }
        }
        return out;
    }

    private static List<ArchaicJei.GridRecipe> crucible() {
        List<ArchaicJei.GridRecipe> out = new ArrayList<>();
        for (Object o : ThaumcraftApi.getCraftingRecipes()) {
            if (!(o instanceof CrucibleRecipe r) || r.getRecipeOutput().isEmpty()) continue;
            List<ItemStack> cat = alts(r.catalyst);
            if (cat.isEmpty()) continue;
            out.add(new ArchaicJei.GridRecipe(1, 1, Collections.singletonList(cat), r.getRecipeOutput().copy(), false)
                    .footer(I18n.format("jei.thaumcraft4.essentia", fmt(r.aspects))));
        }
        return out;
    }

    /** central item in the middle, ingredients around it (the first 8; TC4 allows more pedestals) */
    private static List<ArchaicJei.GridRecipe> infusion() {
        List<ArchaicJei.GridRecipe> out = new ArrayList<>();
        int[] slots = {0, 1, 2, 3, 5, 6, 7, 8};
        for (Object o : ThaumcraftApi.getCraftingRecipes()) {
            if (!(o instanceof InfusionRecipe r) || r.getRecipeInput() == null || r.getRecipeInput().isEmpty()) continue;
            ItemStack res = r.getRecipeOutput() instanceof ItemStack s ? s : ItemStack.EMPTY;
            if (res.isEmpty()) continue;
            List<List<ItemStack>> in = new ArrayList<>();
            for (int i = 0; i < 9; i++) in.add(Collections.emptyList());
            in.set(4, Collections.singletonList(r.getRecipeInput().copy()));
            ItemStack[] comps = r.getComponents();
            for (int i = 0; i < comps.length && i < slots.length; i++) in.set(slots[i], Collections.singletonList(comps[i].copy()));
            out.add(new ArchaicJei.GridRecipe(3, 3, in, res.copy(), false)
                    .footer(I18n.format("jei.thaumcraft4.essentia", fmt(r.getAspects())), I18n.format("jei.thaumcraft4.instability", r.getInstability())));
        }
        return out;
    }

    public static void register() {
        String mod = Reference.MOD_NAME;
        ArchaicJei.registerGridCategory(new ArchaicJei.GridCategory(Reference.MOD_ID + ".arcane", mod, "jei.thaumcraft4.arcane", 3, 3,
                device(ConfigBlocks.blockTable, 15), TC4Jei::arcane).footer(1));
        ArchaicJei.registerGridCategory(new ArchaicJei.GridCategory(Reference.MOD_ID + ".crucible", mod, "jei.thaumcraft4.crucible", 1, 1,
                device(ConfigBlocks.blockMetalDevice, 0), TC4Jei::crucible).footer(1));
        ArchaicJei.registerGridCategory(new ArchaicJei.GridCategory(Reference.MOD_ID + ".infusion", mod, "jei.thaumcraft4.infusion", 3, 3,
                device(ConfigBlocks.blockStoneDevice, 2), TC4Jei::infusion).footer(2));
    }
}
