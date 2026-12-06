package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AICultistHurtByTarget;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

/** TC4 EntityCultistKnight (Crimson Knight): plate-armoured melee cultist. */
public class EntityCultistKnight extends EntityCultist {
    public EntityCultistKnight(World world) {
        super(world);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityLivingBase.class, 1.0, false));
        tasks.addTask(4, new EntityAIRestrictOpenDoor(this));
        tasks.addTask(5, new EntityAIOpenDoor(this, true));
        tasks.addTask(6, new EntityAIMoveTowardsRestriction(this, 0.8));
        tasks.addTask(7, new EntityAIWander(this, 0.8));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new AICultistHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(36.0);
    }

    @Override
    protected void addRandomArmor() {
        equip(EntityEquipmentSlot.HEAD, "itemHelmetCultistPlate");
        equip(EntityEquipmentSlot.CHEST, "itemChestCultistPlate");
        equip(EntityEquipmentSlot.LEGS, "itemLegsCultistPlate");
        equip(EntityEquipmentSlot.FEET, "itemBootsCultist");
        if (rand.nextFloat() < (world.getDifficulty() == EnumDifficulty.HARD ? 0.05F : 0.01F)) {
            if (rand.nextInt(5) == 0) {
                equip(EntityEquipmentSlot.MAINHAND, "itemSwordVoid");
                equip(EntityEquipmentSlot.HEAD, "itemHelmetCultistRobe");
            } else {
                equip(EntityEquipmentSlot.MAINHAND, "itemSwordThaumium");
                if (rand.nextBoolean()) setItemStackToSlot(EntityEquipmentSlot.HEAD, ItemStack.EMPTY);
            }
        }
        if (getHeldItemMainhand().isEmpty()) setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
    }

    @Override
    protected void enchantEquipment() {
        float f = world.getDifficultyForLocation(getPosition()).getClampedAdditionalDifficulty();
        if (!getHeldItemMainhand().isEmpty() && rand.nextFloat() < 0.25F * f)
            EnchantmentHelper.addRandomEnchantment(rand, getHeldItemMainhand(), (int) (5.0F + f * rand.nextInt(18)), false);
    }
}
