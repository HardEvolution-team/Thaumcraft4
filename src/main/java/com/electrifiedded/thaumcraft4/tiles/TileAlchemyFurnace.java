package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.util.Bellows;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import javax.annotation.Nullable;

/**
 * TC4 TileAlchemyFurnace (stone device 0): burns items into their essentia (stored as "vis", max 50) and feeds it to the alembics
 * stacked above it. Slot 0 = material, slot 1 = fuel (alchemical / nitor fuel speeds the alembic feed up).
 */
public class TileAlchemyFurnace extends TileThaumcraft implements ISidedInventory {
    private static final int[] SLOTS_BOTTOM = {1}, SLOTS_TOP = {}, SLOTS_SIDES = {0};
    public AspectList aspects = new AspectList();
    public int vis;
    private final int maxVis = 50;
    public int smeltTime = 100;
    int bellows = -1;
    boolean speedBoost = false;
    private NonNullList<ItemStack> stacks = NonNullList.withSize(2, ItemStack.EMPTY);
    public int furnaceBurnTime;
    public int currentItemBurnTime;
    public int furnaceCookTime;
    private String customName;
    int count = 0;

    @Override public boolean isTicking() { return true; }

    // ---- inventory ----------------------------------------------------------------------------------------------
    @Override public int getSizeInventory() { return 2; }
    @Override public boolean isEmpty() { return stacks.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getStackInSlot(int i) { return stacks.get(i); }
    @Override public ItemStack decrStackSize(int i, int n) { return ItemStackHelper.getAndSplit(stacks, i, n); }
    @Override public ItemStack removeStackFromSlot(int i) { return ItemStackHelper.getAndRemove(stacks, i); }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        stacks.set(i, s);
        if (s.getCount() > getInventoryStackLimit()) s.setCount(getInventoryStackLimit());
    }

    @Override public String getName() { return hasCustomName() ? customName : "container.alchemyfurnace"; }
    @Override public boolean hasCustomName() { return customName != null && !customName.isEmpty(); }
    @Override public ITextComponent getDisplayName() { return hasCustomName() ? new TextComponentString(customName) : new TextComponentTranslation(getName()); }
    public void setGuiDisplayName(String n) { customName = n; }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int v) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { stacks.clear(); }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack s) {
        if (slot == 0) {
            AspectList al = AspectGenerator.getAspects(s);
            return al != null && al.size() > 0;
        }
        return slot == 1 && isItemFuel(s);
    }

    public static boolean isItemFuel(ItemStack s) { return TileEntityFurnace.getItemBurnTime(s) > 0; }

    @Override public int[] getSlotsForFace(EnumFacing f) { return f == EnumFacing.DOWN ? SLOTS_BOTTOM : f == EnumFacing.UP ? SLOTS_TOP : SLOTS_SIDES; }
    @Override public boolean canInsertItem(int i, ItemStack s, EnumFacing f) { return f != EnumFacing.UP && isItemValidForSlot(i, s); }
    @Override public boolean canExtractItem(int i, ItemStack s, EnumFacing f) { return f != EnumFacing.DOWN || i != 1 || s.getItem() == Items.BUCKET; }

    private final SidedInvWrapper[] handlers = {new SidedInvWrapper(this, EnumFacing.DOWN), new SidedInvWrapper(this, EnumFacing.UP), new SidedInvWrapper(this, EnumFacing.NORTH)};

    @Override
    public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing f) { return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, f); }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing f) {
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) handlers[f == EnumFacing.DOWN ? 0 : f == EnumFacing.UP ? 1 : 2];
        return super.getCapability(cap, f);
    }

    // ---- nbt ----------------------------------------------------------------------------------------------------
    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        furnaceBurnTime = tag.getShort("BurnTime");
        vis = tag.getShort("Vis");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setShort("BurnTime", (short) furnaceBurnTime);
        tag.setShort("Vis", (short) vis);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stacks = NonNullList.withSize(2, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, stacks);
        speedBoost = tag.getBoolean("speedBoost");
        furnaceCookTime = tag.getShort("CookTime");
        currentItemBurnTime = TileEntityFurnace.getItemBurnTime(stacks.get(1));
        if (tag.hasKey("CustomName")) customName = tag.getString("CustomName");
        aspects.readFromNBT(tag);
        vis = aspects.visSize();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("speedBoost", speedBoost);
        tag.setShort("CookTime", (short) furnaceCookTime);
        ItemStackHelper.saveAllItems(tag, stacks);
        if (hasCustomName()) tag.setString("CustomName", customName);
        aspects.writeToNBT(tag);
        return tag;
    }

    // ---- gui scaling --------------------------------------------------------------------------------------------
    public int getCookProgressScaled(int n) { if (smeltTime <= 0) smeltTime = 1; return furnaceCookTime * n / smeltTime; }
    public int getContentsScaled(int n) { return vis * n / maxVis; }
    public int getBurnTimeRemainingScaled(int n) { if (currentItemBurnTime == 0) currentItemBurnTime = 200; return furnaceBurnTime * n / currentItemBurnTime; }
    public boolean isBurning() { return furnaceBurnTime > 0; }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        super.onDataPacket(net, pkt);
        if (world != null) {
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 8);
            world.checkLight(pos);
        }
    }

    private void updateBlock() {
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    // ---- tick ---------------------------------------------------------------------------------------------------
    @Override
    public void updateEntity() {
        boolean wasBurning = furnaceBurnTime > 0;
        boolean dirty = false;
        count++;
        if (furnaceBurnTime > 0) furnaceBurnTime--;
        if (world.isRemote) return;
        if (bellows < 0) getBellows();
        if (count % (speedBoost ? 20 : 40) == 0 && aspects.size() > 0) feedAlembics();
        ItemStack fuel = stacks.get(1);
        if (furnaceBurnTime == 0 && canSmelt()) {
            currentItemBurnTime = furnaceBurnTime = TileEntityFurnace.getItemBurnTime(fuel);
            if (furnaceBurnTime > 0) {
                dirty = true;
                speedBoost = false;
                if (!fuel.isEmpty()) {
                    if (fuel.isItemEqual(new ItemStack(ConfigItems.itemResource, 1, 0))) speedBoost = true;
                    fuel.shrink(1);
                    if (fuel.isEmpty()) stacks.set(1, fuel.getItem().getContainerItem(fuel));
                }
            }
        }
        if (isBurning() && canSmelt()) {
            furnaceCookTime++;
            if (furnaceCookTime >= smeltTime) {
                furnaceCookTime = 0;
                smeltItem();
                dirty = true;
            }
        } else furnaceCookTime = 0;
        if (wasBurning != furnaceBurnTime > 0) {
            dirty = true;
            updateBlock();
        }
        if (dirty) markDirty();
    }

    /** pass essentia up into the alembics stacked above (up to 5 high), matching alembics first, then empty ones */
    private void feedAlembics() {
        AspectList exclude = new AspectList();
        int deep = 0;
        while (deep < 5) {
            TileEntity te = world.getTileEntity(pos.up(++deep));
            if (!(te instanceof TileAlembic al)) break;
            if (al.aspect != null && al.amount < al.maxAmount && aspects.getAmount(al.aspect) > 0) {
                takeFromContainer(al.aspect, 1);
                al.addToContainer(al.aspect, 1);
                exclude.merge(al.aspect, 1);
                updateBlock();
            }
        }
        deep = 0;
        while (deep < 5) {
            TileEntity te = world.getTileEntity(pos.up(++deep));
            if (!(te instanceof TileAlembic al)) break;
            if (al.aspect == null || al.amount == 0) {
                Aspect as = null;
                if (al.aspectFilter == null) as = takeRandomAspect(exclude);
                else if (takeFromContainer(al.aspectFilter, 1)) as = al.aspectFilter;
                if (as != null) {
                    al.addToContainer(as, 1);
                    updateBlock();
                    break;
                }
            }
        }
    }

    private boolean canSmelt() {
        ItemStack in = stacks.get(0);
        if (in.isEmpty()) return false;
        AspectList al = AspectGenerator.getAspects(in);
        if (al == null || al.size() == 0) return false;
        int vs = al.visSize();
        if (vs > maxVis - vis) return false;
        smeltTime = (int) (vs * 10 * (1.0F - 0.125F * bellows));
        return true;
    }

    public void getBellows() { bellows = Bellows.count(world, pos, EnumFacing.VALUES); }

    public void smeltItem() {
        if (!canSmelt()) return;
        AspectList al = AspectGenerator.getAspects(stacks.get(0));
        for (Aspect a : al.getAspects()) aspects.add(a, al.getAmount(a));
        vis = aspects.visSize();
        stacks.get(0).shrink(1);
    }

    public Aspect takeRandomAspect(AspectList exclude) {
        if (aspects.size() > 0) {
            AspectList temp = aspects.copy();
            if (exclude.size() > 0) for (Aspect a : exclude.getAspects()) temp.remove(a);
            if (temp.size() > 0) {
                Aspect tag = temp.getAspects()[world.rand.nextInt(temp.getAspects().length)];
                aspects.remove(tag, 1);
                vis--;
                return tag;
            }
        }
        return null;
    }

    public boolean takeFromContainer(Aspect tag, int amount) {
        if (aspects != null && aspects.getAmount(tag) >= amount) {
            aspects.remove(tag, amount);
            vis -= amount;
            return true;
        }
        return false;
    }
}
