package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

import java.util.ArrayList;

/**
 * TC4 TileMirror: items that touch (or get pushed into by a hopper) a linked mirror come out of its partner. Every item moved
 * adds instability, which slows the ejecting down (tickrate = instability/50, squared) and drains away over time or via Ordo vis.
 */
public class TileMirror extends TileMirrorLink implements IInventory {
    public int instability;
    private ArrayList<ItemStack> outputStacks = new ArrayList<>();

    @Override protected boolean isPartner(TileEntity te) { return te instanceof TileMirror; }

    private EnumFacing face() { return EnumFacing.byIndex(getBlockMetadata() % 6); }

    public boolean transport(EntityItem ie) {
        ItemStack items = ie.getItem();
        if (!linked || !isLinkValid()) return false;
        World tw = DimensionManager.getWorld(linkDim);
        TileEntity target = tw == null ? null : tw.getTileEntity(linkPos());
        if (!(target instanceof TileMirror tm)) return false;
        tm.addStack(items);
        addInstability(null, items.getCount());
        ie.setDead();
        markDirty();
        target.markDirty();
        world.addBlockEvent(pos, ConfigBlocks.blockMirror, 1, 0);
        return true;
    }

    public void eject() {
        if (outputStacks.size() > 0 && count > 20) {
            int i = world.rand.nextInt(outputStacks.size());
            ItemStack st = outputStacks.get(i);
            if (!st.isEmpty()) {
                ItemStack out = st.copy();
                out.setCount(1);
                if (spawnItem(out)) {
                    st.shrink(1);
                    addInstability(null, 1);
                    world.addBlockEvent(pos, ConfigBlocks.blockMirror, 1, 0);
                    if (st.isEmpty()) outputStacks.remove(i);
                    markDirty();
                }
            } else outputStacks.remove(i);
        }
    }

    public boolean spawnItem(ItemStack stack) {
        EnumFacing f = face();
        EntityItem e = new EntityItem(world, pos.getX() + 0.5 - f.getXOffset() * 0.3, pos.getY() + 0.5 - f.getYOffset() * 0.3,
                pos.getZ() + 0.5 - f.getZOffset() * 0.3, stack);
        e.motionX = f.getXOffset() * 0.15F;
        e.motionY = f.getYOffset() * 0.15F;
        e.motionZ = f.getZOffset() * 0.15F;
        e.timeUntilPortal = 20;
        return world.spawnEntity(e);
    }

    protected void addInstability(World tw, int amt) {
        instability += amt;
        if (tw != null && tw.getTileEntity(linkPos()) instanceof TileMirror m) {
            m.instability = Math.max(0, m.instability + amt);
            m.markDirty();
        }
    }

    /** items waiting to come out */
    public int pending() { int n = 0; for (ItemStack s : outputStacks) n += s.getCount(); return n; }

    public void addStack(ItemStack stack) {
        outputStacks.add(stack);
        markDirty();
    }

    @Override
    public boolean receiveClientEvent(int id, int type) {
        if (id != 1) return super.receiveClientEvent(id, type);
        if (world.isRemote) {
            EnumFacing f = face();
            for (int q = 0; q < 3; q++)
                world.spawnParticle(EnumParticleTypes.SPELL_MOB, pos.getX() + 0.33 + world.rand.nextFloat() * 0.33 - f.getXOffset() / 2.0,
                        pos.getY() + 0.33 + world.rand.nextFloat() * 0.33 - f.getYOffset() / 2.0,
                        pos.getZ() + 0.33 + world.rand.nextFloat() * 0.33 - f.getZOffset() / 2.0, 0.0, 0.0, 0.0);
        }
        return true;
    }

    @Override
    public void updateEntity() {
        if (world.isRemote) return;
        int tickrate = instability / 50;
        if (tickrate == 0 || count % (tickrate * tickrate) == 0) eject();
        checkInstability();
        checkLink();
    }

    public void checkInstability() {
        if (instability > 0 && count % 20 == 0) {
            instability--;
            sync();
        }
        if (instability > 0) {
            int amt = VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.ORDER, Math.min(instability, 1));
            if (amt > 0) addInstability(world.getMinecraftServer().getWorld(linkDim), -amt);
        }
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        instability = tag.getInteger("instability");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        tag.setInteger("instability", instability);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        NBTTagList list = tag.getTagList("Items", 10);
        outputStacks = new ArrayList<>();
        for (int i = 0; i < list.tagCount(); i++) {
            ItemStack s = new ItemStack(list.getCompoundTagAt(i));
            if (!s.isEmpty()) outputStacks.add(s);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (ItemStack s : outputStacks)
            if (!s.isEmpty()) list.appendTag(s.writeToNBT(new NBTTagCompound()));
        tag.setTag("Items", list);
        return tag;
    }

    // ---- IInventory: hoppers/droppers push items in, they are sent straight through the link ----

    @Override public int getSizeInventory() { return 1; }
    @Override public boolean isEmpty() { return true; }
    @Override public ItemStack getStackInSlot(int i) { return ItemStack.EMPTY; }
    @Override public ItemStack decrStackSize(int i, int n) { return ItemStack.EMPTY; }
    @Override public ItemStack removeStackFromSlot(int i) { return ItemStack.EMPTY; }

    @Override
    public void setInventorySlotContents(int i, ItemStack stack) {
        if (stack.isEmpty()) return;
        World tw = world.getMinecraftServer() == null ? null : world.getMinecraftServer().getWorld(linkDim);
        if (tw != null && tw.getTileEntity(linkPos()) instanceof TileMirror t) {
            t.addStack(stack.copy());
            addInstability(null, stack.getCount());
            world.addBlockEvent(pos, ConfigBlocks.blockMirror, 1, 0);
        } else spawnItem(stack.copy());
    }

    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return false; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}

    @Override
    public boolean isItemValidForSlot(int i, ItemStack s) {
        World tw = world.getMinecraftServer() == null ? null : world.getMinecraftServer().getWorld(linkDim);
        return tw != null && tw.getTileEntity(linkPos()) instanceof TileMirror;
    }

    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() {}
    @Override public String getName() { return "container.mirror"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }
}
