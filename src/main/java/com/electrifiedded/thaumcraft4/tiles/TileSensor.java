package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** TC4 TileSensor = Arcane Ear (wooden device meta 1): hears note blocks of the same pitch/instrument within 64 blocks and emits redstone for 10 ticks. */
public class TileSensor extends TileThaumcraft {
    public byte note = 0;
    public byte tone = 0;
    public int redstoneSignal = 0;
    /** note block events of this tick: {x, y, z, instrument ordinal, note} (filled by EarEvents, cleared at the end of the world tick) */
    public static final Map<World, List<int[]>> noteBlockEvents = new WeakHashMap<>();

    @Override public boolean isTicking() { return true; }

    @Override
    public void writeLegacyNBT(NBTTagCompound tag) {
        super.writeLegacyNBT(tag);
        tag.setByte("note", note);
        tag.setByte("tone", tone);
    }

    @Override
    public void readLegacyNBT(NBTTagCompound tag) {
        super.readLegacyNBT(tag);
        note = (byte) Math.max(0, Math.min(24, tag.getByte("note")));
        tone = tag.getByte("tone");
    }

    /** the client needs the signal to draw the lit ear */
    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setBoolean("on", redstoneSignal > 0);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        redstoneSignal = tag.getBoolean("on") ? 1 : 0;
    }

    @Override
    public void updateEntity() {
        if (world.isRemote) return;
        if (redstoneSignal > 0 && --redstoneSignal == 0) changed();
        List<int[]> events = noteBlockEvents.get(world);
        if (events == null) return;
        for (int[] d : events) {
            if (d[3] == tone && d[4] == note && pos.distanceSqToCenter(d[0] + 0.5, d[1] + 0.5, d[2] + 0.5) <= 4096.0) {
                triggerNote(world, pos, false);
                redstoneSignal = 10;
                changed();
                break;
            }
        }
    }

    private void changed() {
        IBlockState st = world.getBlockState(pos);
        world.notifyNeighborsOfStateChange(pos, ConfigBlocks.blockWoodenDevice, true);
        world.notifyNeighborsOfStateChange(pos.down(), ConfigBlocks.blockWoodenDevice, true);
        world.notifyBlockUpdate(pos, st, st, 3);
    }

    private static byte toneOf(World w, BlockPos pos) {
        Material m = w.getBlockState(pos.down()).getMaterial();
        if (m == Material.ROCK) return 1;
        if (m == Material.SAND) return 2;
        if (m == Material.GLASS) return 3;
        if (m == Material.WOOD) return 4;
        return 0;
    }

    public void updateTone() {
        tone = toneOf(world, pos);
    }

    public void changePitch() {
        note = (byte) ((note + 1) % 25);
        markDirty();
    }

    public void triggerNote(World w, BlockPos p, boolean sound) {
        if (w.getBlockState(p.up()).getMaterial() == Material.AIR)
            w.addBlockEvent(p, ConfigBlocks.blockWoodenDevice, sound ? toneOf(w, p) : -1, note);
    }

    public static void record(World w, BlockPos p, int instrument, int note) {
        noteBlockEvents.computeIfAbsent(w, k -> new ArrayList<>()).add(new int[]{p.getX(), p.getY(), p.getZ(), instrument, note});
    }
}
