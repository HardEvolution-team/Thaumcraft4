package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.util.CropUtils;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Collections;

/** TC4 TileArcaneLampGrowth: herba essentia = 100 charges; each tick schedules a growth tick for one plant within 6 blocks. */
public class TileArcaneLampGrowth extends TileArcaneLampEssentia {
    private boolean reserve;
    private BlockPos last = BlockPos.ORIGIN;
    private IBlockState lastState = Blocks.AIR.getDefaultState();
    private final ArrayList<BlockPos> checklist = new ArrayList<>();

    public TileArcaneLampGrowth() { charges = -1; }

    @Override protected Aspect aspect() { return Aspect.PLANT; }

    @Override
    public void updateEntity() {
        if (world.isRemote) return;
        if (charges <= 0) {
            if (reserve) { charges = 100; reserve = false; sync(); }
            else if (drawEssentia()) { charges = 100; sync(); }
        }
        if (!reserve && drawEssentia()) reserve = true;
        if (charges == 0) { charges = -1; sync(); }
        if (charges > 0) updatePlant();
    }

    boolean isPlant(BlockPos p) {
        IBlockState s = world.getBlockState(p);
        Material mat = s.getMaterial();
        return (s.getBlock() instanceof IGrowable || mat == Material.CACTUS || mat == Material.PLANTS) && mat != Material.GRASS;
    }

    private void updatePlant() {
        if (world.isBlockLoaded(last) && world.getBlockState(last) != lastState) {
            if (world.getClosestPlayer(last.getX(), last.getY(), last.getZ(), 32.0, false) != null) MsgBlockSparkle.send(world, last, 4259648);
            lastState = world.getBlockState(last);
        }
        int d = 6;
        if (checklist.isEmpty()) {
            for (int a = -d; a <= d; a++) for (int b = -d; b <= d; b++) checklist.add(pos.add(a, d, b));
            Collections.shuffle(checklist, world.rand);
        }
        BlockPos p = checklist.remove(0);
        if (!world.isBlockLoaded(p)) return;
        for (; p.getY() >= pos.getY() - d; p = p.down()) {
            if (!world.isAirBlock(p) && isPlant(p) && getDistanceSq(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) < d * d
                    && !CropUtils.isGrownCrop(world, p) && CropUtils.doesLampGrow(world, p)) {
                charges--;
                last = p;
                lastState = world.getBlockState(p);
                Block b = lastState.getBlock();
                world.scheduleUpdate(p, b, 1);
                // 1.12 crops grow on random ticks only: give one directly (TC4 1.7 updateTick == random tick)
                if (b.getTickRandomly()) b.randomTick(world, p, lastState, world.rand);
                return;
            }
        }
    }

    @Override
    public int getSuctionAmount(EnumFacing face) { return face != facing || reserve && charges > 0 ? 0 : 128; }

    @Override
    public void readCustomNBT(NBTTagCompound t) {
        facing = EnumFacing.byIndex(t.getInteger("orientation"));
        reserve = t.getBoolean("reserve");
        charges = t.getInteger("charges");
    }

    @Override
    public void writeCustomNBT(NBTTagCompound t) {
        t.setInteger("orientation", facing.getIndex());
        t.setBoolean("reserve", reserve);
        t.setInteger("charges", charges);
    }
}
