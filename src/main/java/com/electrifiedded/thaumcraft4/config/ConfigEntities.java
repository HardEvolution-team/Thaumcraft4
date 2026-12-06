package com.electrifiedded.thaumcraft4.config;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.entities.EntityFallingTaint;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

/** TC4 ConfigEntities: TC4 names, network ids in TC4 order as the entities get ported. */
public final class ConfigEntities {
    private ConfigEntities() {}

    private static int id = 0;

    private static void reg(Class<? extends net.minecraft.entity.Entity> c, String name, int range, int freq, boolean vel) {
        EntityRegistry.registerModEntity(new ResourceLocation(Reference.MOD_ID, name), c, name, id++, Thaumcraft4.instance, range, freq, vel);
    }

    public static void init() {
        reg(EntityFallingTaint.class, "FallingTaint", 64, 3, true);
        reg(com.electrifiedded.thaumcraft4.entities.EntitySpecialItem.class, "SpecialItem", 64, 20, true);
    }
}
