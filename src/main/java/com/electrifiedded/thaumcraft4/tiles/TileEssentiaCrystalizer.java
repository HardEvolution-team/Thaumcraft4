package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/** TC4 TileEssentiaCrystalizer (tube meta 7): sucks one essentia, crystallises it for 200 steps (earth vis speeds it up), ejects crystal essence backwards. */
public class TileEssentiaCrystalizer extends TileThaumcraft implements IAspectContainer, IEssentiaTransport {
    public Aspect aspect = null;
    public EnumFacing facing = EnumFacing.DOWN;
    int count = 0, progress = 0, venting = 0;
    public float spin = 0.0F, spinInc = 0.0F;
    float tr = 1.0F, tg = 1.0F, tb = 1.0F;
    public float cr = 1.0F, cg = 1.0F, cb = 1.0F;

    @Override public boolean isTicking() { return true; }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(pos); }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        aspect = Aspect.getAspect(tag.getString("Aspect"));
        facing = EnumFacing.byIndex(tag.getByte("face"));
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        if (aspect != null) tag.setString("Aspect", aspect.getTag());
        tag.setByte("face", (byte) facing.getIndex());
    }

    private void sync() {
        markDirty();
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
    }

    @Override public AspectList getAspects() { AspectList al = new AspectList(); if (aspect != null) al.add(aspect, 1); return al; }
    @Override public void setAspects(AspectList aspects) {}

    @Override
    public int addToContainer(Aspect tt, int am) {
        if (am == 0) return am;
        if (aspect == null) { am--; aspect = tt; sync(); }
        return am;
    }

    @Override public boolean takeFromContainer(Aspect tt, int am) { if (aspect != null && am == 1) { aspect = null; sync(); return true; } return false; }
    @Override public boolean takeFromContainer(AspectList ot) { return false; }
    @Override public boolean doesContainerContainAmount(Aspect tag, int amt) { return amt == 1 && aspect != null && tag == aspect; }
    @Override public boolean doesContainerContain(AspectList ot) { for (Aspect t : ot.getAspects()) if (aspect == null || aspect != t || ot.getAmount(t) != 1) return false; return true; }
    @Override public int containerContains(Aspect tag) { return aspect != null && tag == aspect ? 1 : 0; }
    @Override public boolean doesContainerAccept(Aspect tag) { return true; }
    @Override public boolean isConnectable(EnumFacing f) { return f == facing; }
    @Override public boolean canInputFrom(EnumFacing f) { return f == facing; }
    @Override public boolean canOutputTo(EnumFacing f) { return false; }
    @Override public void setSuction(Aspect a, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public Aspect getSuctionType(EnumFacing loc) { return null; }
    @Override public int getSuctionAmount(EnumFacing loc) { return gettingPower() ? 0 : loc == facing && aspect == null ? 128 : 64; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return aspect; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return aspect == null ? 0 : 1; }
    @Override public int takeEssentia(Aspect a, int amount, EnumFacing face) { return 0; }
    @Override public int addEssentia(Aspect a, int amount, EnumFacing face) { return canInputFrom(face) ? amount - addToContainer(a, amount) : 0; }
    public boolean gettingPower() { return world.isBlockPowered(pos); }

    @Override
    public void updateEntity() {
        if (!world.isRemote) {
            if (++count % 5 == 0 && !gettingPower()) {
                if (aspect == null) { fillReservoir(); progress = 0; }
                else progress += 1 + VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.EARTH, Math.min(20, Math.max(1, (200 - progress) / 2))) * 2;
            }
            if (aspect != null && progress >= 200) {
                eject();
                aspect = null;
                progress = 0;
                sync();
            }
        } else {
            if (aspect == null) tr = tg = tb = 1.0F;
            else { int c = aspect.getColor(); tr = (c >> 16 & 255) / 220.0F; tg = (c >> 8 & 255) / 220.0F; tb = (c & 255) / 220.0F; }
            cr = approach(cr, tr); cg = approach(cg, tg); cb = approach(cb, tb);
            spin += spinInc;
            if (spin > 360.0F) spin -= 360.0F;
            if (aspect != null && spinInc < 20.0F && !gettingPower()) spinInc = Math.min(20.0F, spinInc + 0.1F);
            else if ((aspect == null || gettingPower()) && spinInc > 0.0F) spinInc = Math.max(0.0F, spinInc - 0.2F);
            if (venting > 0) {
                venting--;
                EnumFacing o = facing.getOpposite();
                world.spawnParticle(net.minecraft.util.EnumParticleTypes.SMOKE_NORMAL, pos.getX() + 0.5F + (0.1F - world.rand.nextFloat() * 0.2F) + o.getXOffset() / 2.1F,
                        pos.getY() + 0.5F + (0.1F - world.rand.nextFloat() * 0.2F) + o.getYOffset() / 2.1F, pos.getZ() + 0.5F + (0.1F - world.rand.nextFloat() * 0.2F) + o.getZOffset() / 2.1F,
                        o.getXOffset() / 4.0F, o.getYOffset() / 4.0F, o.getZOffset() / 4.0F);
            }
        }
    }

    private static float approach(float c, float t) { return c < t ? Math.min(t, c + 0.05F) : c > t ? Math.max(t, c - 0.05F) : c; }

    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id >= 0) { if (world.isRemote) venting = 7; return true; }
        return super.receiveClientEvent(id, param);
    }

    public void eject() {
        ItemStack stack = new ItemStack(ConfigItems.itemCrystalEssence, 1, 0);
        ((com.electrifiedded.thaumcraft4.items.ItemCrystalEssence) stack.getItem()).setAspects(stack, new AspectList().add(aspect, 1));
        EnumFacing o = facing.getOpposite();
        TileEntity inv = world.getTileEntity(pos.offset(o));
        if (inv != null) {
            IItemHandler h = inv.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, facing);
            if (h != null) stack = ItemHandlerHelper.insertItemStacked(h, stack, false);
        }
        if (!stack.isEmpty()) {
            EntityItem ie = new EntityItem(world, pos.getX() + 0.5 + o.getXOffset() * 0.65, pos.getY() + 0.5 + o.getYOffset() * 0.65, pos.getZ() + 0.5 + o.getZOffset() * 0.65, stack);
            ie.motionX = o.getXOffset() * 0.04F;
            ie.motionY = o.getYOffset() * 0.04F;
            ie.motionZ = o.getZOffset() * 0.04F;
            world.addBlockEvent(pos, getBlockType(), 0, 0);
            world.spawnEntity(ie);
        }
        world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.25F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
    }

    void fillReservoir() {
        TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, facing);
        if (te == null) return;
        IEssentiaTransport ic = (IEssentiaTransport) te;
        EnumFacing opp = facing.getOpposite();
        if (!ic.canOutputTo(opp)) return;
        Aspect ta = null;
        if (ic.getEssentiaAmount(opp) > 0 && ic.getSuctionAmount(opp) < getSuctionAmount(facing) && getSuctionAmount(facing) >= ic.getMinimumSuction()) ta = ic.getEssentiaType(opp);
        if (ta != null && ic.getSuctionAmount(opp) < getSuctionAmount(facing)) addToContainer(ta, ic.takeEssentia(ta, 1, opp));
    }
}
