package com.electrifiedded.thaumcraft4.entities.projectile;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/** TC4 EntityBottleTaint: thrown bottle of taint; poisons living things around and starts a small tainted patch. */
public class EntityBottleTaint extends EntityThrowable {
    public EntityBottleTaint(World world) { super(world); }
    public EntityBottleTaint(World world, EntityLivingBase thrower) { super(world, thrower); }

    @Override protected float getGravityVelocity() { return 0.05F; }

    @Override
    protected void onImpact(RayTraceResult r) {
        if (!world.isRemote) {
            for (EntityLivingBase el : world.getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(posX, posY, posZ, posX, posY, posZ).grow(5.0))) {
                if (!(el instanceof ITaintedMob) && el.getCreatureAttribute() != EnumCreatureAttribute.UNDEAD)
                    el.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 100, 0, false, true));
            }
            int x = (int) posX, y = (int) posY, z = (int) posZ;
            for (int a = 0; a < 10; a++) {
                int xx = x + (int) ((rand.nextFloat() - rand.nextFloat()) * 5.0F);
                int zz = z + (int) ((rand.nextFloat() - rand.nextFloat()) * 5.0F);
                if (world.rand.nextBoolean() && world.getBiome(new BlockPos(xx, 64, zz)) != TC4Biomes.biomeTaint) {
                    WorldUtils.setBiomeAt(world, xx, zz, TC4Biomes.biomeTaint);
                    BlockPos below = new BlockPos(xx, y - 1, zz), at = new BlockPos(xx, y, zz);
                    if (world.getBlockState(below).isNormalCube() && world.getBlockState(at).getBlock().isReplaceable(world, at))
                        world.setBlockState(at, ConfigBlocks.blockTaintFibres.getStateFromMeta(0), 3);
                }
            }
            setDead();
        } else {
            for (int a = 0; a < 40; a++) MobFX.sploosh(world, (int) posX, (int) posY, (int) posZ);
        }
    }
}
