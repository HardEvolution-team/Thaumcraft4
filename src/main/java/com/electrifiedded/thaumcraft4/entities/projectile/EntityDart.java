package com.electrifiedded.thaumcraft4.entities.projectile;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** TC4 EntityDart: arrow shot by mobs at a target (no pickup). */
public class EntityDart extends EntityArrow implements IEntityAdditionalSpawnData {
    private boolean first = true;

    public EntityDart(World world) { super(world); setSize(0.5F, 0.5F); }

    public EntityDart(World world, EntityLivingBase shooter, EntityLivingBase target, float velocity, float inaccuracy) {
        super(world, shooter);
        pickupStatus = PickupStatus.DISALLOWED;
        double dx = target.posX - shooter.posX, dy = target.getEntityBoundingBox().minY + target.height / 3.0F - posY, dz = target.posZ - shooter.posZ;
        double dist = MathHelper.sqrt(dx * dx + dz * dz);
        if (dist >= 1.0E-7) shoot(dx, dy + dist * 0.2, dz, velocity, inaccuracy);
    }

    @Override protected ItemStack getArrowStack() { return ItemStack.EMPTY; }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeDouble(motionX);
        data.writeDouble(motionY);
        data.writeDouble(motionZ);
        data.writeFloat(rotationYaw);
        data.writeFloat(rotationPitch);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        motionX = data.readDouble();
        motionY = data.readDouble();
        motionZ = data.readDouble();
        rotationYaw = data.readFloat();
        rotationPitch = data.readFloat();
    }

    @Override
    public void onUpdate() {
        if (first && world.isRemote) {
            first = false;
            for (int a = 0; a < 5; a++)
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, posX - motionX / 1.5, posY - motionY / 1.5, posZ - motionZ / 1.5,
                        motionX / 9.0 + rand.nextGaussian() * 0.01, motionY / 9.0 + rand.nextGaussian() * 0.01, motionZ / 9.0 + rand.nextGaussian() * 0.01);
        }
        super.onUpdate();
    }
}
