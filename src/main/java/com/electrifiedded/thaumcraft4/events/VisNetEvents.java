package com.electrifiedded.thaumcraft4.events;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** TC4 EventHandlerWorld.worldUnload: forget the vis sources of an unloaded dimension. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class VisNetEvents {
    private VisNetEvents() {}

    @SubscribeEvent
    public static void onUnload(WorldEvent.Unload e) {
        VisNetHandler.clearWorld(e.getWorld().provider.getDimension());
    }
}
