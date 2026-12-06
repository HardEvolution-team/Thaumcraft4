package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.tiles.TileThaumatorium;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;

/** TC4 ContainerThaumatorium: one catalyst slot; {@code enchantItem(button)} toggles the button-th listed recipe on the tile. */
public class ContainerThaumatorium extends Container {
    private final TileThaumatorium thaumatorium;
    private final EntityPlayer player;
    public ArrayList<CrucibleRecipe> recipes = new ArrayList<>();

    public ContainerThaumatorium(InventoryPlayer inv, TileThaumatorium te) {
        player = inv.player;
        thaumatorium = te;
        te.eventHandler = this;
        addSlotToContainer(new Slot(te, 0, 48, 16));
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 142));
        onCraftMatrixChanged(te);
    }

    @Override
    public void onCraftMatrixChanged(IInventory inv) {
        super.onCraftMatrixChanged(inv);
        updateRecipes();
    }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        if (!thaumatorium.getWorld().isRemote) thaumatorium.eventHandler = null;
    }

    public void updateRecipes() {
        recipes.clear();
        for (Object r : ThaumcraftApi.getCraftingRecipes()) {
            if (!(r instanceof CrucibleRecipe cr)) continue;
            if (ThaumcraftApiHelper.isResearchComplete(player, cr.key) && !thaumatorium.inputStack.isEmpty() && cr.catalystMatches(thaumatorium.inputStack)) recipes.add(cr);
            else if (thaumatorium.recipeHash.contains(cr.hash)) recipes.add(cr);
        }
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int button) {
        if (button < 0 || button >= recipes.size()) return false;
        CrucibleRecipe r = recipes.get(button);
        int at = thaumatorium.recipeHash.indexOf(r.hash);
        if (at >= 0) {
            thaumatorium.recipeEssentia.remove(at);
            thaumatorium.recipePlayer.remove(at);
            thaumatorium.recipeHash.remove(at);
            thaumatorium.currentCraft = -1;
        } else if (thaumatorium.recipeHash.size() < thaumatorium.maxRecipes) {
            thaumatorium.recipeEssentia.add(r.aspects.copy());
            thaumatorium.recipePlayer.add(p.getName());
            thaumatorium.recipeHash.add(r.hash);
        }
        thaumatorium.markDirty();
        net.minecraft.block.state.IBlockState s = thaumatorium.getWorld().getBlockState(thaumatorium.getPos());
        thaumatorium.getWorld().notifyBlockUpdate(thaumatorium.getPos(), s, s, 3);
        return true;
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return thaumatorium.isUsableByPlayer(p); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack st = slot.getStack();
            ret = st.copy();
            if (index != 0) {
                if (!mergeItemStack(st, 0, 1, false)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(st, 1, 37, true)) return ItemStack.EMPTY;
            if (st.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
            if (st.getCount() == ret.getCount()) return ItemStack.EMPTY;
            slot.onTake(p, st);
        }
        return ret;
    }
}
