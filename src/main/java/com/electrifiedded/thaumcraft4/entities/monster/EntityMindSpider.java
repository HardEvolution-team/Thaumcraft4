package com.electrifiedded.thaumcraft4.entities.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityMindSpider: tiny spider that haunts a "viewer" (warp events); harmless ones vanish after 60 s. */
public class EntityMindSpider extends EntitySpider {
    private static final DataParameter<Boolean> HARMLESS = EntityDataManager.createKey(EntityMindSpider.class, DataSerializers.BOOLEAN);
    private static final DataParameter<String> VIEWER = EntityDataManager.createKey(EntityMindSpider.class, DataSerializers.STRING);
    private int lifeSpan = Integer.MAX_VALUE;

    public EntityMindSpider(World world) {
        super(world);
        setSize(0.3F, 0.3F);
        experienceValue = 1;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(1.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(HARMLESS, false);
        dataManager.register(VIEWER, "");
    }

    public String getViewer() { return dataManager.get(VIEWER); }
    public void setViewer(String p) { dataManager.set(VIEWER, p == null ? "" : p); }
    public boolean isHarmless() { return dataManager.get(HARMLESS); }

    public void setHarmless(boolean h) {
        if (h) lifeSpan = 1200;
        dataManager.set(HARMLESS, h);
    }

    @Override protected int getExperiencePoints(EntityPlayer p) { return isHarmless() ? 0 : super.getExperiencePoints(p); }
    @Override protected float getSoundPitch() { return 0.7F; }
    @Override public float getEyeHeight() { return 0.1F; }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote && ticksExisted > lifeSpan) setDead();
    }

    @Override
    public boolean attackEntityAsMob(net.minecraft.entity.Entity e) { return !isHarmless() && super.attackEntityAsMob(e); }

    @Override public boolean canAttackClass(Class<? extends net.minecraft.entity.EntityLivingBase> c) { return !isHarmless() && super.canAttackClass(c); }

    @Override
    public void setAttackTarget(@Nullable net.minecraft.entity.EntityLivingBase t) {
        super.setAttackTarget(isHarmless() ? null : t);
    }

    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) {}
    @Override public boolean doesEntityNotTriggerPressurePlate() { return true; }
    @Override protected boolean canTriggerWalking() { return false; }
    @Override public boolean isPotionApplicable(net.minecraft.potion.PotionEffect e) { return super.isPotionApplicable(e); }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        dataManager.set(HARMLESS, nbt.getByte("harmless") != 0);
        dataManager.set(VIEWER, nbt.getString("viewer"));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("harmless", (byte) (isHarmless() ? 1 : 0));
        nbt.setString("viewer", getViewer());
    }
}
