package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.blocks.MaterialTaint;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.BlockFluidBase;

import java.util.ArrayList;
import java.util.Collections;

/** TC4 TileFluxScrubber (blockStoneDevice 14): eats flux goo/gas in a 16 radius using vis (air), turns it into Magic essentia. */
public class TileFluxScrubber extends TileThaumcraft implements IEssentiaTransport {
    public int essentia = 0;
    public int charges = 0;
    public int power = 0;
    public EnumFacing facing = EnumFacing.DOWN;
    public int count = 0;
    private final ArrayList<BlockPos> checklist = new ArrayList<>();

    @Override public boolean isTicking() { return true; }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (count == 0) count = world.rand.nextInt(1000);
        if (world.isRemote) return;
        if (charges >= 4) {
            charges -= 4;
            if (world.rand.nextInt(4) == 0) { essentia = Math.min(4, essentia + 1); markDirty(); }
        }
        if (power < 5) power += VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.AIR, 10);
        if (power >= 5) checkFlux();
    }

    private void checkFlux() {
        int d = 16;
        if (checklist.isEmpty()) {
            for (int a = -d; a <= d; a++) for (int c = -d; c <= d; c++) for (int b = -d; b <= d; b++)
                checklist.add(pos.add(a, c, b));
            Collections.shuffle(checklist, world.rand);
        }
        int cc = 0;
        while (cc < 16 && !checklist.isEmpty()) {
            cc++;
            BlockPos p = checklist.remove(checklist.size() - 1);
            if (!world.isBlockLoaded(p) || world.isAirBlock(p)) continue;
            IBlockState s = world.getBlockState(p);
            if (s.getMaterial() != MaterialTaint.FLUX_GOO || !s.getPropertyKeys().contains(BlockFluidBase.LEVEL)) continue;
            if (pos.distanceSqToCenter(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) >= d * d) continue;
            power -= 5;
            int lmd = s.getValue(BlockFluidBase.LEVEL);
            if (lmd > 0) world.setBlockState(p, s.withProperty(BlockFluidBase.LEVEL, lmd - 1), 3);
            else world.setBlockToAir(p);
            MsgBlockSparkle.send(world, p, 14483711);
            charges++;
            markDirty();
            return;
        }
    }

    @Override public void readCustomNBT(NBTTagCompound t) { facing = EnumFacing.byIndex(t.getInteger("facing")); }
    @Override public void writeCustomNBT(NBTTagCompound t) { t.setInteger("facing", facing.getIndex()); }

    @Override
    public void readFromNBT(NBTTagCompound t) {
        super.readFromNBT(t);
        charges = t.getInteger("charges"); power = t.getInteger("power"); essentia = t.getInteger("essentia");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound t) {
        super.writeToNBT(t);
        t.setInteger("charges", charges); t.setInteger("power", power); t.setInteger("essentia", essentia);
        return t;
    }

    @Override public boolean isConnectable(EnumFacing face) { return face == facing; }
    @Override public boolean canOutputTo(EnumFacing face) { return face == facing; }
    @Override public boolean canInputFrom(EnumFacing face) { return false; }
    @Override public void setSuction(Aspect aspect, int amount) {}
    @Override public boolean renderExtendedTube() { return false; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public Aspect getSuctionType(EnumFacing face) { return null; }
    @Override public int getSuctionAmount(EnumFacing face) { return 0; }
    @Override public Aspect getEssentiaType(EnumFacing loc) { return Aspect.MAGIC; }
    @Override public int getEssentiaAmount(EnumFacing loc) { return essentia; }
    @Override public int addEssentia(Aspect aspect, int amount, EnumFacing loc) { return 0; }

    @Override
    public int takeEssentia(Aspect aspect, int amount, EnumFacing loc) {
        int re = Math.min(essentia, amount);
        essentia -= re;
        markDirty();
        return re;
    }
}
