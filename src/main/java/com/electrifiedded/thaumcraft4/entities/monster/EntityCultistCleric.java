package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AICultistHurtByTarget;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AILongRangeAttack;
import com.electrifiedded.thaumcraft4.entities.ai.misc.AIAltarFocus;
import com.electrifiedded.thaumcraft4.entities.projectile.EntityGolemOrb;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** TC4 EntityCultistCleric (Crimson Cleric): robed caster, red golem orbs / blaze fireballs; ritualists chant at altars. */
public class EntityCultistCleric extends EntityCultist implements IRangedAttackMob, IEntityAdditionalSpawnData {
    private static final DataParameter<Byte> FLAGS = EntityDataManager.createKey(EntityCultistCleric.class, DataSerializers.BYTE);

    public EntityCultistCleric(World world) {
        super(world);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new AIAltarFocus(this));
        tasks.addTask(2, new AILongRangeAttack(this, 2.0, 1.0, 20, 40, 24.0F));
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
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(30.0);
    }

    @Override
    protected void addRandomArmor() {
        equip(EntityEquipmentSlot.HEAD, "itemHelmetCultistRobe");
        equip(EntityEquipmentSlot.CHEST, "itemChestCultistRobe");
        equip(EntityEquipmentSlot.LEGS, "itemLegsCultistRobe");
        if (rand.nextFloat() < (world.getDifficulty() == EnumDifficulty.HARD ? 0.3F : 0.1F)) equip(EntityEquipmentSlot.FEET, "itemBootsCultist");
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase t, float f) {
        double d0 = t.posX - posX;
        double d1 = t.getEntityBoundingBox().minY + t.height / 2.0F - (posY + height / 2.0F);
        double d2 = t.posZ - posZ;
        swingArm(EnumHand.MAIN_HAND);
        if (rand.nextFloat() > 0.66F) {
            EntityGolemOrb blast = new EntityGolemOrb(world, this, t, true);
            blast.setPosition(blast.posX + blast.motionX / 2.0, blast.posY, blast.posZ + blast.motionZ / 2.0);
            blast.shoot(d0, d1 + 2.0, d2, 0.66F, 3.0F);
            SoundEvent s = TC4Sounds.get("egattack");
            if (s != null) playSound(s, 1.0F, 1.0F + rand.nextFloat() * 0.1F);
            world.spawnEntity(blast);
        } else {
            float f1 = MathHelper.sqrt(f) * 0.5F;
            world.playEvent(null, 1018, new BlockPos(this), 0);
            for (int i = 0; i < 3; i++) {
                EntitySmallFireball fb = new EntitySmallFireball(world, this, d0 + rand.nextGaussian() * f1, d1, d2 + rand.nextGaussian() * f1);
                fb.posY = posY + height / 2.0F + 0.5;
                world.spawnEntity(fb);
            }
        }
    }

    @Override public void setSwingingArms(boolean b) {}
    @Override protected boolean canDespawn() { return !getIsRitualist(); }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(FLAGS, (byte) 0);
    }

    public boolean getIsRitualist() { return (dataManager.get(FLAGS) & 1) != 0; }

    public void setIsRitualist(boolean b) {
        byte v = dataManager.get(FLAGS);
        dataManager.set(FLAGS, (byte) (b ? v | 1 : v & ~1));
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable(source)) return false;
        setIsRitualist(false);
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        dataManager.set(FLAGS, nbt.getByte("Flags"));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("Flags", dataManager.get(FLAGS));
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        BlockPos h = getHomePosition();
        data.writeInt(h.getX());
        data.writeInt(h.getY());
        data.writeInt(h.getZ());
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        setHomePosAndDistance(new BlockPos(data.readInt(), data.readInt(), data.readInt()), 8);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote && getIsRitualist()) {
            BlockPos h = getHomePosition();
            double d0 = h.getX() + 0.5 - posX, d1 = h.getY() + 1.5 - (posY + getEyeHeight()), d2 = h.getZ() + 0.5 - posZ;
            double d3 = MathHelper.sqrt(d0 * d0 + d2 * d2);
            float f = (float) (Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
            float f1 = (float) (-(Math.atan2(d1, d3) * 180.0 / Math.PI));
            rotationPitch = rot(rotationPitch, f1, 10.0F);
            rotationYawHead = rot(rotationYawHead, f, getVerticalFaceSpeed());
        }
    }

    private static float rot(float cur, float tgt, float max) {
        return cur + MathHelper.clamp(MathHelper.wrapDegrees(tgt - cur), -max, max);
    }

    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("chant"); }
    @Override public int getTalkInterval() { return 500; }
}
