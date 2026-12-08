package com.electrifiedded.thaumcraft4.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** TC4 "thaumcraft:name" sound strings -> thaumcraft4 sound events (looked up lazily, null-safe). */
public final class TC4Sounds {
    private TC4Sounds() {}

    public static SoundEvent get(String name) {
        ResourceLocation rl = name.indexOf(':') < 0 ? new ResourceLocation("thaumcraft4", name) : new ResourceLocation(name);
        return ForgeRegistries.SOUND_EVENTS.getValue(rl);
    }

    /** 1.7 world.playSoundAtEntity (server: heard by everybody incl. the entity) */
    public static void atEntity(Entity e, String name, float vol, float pitch) {
        SoundEvent s = get(name);
        if (s != null) e.world.playSound(null, e.posX, e.posY, e.posZ, s, SoundCategory.PLAYERS, vol, pitch);
    }

    /** 1.7 world.playSoundEffect(x, y, z, ...) at a block */
    public static void atEntityPos(World w, net.minecraft.util.math.BlockPos p, String name, float vol, float pitch) {
        SoundEvent s = get(name);
        if (s != null) w.playSound(null, p, s, SoundCategory.BLOCKS, vol, pitch);
    }

    /** 1.7 client world.playSound(x, y, z, name, vol, pitch, false) */
    public static void local(World w, double x, double y, double z, String name, float vol, float pitch) {
        SoundEvent s = get(name);
        if (s != null) w.playSound(x, y, z, s, SoundCategory.BLOCKS, vol, pitch, false);
    }

    /** 1.7 server world.playSoundEffect(x, y, z, name, vol, pitch): broadcast to nearby players */
    public static void at(World w, double x, double y, double z, String name, float vol, float pitch) {
        SoundEvent s = get(name);
        if (s != null) w.playSound(null, x, y, z, s, SoundCategory.NEUTRAL, vol, pitch);
    }
}
