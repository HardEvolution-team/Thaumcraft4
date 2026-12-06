package com.electrifiedded.thaumcraft4.api;

import com.electrifiedded.thaumcraft4.research.Knowledge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;

/** TC4 ThaumcraftApiHelper, crafting-matching part. Empty stacks are treated as TC4's null. */
public final class ThaumcraftApiHelper {
    private ThaumcraftApiHelper() {}

    public static boolean isEmpty(ItemStack s) { return s == null || s.isEmpty(); }

    public static boolean isResearchComplete(EntityPlayer player, String key) {
        return player != null && Knowledge.isResearchComplete(player, key);
    }

    /** TC4 looked players up by name; here only online players are resolvable. */
    public static boolean isResearchComplete(String username, String key) {
        MinecraftServer s = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (s == null) return false;
        EntityPlayerMP p = s.getPlayerList().getPlayerByUsername(username);
        return p != null && Knowledge.isResearchComplete(p, key);
    }

    /** TC4 workbench layout: slot = row + column * 3 (row = x). */
    public static ItemStack getStackInRowAndColumn(Object instance, int row, int column) {
        if (!(instance instanceof IInventory) || row < 0 || row >= 3) return ItemStack.EMPTY;
        IInventory inv = (IInventory) instance;
        int slot = row + column * 3;
        return slot < inv.getSizeInventory() ? inv.getStackInSlot(slot) : ItemStack.EMPTY;
    }

    public static boolean areItemsEqual(ItemStack s1, ItemStack s2) {
        return s1.isItemStackDamageable() && s2.isItemStackDamageable()
            ? s1.getItem() == s2.getItem()
            : s1.getItem() == s2.getItem() && s1.getMetadata() == s2.getMetadata();
    }

    public static boolean containsMatch(boolean strict, ItemStack[] inputs, ItemStack... targets) {
        for (ItemStack input : inputs) for (ItemStack target : targets) if (itemMatches(target, input, strict)) return true;
        return false;
    }

    public static boolean containsMatch(boolean strict, ItemStack input, List<ItemStack> targets) {
        for (ItemStack target : targets) if (itemMatches(target, input, strict)) return true;
        return false;
    }

    public static boolean areItemStackTagsEqualForCrafting(ItemStack slotItem, ItemStack recipeItem) {
        if (isEmpty(recipeItem) || isEmpty(slotItem)) return false;
        NBTTagCompound r = recipeItem.getTagCompound(), s = slotItem.getTagCompound();
        if (r != null && s == null) return false;
        if (r == null) return true;
        for (String k : r.getKeySet()) {
            if (!s.hasKey(k)) return false;
            if (!s.getTag(k).toString().equals(r.getTag(k).toString())) return false;
        }
        return true;
    }

    public static boolean itemMatches(ItemStack target, ItemStack input, boolean strict) {
        boolean ti = isEmpty(input), tt = isEmpty(target);
        if (ti || tt) return false;
        return target.getItem() == input.getItem()
            && (target.getMetadata() == OreDictionary.WILDCARD_VALUE && !strict || target.getMetadata() == input.getMetadata());
    }

    /** Fuzzy (ore dictionary) equality used by infusion recipes; TC4 used only the first ore id. */
    public static boolean oreFuzzyMatch(ItemStack stack0, ItemStack stack1) {
        int[] ids = OreDictionary.getOreIDs(stack0);
        if (ids.length == 0) return false;
        return containsMatch(false, stack1, OreDictionary.getOres(OreDictionary.getOreName(ids[0])));
    }

    /** Shared TC4 recipe slot check (arcane recipes). */
    public static boolean checkItemEquals(ItemStack target, ItemStack input) {
        boolean ti = isEmpty(input), tt = isEmpty(target);
        if (ti && tt) return false; // TC4: null target with null input -> NPE path never reached; callers handle nulls
        if (ti || tt) return false;
        return target.getItem() == input.getItem()
            && (!target.hasTagCompound() || areItemStackTagsEqualForCrafting(input, target))
            && (target.getMetadata() == OreDictionary.WILDCARD_VALUE || target.getMetadata() == input.getMetadata());
    }

    /** TC4 getConnectableTile: the essentia transport on the given side of a block that connects back (face = direction from x,y,z to the neighbour) */
    public static net.minecraft.tileentity.TileEntity getConnectableTile(net.minecraft.world.IBlockAccess world, net.minecraft.util.math.BlockPos pos, net.minecraft.util.EnumFacing face) {
        net.minecraft.tileentity.TileEntity te = world.getTileEntity(pos.offset(face));
        return te instanceof com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport t && t.isConnectable(face.getOpposite()) ? te : null;
    }

    public static void addWarpToPlayer(EntityPlayer player, int amount, boolean temporary) { Knowledge.addWarp(player, temporary ? 2 : 0, amount); }

    public static void addStickyWarpToPlayer(EntityPlayer player, int amount) { Knowledge.addWarp(player, 1, amount); }
}
