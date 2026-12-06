package com.electrifiedded.thaumcraft4.api.crafting;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.HashMap;
import java.util.List;

/** Inputs: ItemStack, or List&lt;ItemStack&gt; (ore dictionary). */
public class ShapedArcaneRecipe implements IArcaneRecipe {
    public ItemStack output;
    public Object[] input;
    public AspectList aspects;
    public String research;
    public int width = 0;
    public int height = 0;
    private boolean mirrored = true;

    public ShapedArcaneRecipe(String research, Block result, AspectList aspects, Object... recipe) { this(research, new ItemStack(result), aspects, recipe); }
    public ShapedArcaneRecipe(String research, Item result, AspectList aspects, Object... recipe) { this(research, new ItemStack(result), aspects, recipe); }

    public ShapedArcaneRecipe(String research, ItemStack result, AspectList aspects, Object... recipe) {
        this.output = result.copy();
        this.research = research;
        this.aspects = aspects;
        StringBuilder shape = new StringBuilder();
        int idx = 0;
        if (recipe[idx] instanceof Boolean) {
            this.mirrored = (Boolean) recipe[idx];
            if (recipe[idx + 1] instanceof Object[]) recipe = (Object[]) recipe[idx + 1];
            else idx = 1;
        }
        if (recipe[idx] instanceof String[]) {
            String[] parts = (String[]) recipe[idx++];
            for (String s : parts) { this.width = s.length(); shape.append(s); }
            this.height = parts.length;
        } else {
            while (recipe[idx] instanceof String) {
                String s = (String) recipe[idx++];
                shape.append(s);
                this.width = s.length();
                this.height++;
            }
        }
        if (this.width * this.height != shape.length()) throw new RuntimeException(invalid(recipe));
        HashMap<Character, Object> itemMap = new HashMap<>();
        for (; idx < recipe.length; idx += 2) {
            Character chr = (Character) recipe[idx];
            Object in = recipe[idx + 1];
            if (in instanceof ItemStack) itemMap.put(chr, ((ItemStack) in).copy());
            else if (in instanceof Item) itemMap.put(chr, new ItemStack((Item) in));
            else if (in instanceof Block) itemMap.put(chr, new ItemStack((Block) in, 1, OreDictionary.WILDCARD_VALUE));
            else if (in instanceof String) itemMap.put(chr, OreDictionary.getOres((String) in));
            else throw new RuntimeException(invalid(recipe));
        }
        this.input = new Object[this.width * this.height];
        int x = 0;
        for (char chr : shape.toString().toCharArray()) this.input[x++] = itemMap.get(chr);
    }

    private String invalid(Object[] recipe) {
        StringBuilder ret = new StringBuilder("Invalid shaped ore recipe: ");
        for (Object tmp : recipe) ret.append(tmp).append(", ");
        return ret.append(this.output).toString();
    }

    @Override public ItemStack getCraftingResult(IInventory inv) { return this.output.copy(); }
    @Override public int getRecipeSize() { return this.input.length; }
    @Override public ItemStack getRecipeOutput() { return this.output; }

    @Override
    public boolean matches(IInventory inv, World world, EntityPlayer player) {
        if (this.research.length() > 0 && !ThaumcraftApiHelper.isResearchComplete(player, this.research)) return false;
        for (int x = 0; x <= 3 - this.width; x++)
            for (int y = 0; y <= 3 - this.height; y++) {
                if (this.checkMatch(inv, x, y, false)) return true;
                if (this.mirrored && this.checkMatch(inv, x, y, true)) return true;
            }
        return false;
    }

    @SuppressWarnings("unchecked")
    private boolean checkMatch(IInventory inv, int startX, int startY, boolean mirror) {
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++) {
                int subX = x - startX, subY = y - startY;
                Object target = null;
                if (subX >= 0 && subY >= 0 && subX < this.width && subY < this.height)
                    target = mirror ? this.input[this.width - subX - 1 + subY * this.width] : this.input[subX + subY * this.width];
                ItemStack slot = ThaumcraftApiHelper.getStackInRowAndColumn(inv, x, y);
                if (target instanceof ItemStack) {
                    if (!ThaumcraftApiHelper.checkItemEquals((ItemStack) target, slot)) return false;
                } else if (target instanceof List) {
                    boolean matched = false;
                    for (ItemStack item : (List<ItemStack>) target) matched = matched || ThaumcraftApiHelper.checkItemEquals(item, slot);
                    if (!matched) return false;
                } else if (!ThaumcraftApiHelper.isEmpty(slot)) {
                    return false;
                }
            }
        return true;
    }

    public ShapedArcaneRecipe setMirrored(boolean mirror) { this.mirrored = mirror; return this; }
    public Object[] getInput() { return this.input; }
    @Override public AspectList getAspects() { return this.aspects; }
    @Override public AspectList getAspects(IInventory inv) { return this.aspects; }
    @Override public String getResearch() { return this.research; }
}
