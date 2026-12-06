package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ContainerAlchemyFurnace: slot 0 = material (only things that have essentia), slot 1 = fuel. */
public class ContainerAlchemyFurnace extends Container {
    private final TileAlchemyFurnace furnace;
    private int lastCook, lastBurn, lastItemBurn, lastVis, lastSmelt;

    public ContainerAlchemyFurnace(InventoryPlayer inv, TileAlchemyFurnace te) {
        furnace = te;
        addSlotToContainer(new Slot(te, 0, 80, 8) {
            @Override public boolean isItemValid(ItemStack s) { return te.isItemValidForSlot(0, s); }
        });
        addSlotToContainer(new Slot(te, 1, 80, 48));
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 142));
    }

    @Override
    public void addListener(IContainerListener l) {
        super.addListener(l);
        l.sendWindowProperty(this, 0, furnace.furnaceCookTime);
        l.sendWindowProperty(this, 1, furnace.furnaceBurnTime);
        l.sendWindowProperty(this, 2, furnace.currentItemBurnTime);
        l.sendWindowProperty(this, 3, furnace.vis);
        l.sendWindowProperty(this, 4, furnace.smeltTime);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener l : listeners) {
            if (lastCook != furnace.furnaceCookTime) l.sendWindowProperty(this, 0, furnace.furnaceCookTime);
            if (lastBurn != furnace.furnaceBurnTime) l.sendWindowProperty(this, 1, furnace.furnaceBurnTime);
            if (lastItemBurn != furnace.currentItemBurnTime) l.sendWindowProperty(this, 2, furnace.currentItemBurnTime);
            if (lastVis != furnace.vis) l.sendWindowProperty(this, 3, furnace.vis);
            if (lastSmelt != furnace.smeltTime) l.sendWindowProperty(this, 4, furnace.smeltTime);
        }
        lastCook = furnace.furnaceCookTime;
        lastBurn = furnace.furnaceBurnTime;
        lastItemBurn = furnace.currentItemBurnTime;
        lastVis = furnace.vis;
        lastSmelt = furnace.smeltTime;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int v) {
        switch (id) {
            case 0 -> furnace.furnaceCookTime = v;
            case 1 -> furnace.furnaceBurnTime = v;
            case 2 -> furnace.currentItemBurnTime = v;
            case 3 -> furnace.vis = v;
            case 4 -> furnace.smeltTime = v;
            default -> {}
        }
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return furnace.isUsableByPlayer(p); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack st = slot.getStack();
            ret = st.copy();
            if (index > 1) {
                AspectList al = AspectGenerator.getAspects(st);
                if (TileAlchemyFurnace.isItemFuel(st)) {
                    if (!mergeItemStack(st, 1, 2, false) && !mergeItemStack(st, 0, 1, false)) return ItemStack.EMPTY;
                } else if (al != null && al.size() > 0) {
                    if (!mergeItemStack(st, 0, 1, false)) return ItemStack.EMPTY;
                } else if (index < 29) {
                    if (!mergeItemStack(st, 29, 38, false)) return ItemStack.EMPTY;
                } else if (!mergeItemStack(st, 2, 29, false)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(st, 2, 38, false)) return ItemStack.EMPTY;
            if (st.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
            if (st.getCount() == ret.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, st);
        }
        return ret;
    }
}
