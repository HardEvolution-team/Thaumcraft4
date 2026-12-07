package com.electrifiedded.thaumcraft4.crafting;

import com.electrifiedded.thaumcraft4.items.armor.ItemRobeArmor;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

/**
 * TC4 RecipesRobeArmorDyes + RecipesVoidRobeArmorDyes: a (void) robe piece with dyes mixes the colours like vanilla leather
 * (the void robe is an ItemRobeArmor in this port, so one recipe covers both).
 */
public class RecipesRobeArmorDyes extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        ItemStack armor = ItemStack.EMPTY;
        int dyes = 0;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s.isEmpty()) continue;
            if (s.getItem() instanceof ItemRobeArmor) {
                if (!armor.isEmpty()) return false;
                armor = s;
            } else if (s.getItem() == Items.DYE) dyes++;
            else return false;
        }
        return !armor.isEmpty() && dyes > 0;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        ItemStack out = ItemStack.EMPTY;
        int[] rgb = new int[3];
        int i = 0, j = 0;
        ItemRobeArmor robe = null;
        for (int k = 0; k < inv.getSizeInventory(); k++) {
            ItemStack s = inv.getStackInSlot(k);
            if (s.isEmpty()) continue;
            if (s.getItem() instanceof ItemRobeArmor r) {
                if (!out.isEmpty()) return ItemStack.EMPTY;
                robe = r;
                out = s.copy();
                out.setCount(1);
                if (r.hasColor(s)) {
                    int l = r.getColor(out);
                    float f = (l >> 16 & 255) / 255.0F, f1 = (l >> 8 & 255) / 255.0F, f2 = (l & 255) / 255.0F;
                    i = (int) (i + Math.max(f, Math.max(f1, f2)) * 255.0F);
                    rgb[0] = (int) (rgb[0] + f * 255.0F);
                    rgb[1] = (int) (rgb[1] + f1 * 255.0F);
                    rgb[2] = (int) (rgb[2] + f2 * 255.0F);
                    j++;
                }
            } else if (s.getItem() == Items.DYE) {
                float[] c = EnumDyeColor.byDyeDamage(s.getMetadata()).getColorComponentValues();
                int r = (int) (c[0] * 255.0F), g = (int) (c[1] * 255.0F), b = (int) (c[2] * 255.0F);
                i += Math.max(r, Math.max(g, b));
                rgb[0] += r;
                rgb[1] += g;
                rgb[2] += b;
                j++;
            } else return ItemStack.EMPTY;
        }
        if (robe == null) return ItemStack.EMPTY;
        int r = rgb[0] / j, g = rgb[1] / j, b = rgb[2] / j;
        float f = (float) i / j, f1 = Math.max(r, Math.max(g, b));
        r = (int) (r * f / f1);
        g = (int) (g * f / f1);
        b = (int) (b * f / f1);
        robe.setColor(out, ((r << 8) + g << 8) + b);
        return out;
    }

    @Override public boolean canFit(int w, int h) { return w * h >= 2; }
    @Override public ItemStack getRecipeOutput() { return ItemStack.EMPTY; }
    @Override public boolean isDynamic() { return true; }
}
