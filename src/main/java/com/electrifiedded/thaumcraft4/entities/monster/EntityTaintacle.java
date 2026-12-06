package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.damagesource.DamageSourceThaumcraft;
import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.blocks.MaterialTaint;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.init.MobEffects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import javax.annotation.Nullable;

/** TC4 EntityTaintacle: rooted tentacle of the taint lands; lashes what comes near, raises small tendrils under far targets. */
public class EntityTaintacle extends EntityMob implements ITaintedMob {
    public float flailIntensity = 1.0F;
    protected Entity entityToAttack;
    public int attackTime;

    public EntityTaintacle(World world) {
        super(world);
        setSize(0.66F, 3.0F);
        experienceValue = 10;
    }

    @Override
    public boolean getCanSpawnHere() {
        BlockPos p = new BlockPos(MathHelper.floor(posX), MathHelper.floor(getEntityBoundingBox().minY), MathHelper.floor(posZ));
        boolean none = world.getEntitiesWithinAABB(EntityTaintacle.class, getEntityBoundingBox().grow(24.0, 8.0, 24.0)).isEmpty();
        IBlockState s = world.getBlockState(p);
        int md = LegacyMetaBlock.meta(s);
        boolean onTaint = (s.getBlock() == ConfigBlocks.blockTaintFibres && md == 0 || s.getBlock() == ConfigBlocks.blockTaint && md == 1)
                && world.getBiome(p) == TC4Biomes.biomeTaint;
        return none && onTaint && super.getCanSpawnHere();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(50.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0);
    }

    @Override public boolean canBeCollidedWith() { return true; }
    @Override public boolean canBePushed() { return true; }

    protected Entity findPlayerToAttack() {
        Entity entity = null;
        double distance = Double.MAX_VALUE;
        for (EntityLivingBase el : world.getEntitiesWithinAABB(EntityLivingBase.class,
                getEntityBoundingBox().grow(height * 6.0F, height * 3.0F, height * 6.0F))) {
            double d = el.getDistanceSq(this);
            if (el != this && !(el instanceof ITaintedMob) && d < distance) {
                distance = d;
                entity = el;
            }
        }
        return entity;
    }

    /** rooted: only falls */
    @Override
    public void move(MoverType type, double x, double y, double z) {
        super.move(type, 0.0, Math.min(0.0, y), 0.0);
    }

    @Override
    protected void updateAITasks() {
        if (entityToAttack != null) faceEntity(entityToAttack, 5.0F);
    }

    private boolean inTaint(BlockPos p) { return world.getBiome(p) == TC4Biomes.biomeTaint; }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (attackTime > 0) attackTime--;
        if (!world.isRemote && ticksExisted % 20 == 0 && !inTaint(new BlockPos(this))) damageEntity(DamageSource.STARVE, 1.0F);
        if (world.isRemote) {
            if (ticksExisted > height * 10.0F && (hurtTime > 0 || attackTime > 0 || entityToAttack != null && entityToAttack.getDistance(this) < height)) {
                if (flailIntensity < 3.0F) flailIntensity += 0.2F;
            } else if (flailIntensity > 1.0F) {
                flailIntensity -= 0.2F;
            }
            if (ticksExisted < height * 10.0F && onGround) MobFX.tentacleArise(this);
        }
        if (entityToAttack == null) {
            if (!world.isRemote) entityToAttack = findPlayerToAttack();
        } else if (entityToAttack.isEntityAlive() && getAgitationState()) {
            float f1 = entityToAttack.getDistance(this);
            if (!world.isRemote && canEntityBeSeen(entityToAttack)) attackEntity(entityToAttack, f1);
        } else {
            entityToAttack = null;
        }
    }

    protected void attackEntity(Entity e, float dist) {
        if (attackTime > 0) return;
        if (dist <= height && e.getEntityBoundingBox().maxY > getEntityBoundingBox().minY && e.getEntityBoundingBox().minY < getEntityBoundingBox().maxY) {
            attackTime = 20;
            attackEntityAsMob(e);
            SoundEvent s = TC4Sounds.get("tentacle");
            if (s != null) playSound(s, getSoundVolume(), getSoundPitch());
        } else if (dist > height && e.onGround && !(this instanceof EntityTaintacleSmall)) {
            spawnTentacles(e);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        float i = (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        if (isPotionActive(MobEffects.STRENGTH)) i += 3 << getActivePotionEffect(MobEffects.STRENGTH).getAmplifier();
        if (isPotionActive(MobEffects.WEAKNESS)) i -= 2 << getActivePotionEffect(MobEffects.WEAKNESS).getAmplifier();
        int j = 0;
        if (target instanceof EntityLivingBase) {
            i += EnchantmentHelper.getModifierForCreature(getHeldItemMainhand(), ((EntityLivingBase) target).getCreatureAttribute());
            j += EnchantmentHelper.getKnockbackModifier(this);
        }
        boolean flag = target.attackEntityFrom(DamageSourceThaumcraft.causeTentacleDamage(this), i);
        if (flag) {
            if (j > 0) {
                target.addVelocity(-MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F) * j * 0.5F, 0.1,
                        MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F) * j * 0.5F);
                motionX *= 0.6;
                motionZ *= 0.6;
            }
            int k = EnchantmentHelper.getFireAspectModifier(this);
            if (k > 0) target.setFire(k * 4);
            if (target instanceof EntityLivingBase) EnchantmentHelper.applyThornEnchantments((EntityLivingBase) target, this);
            EnchantmentHelper.applyArthropodEnchantments(this, target);
        }
        return flag;
    }

    protected void spawnTentacles(Entity e) {
        BlockPos p = new BlockPos(MathHelper.floor(e.posX), MathHelper.floor(e.getEntityBoundingBox().minY), MathHelper.floor(e.posZ));
        Biome b = world.getBiome(p);
        boolean eldritch = b == TC4Biomes.biomeEldritchLands && b != null;
        if (eldritch || b == TC4Biomes.biomeTaint
                && (world.getBlockState(p).getMaterial() == MaterialTaint.TAINT || world.getBlockState(p.down()).getMaterial() == MaterialTaint.TAINT)) {
            attackTime = 40 + world.rand.nextInt(20);
            EntityTaintacleSmall t = new EntityTaintacleSmall(world);
            t.setLocationAndAngles(e.posX + world.rand.nextFloat() - world.rand.nextFloat(), e.posY,
                    e.posZ + world.rand.nextFloat() - world.rand.nextFloat(), 0.0F, 0.0F);
            world.spawnEntity(t);
            SoundEvent s = TC4Sounds.get("tentacle");
            if (s != null) playSound(s, getSoundVolume(), getSoundPitch());
            if (eldritch && world.isAirBlock(p) && WorldUtils.isAdjacentToSolidBlock(world, p.getX(), p.getY(), p.getZ())) {
                WorldUtils.setBiomeAt(world, p.getX(), p.getZ(), TC4Biomes.biomeTaint);
                world.setBlockState(p, LegacyMetaBlock.state(ConfigBlocks.blockTaintFibres, world.rand.nextInt(4) == 0 ? 1 : 0), 3);
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource ds, float amount) {
        if (!(this instanceof EntityTaintacleSmall) && ds.getTrueSource() != null && getDistance(ds.getTrueSource()) > 16.0F && !world.isRemote)
            spawnTentacles(ds.getTrueSource());
        return super.attackEntityFrom(ds, amount);
    }

    public boolean getAgitationState() {
        return entityToAttack != null && entityToAttack.getDistanceSq(this) < height * 7.0F * (height * 7.0F);
    }

    public void faceEntity(Entity e, float max) {
        double d0 = e.posX - posX, d1 = e.posZ - posZ;
        float f2 = (float) (Math.atan2(d1, d0) * 180.0 / Math.PI) - 90.0F;
        float f3 = MathHelper.wrapDegrees(f2 - rotationYaw);
        rotationYaw += MathHelper.clamp(f3, -max, max);
    }

    @Override public int getTalkInterval() { return 200; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("roots"); }
    @Override protected float getSoundPitch() { return 1.3F - height / 10.0F; }
    @Override protected float getSoundVolume() { return height / 8.0F; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return TC4Sounds.get("tentacle"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("tentacle"); }
    @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEFINED; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) { TaintMobs.drop(this, true); }
}
