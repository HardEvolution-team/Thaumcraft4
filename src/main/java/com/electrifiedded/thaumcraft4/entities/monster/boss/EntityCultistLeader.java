package com.electrifiedded.thaumcraft4.entities.monster.boss;

import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AICultistHurtByTarget;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AILongRangeAttack;
import com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents;
import com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier;
import com.electrifiedded.thaumcraft4.entities.monster.*;
import com.electrifiedded.thaumcraft4.entities.projectile.EntityGolemOrb;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityCultistLeader (Crimson Praetor): armoured boss that fires orbs and heals the cultists around it. */
public class EntityCultistLeader extends EntityThaumcraftBoss implements IRangedAttackMob {
    private static final DataParameter<Byte> TITLE = EntityDataManager.createKey(EntityCultistLeader.class, DataSerializers.BYTE);
    private static final String[] TITLES = {"Alberic", "Anselm", "Bastian", "Beturian", "Chabier", "Chorache", "Chuse", "Dodorol", "Ebardo", "Ferrando", "Fertus", "Guillen", "Larpe", "Obano", "Zelipe"};

    public EntityCultistLeader(World world) {
        super(world);
        setSize(0.75F, 2.25F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new AILongRangeAttack(this, 16.0, 1.0, 30, 40, 24.0F));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityLivingBase.class, 1.1, false));
        tasks.addTask(6, new EntityAIMoveTowardsRestriction(this, 0.8));
        tasks.addTask(7, new EntityAIWander(this, 0.8));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new AICultistHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        experienceValue = 40;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32);
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(125.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(TITLE, (byte) 0);
    }

    @Override
    public void generateName() {
        int t = (int) getEntityAttribute(ChampionEvents.CHAMPION_MOD).getAttributeValue();
        if (t >= 0 && t < ChampionModifier.mods.length) {
            try {
                setCustomNameTag(String.format(I18n.translateToLocal("entity.thaumcraft4.CultistLeader.name").replace("%d", "%s"), getTitle(), ChampionModifier.mods[t].getModNameLocalized()));
            } catch (RuntimeException ignored) { }
        }
    }

    public String getTitle() { return TITLES[Math.floorMod(dataManager.get(TITLE), TITLES.length)]; }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) { super.writeEntityToNBT(nbt); nbt.setByte("title", dataManager.get(TITLE)); }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) { super.readEntityFromNBT(nbt); dataManager.set(TITLE, nbt.getByte("title")); }

    /** armour/weapon items come with stage 11; the slots stay empty until they exist */
    private void equip(EntityEquipmentSlot slot, String field) {
        Item i = ResearchStacks.item(field);
        if (i != Items.AIR) setItemStackToSlot(slot, new ItemStack(i));
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        equip(EntityEquipmentSlot.HEAD, "itemHelmetCultistLeaderPlate");
        equip(EntityEquipmentSlot.CHEST, "itemChestCultistLeaderPlate");
        equip(EntityEquipmentSlot.LEGS, "itemLegsCultistLeaderPlate");
        equip(EntityEquipmentSlot.FEET, "itemBootsCultist");
        equip(EntityEquipmentSlot.MAINHAND, world.getDifficulty() == EnumDifficulty.EASY ? "itemSwordVoid" : "itemSwordCrimson");
        ItemStack held = getHeldItemMainhand();
        float f = difficulty.getClampedAdditionalDifficulty();
        if (!held.isEmpty() && rand.nextFloat() < 0.5F * f) EnchantmentHelper.addRandomEnchantment(rand, held, (int) (7.0F + f * rand.nextInt(22)), false);
        dataManager.set(TITLE, (byte) rand.nextInt(TITLES.length));
        return super.onInitialSpawn(difficulty, data);
    }

    @Override public boolean isOnSameTeam(Entity e) { return e instanceof EntityCultist || e instanceof EntityCultistLeader; }

    @Override
    public boolean canAttackClass(Class<? extends EntityLivingBase> c) {
        return c != EntityCultistCleric.class && c != EntityCultistLeader.class && c != EntityCultistKnight.class && super.canAttackClass(c);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        entityDropItem(new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemLootbag, 1, 2), 1.5F);
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        for (EntityCultist e : world.getEntitiesWithinAABB(EntityCultist.class, new AxisAlignedBB(posX - 8, posY - 8, posZ - 8, posX + 8, posY + 8, posZ + 8)))
            if (!e.isPotionActive(MobEffects.REGENERATION)) e.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 60, 1));
    }

    @Override public void setSwingingArms(boolean swing) {}

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float f) {
        if (canEntityBeSeen(target)) {
            swingArm(EnumHand.MAIN_HAND);
            getLookHelper().setLookPosition(target.posX, target.getEntityBoundingBox().minY + target.height / 2.0F, target.posZ, 30.0F, 30.0F);
            EntityGolemOrb blast = new EntityGolemOrb(world, this, target, true);
            blast.setPosition(blast.posX + blast.motionX / 2.0, blast.posY, blast.posZ + blast.motionZ / 2.0);
            double d0 = target.posX - posX, d1 = target.getEntityBoundingBox().minY + target.height / 2.0F - (posY + height / 2.0F), d2 = target.posZ - posZ;
            blast.shoot(d0, d1 + 2.0, d2, 0.66F, 3.0F);
            TC4Sounds.atEntity(this, "egattack", 1.0F, 1.0F + rand.nextFloat() * 0.1F);
            world.spawnEntity(blast);
        }
    }
}
