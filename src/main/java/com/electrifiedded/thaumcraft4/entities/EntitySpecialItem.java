package com.electrifiedded.thaumcraft4.entities;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** TC4 EntitySpecialItem: floating item (cancels gravity), explosion-proof; rendered with light rays (RenderSpecialItem). */
public class EntitySpecialItem extends EntityItem {
    public EntitySpecialItem(World world, double x, double y, double z, ItemStack stack) {
        super(world);
        setSize(0.25F, 0.25F);
        setPosition(x, y, z);
        setItem(stack);
        rotationYaw = (float) (Math.random() * 360.0);
        motionX = (float) (Math.random() * 0.2F - 0.1F);
        motionY = 0.2F;
        motionZ = (float) (Math.random() * 0.2F - 0.1F);
    }

    public EntitySpecialItem(World world) {
        super(world);
        setSize(0.25F, 0.25F);
    }

    @Override
    public void onUpdate() {
        if (motionY > 0.0) motionY *= 0.9F;
        motionY += 0.04F;
        super.onUpdate();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return !source.isExplosion() && super.attackEntityFrom(source, amount);
    }
}
