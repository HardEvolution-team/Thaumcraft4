package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AICreeperSwell;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityTaintCreeper: weak blast (no block damage) that taints the living around and spreads taint biome + fibres. */
public class EntityTaintCreeper extends EntityMob implements ITaintedMob {
    private static final DataParameter<Integer> STATE = EntityDataManager.createKey(EntityTaintCreeper.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> POWERED = EntityDataManager.createKey(EntityTaintCreeper.class, DataSerializers.BOOLEAN);
    private int lastActiveTime;
    private int timeSinceIgnited;
    private int fuseTime = 30;
    private int explosionRadius = 3;

    public EntityTaintCreeper(World world) {
        super(world);
        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new AICreeperSwell(this));
        tasks.addTask(3, new EntityAIAvoidEntity<>(this, EntityOcelot.class, 6.0F, 1.0, 1.2));
        tasks.addTask(4, new AIAttackOnCollide(this, 1.0, false));
        tasks.addTask(5, new EntityAIWander(this, 1.0));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        targetTasks.addTask(2, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25);
    }

    @Override protected boolean canDespawn() { return false; }
    @Override public int getMaxFallHeight() { return getAttackTarget() == null ? 3 : 3 + (int) (getHealth() - 1.0F); }

    @Override
    public void fall(float distance, float mult) {
        super.fall(distance, mult);
        timeSinceIgnited = (int) (timeSinceIgnited + distance * 1.5F);
        if (timeSinceIgnited > fuseTime - 5) timeSinceIgnited = fuseTime - 5;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        if (dataManager.get(POWERED)) nbt.setBoolean("powered", true);
        nbt.setShort("Fuse", (short) fuseTime);
        nbt.setByte("ExplosionRadius", (byte) explosionRadius);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        dataManager.set(POWERED, nbt.getBoolean("powered"));
        if (nbt.hasKey("Fuse")) fuseTime = nbt.getShort("Fuse");
        if (nbt.hasKey("ExplosionRadius")) explosionRadius = nbt.getByte("ExplosionRadius");
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(STATE, -1);
        dataManager.register(POWERED, false);
    }

    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) { TaintMobs.drop(this, true); }

    @Override
    public void onUpdate() {
        if (isEntityAlive()) {
            lastActiveTime = timeSinceIgnited;
            int state = getCreeperState();
            if (state > 0 && timeSinceIgnited == 0) playSound(SoundEvents.ENTITY_CREEPER_PRIMED, 1.0F, 0.5F);
            timeSinceIgnited += state;
            if (timeSinceIgnited < 0) timeSinceIgnited = 0;
            if (timeSinceIgnited >= 30) {
                timeSinceIgnited = 30;
                if (!world.isRemote) {
                    world.createExplosion(this, posX, posY + height / 2.0F, posZ, 1.5F, false);
                    for (EntityLivingBase el : world.getEntitiesWithinAABB(EntityLivingBase.class, getEntityBoundingBox().grow(6.0))) {
                        if (!(el instanceof ITaintedMob) && !el.isEntityUndead() && TC4Potions.FLUX_TAINT != null)
                            el.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 100, 0, false, true));
                    }
                    int x = (int) posX, y = (int) posY, z = (int) posZ;
                    for (int a = 0; a < 10; a++) {
                        int xx = x + (int) ((rand.nextFloat() - rand.nextFloat()) * 5.0F);
                        int zz = z + (int) ((rand.nextFloat() - rand.nextFloat()) * 5.0F);
                        BlockPos col = new BlockPos(xx, y, zz);
                        if (world.rand.nextBoolean() && TC4Biomes.biomeTaint != null && world.getBiome(col) != TC4Biomes.biomeTaint) {
                            WorldUtils.setBiomeAt(world, xx, zz, TC4Biomes.biomeTaint);
                            if (world.getBlockState(col.down()).isNormalCube() && world.getBlockState(col).getBlock().isReplaceable(world, col))
                                world.setBlockState(col, LegacyMetaBlock.state(ConfigBlocks.blockTaintFibres, 0), 3);
                        }
                    }
                    setDead();
                } else {
                    for (int a = 0; a < 100; a++) MobFX.taintsplosion(this);
                }
            }
        }
        super.onUpdate();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote && ticksExisted < 5) for (int a = 0; a < 10; a++) MobFX.sploosh(this);
    }

    public float getCreeperFlashIntensity(float pt) {
        return (lastActiveTime + (timeSinceIgnited - lastActiveTime) * pt) / 28.0F;
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_CREEPER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_CREEPER_DEATH; }
    @Override protected float getSoundPitch() { return 0.7F; }
    @Override public boolean attackEntityAsMob(Entity e) { return true; }
    public int getCreeperState() { return dataManager.get(STATE); }
    public void setCreeperState(int s) { dataManager.set(STATE, s); }
}
