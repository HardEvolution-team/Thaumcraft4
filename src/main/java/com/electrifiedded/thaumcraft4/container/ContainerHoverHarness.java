package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.items.ItemJarFilled;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** TC4 ContainerHoverHarness: one slot for the jar of Potentia that fuels the held Thaumostatic Harness. The harness slot itself is locked. */
public class ContainerHoverHarness extends Container {
    private final World world;
    private final EntityPlayer player;
    private final ItemStack harness;
    private final int blockSlot;
    public final IInventory input = new InventoryBasic("container.hoverharness", false, 1);

    public static boolean validJar(ItemStack jar) {
        if (jar.getItem() instanceof ItemJarFilled j && jar.hasTagCompound()) {
            AspectList a = j.getAspects(jar);
            return a != null && a.size() > 0 && a.getAmount(Aspect.ENERGY) > 0;
        }
        return false;
    }

    public ContainerHoverHarness(InventoryPlayer inv, World world) {
        this.world = world;
        this.player = inv.player;
        this.harness = inv.getCurrentItem();
        this.blockSlot = inv.currentItem + 28;
        addSlotToContainer(new Slot(input, 0, 80, 32) {
            @Override public boolean isItemValid(ItemStack s) { return validJar(s); }
            @Override public int getSlotStackLimit() { return 1; }
        });
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 8 + i * 18, 142));
        if (!world.isRemote && harness.hasTagCompound() && harness.getTagCompound().hasKey("jar")) {
            ItemStack jar = new ItemStack(harness.getTagCompound().getCompoundTag("jar"));
            if (!jar.isEmpty()) input.setInventorySlotContents(0, jar);
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        if (index == blockSlot) return ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;
        ItemStack in = slot.getStack(), copy = in.copy();
        if (index == 0) {
            if (!mergeItemStack(in, 1, inventorySlots.size(), true)) return ItemStack.EMPTY;
        } else if (!validJar(in) || !mergeItemStack(in, 0, 1, false)) return ItemStack.EMPTY;
        if (in.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
        return copy;
    }

    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType type, EntityPlayer p) {
        if (slotId == blockSlot) return ItemStack.EMPTY;
        if (type == ClickType.SWAP && dragType == p.inventory.currentItem) return ItemStack.EMPTY;
        return super.slotClick(slotId, dragType, type, p);
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return true; }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        if (world.isRemote) return;
        ItemStack held = p.inventory.getCurrentItem();
        ItemStack jar = input.removeStackFromSlot(0);
        if (held.getItem() == harness.getItem()) {
            if (!held.hasTagCompound()) held.setTagCompound(new NBTTagCompound());
            held.getTagCompound().setTag("jar", jar.isEmpty() ? new NBTTagCompound() : jar.writeToNBT(new NBTTagCompound()));
        } else if (!jar.isEmpty()) p.dropItem(jar, false);
        p.inventory.markDirty();
    }
}
