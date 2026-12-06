package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Registers the Outer Lands dimension, loads/saves the labyrinth map and wires the MazeHooks used by the eldritch altar/lock. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class OuterLands {
    private OuterLands() {}

    public static void init() {
        WorldProviderOuter.TYPE = DimensionType.register("The Outer Lands", "_outer", TC4Config.dimensionOuterId, WorldProviderOuter.class, false);
        DimensionManager.registerDimension(TC4Config.dimensionOuterId, WorldProviderOuter.TYPE);
        MazeHooks.check = MazeHandler::mazesInRange;
        MazeHooks.start = (world, cx, cz, w, h, seed) -> new Thread(new MazeThread(cx, cz, w, h, seed), "TC4 maze").start();
        MazeHooks.boss = BossRooms::spawn;
    }

    @SubscribeEvent
    public static void load(WorldEvent.Load e) {
        World w = e.getWorld();
        if (!w.isRemote && w.provider.getDimension() == 0) MazeHandler.loadMaze(w);
    }

    @SubscribeEvent
    public static void save(WorldEvent.Save e) {
        World w = e.getWorld();
        if (!w.isRemote && w.provider.getDimension() == 0) MazeHandler.saveMaze(w);
    }
}
