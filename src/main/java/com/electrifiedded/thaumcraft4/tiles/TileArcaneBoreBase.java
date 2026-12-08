package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.wands.IWandable;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

/** TC4 TileArcaneBoreBase (wooden device meta 4): the item output side (wand click changes it) and an entropy essentia input for a speed boost. */
public class TileArcaneBoreBase extends TileThaumcraft implements IWandable, IEssentiaTransport {
    public EnumFacing orientation = EnumFacing.NORTH;

    @Override public boolean isTicking() { return false; }

    @Override public void readCustomNBT(NBTTagCompound t) { orientation = EnumFacing.byIndex(t.getInteger("orientation")); }
    @Override public void writeCustomNBT(NBTTagCompound t) { t.setInteger("orientation", orientation.getIndex()); }

    @Override
    public int onWandRightClick(World world, ItemStack wand, EntityPlayer player, int x, int y, int z, int side, int md) {
        orientation = EnumFacing.byIndex(side);
        TC4Sounds.local(world, x + 0.5, y + 0.5, z + 0.5, "tool", 0.3F, 1.9F + world.rand.nextFloat() * 0.2F);
        player.swingArm(EnumHand.MAIN_HAND);
        markDirty();
        if (!world.isRemote) { net.minecraft.block.state.IBlockState s = world.getBlockState(pos); world.notifyBlockUpdate(pos, s, s, 3); }
        return 0;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wand, EntityPlayer player) { return null; }
    @Override public void onUsingWandTick(ItemStack wand, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wand, World world, EntityPlayer player, int count) {}

    boolean drawEssentia() {
        for (EnumFacing facing : EnumFacing.VALUES) {
            TileEntity te = ThaumcraftApiHelper.getConnectableTile(world, pos, facing);
            if (te == null) continue;
            IEssentiaTransport ic = (IEssentiaTransport) te;
            if (!ic.canOutputTo(facing.getOpposite())) return false;
            if (ic.getSuctionAmount(facing.getOpposite()) < getSuctionAmount(facing) && ic.takeEssentia(Aspect.ENTROPY, 1, facing.getOpposite()) == 1) return true;
        }
        return false;
    }

    @Override public boolean isConnectable(EnumFacing face) { return true; }
    @Override public boolean canInputFrom(EnumFacing face) { return true; }
    @Override public boolean canOutputTo(EnumFacing face) { return false; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public Aspect getSuctionType(EnumFacing face) { return Aspect.ENTROPY; }
    @Override public int getSuctionAmount(EnumFacing face) { return face != orientation ? 128 : 0; }
    @Override public int takeEssentia(Aspect aspect, int amount, EnumFacing face) { return 0; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing face) { return 0; }
    @Override public Aspect getEssentiaType(EnumFacing face) { return null; }
    @Override public int getEssentiaAmount(EnumFacing face) { return 0; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public boolean renderExtendedTube() { return true; }
}
