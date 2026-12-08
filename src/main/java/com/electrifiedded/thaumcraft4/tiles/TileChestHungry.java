package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;

/** TC4 TileChestHungry: 27-slot chest with a lid animation; the block swallows item entities that touch it. */
public class TileChestHungry extends TileThaumcraft implements IInventory {
    private final NonNullList<ItemStack> contents = NonNullList.withSize(27, ItemStack.EMPTY);
    private final InvWrapper handler = new InvWrapper(this);
    public float lidAngle, prevLidAngle;
    public int numUsingPlayers;
    /** 1.7 side the front faces (2..5) */
    public byte orientation = 3;

    @Override public boolean isTicking() { return true; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        contents.clear();
        for (int i = 0; i < 27; i++) contents.set(i, ItemStack.EMPTY);
        net.minecraft.nbt.NBTTagList l = tag.getTagList("Items", 10);
        for (int i = 0; i < l.tagCount(); i++) {
            NBTTagCompound t = l.getCompoundTagAt(i);
            int s = t.getByte("Slot") & 255;
            if (s < 27) contents.set(s, new ItemStack(t));
        }
        orientation = tag.hasKey("or") ? tag.getByte("or") : 3;
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        net.minecraft.nbt.NBTTagList l = new net.minecraft.nbt.NBTTagList();
        for (int i = 0; i < 27; i++) {
            if (contents.get(i).isEmpty()) continue;
            NBTTagCompound t = new NBTTagCompound();
            t.setByte("Slot", (byte) i);
            contents.get(i).writeToNBT(t);
            l.appendTag(t);
        }
        tag.setTag("Items", l);
        tag.setByte("or", orientation);
    }

    @Override
    public void updateEntity() {
        prevLidAngle = lidAngle;
        float step = 0.1F;
        if (numUsingPlayers > 0 && lidAngle == 0.0F)
            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
        if ((numUsingPlayers == 0 && lidAngle > 0.0F) || (numUsingPlayers > 0 && lidAngle < 1.0F)) {
            float old = lidAngle;
            lidAngle += numUsingPlayers > 0 ? step : -step;
            if (lidAngle > 1.0F) lidAngle = 1.0F;
            if (lidAngle < 0.5F && old >= 0.5F)
                world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
            if (lidAngle < 0.0F) lidAngle = 0.0F;
        }
    }

    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id == 1) { numUsingPlayers = param; return true; }
        if (id == 2) { if (lidAngle < param / 10.0F) lidAngle = param / 10.0F; return true; }
        return super.receiveClientEvent(id, param);
    }

    @Override public void openInventory(EntityPlayer p) {
        if (p.isSpectator()) return;
        numUsingPlayers++;
        world.addBlockEvent(pos, ConfigBlocks.blockChestHungry, 1, numUsingPlayers);
    }

    @Override public void closeInventory(EntityPlayer p) {
        if (p.isSpectator()) return;
        numUsingPlayers--;
        world.addBlockEvent(pos, ConfigBlocks.blockChestHungry, 1, numUsingPlayers);
    }

    @Override public int getSizeInventory() { return 27; }
    @Override public boolean isEmpty() { for (ItemStack s : contents) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getStackInSlot(int i) { return contents.get(i); }
    @Override public ItemStack decrStackSize(int i, int n) { ItemStack r = ItemStackHelper.getAndSplit(contents, i, n); if (!r.isEmpty()) markDirty(); return r; }
    @Override public ItemStack removeStackFromSlot(int i) { return ItemStackHelper.getAndRemove(contents, i); }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        contents.set(i, s);
        if (s.getCount() > getInventoryStackLimit()) s.setCount(getInventoryStackLimit());
        markDirty();
    }

    @Override public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer p) {
        return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { contents.clear(); for (int i = 0; i < 27; i++) contents.set(i, ItemStack.EMPTY); }
    @Override public String getName() { return "Hungry Chest"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, f);
    }

    @SuppressWarnings("unchecked")
    @Nullable @Override
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? (T) handler : super.getCapability(cap, f);
    }
}
