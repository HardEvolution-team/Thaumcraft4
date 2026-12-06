package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.ItemWispEssence;
import com.electrifiedded.thaumcraft4.network.MsgBlockZap;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import javax.annotation.Nullable;
import java.awt.Color;
import java.util.ArrayList;

/** TC4 EntityWisp: aspect-coloured floating zapper (ghast-style flight), drops wisp essence of its aspect. */
public class EntityWisp extends EntityFlying implements IMob {
    private static final DataParameter<String> TYPE = EntityDataManager.createKey(EntityWisp.class, DataSerializers.STRING);

    public int courseChangeCooldown = 0;
    public double waypointX, waypointY, waypointZ;
    private Entity targetedEntity = null;
    private int aggroCooldown = 0;
    public int prevAttackCounter = 0;
    public int attackCounter = 0;

    public EntityWisp(World world) {
        super(world);
        setSize(0.9F, 0.9F);
        experienceValue = 5;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(22.0);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0);
    }

    @Override protected boolean canTriggerWalking() { return false; }
    @Override protected int decreaseAirSupply(int air) { return air; }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        if (src.getImmediateSource() instanceof EntityLivingBase) {
            targetedEntity = src.getImmediateSource();
            aggroCooldown = 200;
        }
        if (src.getTrueSource() instanceof EntityLivingBase) {
            targetedEntity = src.getTrueSource();
            aggroCooldown = 200;
        }
        return super.attackEntityFrom(src, amount);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(TYPE, "");
    }

    @Override
    public void onDeath(DamageSource src) {
        super.onDeath(src);
        if (world.isRemote) MobFX.burst(world, posX, posY + 0.45F, posZ, 1.0F);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote && ticksExisted <= 1) MobFX.burst(world, posX, posY + 0.45F, posZ, 1.0F);
        if (world.isRemote && world.rand.nextBoolean() && Aspect.getAspect(getType()) != null) {
            Color c = new Color(Aspect.getAspect(getType()).getColor());
            MobFX.wisp(world, posX + (rand.nextFloat() - rand.nextFloat()) * 0.7F, posY + 0.45F + (rand.nextFloat() - rand.nextFloat()) * 0.7F,
                    posZ + (rand.nextFloat() - rand.nextFloat()) * 0.7F, c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F);
        }
    }

    public String getType() { return dataManager.get(TYPE); }
    public void setType(String t) { dataManager.set(TYPE, t); }

    @Override
    protected void updateAITasks() {
        if (!world.isRemote && Aspect.getAspect(getType()) == null) {
            Biome bg = world.getBiome(new BlockPos(MathHelper.ceil(posX), 0, MathHelper.ceil(posZ)));
            if (bg == TC4Biomes.biomeEerie) {
                Aspect[] eerie = {Aspect.DARKNESS, Aspect.UNDEAD, Aspect.ENTROPY, Aspect.ELDRITCH, Aspect.POISON, Aspect.DEATH};
                setType(eerie[rand.nextInt(6)].getTag());
            } else if (world.rand.nextInt(10) != 0) {
                java.util.List<Aspect> as = Aspect.getPrimalAspects();
                setType(as.get(world.rand.nextInt(as.size())).getTag());
            } else {
                java.util.List<Aspect> as = Aspect.getCompoundAspects();
                setType(as.get(world.rand.nextInt(as.size())).getTag());
            }
        }
        if (!world.isRemote && world.getDifficulty() == EnumDifficulty.PEACEFUL) setDead();

        prevAttackCounter = attackCounter;
        double attackrange = 16.0;
        double d = waypointX - posX, d1 = waypointY - posY, d2 = waypointZ - posZ;
        double d3 = d * d + d1 * d1 + d2 * d2;
        if (d3 < 1.0 || d3 > 3600.0) {
            waypointX = posX + (rand.nextFloat() * 2.0F - 1.0F) * 16.0;
            waypointY = posY + (rand.nextFloat() * 2.0F - 1.0F) * 16.0;
            waypointZ = posZ + (rand.nextFloat() * 2.0F - 1.0F) * 16.0;
        }
        if (courseChangeCooldown-- <= 0) {
            courseChangeCooldown += rand.nextInt(5) + 2;
            d3 = MathHelper.sqrt(d3);
            if (isCourseTraversable(d3)) {
                motionX += d / d3 * 0.1;
                motionY += d1 / d3 * 0.1;
                motionZ += d2 / d3 * 0.1;
            } else {
                waypointX = posX;
                waypointY = posY;
                waypointZ = posZ;
            }
        }
        if (targetedEntity != null && targetedEntity.isDead) targetedEntity = null;
        aggroCooldown--;
        if (world.rand.nextInt(1000) == 0 && (targetedEntity == null || aggroCooldown-- <= 0)) {
            targetedEntity = world.getNearestAttackablePlayer(this, 16.0, 16.0);
            if (targetedEntity != null) aggroCooldown = 50;
        }
        if (targetedEntity != null && targetedEntity.getDistanceSq(this) < attackrange * attackrange) {
            double d5 = targetedEntity.posX - posX;
            double d7 = targetedEntity.posZ - posZ;
            renderYawOffset = rotationYaw = -((float) Math.atan2(d5, d7)) * 180.0F / 3.141593F;
            if (canEntityBeSeen(targetedEntity)) {
                attackCounter++;
                if (attackCounter == 20) {
                    TC4Sounds.atEntity(this, "zap", 1.0F, 1.1F);
                    MsgBlockZap.send(world, (float) posX, (float) (posY + height / 2), (float) posZ, (float) targetedEntity.posX,
                            (float) (targetedEntity.posY + targetedEntity.height / 2), (float) targetedEntity.posZ);
                    float damage = (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
                    if (!(Math.abs(targetedEntity.motionX) > 0.1F) && !(Math.abs(targetedEntity.motionY) > 0.1F)
                            && !(Math.abs(targetedEntity.motionZ) > 0.1F)) {
                        if (world.rand.nextFloat() < 0.66F) targetedEntity.attackEntityFrom(DamageSource.causeMobDamage(this), damage + 1.0F);
                    } else if (world.rand.nextFloat() < 0.4F) {
                        targetedEntity.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
                    }
                    attackCounter = -20 + world.rand.nextInt(20);
                }
            } else if (attackCounter > 0) {
                attackCounter--;
            }
        } else {
            renderYawOffset = rotationYaw = -((float) Math.atan2(motionX, motionZ)) * 180.0F / 3.141593F;
            if (attackCounter > 0) attackCounter--;
        }
    }

    private boolean isCourseTraversable(double d3) {
        double d4 = (waypointX - posX) / d3, d5 = (waypointY - posY) / d3, d6 = (waypointZ - posZ) / d3;
        AxisAlignedBB bb = getEntityBoundingBox();
        for (int i = 1; i < d3; i++) {
            bb = bb.offset(d4, d5, d6);
            if (!world.getCollisionBoxes(this, bb).isEmpty()) return false;
        }
        BlockPos p = new BlockPos((int) waypointX, (int) waypointY, (int) waypointZ);
        if (world.getBlockState(p).getMaterial().isLiquid()) return false;
        for (int a = 0; a < 11; a++) if (!world.isAirBlock(p.down(a))) return true;
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("wisplive"); }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.BLOCK_FIRE_EXTINGUISH; }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("wispdead"); }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (Aspect.getAspect(getType()) != null) {
            ItemStack ess = new ItemStack(ConfigItems.itemWispEssence);
            ((ItemWispEssence) ess.getItem()).setAspects(ess, new AspectList().add(Aspect.getAspect(getType()), 2));
            entityDropItem(ess, 0.0F);
        }
    }

    @Override protected float getSoundVolume() { return 0.25F; }
    @Override protected boolean canDespawn() { return true; }

    @Override
    public boolean getCanSpawnHere() {
        int count = world.getEntitiesWithinAABB(EntityWisp.class, getEntityBoundingBox().grow(16.0)).size();
        return count < 8 && world.getDifficulty() != EnumDifficulty.PEACEFUL && isValidLightLevel() && super.getCanSpawnHere();
    }

    protected boolean isValidLightLevel() {
        BlockPos p = new BlockPos(posX, getEntityBoundingBox().minY, posZ);
        if (world.getLightFor(EnumSkyBlock.SKY, p) > rand.nextInt(32)) return false;
        int l = world.getLightFromNeighbors(p);
        if (world.isThundering()) {
            int i1 = world.getSkylightSubtracted();
            world.setSkylightSubtracted(10);
            l = world.getLightFromNeighbors(p);
            world.setSkylightSubtracted(i1);
        }
        return l <= rand.nextInt(8);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setString("Type", getType());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        setType(nbt.getString("Type"));
    }

    @Override public int getMaxSpawnedInChunk() { return 2; }
}
