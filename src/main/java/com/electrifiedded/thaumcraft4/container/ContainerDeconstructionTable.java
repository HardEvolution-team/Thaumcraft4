package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.research.Knowledge;
import com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.block.state.IBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ContainerDeconstructionTable: slot 0 takes anything with aspects; button 1 collects the floating aspect into the player's pool. */
public class ContainerDeconstructionTable extends Container {
    private final TileDeconstructionTable table;
    private int lastBreakTime;

    public ContainerDeconstructionTable(InventoryPlayer inv, TileDeconstructionTable te) {
        table = te;
        addSlotToContainer(new Slot(te, 0, 64, 16) {
            @Override public boolean isItemValid(ItemStack s) { return te.isItemValidForSlot(0, s); }
        });
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 142));
    }

    @Override
    public void addListener(IContainerListener l) {
        super.addListener(l);
        l.sendWindowProperty(this, 0, table.breaktime);
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int button) {
        if (button == 1 && table.aspect != null && !p.world.isRemote) {
            Knowledge.addAspectPool(p, table.aspect, (short) 1);
            table.aspect = null;
            table.markDirty();
            IBlockState st = table.getWorld().getBlockState(table.getPos());
            table.getWorld().notifyBlockUpdate(table.getPos(), st, st, 3);
        }
        return false;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (lastBreakTime != table.breaktime) for (IContainerListener l : listeners) l.sendWindowProperty(this, 0, table.breaktime);
        lastBreakTime = table.breaktime;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int v) {
        if (id == 0) table.breaktime = v;
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return table.isUsableByPlayer(p); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack st = slot.getStack();
            ret = st.copy();
            if (index != 0) {
                AspectList al = AspectGenerator.getAspects(st);
                if (al != null && al.size() > 0) {
                    if (!mergeItemStack(st, 0, 1, false)) return ItemStack.EMPTY;
                } else if (index >= 1 && index < 28) {
                    if (!mergeItemStack(st, 28, 37, false)) return ItemStack.EMPTY;
                } else if (index >= 28 && index < 37 && !mergeItemStack(st, 1, 28, false)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(st, 1, 37, false)) return ItemStack.EMPTY;
            if (st.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
            if (st.getCount() == ret.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, st);
        }
        return ret;
    }
}
