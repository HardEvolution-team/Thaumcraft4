package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.blocks.BlockAlchemyFurnace;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;

/**
 * TC4 TileAlchemyFurnaceAdvanced (blockAlchemyFurnace meta 0, the centre of the 3x3x2 Alchemical Construct): swallows items
 * into essentia (max 500) using heat (fire vis), power1 (entropy vis) and power2 (water vis) drained from the VisNet.
 */
public class TileAlchemyFurnaceAdvanced extends TileThaumcraft {
    public AspectList aspects = new AspectList();
    public int vis;
    public int maxVis = 500;
    public int heat = 0;
    public int power1 = 0;
    public int power2 = 0;
    public int maxPower = 500;
    public boolean destroy = false;
    int count = 0;
    int processed = 0;

    @Override public boolean isTicking() { return true; }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        vis = tag.getShort("vis");
        heat = tag.getShort("heat");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setShort("vis", (short) vis);
        tag.setShort("heat", (short) heat);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        aspects.readFromNBT(tag);
        power1 = tag.getShort("power1");
        power2 = tag.getShort("power2");
        if (vis == 0) vis = aspects.visSize();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        aspects.writeToNBT(tag);
        tag.setShort("power1", (short) power1);
        tag.setShort("power2", (short) power2);
        return tag;
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        super.onDataPacket(net, pkt);
        if (world != null) world.checkLightFor(EnumSkyBlock.BLOCK, pos);
    }

    private void sync() {
        IBlockState st = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, st, st, 3);
    }

    @Override
    public void updateEntity() {
        count++;
        if (world.isRemote) return;
        if (destroy) {
            // a part of the construct was broken: give every other block back as its plain ingredient
            BlockAlchemyFurnace blk = (BlockAlchemyFurnace) getBlockType();
            for (int a = -1; a <= 1; a++)
                for (int b = 0; b <= 1; b++)
                    for (int c = -1; c <= 1; c++) {
                        BlockPos p = pos.add(a, b, c);
                        if ((a != 0 || b != 0 || c != 0) && world.getBlockState(p).getBlock() == blk) blk.restore(world, p);
                    }
            blk.restore(world, pos);
            return;
        }
        if (processed > 0) processed--;
        if (count % 5 == 0) {
            int pt = heat--;
            if (heat <= maxPower) heat += VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.FIRE, 50);
            if (power1 <= maxPower) power1 += VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.ENTROPY, 50);
            if (power2 <= maxPower) power2 += VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.WATER, 50);
            if (pt / 50 != heat / 50) sync();
        }
    }

    public boolean process(ItemStack stack) {
        if (processed != 0 || !canSmelt(stack)) return false;
        AspectList al = AspectGenerator.getAspects(stack);
        int aa = al.visSize();
        if (aa * 2 <= heat && aa <= power1 && aa <= power2) {
            heat -= aa * 2;
            power1 -= aa;
            power2 -= aa;
            processed += (int) (5.0F + Math.max(0.0F, (1.0F - (float) heat / maxPower) * 100.0F));
            aspects.add(al);
            vis = aspects.visSize();
            markDirty();
            sync();
            return true;
        }
        return false;
    }

    private boolean canSmelt(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        AspectList al = AspectGenerator.getAspects(stack);
        return al != null && al.size() != 0 && al.visSize() + aspects.visSize() <= maxVis;
    }

    @SuppressWarnings("unused")
    private static int meta(IBlockState s) { return LegacyMetaBlock.meta(s); }
}
