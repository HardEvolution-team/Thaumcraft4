package com.electrifiedded.thaumcraft4.entities.monster.boss;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntitySpecialItem;
import com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents;
import com.electrifiedded.thaumcraft4.entities.monster.EntityTaintacle;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityTaintacleGiant: 6-block taintacle boss (always a champion, damage-capped, only the last one drops the pearl). */
public class EntityTaintacleGiant extends EntityTaintacle {
    private static final DataParameter<Integer> ANGER = EntityDataManager.createKey(EntityTaintacleGiant.class, DataSerializers.VARINT);
    private final BossInfoServer bossInfo = new BossInfoServer(getDisplayName(), BossInfo.Color.PURPLE, BossInfo.Overlay.PROGRESS);

    public EntityTaintacleGiant(World world) {
        super(world);
        setSize(1.1F, 6.0F);
        experienceValue = 20;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(ANGER, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(125.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(9.0);
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        ChampionEvents.makeChampion(this, true);
        return data;
    }

    @Override public void setCustomNameTag(String n) { super.setCustomNameTag(n); bossInfo.setName(getDisplayName()); }
    @Override public void addTrackingPlayer(EntityPlayerMP p) { super.addTrackingPlayer(p); bossInfo.addPlayer(p); }
    @Override public void removeTrackingPlayer(EntityPlayerMP p) { super.removeTrackingPlayer(p); bossInfo.removePlayer(p); }
    public int getAnger() { return dataManager.get(ANGER); }
    public void setAnger(int a) { dataManager.set(ANGER, a); }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (getAnger() > 0) setAnger(getAnger() - 1);
        if (world.isRemote && rand.nextInt(15) == 0 && getAnger() > 0)
            world.spawnParticle(EnumParticleTypes.VILLAGER_ANGRY, posX + rand.nextFloat() * width - width / 2.0, getEntityBoundingBox().minY + height + rand.nextFloat() * 0.5,
                    posZ + rand.nextFloat() * width - width / 2.0, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02, rand.nextGaussian() * 0.02);
        if (!world.isRemote) {
            if (ticksExisted % 30 == 0) heal(1.0F);
            bossInfo.setPercent(getHealth() / getMaxHealth());
        }
    }

    @Override public boolean getCanSpawnHere() { return false; }
    @Override protected boolean canDespawn() { return false; }
    @Override public boolean canBreatheUnderwater() { return true; }
    @Override protected int decreaseAirSupply(int air) { return air; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (world.getEntitiesWithinAABB(EntityTaintacleGiant.class, getEntityBoundingBox().grow(48.0)).stream().noneMatch(e -> e != this && !e.isDead)) {
            EntitySpecialItem pearl = new EntitySpecialItem(world, posX, posY + height / 2.0F, posZ, new ItemStack(ConfigItems.itemEldritchObject, 1, 3));
            pearl.setPickupDelay(10);
            pearl.motionY = 0.1F;
            pearl.motionX = pearl.motionZ = 0.0;
            world.spawnEntity(pearl);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (!world.isRemote && damage > 35.0F) {
            if (getAnger() == 0) {
                addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 200, (int) (damage / 15.0F)));
                addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 200, (int) (damage / 40.0F)));
                addPotionEffect(new PotionEffect(MobEffects.SPEED, 200, (int) (damage / 40.0F)));
                setAnger(200);
                if (source.getTrueSource() instanceof EntityPlayer p) p.sendMessage(new TextComponentString(getName() + " ").appendSibling(new TextComponentTranslation("tc.boss.enrage")));
            }
            damage = 35.0F;
        }
        return super.attackEntityFrom(source, damage);
    }
}
