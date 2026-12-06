package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityInhabitedZombie: crimson-armoured zombie that bursts into an Eldritch Crab (wearing the helm) on death. */
public class EntityInhabitedZombie extends EntityZombie {
    /** Cultist class (stage 12.3) for the zombie's hunting target task; set when cultists exist. */
    public static Class<? extends EntityLivingBase> cultistClass = null;

    public EntityInhabitedZombie(World world) {
        super(world);
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        if (cultistClass != null) targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, cultistClass, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0);
        getEntityAttribute(SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(0.0);
    }

    @Override public void onKillEntity(EntityLivingBase e) {}

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        float diff = world.getDifficulty() == EnumDifficulty.HARD ? 0.9F : 0.6F;
        setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(ResearchStacks.item("itemHelmetCultistPlate")));
        if (rand.nextFloat() <= diff) setItemStackToSlot(EntityEquipmentSlot.CHEST, new ItemStack(ResearchStacks.item("itemChestCultistPlate")));
        if (rand.nextFloat() <= diff) setItemStackToSlot(EntityEquipmentSlot.LEGS, new ItemStack(ResearchStacks.item("itemLegsCultistPlate")));
        return data;
    }

    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {}
    @Override protected void dropEquipment(boolean recentlyHit, int looting) {}

    @Override
    protected void onDeathUpdate() {
        if (!world.isRemote) {
            Entity crab = EntityList.createEntityByIDFromName(new ResourceLocation("thaumcraft4", "EldritchCrab"), world);
            if (crab != null) {
                crab.setPositionAndRotation(posX, posY + getEyeHeight(), posZ, rotationYaw, rotationPitch);
                if (crab instanceof EntityEldritchCrab) ((EntityEldritchCrab) crab).setHelm(true);
                world.spawnEntity(crab);
            }
            if ((recentlyHit > 0 || isPlayer()) && canDropLoot() && world.getGameRules().getBoolean("doMobLoot")) {
                int i = getExperiencePoints(attackingPlayer);
                while (i > 0) {
                    int j = EntityXPOrb.getXPSplit(i);
                    i -= j;
                    world.spawnEntity(new EntityXPOrb(world, posX, posY, posZ, j));
                }
            }
        }
        for (int i = 0; i < 20; i++)
            world.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, posX + rand.nextFloat() * width * 2.0F - width, posY + rand.nextFloat() * height,
                    posZ + rand.nextFloat() * width * 2.0F - width, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02);
        setDead();
    }

    @Override public void onDeath(DamageSource src) {}

    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("crabtalk"); }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.ENTITY_HOSTILE_HURT; }

    @Override
    public boolean getCanSpawnHere() {
        return world.getEntitiesWithinAABB(EntityInhabitedZombie.class, getEntityBoundingBox().grow(32.0, 16.0, 32.0)).isEmpty() && super.getCanSpawnHere();
    }
}
