package com.electrifiedded.thaumcraft4.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

/** Bits of TC4 EntityUtils the mobs use. */
public final class EntityUtils {
    private EntityUtils() {}

    /** TC4 setRecentlyHit: lets kills by summoned creatures still drop XP/rare loot. */
    public static void setRecentlyHit(EntityLivingBase e, int ticks) {
        try {
            ObfuscationReflectionHelper.setPrivateValue(EntityLivingBase.class, e, ticks, "field_70718_bc");
        } catch (Exception ignored) {
        }
    }
}
