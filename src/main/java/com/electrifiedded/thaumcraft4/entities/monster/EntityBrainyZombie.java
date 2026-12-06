package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityBrainyZombie: tougher zombie (25 hp, 5 dmg, +3 armour, no reinforcements) dropping zombie brains. */
public class EntityBrainyZombie extends EntityZombie {
    public EntityBrainyZombie(World world) {
        super(world);
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(25.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0);
        getEntityAttribute(SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(0.0);
    }

    @Override
    public int getTotalArmorValue() {
        return Math.min(20, super.getTotalArmorValue() + 3);
    }

    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        for (int a = 0; a < 3; a++) if (world.rand.nextBoolean()) dropItem(Items.ROTTEN_FLESH, 1);
        if (world.rand.nextInt(10) - looting <= 4) entityDropItem(new ItemStack(ConfigItems.itemZombieBrain), 1.5F);
    }

    /** 1.7 EntityLivingBase.onDeath: rare drop roll after a player hit. */
    @Override
    protected void dropLoot(boolean recentlyHit, int looting, DamageSource src) {
        super.dropLoot(recentlyHit, looting, src);
        if (recentlyHit) {
            int j = rand.nextInt(200) - looting;
            if (j < 5) dropRareDrop(j <= 0 ? 1 : 0);
        }
    }

    protected void dropRareDrop(int i) {}
}
