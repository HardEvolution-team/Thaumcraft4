package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** TC4 EntityGiantBrainyZombie: grows with anger (1..2) when hurt, slowly calms down; size and damage follow the anger. */
public class EntityGiantBrainyZombie extends EntityBrainyZombie {
    private static final DataParameter<Float> ANGER = EntityDataManager.createKey(EntityGiantBrainyZombie.class, DataSerializers.FLOAT);

    public EntityGiantBrainyZombie(World world) {
        super(world);
        experienceValue = 15;
        multiplySize(1.2F + getAnger());
        tasks.addTask(2, new EntityAILeapAtTarget(this, 0.4F));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (getAnger() > 1.0F) {
            setAnger(getAnger() - 0.002F);
            multiplySize(1.2F + getAnger());
        }
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0F + (getAnger() - 1.0F) * 5.0F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(ANGER, 1.0F);
    }

    public float getAnger() { return dataManager.get(ANGER); }
    public void setAnger(float f) { dataManager.set(ANGER, f); }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        setAnger(Math.min(2.0F, getAnger() + 0.1F));
        return super.attackEntityFrom(src, amount);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(60.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(7.0);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        for (int a = 0; a < 12; a++) if (world.rand.nextBoolean()) dropItem(Items.ROTTEN_FLESH, 2);
        if (world.rand.nextInt(10) - looting <= 4) entityDropItem(new ItemStack(ConfigItems.itemZombieBrain), 2.0F);
    }

    @Override
    protected void dropRareDrop(int i) {
        switch (rand.nextInt(4)) {
            case 0 -> entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 2), 2.0F);
            case 1 -> dropItem(Items.CARROT, 1);
            case 2 -> dropItem(Items.POTATO, 1);
            default -> entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 6), 2.0F);
        }
    }
}
