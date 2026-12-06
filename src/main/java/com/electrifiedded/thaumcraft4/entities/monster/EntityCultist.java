package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityCultist: base of the Crimson Cult (knight/cleric); a team, never attack each other. */
public class EntityCultist extends EntityMob {
    public EntityCultist(World world) {
        super(world);
        setSize(0.6F, 1.8F);
        experienceValue = 10;
        if (getNavigator() instanceof PathNavigateGround) ((PathNavigateGround) getNavigator()).setBreakDoors(true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0);
    }

    @Override public boolean canPickUpLoot() { return false; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        int r = rand.nextInt(10);
        if (r == 0) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 9), 1.5F);
        else if (r <= 1) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 17), 1.5F);
        else if (r <= 3 + looting) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 18), 1.5F);
    }

    /** TC4 dropRareDrop: eldritch object meta 1 (crimson rites) once stage 13 has it */
    @Override
    protected void dropLoot(boolean recentlyHit, int looting, net.minecraft.util.DamageSource src) {
        super.dropLoot(recentlyHit, looting, src);
        if (recentlyHit && rand.nextInt(200) - looting < 5) {
            Item eo = ResearchStacks.item("itemEldritchObject");
            if (eo != net.minecraft.init.Items.AIR) entityDropItem(new ItemStack(eo, 1, 1), 1.0F);
        }
    }

    protected void addRandomArmor() {}
    protected void enchantEquipment() {}

    /** a TC4 late-stage item in a slot; skipped while the item does not exist yet */
    protected void equip(EntityEquipmentSlot slot, String field) {
        Item i = ResearchStacks.item(field);
        if (i != net.minecraft.init.Items.AIR) setItemStackToSlot(slot, new ItemStack(i));
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance diff, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(diff, data);
        addRandomArmor();
        enchantEquipment();
        return data;
    }

    @Override protected boolean canDespawn() { return true; }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        if (nbt.hasKey("HomeD")) setHomePosAndDistance(new BlockPos(nbt.getInteger("HomeX"), nbt.getInteger("HomeY"), nbt.getInteger("HomeZ")), nbt.getInteger("HomeD"));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        if (hasHome() && getMaximumHomeDistance() > 0.0F) {
            nbt.setInteger("HomeD", (int) getMaximumHomeDistance());
            nbt.setInteger("HomeX", getHomePosition().getX());
            nbt.setInteger("HomeY", getHomePosition().getY());
            nbt.setInteger("HomeZ", getHomePosition().getZ());
        }
    }

    /** cultists and the praetor (boss, stage 13) are one team */
    public static Class<? extends Entity> leaderClass = null;

    @Override
    public boolean isOnSameTeam(Entity e) {
        return e instanceof EntityCultist || leaderClass != null && leaderClass.isInstance(e) || super.isOnSameTeam(e);
    }

    @Override
    public boolean canAttackClass(Class<? extends EntityLivingBase> c) {
        return !EntityCultist.class.isAssignableFrom(c) && (leaderClass == null || !leaderClass.isAssignableFrom(c)) && super.canAttackClass(c);
    }
}
