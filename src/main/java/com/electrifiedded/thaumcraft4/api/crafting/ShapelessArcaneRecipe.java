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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ShapelessArcaneRecipe implements IArcaneRecipe {
    private final ItemStack output;
    private final ArrayList<Object> input = new ArrayList<>();
    public AspectList aspects;
    public String research;

    public ShapelessArcaneRecipe(String research, Block result, AspectList aspects, Object... recipe) { this(research, new ItemStack(result), aspects, recipe); }
    public ShapelessArcaneRecipe(String research, Item result, AspectList aspects, Object... recipe) { this(research, new ItemStack(result), aspects, recipe); }

    public ShapelessArcaneRecipe(String research, ItemStack result, AspectList aspects, Object... recipe) {
        this.output = result.copy();
        this.research = research;
        this.aspects = aspects;
        for (Object in : recipe) {
            if (in instanceof ItemStack) this.input.add(((ItemStack) in).copy());
            else if (in instanceof Item) this.input.add(new ItemStack((Item) in));
            else if (in instanceof Block) this.input.add(new ItemStack((Block) in));
            else if (in instanceof String) this.input.add(OreDictionary.getOres((String) in));
            else {
                StringBuilder ret = new StringBuilder("Invalid shapeless ore recipe: ");
                for (Object tmp : recipe) ret.append(tmp).append(", ");
                throw new RuntimeException(ret.append(this.output).toString());
            }
        }
    }

    @Override public int getRecipeSize() { return this.input.size(); }
    @Override public ItemStack getRecipeOutput() { return this.output; }
    @Override public ItemStack getCraftingResult(IInventory inv) { return this.output.copy(); }

    @Override
    @SuppressWarnings("unchecked")
    public boolean matches(IInventory inv, World world, EntityPlayer player) {
        if (this.research.length() > 0 && !ThaumcraftApiHelper.isResearchComplete(player, this.research)) return false;
        ArrayList<Object> required = new ArrayList<>(this.input);
        for (int x = 0; x < 9; x++) {
            ItemStack slot = inv.getStackInSlot(x);
            if (ThaumcraftApiHelper.isEmpty(slot)) continue;
            boolean inRecipe = false;
            Iterator<Object> req = required.iterator();
            while (req.hasNext()) {
                boolean match = false;
                Object next = req.next();
                if (next instanceof ItemStack) match = ThaumcraftApiHelper.checkItemEquals((ItemStack) next, slot);
                else if (next instanceof List) for (ItemStack item : (List<ItemStack>) next) match = match || ThaumcraftApiHelper.checkItemEquals(item, slot);
                if (match) { inRecipe = true; req.remove(); break; }
            }
            if (!inRecipe) return false;
        }
        return required.isEmpty();
    }

    public ArrayList<Object> getInput() { return this.input; }
    @Override public AspectList getAspects() { return this.aspects; }
    @Override public AspectList getAspects(IInventory inv) { return this.aspects; }
    @Override public String getResearch() { return this.research; }
}
