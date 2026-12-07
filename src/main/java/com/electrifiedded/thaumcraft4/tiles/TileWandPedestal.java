package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.nodes.INode;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.items.baubles.ItemAmuletVis;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import java.util.ArrayList;
import java.util.List;

/**
 * TC4 TileWandPedestal (blockStoneDevice 5): recharges a wand or vis amulet from aura nodes within 8 blocks, one vis per 5 ticks.
 * With a Wand Pedestal Focus (stone device 8) on top it also breaks compound aspects down into primals. Runs on both sides like TC4
 * (the client copy only drives the drain beam).
 */
public class TileWandPedestal extends TileThaumcraft implements ISidedInventory, IAspectContainer {
    private static final int[] SLOTS = {0};
    private ItemStack stack = ItemStack.EMPTY;
    private String customName;
    int counter = 0;
    boolean somethingChanged = false;
    public boolean draining = false;
    public int drainX, drainY, drainZ, drainColor;
    private List<BlockPos> nodes = null;

    @Override public boolean isTicking() { return true; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos, pos.add(1, 1, 1)).grow(2.0); }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        stack = ItemStack.EMPTY;
        NBTTagList l = tag.getTagList("Items", 10);
        for (int i = 0; i < l.tagCount(); i++) {
            NBTTagCompound t = l.getCompoundTagAt(i);
            if (t.getByte("Slot") == 0) stack = new ItemStack(t);
        }
        if (tag.hasKey("CustomName")) customName = tag.getString("CustomName");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        NBTTagList l = new NBTTagList();
        if (!stack.isEmpty()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setByte("Slot", (byte) 0);
            stack.writeToNBT(t);
            l.appendTag(t);
        }
        tag.setTag("Items", l);
        if (hasCustomName()) tag.setString("CustomName", customName);
    }

    public void sync() {
        markDirty();
        if (world != null && !world.isRemote) {
            net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    public void dropContents() {
        if (stack.isEmpty() || world.isRemote) return;
        InventoryHelper.spawnItemStack(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack);
        stack = ItemStack.EMPTY;
        sync();
    }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (nodes == null) findNodes();
        counter++;
        boolean recalc = false;
        ItemStack held = getStackInSlot(0);
        if (counter % 20 == 0 && somethingChanged && !nodes.isEmpty() && !held.isEmpty()) {
            world.notifyNeighborsOfStateChange(pos, getBlockType(), true);
            somethingChanged = false;
        }
        if (counter % 5 == 0 && !nodes.isEmpty() && !held.isEmpty()) {
            boolean focus = world.getBlockState(pos.up()).getBlock() == ConfigBlocks.blockStoneDevice && LegacyMetaBlock.meta(world, pos.up()) == 8;
            AspectList room = null;
            int min = 1;
            if (held.getItem() instanceof ItemWandCasting wand) {
                if (wand.getCap(held).getTag().equals("iron") || wand.getRod(held).getTag().equals("wood")) min = 0;
                room = wand.getAspectsWithRoom(held);
            } else if (held.getItem() instanceof ItemAmuletVis amulet) {
                room = amulet.getAspectsWithRoom(held);
            }
            if (room != null) {
                draining = false;
                if (room.size() > 0) {
                    drain(held, room, min, focus);
                    if (!draining) recalc = true;
                }
            }
        }
        if (counter % 100 == 0 && (recalc || nodes.isEmpty())) findNodes();
    }

    private void addVis(ItemStack held, Aspect a) {
        if (held.getItem() instanceof ItemWandCasting w) w.addVis(held, a, 1, true);
        else if (held.getItem() instanceof ItemAmuletVis am) am.addVis(held, a, 1, true);
    }

    private void drain(ItemStack held, AspectList room, int min, boolean focus) {
        boolean wand = held.getItem() instanceof ItemWandCasting;
        for (BlockPos co : nodes) {
            TileEntity te = world.getTileEntity(co);
            if (!(te instanceof INode node)) continue; // TC4 also skips TileJarNode (jarred nodes)
            for (Aspect aspect : room.getAspects()) {
                if (node.getAspects().getAmount(aspect) > min) {
                    addVis(held, aspect);
                    node.takeFromContainer(aspect, 1);
                    if (wand) somethingChanged = true;
                    beam(co, aspect);
                    return;
                }
            }
            if (focus) {
                for (Aspect ax : node.getAspects().getAspects()) {
                    if (ax == null || ax.isPrimal()) continue;
                    AspectList primals = AspectMath.reduceToPrimals(new AspectList().add(ax, 1));
                    for (Aspect a2 : room.getAspects()) {
                        if (primals.getAmount(a2) > 0 && node.getAspects().getAmount(ax) > min) {
                            addVis(held, a2);
                            node.takeFromContainer(ax, 1);
                            if (wand) somethingChanged = true;
                            beam(co, ax);
                            return;
                        }
                    }
                }
            }
        }
    }

    private void beam(BlockPos co, Aspect a) {
        draining = true;
        if (world.isRemote) {
            drainX = co.getX();
            drainY = co.getY();
            drainZ = co.getZ();
            drainColor = a.getColor();
        }
    }

    private void findNodes() {
        nodes = new ArrayList<>();
        for (int xx = -8; xx <= 8; xx++)
            for (int yy = -8; yy <= 8; yy++)
                for (int zz = -8; zz <= 8; zz++) {
                    BlockPos p = pos.add(xx, yy, zz);
                    if (world.isBlockLoaded(p) && world.getTileEntity(p) instanceof INode) nodes.add(p);
                }
    }

    // ---- inventory ----
    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return stack.isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return i == 0 ? stack : ItemStack.EMPTY; }

    @Override
    public ItemStack decrStackSize(int i, int n) {
        if (i != 0 || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack r = stack.splitStack(n);
        if (stack.isEmpty()) stack = ItemStack.EMPTY;
        sync();
        return r;
    }

    @Override
    public ItemStack removeStackFromSlot(int i) {
        ItemStack r = stack;
        stack = ItemStack.EMPTY;
        return r;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        stack = s;
        if (s.getCount() > 1) s.setCount(1);
        sync();
    }

    @Override public int getInventoryStackLimit() { return 1; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer p) {
        return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    public static boolean accepts(ItemStack s) { return !s.isEmpty() && (s.getItem() instanceof ItemWandCasting || s.getItem() instanceof ItemAmuletVis); }

    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return accepts(s); }
    @Override public int[] getSlotsForFace(EnumFacing side) { return SLOTS; }
    @Override public boolean canInsertItem(int i, ItemStack s, EnumFacing side) { return getStackInSlot(i).isEmpty() && accepts(s); }
    @Override public boolean canExtractItem(int i, ItemStack s, EnumFacing side) { return true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { stack = ItemStack.EMPTY; }
    @Override public String getName() { return hasCustomName() ? customName : "container.wandpedestal"; }
    @Override public boolean hasCustomName() { return customName != null && !customName.isEmpty(); }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }

    // ---- aspect container: shows the held vis (in whole points) to goggles/thaumometer ----
    @Override
    public AspectList getAspects() {
        AspectList al = null;
        if (stack.getItem() instanceof ItemWandCasting w) al = w.getAllVis(stack);
        else if (stack.getItem() instanceof ItemAmuletVis am) al = am.getAllVis(stack);
        if (al == null) return null;
        AspectList out = new AspectList();
        for (Aspect a : al.getAspectsSorted()) out.add(a, al.getAmount(a) / 100);
        return out;
    }

    @Override public void setAspects(AspectList aspects) {}
    @Override public int addToContainer(Aspect tag, int amount) { return 0; }
    @Override public boolean takeFromContainer(Aspect tag, int amount) { return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amount) { return false; }
    @Override public boolean doesContainerContain(AspectList ot) { return false; }
    @Override public int containerContains(Aspect tag) { return 0; }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }
}
