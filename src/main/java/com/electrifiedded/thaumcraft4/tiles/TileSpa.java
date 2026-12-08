package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.items.ItemBathSalts;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import javax.annotation.Nullable;

/** TC4 TileSpa (stone device meta 12): turns 1 bucket of water + bath salts (or any placeable fluid when mix is off) into fluid source blocks above it. */
public class TileSpa extends TileThaumcraft implements ISidedInventory {
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    private boolean mix = true;
    private int counter = 0;
    public final FluidTank tank = new FluidTank(5000) {
        @Override protected void onContentsChanged() { sync(); }
    };

    private final IFluidHandler sideTank = new IFluidHandler() {
        @Override public IFluidTankProperties[] getTankProperties() { return tank.getTankProperties(); }
        @Override public int fill(FluidStack r, boolean doFill) { return tank.fill(r, doFill); }
        @Nullable @Override public FluidStack drain(FluidStack r, boolean doDrain) { return tank.drain(r, doDrain); }
        @Nullable @Override public FluidStack drain(int n, boolean doDrain) { return tank.drain(n, doDrain); }
    };
    private final SidedInvWrapper[] wrappers = new SidedInvWrapper[6];

    public TileSpa() { for (EnumFacing f : EnumFacing.values()) wrappers[f.getIndex()] = new SidedInvWrapper(this, f); }

    @Override public boolean isTicking() { return true; }

    private void sync() {
        markDirty();
        if (world != null && !world.isRemote) { IBlockState s = world.getBlockState(pos); world.notifyBlockUpdate(pos, s, s, 3); }
    }

    public void toggleMix() { mix = !mix; sync(); }
    public boolean getMix() { return mix; }

    @Override
    public void readCustomNBT(NBTTagCompound t) {
        mix = t.getBoolean("mix");
        tank.setFluid(FluidStack.loadFluidStackFromNBT(t));
        items.clear();
        for (int i = 0; i < 1; i++) items.set(i, ItemStack.EMPTY);
        net.minecraft.nbt.NBTTagList l = t.getTagList("Items", 10);
        for (int i = 0; i < l.tagCount(); i++) {
            NBTTagCompound c = l.getCompoundTagAt(i);
            if (c.getByte("Slot") == 0) items.set(0, new ItemStack(c));
        }
    }

    @Override
    public void writeCustomNBT(NBTTagCompound t) {
        t.setBoolean("mix", mix);
        if (tank.getFluid() != null) tank.getFluid().writeToNBT(t);
        net.minecraft.nbt.NBTTagList l = new net.minecraft.nbt.NBTTagList();
        if (!items.get(0).isEmpty()) {
            NBTTagCompound c = new NBTTagCompound();
            c.setByte("Slot", (byte) 0);
            items.get(0).writeToNBT(c);
            l.appendTag(c);
        }
        t.setTag("Items", l);
    }

    @Override
    public void updateEntity() {
        if (world.isRemote || counter++ % 40 != 0 || world.isBlockPowered(pos) || !hasIngredients()) return;
        Block tb = mix ? ConfigBlocks.blockFluidPure : tank.getFluid().getFluid().getBlock();
        if (tb == null) return;
        BlockPos up = pos.up();
        IBlockState us = world.getBlockState(up);
        if (us.getBlock() == tb && level(us) == 0) {
            for (int xx = -2; xx <= 2; xx++)
                for (int zz = -2; zz <= 2; zz++) {
                    BlockPos p = up.add(xx, 0, zz);
                    if (isValidLocation(p, true, tb)) {
                        consumeIngredients();
                        world.setBlockState(p, tb.getDefaultState(), 3);
                        return;
                    }
                }
        } else if (isValidLocation(up, false, tb)) {
            consumeIngredients();
            world.setBlockState(up, tb.getDefaultState(), 3);
        }
    }

    private static int level(IBlockState s) { return s.getPropertyKeys().contains(BlockFluidBase.LEVEL) ? s.getValue(BlockFluidBase.LEVEL) : 0; }

    private boolean hasIngredients() {
        FluidStack f = tank.getFluid();
        if (mix) {
            if (f == null || f.getFluid() != FluidRegistry.WATER || f.amount < 1000) return false;
            return !items.get(0).isEmpty() && items.get(0).getItem() instanceof ItemBathSalts;
        }
        return f != null && f.getFluid().canBePlacedInWorld() && f.amount >= 1000;
    }

    private void consumeIngredients() {
        if (mix) decrStackSize(0, 1);
        tank.drain(1000, true);
    }

    private boolean isValidLocation(BlockPos p, boolean mustBeAdjacent, Block target) {
        if ((target == Blocks.WATER || target == Blocks.FLOWING_WATER) && world.provider.doesWaterVaporize()) return false;
        IBlockState b = world.getBlockState(p);
        IBlockState bb = world.getBlockState(p.down());
        if (bb.isSideSolid(world, p.down(), EnumFacing.UP) && b.getBlock().isReplaceable(world, p) && (b.getBlock() != target || level(b) != 0)) {
            if (!mustBeAdjacent) return true;
            for (EnumFacing f : EnumFacing.HORIZONTALS) {
                IBlockState n = world.getBlockState(p.offset(f));
                if (n.getBlock() == target && level(n) == 0) return true;
            }
        }
        return false;
    }

    // ---- inventory (bath salts slot) ----------------------------------------------------------------------------
    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return items.get(0).isEmpty(); }
    @Override public ItemStack getStackInSlot(int i) { return items.get(i); }
    @Override public ItemStack decrStackSize(int i, int n) { ItemStack r = ItemStackHelper.getAndSplit(items, i, n); if (!r.isEmpty()) sync(); return r; }
    @Override public ItemStack removeStackFromSlot(int i) { return ItemStackHelper.getAndRemove(items, i); }
    @Override public void setInventorySlotContents(int i, ItemStack s) { items.set(i, s); if (s.getCount() > 64) s.setCount(64); sync(); }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public boolean isItemValidForSlot(int i, ItemStack s) { return s.getItem() instanceof ItemBathSalts; }
    @Override public int[] getSlotsForFace(EnumFacing f) { return f != EnumFacing.UP ? new int[]{0} : new int[0]; }
    @Override public boolean canInsertItem(int i, ItemStack s, EnumFacing f) { return f != EnumFacing.UP && isItemValidForSlot(i, s); }
    @Override public boolean canExtractItem(int i, ItemStack s, EnumFacing f) { return f != EnumFacing.UP; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { items.set(0, ItemStack.EMPTY); }
    @Override public String getName() { return "thaumcraft.spa"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) {
        if (cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return f != EnumFacing.UP;
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return f != EnumFacing.UP;
        return super.hasCapability(cap, f);
    }

    @SuppressWarnings("unchecked")
    @Nullable @Override
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        if (cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY && f != EnumFacing.UP) return (T) sideTank;
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && f != EnumFacing.UP) return (T) wrappers[(f == null ? EnumFacing.NORTH : f).getIndex()];
        return super.getCapability(cap, f);
    }
}
