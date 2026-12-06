package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** TC4 EntityShockOrb: area magic damage, leaves short-lived "shock" airy blocks (BlockAiry meta 10). */
public class EntityShockOrb extends EntityThrowable {
    public int area = 4;
    public int damage = 5;

    public EntityShockOrb(World world) { super(world); }
    public EntityShockOrb(World world, EntityLivingBase thrower) { super(world, thrower); }

    @Override protected float getGravityVelocity() { return 0.05F; }

    private boolean seesPoint(double x, double y, double z) {
        return world.rayTraceBlocks(new Vec3d(x, y, z), new Vec3d(posX, posY, posZ), false) == null;
    }

    @Override
    protected void onImpact(RayTraceResult mop) {
        if (!world.isRemote) {
            for (Entity e : world.getEntitiesWithinAABBExcludingEntity(this, getEntityBoundingBox().grow(area))) {
                if (seesPoint(e.posX, e.posY, e.posZ)) e.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, getThrower()), damage);
            }
            for (int a = 0; a < 20; a++) {
                int xx = MathHelper.floor(posX) + rand.nextInt(area) - rand.nextInt(area);
                int yy = MathHelper.floor(posY) + area;
                int zz = MathHelper.floor(posZ) + rand.nextInt(area) - rand.nextInt(area);
                while (world.isAirBlock(new BlockPos(xx, yy, zz)) && yy > MathHelper.floor(posY) - area) yy--;
                BlockPos up = new BlockPos(xx, yy + 1, zz);
                if (world.isAirBlock(up) && !world.isAirBlock(new BlockPos(xx, yy, zz)) && world.getBlockState(up).getBlock() != ConfigBlocks.blockAiry
                        && seesPoint(xx + 0.5, yy + 1.5, zz + 0.5))
                    world.setBlockState(up, ConfigBlocks.blockAiry.getStateFromMeta(10), 3);
            }
        }
        MobFX.burst(world, posX, posY, posZ, 3.0F);
        TC4Sounds.local(world, posX, posY, posZ, "shock", 1.0F, 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
        setDead();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (ticksExisted > 500) setDead();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable(source)) return false;
        markVelocityChanged();
        if (source.getTrueSource() != null) {
            Vec3d v = source.getTrueSource().getLookVec();
            motionX = v.x * 0.9;
            motionY = v.y * 0.9;
            motionZ = v.z * 0.9;
            TC4Sounds.atEntity(this, "zap", 1.0F, 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
            return true;
        }
        return false;
    }
}
