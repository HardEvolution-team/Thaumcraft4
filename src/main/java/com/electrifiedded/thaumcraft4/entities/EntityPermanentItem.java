package com.electrifiedded.thaumcraft4.entities;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** TC4 EntityPermanentItem: a special item that never despawns (the runed tablet in the key room). */
public class EntityPermanentItem extends EntitySpecialItem {
    public EntityPermanentItem(World world) { super(world); lifespan = Integer.MAX_VALUE; }

    public EntityPermanentItem(World world, double x, double y, double z, ItemStack stack) {
        super(world, x, y, z, stack);
        lifespan = Integer.MAX_VALUE;
        motionX = (float) (Math.random() * 0.2F - 0.1F);
        motionY = 0.2F;
        motionZ = (float) (Math.random() * 0.2F - 0.1F);
    }
}
