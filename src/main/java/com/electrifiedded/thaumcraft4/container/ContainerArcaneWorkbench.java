package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.crafting.ArcaneCrafting;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraftforge.fml.common.FMLCommonHandler;

/** TC4 ContainerArcaneWorkbench: result 0 (160,64), wand 1 (160,24), grid 2-10, inventory 11-37, hotbar 38-46. */
public class ContainerArcaneWorkbench extends Container {
    public final TileArcaneWorkbench tileEntity;
    private final InventoryPlayer ip;

    static class DummyContainer extends Container {
        @Override public boolean canInteractWith(EntityPlayer p) { return false; }
    }

    class ResultSlot extends Slot {
        ResultSlot(IInventory inv, int idx, int x, int y) { super(inv, idx, x, y); }
        @Override public boolean isItemValid(ItemStack s) { return false; }

        @Override
        public ItemStack onTake(EntityPlayer player, ItemStack stack) {
            net.minecraftforge.fml.common.FMLCommonHandler.instance().firePlayerCraftingEvent(player, stack, tileEntity);
            AspectList aspects = ArcaneCrafting.aspects(tileEntity, player);
            ItemStack wandStack = tileEntity.getStackInSlot(10);
            if (aspects.size() > 0 && wandStack.getItem() instanceof ItemWandCasting w) w.consumeAllVisCrafting(wandStack, player, aspects, true);
            for (int i = 0; i < 9; i++) {
                ItemStack in = tileEntity.getStackInSlot(i);
                if (in.isEmpty()) continue;
                tileEntity.decrStackSize(i, 1);
                if (in.getItem().hasContainerItem(in)) {
                    ItemStack cont = in.getItem().getContainerItem(in);
                    if (!cont.isEmpty() && cont.isItemStackDamageable() && cont.getMetadata() > cont.getMaxDamage()) {
                        net.minecraftforge.event.ForgeEventFactory.onPlayerDestroyItem(player, cont, null);
                    } else if (!cont.isEmpty()) {
                        if (tileEntity.getStackInSlot(i).isEmpty()) tileEntity.setInventorySlotContents(i, cont);
                        else if (!player.inventory.addItemStackToInventory(cont)) player.dropItem(cont, false);
                    }
                }
            }
            return stack;
        }
    }

    class WandSlot extends Slot {
        WandSlot(IInventory inv, int idx, int x, int y) { super(inv, idx, x, y); }
        @Override public boolean isItemValid(ItemStack s) { return tileEntity.isItemValidForSlot(10, s); }
    }

    public ContainerArcaneWorkbench(InventoryPlayer inv, TileArcaneWorkbench te) {
        this.tileEntity = te;
        te.eventHandler = this;
        this.ip = inv;
        addSlotToContainer(new ResultSlot(te, 9, 160, 64));
        addSlotToContainer(new WandSlot(te, 10, 160, 24));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) addSlotToContainer(new Slot(te, c + r * 3, 40 + c * 24, 40 + r * 24));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(inv, c + r * 9 + 9, 16 + c * 18, 151 + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(inv, c, 16 + c * 18, 209));
        onCraftMatrixChanged(te);
    }

    @Override
    public void onCraftMatrixChanged(IInventory unused) {
        InventoryCrafting ic = new InventoryCrafting(new DummyContainer(), 3, 3);
        for (int a = 0; a < 9; a++) ic.setInventorySlotContents(a, tileEntity.getStackInSlot(a));
        net.minecraft.item.crafting.IRecipe vr = CraftingManager.findMatchingRecipe(ic, tileEntity.getWorld());
        tileEntity.setSoftly(9, vr == null ? ItemStack.EMPTY : vr.getCraftingResult(ic));
        ItemStack wandStack = tileEntity.getStackInSlot(10);
        if (tileEntity.getStackInSlot(9).isEmpty() && wandStack.getItem() instanceof ItemWandCasting w
                && w.consumeAllVisCrafting(wandStack, ip.player, ArcaneCrafting.aspects(tileEntity, ip.player), false)) {
            tileEntity.setSoftly(9, ArcaneCrafting.result(tileEntity, ip.player));
        }
        detectAndSendChanges();
    }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        if (!tileEntity.getWorld().isRemote) tileEntity.eventHandler = null;
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return tileEntity.isUsableByPlayer(p); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ret;
        ItemStack in = slot.getStack();
        ret = in.copy();
        boolean wand = in.getItem() instanceof ItemWandCasting w && !w.isStaff(in);
        if (index == 0) {
            if (!mergeItemStack(in, 11, 47, true)) return ItemStack.EMPTY;
            slot.onSlotChange(in, ret);
        } else if (index >= 11 && index < 38) {
            if (wand ? !mergeItemStack(in, 1, 2, false) : !mergeItemStack(in, 38, 47, false)) return ItemStack.EMPTY;
        } else if (index >= 38 && index < 47) {
            if (wand ? !mergeItemStack(in, 1, 2, false) : !mergeItemStack(in, 11, 38, false)) return ItemStack.EMPTY;
        } else if (!mergeItemStack(in, 11, 47, false)) return ItemStack.EMPTY;
        if (in.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        if (in.getCount() == ret.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, in);
        return ret;
    }

    /** TC4: no split/half clicks on the result and wand slots */
    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType type, EntityPlayer player) {
        if (type == ClickType.CLONE) return super.slotClick(slotId, 1, type, player);
        if ((slotId == 0 || slotId == 1) && dragType > 0) dragType = 0;
        return super.slotClick(slotId, dragType, type, player);
    }

    @Override
    public boolean canMergeSlot(ItemStack stack, Slot slot) { return slot.inventory != tileEntity && super.canMergeSlot(stack, slot); }
}
