package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;

/** Shared bit of the TC4 taint creatures. */
final class TaintMobs {
    private TaintMobs() {}

    /** TC4: tainted tendril (resource 11) or taint goo (12), half each, when {@code drop} */
    static void drop(EntityLiving e, boolean drop) {
        if (drop) e.entityDropItem(new ItemStack(ConfigItems.itemResource, 1, e.world.rand.nextBoolean() ? 11 : 12), e.height / 2.0F);
    }
}
