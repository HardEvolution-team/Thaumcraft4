package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.util.MobFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** TC4 EntityAlumentum: thrown alumentum, explodes (power 1.66) on impact. Launch velocity 0.75 (set by the launcher). */
public class EntityAlumentum extends EntityThrowable {
    public EntityAlumentum(World world) { super(world); }
    public EntityAlumentum(World world, EntityLivingBase thrower) { super(world, thrower); }
    public EntityAlumentum(World world, double x, double y, double z) { super(world, x, y, z); }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote)
            for (int a = 0; a < 3; a++) {
                MobFX.wisp(world, posX + (rand.nextFloat() - rand.nextFloat()) * 0.3, posY + (rand.nextFloat() - rand.nextFloat()) * 0.3,
                        posZ + (rand.nextFloat() - rand.nextFloat()) * 0.3, 1.0F, 0.6F, 0.1F);
                MobFX.wisp(world, (posX + prevPosX) / 2.0 + (rand.nextFloat() - rand.nextFloat()) * 0.3, (posY + prevPosY) / 2.0 + (rand.nextFloat() - rand.nextFloat()) * 0.3,
                        (posZ + prevPosZ) / 2.0 + (rand.nextFloat() - rand.nextFloat()) * 0.3, 1.0F, 0.6F, 0.1F);
            }
    }

    @Override
    protected void onImpact(RayTraceResult r) {
        if (!world.isRemote) {
            world.createExplosion(null, posX, posY, posZ, 1.66F, world.getGameRules().getBoolean("mobGriefing"));
            setDead();
        }
    }
}
