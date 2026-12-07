package com.electrifiedded.thaumcraft4.events;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.tiles.TileSensor;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** feeds the Arcane Ear: note block plays are collected for one world tick */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class EarEvents {
    private EarEvents() {}

    @SubscribeEvent
    public static void noteEvent(NoteBlockEvent.Play e) {
        if (!e.getWorld().isRemote) TileSensor.record(e.getWorld(), e.getPos(), e.getInstrument().ordinal(), e.getVanillaNoteId());
    }

    @SubscribeEvent
    public static void worldTick(TickEvent.WorldTickEvent e) {
        if (e.phase == TickEvent.Phase.END && !e.world.isRemote) TileSensor.noteBlockEvents.remove(e.world);
    }
}
