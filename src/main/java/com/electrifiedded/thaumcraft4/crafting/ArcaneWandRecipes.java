package com.electrifiedded.thaumcraft4.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.crafting.IArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.wands.WandCap;
import com.electrifiedded.thaumcraft4.api.wands.WandRod;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** TC4 ArcaneWandRecipe (cap-rod-cap diagonal) and ArcaneSceptreRecipe (3 caps + rod + primal charm). */
public final class ArcaneWandRecipes {
    private ArcaneWandRecipes() {}

    static ItemStack at(IInventory inv, int x, int y) { return ThaumcraftApiHelper.getStackInRowAndColumn(inv, x, y); }

    static boolean same(ItemStack target, ItemStack input) {
        if (target.isEmpty() || input.isEmpty()) return false;
        return target.getItem() == input.getItem()
                && (!target.hasTagCompound() || ItemStack.areItemStackTagsEqual(target, input))
                && (target.getMetadata() == 32767 || target.getMetadata() == input.getMetadata());
    }

    static WandCap capOf(ItemStack s) {
        for (WandCap wc : WandCap.caps.values()) if (same(s, wc.getItem())) return wc;
        return null;
    }

    static WandRod rodOf(ItemStack s) {
        for (WandRod wr : WandRod.rods.values()) if (same(s, wr.getItem())) return wr;
        return null;
    }

    static AspectList all(int cost) {
        AspectList al = new AspectList();
        for (Aspect as : Aspect.getPrimalAspects()) al.add(as, cost);
        return al;
    }

    public static class Wand implements IArcaneRecipe {
        boolean shape(IInventory inv) {
            return at(inv, 0, 0).isEmpty() && at(inv, 0, 1).isEmpty() && at(inv, 1, 0).isEmpty()
                    && at(inv, 1, 2).isEmpty() && at(inv, 2, 1).isEmpty() && at(inv, 2, 2).isEmpty()
                    && !at(inv, 0, 2).isEmpty() && !at(inv, 2, 0).isEmpty() && !at(inv, 1, 1).isEmpty() && same(at(inv, 0, 2), at(inv, 2, 0));
        }

        @Override
        public ItemStack getCraftingResult(IInventory inv) {
            if (!shape(inv)) return ItemStack.EMPTY;
            WandCap wc = capOf(at(inv, 0, 2));
            WandRod wr = rodOf(at(inv, 1, 1));
            if (wc == null || wr == null || (wr.getTag().equals("wood") && wc.getTag().equals("iron"))) return ItemStack.EMPTY;
            ItemStack out = new ItemStack(ConfigItems.itemWandCasting, 1, wc.getCraftCost() * wr.getCraftCost());
            ItemWandCasting w = (ItemWandCasting) out.getItem();
            w.setCap(out, wc);
            w.setRod(out, wr);
            return out;
        }

        @Override
        public AspectList getAspects(IInventory inv) {
            if (!shape(inv)) return new AspectList();
            WandCap wc = capOf(at(inv, 0, 2));
            WandRod wr = rodOf(at(inv, 1, 1));
            return wc == null || wr == null ? new AspectList() : all(wc.getCraftCost() * wr.getCraftCost());
        }

        @Override public ItemStack getRecipeOutput() { return ItemStack.EMPTY; }

        @Override
        public boolean matches(IInventory inv, World world, EntityPlayer player) {
            if (!shape(inv)) return false;
            WandCap wc = capOf(at(inv, 0, 2));
            WandRod wr = rodOf(at(inv, 1, 1));
            return wc != null && wr != null && ThaumcraftApiHelper.isResearchComplete(player, wc.getResearch())
                    && ThaumcraftApiHelper.isResearchComplete(player, wr.getResearch());
        }

        @Override public int getRecipeSize() { return 9; }
        @Override public AspectList getAspects() { return null; }
        @Override public String getResearch() { return ""; }
    }

    public static class Sceptre implements IArcaneRecipe {
        static boolean sameExact(ItemStack t, ItemStack i) {
            return !t.isEmpty() && !i.isEmpty() && t.getItem() == i.getItem() && t.getMetadata() == i.getMetadata();
        }

        boolean shape(IInventory inv) {
            ItemStack cap1 = at(inv, 1, 0), cap2 = at(inv, 2, 1), cap3 = at(inv, 0, 2), rod = at(inv, 1, 1), focus = at(inv, 2, 0);
            return at(inv, 0, 0).isEmpty() && at(inv, 0, 1).isEmpty() && at(inv, 1, 2).isEmpty() && at(inv, 2, 2).isEmpty()
                    && !cap1.isEmpty() && !cap2.isEmpty() && !cap3.isEmpty() && !rod.isEmpty() && !focus.isEmpty()
                    && sameExact(focus, new ItemStack(ConfigItems.itemResource, 1, 15)) && same(cap1, cap2) && same(cap1, cap3);
        }

        @Override
        public ItemStack getCraftingResult(IInventory inv) {
            if (!shape(inv)) return ItemStack.EMPTY;
            WandCap wc = capOf(at(inv, 1, 0));
            WandRod wr = rodOf(at(inv, 1, 1));
            if (wc == null || wr == null) return ItemStack.EMPTY;
            ItemStack out = new ItemStack(ConfigItems.itemWandCasting, 1, (int) (wc.getCraftCost() * wr.getCraftCost() * 1.5F));
            ItemWandCasting w = (ItemWandCasting) out.getItem();
            w.setCap(out, wc);
            w.setRod(out, wr);
            out.getOrCreateSubCompound("tc4x");
            out.getTagCompound().removeTag("tc4x");
            out.getTagCompound().setByte("sceptre", (byte) 1);
            return out;
        }

        @Override
        public AspectList getAspects(IInventory inv) {
            if (!shape(inv)) return new AspectList();
            WandCap wc = capOf(at(inv, 1, 0));
            WandRod wr = rodOf(at(inv, 1, 1));
            return wc == null || wr == null ? new AspectList() : all((int) (wc.getCraftCost() * wr.getCraftCost() * 1.5F));
        }

        @Override public ItemStack getRecipeOutput() { return ItemStack.EMPTY; }

        @Override
        public boolean matches(IInventory inv, World world, EntityPlayer player) {
            if (!ThaumcraftApiHelper.isResearchComplete(player, "SCEPTRE") || !shape(inv)) return false;
            WandCap wc = capOf(at(inv, 1, 0));
            WandRod wr = rodOf(at(inv, 1, 1));
            return wc != null && wr != null && ThaumcraftApiHelper.isResearchComplete(player, wc.getResearch())
                    && ThaumcraftApiHelper.isResearchComplete(player, wr.getResearch());
        }

        @Override public int getRecipeSize() { return 9; }
        @Override public AspectList getAspects() { return null; }
        @Override public String getResearch() { return ""; }
    }
}
