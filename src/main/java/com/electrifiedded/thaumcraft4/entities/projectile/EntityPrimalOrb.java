package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

import java.util.Random;

/** TC4 EntityPrimalOrb: the primal focus' wobbling (or seeking) orb; big explosion, and may leave a node or taint. */
public class EntityPrimalOrb extends EntityThrowable implements IEntityAdditionalSpawnData {
    private static final float[][] COLORS = {{1.0F, 1.0F, 0.3F}, {1.0F, 0.3F, 0.2F}, {0.3F, 0.5F, 1.0F}, {0.3F, 0.9F, 0.3F}, {0.7F, 0.7F, 0.8F}, {0.3F, 0.3F, 0.3F}};
    int count = 0;
    boolean seeker = false;
    int oi = 0;

    public EntityPrimalOrb(World world) { super(world); }

    public EntityPrimalOrb(World world, EntityLivingBase thrower, boolean seeker) {
        super(world, thrower);
        this.seeker = seeker;
        oi = thrower.getEntityId();
        shoot(thrower, thrower.rotationPitch, thrower.rotationYaw, 0.0F, 0.5F, 1.0F);
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeBoolean(seeker); data.writeInt(oi); }
    @Override public void readSpawnData(ByteBuf data) { seeker = data.readBoolean(); oi = data.readInt(); }

    @Override protected float getGravityVelocity() { return 0.001F; }

    @Override
    public void onUpdate() {
        count++;
        if (world.getBlockState(new BlockPos(this)).getBlock() == Blocks.PORTAL) onImpact(new RayTraceResult(this));
        if (world.isRemote) {
            for (int a = 0; a < 7; a++) {
                float[] c = COLORS[a < 6 ? a : rand.nextInt(6)];
                MobFX.wisp(world, posX + (rand.nextFloat() - rand.nextFloat()) * 0.2, posY + (rand.nextFloat() - rand.nextFloat()) * 0.2,
                        posZ + (rand.nextFloat() - rand.nextFloat()) * 0.2, c[0], c[1], c[2]);
            }
        }
        Random rr = new Random(getEntityId() + count);
        if (ticksExisted > 20) {
            if (!seeker) {
                motionX += (rr.nextFloat() - rr.nextFloat()) * 0.01F;
                motionY += (rr.nextFloat() - rr.nextFloat()) * 0.01F;
                motionZ += (rr.nextFloat() - rr.nextFloat()) * 0.01F;
            } else {
                double d = Double.MAX_VALUE;
                Entity t = null;
                for (EntityLivingBase e : world.getEntitiesWithinAABB(EntityLivingBase.class, getEntityBoundingBox().grow(16.0))) {
                    if (e.getEntityId() != oi && !e.isDead) {
                        double dd = getDistanceSq(e);
                        if (dd < d) { d = dd; t = e; }
                    }
                }
                if (t != null) {
                    double dx = (t.posX - posX) / d, dy = (t.getEntityBoundingBox().minY + t.height * 0.9 - posY) / d, dz = (t.posZ - posZ) / d;
                    motionX = MathHelper.clamp(motionX + dx * 0.2, -0.2, 0.2);
                    motionY = MathHelper.clamp(motionY + dy * 0.2, -0.2, 0.2);
                    motionZ = MathHelper.clamp(motionZ + dz * 0.2, -0.2, 0.2);
                }
            }
        }
        super.onUpdate();
        if (ticksExisted > 5000) setDead();
    }

    @Override
    protected void onImpact(RayTraceResult mop) {
        if (world.isRemote) {
            for (int a = 0; a < 6; a++)
                for (int b = 0; b < 6; b++) {
                    float[] c = COLORS[b];
                    MobFX.wisp(world, posX + (rand.nextFloat() - rand.nextFloat()) * 0.5, posY + (rand.nextFloat() - rand.nextFloat()) * 0.5,
                            posZ + (rand.nextFloat() - rand.nextFloat()) * 0.5, c[0], c[1], c[2]);
                }
            return;
        }
        float specialchance = 1.0F, expl = 2.0F;
        if (mop.typeOfHit == RayTraceResult.Type.BLOCK && world.getBlockState(new BlockPos(this)).getBlock() == Blocks.PORTAL) {
            expl = 4.0F;
            specialchance = 10.0F;
        }
        world.createExplosion(null, posX, posY, posZ, expl, true);
        if (!seeker && rand.nextInt(100) <= specialchance) {
            if (rand.nextBoolean()) taintSplosion();
            else {
                BlockPos hp = mop.typeOfHit == RayTraceResult.Type.BLOCK ? mop.getBlockPos() : new BlockPos(this);
                ThaumcraftWorldGenerator.createRandomNodeAt(world, hp.getX(), hp.getY(), hp.getZ(), rand, false, false, true);
            }
        }
        setDead();
    }

    public void taintSplosion() {
        int x = (int) posX, z = (int) posZ;
        for (int a = 0; a < 10; a++) {
            int xx = x + (int) (rand.nextFloat() - rand.nextFloat() * 6.0F);
            int zz = z + (int) (rand.nextFloat() - rand.nextFloat() * 6.0F);
            if (rand.nextBoolean() && world.getBiome(new BlockPos(xx, 64, zz)) != TC4Biomes.biomeTaint) {
                WorldUtils.setBiomeAt(world, xx, zz, TC4Biomes.biomeTaint);
                int yy = world.getHeight(xx, zz);
                if (!world.isAirBlock(new BlockPos(xx, yy - 1, zz))) world.setBlockState(new BlockPos(xx, yy, zz), ConfigBlocks.blockTaintFibres.getStateFromMeta(0), 3);
            }
        }
    }
}
