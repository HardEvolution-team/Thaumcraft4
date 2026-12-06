package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.misc.AIConvertGrass;
import com.electrifiedded.thaumcraft4.util.MobFX;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** TC4 EntityTaintSheep: turns grass into fibrous taint while grazing, shears purple wool. */
public class EntityTaintSheep extends EntityMob implements IShearable, ITaintedMob {
    private static final DataParameter<Byte> FLAGS = EntityDataManager.createKey(EntityTaintSheep.class, DataSerializers.BYTE);
    private int sheepTimer;
    private final AIConvertGrass convertGrass = new AIConvertGrass(this);

    public EntityTaintSheep(World world) {
        super(world);
        setSize(0.9F, 1.3F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, convertGrass);
        tasks.addTask(3, new AIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityVillager.class, 1.0, true));
        tasks.addTask(6, new EntityAIWander(this, 1.0));
        tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(0, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityVillager.class, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25);
    }

    @Override protected boolean canDespawn() { return false; }
    @Override public int getTotalArmorValue() { return 1; }

    @Override
    protected void updateAITasks() {
        sheepTimer = convertGrass.getTimer();
        super.updateAITasks();
    }

    @Override
    public void onLivingUpdate() {
        if (world.isRemote) sheepTimer = Math.max(0, sheepTimer - 1);
        super.onLivingUpdate();
        if (world.isRemote && ticksExisted < 5) for (int a = 0; a < 10; a++) MobFX.sploosh(this);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(FLAGS, (byte) 0);
    }

    @Override @Nullable protected ResourceLocation getLootTable() { return null; }
    @Override protected void dropFewItems(boolean recentlyHit, int looting) { TaintMobs.drop(this, world.rand.nextInt(3) == 0); }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        if (id == 10) sheepTimer = 40;
        else super.handleStatusUpdate(id);
    }

    /** head height while grazing (vanilla getHeadRotationPointY) */
    @SideOnly(Side.CLIENT)
    public float getHeadRotationPointY(float pt) {
        if (sheepTimer <= 0) return 0.0F;
        if (sheepTimer >= 4 && sheepTimer <= 36) return 1.0F;
        return sheepTimer < 4 ? (sheepTimer - pt) / 4.0F : -(sheepTimer - 40 - pt) / 4.0F;
    }

    /** head pitch while grazing (vanilla getHeadRotationAngleX) */
    @SideOnly(Side.CLIENT)
    public float getHeadRotationAngleX(float pt) {
        if (sheepTimer > 4 && sheepTimer <= 36) {
            float f = (sheepTimer - 4 - pt) / 32.0F;
            return (float) (Math.PI / 5) + 0.2199115F * MathHelper.sin(f * 28.7F);
        }
        return sheepTimer > 0 ? (float) (Math.PI / 5) : rotationPitch * 0.017453292F;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setBoolean("Sheared", getSheared());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        setSheared(nbt.getBoolean("Sheared"));
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_SHEEP_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_SHEEP_AMBIENT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_SHEEP_AMBIENT; }
    @Override protected void playStepSound(BlockPos pos, Block b) { playSound(SoundEvents.ENTITY_SHEEP_STEP, 0.15F, 1.0F); }
    @Override protected float getSoundPitch() { return 0.7F; }

    public boolean getSheared() { return (dataManager.get(FLAGS) & 16) != 0; }

    public void setSheared(boolean b) {
        byte v = dataManager.get(FLAGS);
        dataManager.set(FLAGS, (byte) (b ? v | 16 : v & ~16));
    }

    @Override public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) { return !getSheared(); }

    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
        List<ItemStack> ret = new ArrayList<>();
        setSheared(true);
        int i = 1 + rand.nextInt(3);
        for (int j = 0; j < i; j++) ret.add(new ItemStack(Blocks.WOOL, 1, 10));
        return ret;
    }
}
