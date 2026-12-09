package com.electrifiedded.thaumcraft4.items.baubles;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.cap.IBaublesItemHandler;
import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.util.NonNullList;

import java.util.HashMap;
import java.util.TreeMap;

/**
 * TC4 ItemFocusPouch / ItemFocusPouchBauble: belt bauble holding 18 foci (GUI 5). Foci inside a worn or carried pouch show up in the
 * focus wheel and can be swapped into the wand ({@link WandManager.PouchSource}).
 */
public class ItemFocusPouch extends TC4Bauble {
    public static final int GUI_POUCH = 5, SIZE = 18;

    public ItemFocusPouch() { super(new int[]{0}, "focuspouch"); }

    @Override public BaubleType getBaubleType(ItemStack s) { return BaubleType.BELT; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        if (!world.isRemote && hand == EnumHand.MAIN_HAND)
            player.openGui(Thaumcraft4.instance, GUI_POUCH, world, MathHelper.floor(player.posX), MathHelper.floor(player.posY), MathHelper.floor(player.posZ));
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    public static NonNullList<ItemStack> getInventory(ItemStack item) {
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        if (item.hasTagCompound()) {
            NBTTagList l = item.getTagCompound().getTagList("Inventory", 10);
            for (int i = 0; i < l.tagCount(); i++) {
                NBTTagCompound t = l.getCompoundTagAt(i);
                int slot = t.getByte("Slot") & 255;
                if (slot < SIZE) list.set(slot, new ItemStack(t));
            }
        }
        return list;
    }

    public static void setInventory(ItemStack item, NonNullList<ItemStack> list) {
        NBTTagList l = new NBTTagList();
        for (int i = 0; i < list.size(); i++) if (!list.get(i).isEmpty()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setByte("Slot", (byte) i);
            list.get(i).writeToNBT(t);
            l.appendTag(t);
        }
        if (!item.hasTagCompound()) item.setTagCompound(new NBTTagCompound());
        item.getTagCompound().setTag("Inventory", l);
    }

    // ---- WandManager hook: pouch slot value >= 0 = main inventory slot, < 0 = baubles slot (value + 7) ----
    private static final int BAUBLE_SLOTS = 7;

    private static ItemStack pouchStack(EntityPlayer p, int pouchSlot) {
        if (pouchSlot >= 0) return p.inventory.mainInventory.get(pouchSlot);
        IBaublesItemHandler b = BaublesApi.getBaublesHandler(p);
        return b == null ? ItemStack.EMPTY : b.getStackInSlot(pouchSlot + BAUBLE_SLOTS);
    }

    private static void putPouch(EntityPlayer p, int pouchSlot, ItemStack pouch) {
        if (pouchSlot >= 0) { p.inventory.setInventorySlotContents(pouchSlot, pouch); p.inventory.markDirty(); }
        else { IBaublesItemHandler b = BaublesApi.getBaublesHandler(p); if (b != null) b.setStackInSlot(pouchSlot + BAUBLE_SLOTS, pouch); }
    }

    public static final WandManager.PouchSource SOURCE = new WandManager.PouchSource() {
        @Override
        public void collect(EntityPlayer player, TreeMap<String, Integer> foci, HashMap<Integer, Integer> pouches) {
            int count = 0;
            IBaublesItemHandler b = BaublesApi.getBaublesHandler(player);
            if (b != null) for (int a = 0; a < b.getSlots(); a++) {
                ItemStack s = b.getStackInSlot(a);
                if (s.getItem() instanceof ItemFocusPouch) { count++; pouches.put(count, a - BAUBLE_SLOTS); add(foci, s, count); }
            }
            for (int a = 0; a < 36; a++) {
                ItemStack s = player.inventory.mainInventory.get(a);
                if (s.getItem() instanceof ItemFocusPouch) { count++; pouches.put(count, a); add(foci, s, count); }
            }
        }

        private void add(TreeMap<String, Integer> foci, ItemStack pouch, int id) {
            NonNullList<ItemStack> inv = getInventory(pouch);
            for (int q = 0; q < inv.size(); q++) if (inv.get(q).getItem() instanceof ItemFocusBasic fb) foci.put(fb.getSortingHelper(inv.get(q)), q + id * 1000);
        }

        @Override
        public ItemStack fetch(EntityPlayer player, int pouchId, int focusSlot, HashMap<Integer, Integer> pouches) {
            Integer slot = pouches.get(pouchId);
            if (slot == null) return null;
            ItemStack pouch = pouchStack(player, slot).copy();
            NonNullList<ItemStack> inv = getInventory(pouch);
            ItemStack f = inv.get(focusSlot);
            if (!(f.getItem() instanceof ItemFocusBasic)) return null;
            ItemStack out = f.copy();
            inv.set(focusSlot, ItemStack.EMPTY);
            setInventory(pouch, inv);
            putPouch(player, slot, pouch);
            return out;
        }

        @Override
        public boolean store(EntityPlayer player, ItemStack focus, HashMap<Integer, Integer> pouches) {
            for (int slot : pouches.values()) {
                ItemStack pouch = pouchStack(player, slot).copy();
                if (!(pouch.getItem() instanceof ItemFocusPouch)) continue;
                NonNullList<ItemStack> inv = getInventory(pouch);
                for (int q = 0; q < inv.size(); q++) if (inv.get(q).isEmpty()) {
                    inv.set(q, focus.copy());
                    setInventory(pouch, inv);
                    putPouch(player, slot, pouch);
                    return true;
                }
            }
            return false;
        }

        @Override
        public ItemStack peek(EntityPlayer player, int where) {
            int id = where / 1000;
            HashMap<Integer, Integer> pouches = new HashMap<>();
            collect(player, new TreeMap<>(), pouches);
            Integer slot = pouches.get(id);
            if (slot == null) return ItemStack.EMPTY;
            ItemStack pouch = pouchStack(player, slot);
            return pouch.getItem() instanceof ItemFocusPouch ? getInventory(pouch).get(where - id * 1000) : ItemStack.EMPTY;
        }
    };
}
