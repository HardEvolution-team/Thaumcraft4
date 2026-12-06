package com.electrifiedded.thaumcraft4.world.dim;

import net.minecraft.world.World;

/** Late hooks of the Outer Lands (13.4) used by the eldritch altar/ring/lock (13.3). */
public final class MazeHooks {
    private MazeHooks() {}

    public interface MazeCheck { boolean mazesInRange(int cx, int cz, int w, int h); }
    public interface MazeStart { void start(World world, int cx, int cz, int w, int h, long seed); }
    public interface BossSpawn { void spawn(World world, int lockX, int lockY, int lockZ); }

    public static MazeCheck check = (cx, cz, w, h) -> false;
    public static MazeStart start = (world, cx, cz, w, h, seed) -> {};
    public static BossSpawn boss = (world, x, y, z) -> {};
}
