package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

/** TC4 TileFocalManipulator (stone device 13): upgrades a wand focus for vis drained from the vis net + experience levels. */
public class TileFocalManipulator extends TileThaumcraft implements IInventory {
    public NonNullList<ItemStack> contents = NonNullList.withSize(1, ItemStack.EMPTY);
    public AspectList aspects = new AspectList();
    public int size = 0;
    public int upgrade = -1;
    public int rank = -1;
    private int ticks = 0;
    /** client: the GUI must re-read the focus */
    public boolean reset = false;

    @Override public boolean isTicking() { return true; }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        contents = NonNullList.withSize(1, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, contents);
        aspects = new AspectList();
        aspects.readFromNBT(tag);
        size = tag.getInteger("size");
        upgrade = tag.hasKey("upgrade") ? tag.getInteger("upgrade") : -1;
        rank = tag.hasKey("rank") ? tag.getInteger("rank") : -1;
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        ItemStackHelper.saveAllItems(tag, contents);
        aspects.writeToNBT(tag);
        tag.setInteger("size", size);
        tag.setInteger("upgrade", upgrade);
        tag.setInteger("rank", rank);
    }

    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos.getX(), pos.getY() - 1, pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1); }

    private void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public void updateEntity() {
        if (world == null || world.isRemote) return;
        boolean complete = false;
        if (rank < 0) rank = 0;
        if (++ticks % 5 != 0 || size <= 0) return;
        if (aspects.visSize() <= 0 || getStackInSlot(0).isEmpty()) {
            complete = true;
            com.electrifiedded.thaumcraft4.util.TC4Sounds.at(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, "craftfail", 0.33F, 1.0F);
        }
        for (Aspect a : aspects.getAspectsSortedAmount()) {
            int drain = VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), a, Math.min(100, aspects.getAmount(a)));
            if (drain > 0) {
                aspects.reduce(a, drain);
                sync();
            }
        }
        if (aspects.visSize() <= 0 && getStackInSlot(0).getItem() instanceof ItemFocusBasic focus) {
            complete = true;
            focus.applyUpgrade(getStackInSlot(0), FocusUpgradeType.types[upgrade], rank);
            com.electrifiedded.thaumcraft4.util.TC4Sounds.at(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, "wand", 1.0F, 1.0F);
        }
        if (complete) {
            size = 0;
            rank = -1;
            aspects = new AspectList();
            sync();
        }
    }

    /** @return false when it cannot start (wrong id, not enough levels, ...) */
    public boolean startCraft(int id, EntityPlayer p) {
        ItemStack st = getStackInSlot(0);
        if (size > 0 || !(st.getItem() instanceof ItemFocusBasic focus)) return false;
        short[] s = focus.getAppliedUpgrades(st);
        rank = 1;
        while (rank <= 5 && s[rank - 1] != -1) rank++;
        if (rank > 5) return false;
        int xp = rank * 8;
        if (p.experienceLevel < xp) return false;
        FocusUpgradeType[] ut = focus.getPossibleUpgradesByRank(st, rank);
        if (ut == null) return false;
        boolean ok = false;
        for (FocusUpgradeType u : ut) if (u.id == id) { ok = true; break; }
        if (!ok || id < 0 || id >= FocusUpgradeType.types.length || FocusUpgradeType.types[id] == null
                || !focus.canApplyUpgrade(st, p, FocusUpgradeType.types[id], rank)) return false;
        aspects = AspectMath.reduceToPrimals(upgradeCost(id, rank));
        size = aspects.visSize();
        upgrade = id;
        if (!p.capabilities.isCreativeMode) p.addExperienceLevel(-xp);
        com.electrifiedded.thaumcraft4.util.TC4Sounds.at(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, "craftstart", 0.25F, 1.0F);
        sync();
        return true;
    }

    public static AspectList upgradeCost(int id, int rank) {
        int amt = 200;
        for (int a = 1; a < rank; a++) amt *= 2;
        AspectList tal = new AspectList();
        for (Aspect as : FocusUpgradeType.types[id].aspects.getAspects()) tal.add(as, amt);
        return tal;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        contents.set(0, s);
        if (world != null && world.isRemote) reset = true;
        else aspects = new AspectList();
        sync();
    }

    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return contents.get(0).isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return i == 0 ? contents.get(0) : ItemStack.EMPTY; }

    @Override
    public ItemStack decrStackSize(int i, int n) {
        ItemStack r = ItemStackHelper.getAndSplit(contents, i, n);
        if (!r.isEmpty()) { aspects = new AspectList(); sync(); }
        return r;
    }

    @Override
    public ItemStack removeStackFromSlot(int i) {
        ItemStack r = ItemStackHelper.getAndRemove(contents, i);
        if (!r.isEmpty()) { aspects = new AspectList(); sync(); }
        return r;
    }

    @Override public int getInventoryStackLimit() { return 1; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer p) {
        return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return s.getItem() instanceof ItemFocusBasic; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { contents.clear(); }
    @Override public String getName() { return "container.focalmanipulator"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString("Focal Manipulator"); }
}
