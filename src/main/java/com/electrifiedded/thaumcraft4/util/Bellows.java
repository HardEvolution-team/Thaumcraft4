package com.electrifiedded.thaumcraft4.util;

import com.electrifiedded.thaumcraft4.tiles.TileBellows;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 TileBellows.getBellows: number of unpowered arcane bellows next to a machine whose nozzle faces it. */
public final class Bellows {
    private Bellows() {}

    public static int count(World world, BlockPos pos, EnumFacing... dirs) { return TileBellows.getBellows(world, pos, dirs); }
}
