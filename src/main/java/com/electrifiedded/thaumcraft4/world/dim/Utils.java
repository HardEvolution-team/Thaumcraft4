package com.electrifiedded.thaumcraft4.world.dim;

import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/** The bits of TC4 Utils the maze generators use. */
final class Utils {
    private Utils() {}

    static boolean getBit(int value, int bit) { return (value & 1 << bit) != 0; }
    static int setBit(int value, int bit) { return value | 1 << bit; }
    static void setBiomeAt(World w, int x, int z, Biome b) { com.electrifiedded.thaumcraft4.world.WorldUtils.setBiomeAt(w, x, z, b); }
}
