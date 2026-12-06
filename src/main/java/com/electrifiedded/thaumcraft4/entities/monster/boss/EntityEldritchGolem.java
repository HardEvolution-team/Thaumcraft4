package com.electrifiedded.thaumcraft4.entities.monster.boss;

import com.electrifiedded.thaumcraft4.api.entities.IEldritchMob;
import com.electrifiedded.thaumcraft4.blocks.BlockLoot;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AILongRangeAttack;
import com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents;
import com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier;
import com.electrifiedded.thaumcraft4.entities.projectile.EntityGolemOrb;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** TC4 EntityEldritchGolem: iron-golem-sized boss; loses its head when it would die, then fires orb volleys and arcs lightning. */
public class EntityEldritchGolem extends EntityThaumcraftBoss implements IEldritchMob, IRangedAttackMob {
    private static final DataParameter<Byte> HEADLESS = EntityDataManager.createKey(EntityEldritchGolem.class, DataSerializers.BYTE);
    int beamCharge = 0;
    boolean chargingBeam = false;
    int arcing = 0;
    int ax, ay, az;
    private int attackTimer;
    private boolean ranged;

    public EntityEldritchGolem(World world) {
        super(world);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityLivingBase.class, 1.1, false));
        tasks.addTask(6, new EntityAIMoveTowardsRestriction(this, 0.8));
        tasks.addTask(7, new EntityAIWander(this, 0.8));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        setSize(1.75F, 3.5F);
        isImmuneToFire = true;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(HEADLESS, (byte) 0);
    }

    @Override
    public void generateName() {
        int t = (int) getEntityAttribute(ChampionEvents.CHAMPION_MOD).getAttributeValue();
        if (t >= 0 && t < ChampionModifier.mods.length) {
            try {
                setCustomNameTag(String.format(I18n.translateToLocal("entity.thaumcraft4.EldritchGolem.name"), ChampionModifier.mods[t].getModNameLocalized()));
            } catch (RuntimeException ignored) { }
        }
    }

    public boolean isHeadless() { return dataManager.get(HEADLESS) == 1; }
    public void setHeadless(boolean b) { dataManager.set(HEADLESS, (byte) (b ? 1 : 0)); }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) { super.writeEntityToNBT(nbt); nbt.setBoolean("headless", isHeadless()); }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        setHeadless(nbt.getBoolean("headless"));
        if (isHeadless()) makeHeadless();
    }

    @Override public float getEyeHeight() { return isHeadless() ? 3.33F : 3.0F; }
    @Override public int getTotalArmorValue() { return super.getTotalArmorValue() + 6; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(10.0);
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(250.0);
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_IRONGOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_IRONGOLEM_DEATH; }
    @Override protected void playStepSound(BlockPos pos, Block block) { playSound(SoundEvents.ENTITY_IRONGOLEM_STEP, 1.0F, 1.0F); }
    @Override public void setSwingingArms(boolean swing) {}

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        spawnTimer = 100;
        return super.onInitialSpawn(difficulty, data);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (attackTimer > 0) attackTimer--;
        if (motionX * motionX + motionZ * motionZ > 2.5000003E-7F && rand.nextInt(5) == 0) {
            BlockPos p = new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY - 0.2F), MathHelper.floor(posZ));
            IBlockState s = world.getBlockState(p);
            if (s.getMaterial() != net.minecraft.block.material.Material.AIR)
                world.spawnParticle(EnumParticleTypes.BLOCK_CRACK, posX + (rand.nextFloat() - 0.5) * width, getEntityBoundingBox().minY + 0.1, posZ + (rand.nextFloat() - 0.5) * width,
                        4.0 * (rand.nextFloat() - 0.5), 0.5, (rand.nextFloat() - 0.5) * 4.0, Block.getStateId(s));
            if (!world.isRemote && s.getBlock() instanceof BlockLoot) world.destroyBlock(p, true);
        }
        if (!world.isRemote) {
            BlockPos p = new BlockPos(MathHelper.floor(posX + motionX), MathHelper.floor(getEntityBoundingBox().minY), MathHelper.floor(posZ + motionZ));
            IBlockState s = world.getBlockState(p);
            float h = s.getBlockHardness(world, p);
            if (h >= 0.0F && h <= 0.15F) world.destroyBlock(p, true);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (!world.isRemote && damage > getHealth() && !isHeadless()) {
            setHeadless(true);
            spawnTimer = 100;
            double xx = MathHelper.cos(rotationYaw % 360.0F / 180.0F * (float) Math.PI) * 0.75F;
            double zz = MathHelper.sin(rotationYaw % 360.0F / 180.0F * (float) Math.PI) * 0.75F;
            world.createExplosion(this, posX + xx, posY + getEyeHeight(), posZ + zz, 2.0F, false);
            makeHeadless();
            return false;
        }
        return super.attackEntityFrom(source, damage);
    }

    void makeHeadless() {
        if (ranged) return;
        ranged = true;
        tasks.addTask(2, new AILongRangeAttack(this, 3.0, 1.0, 5, 5, 24.0F));
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (attackTimer > 0) return false;
        attackTimer = 10;
        world.setEntityState(this, (byte) 4);
        boolean flag = target.attackEntityFrom(DamageSource.causeMobDamage(this), (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue() * 0.75F);
        if (flag) {
            target.motionY += 0.2000000059604645;
            if (isHeadless()) target.addVelocity(-MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F) * 1.5F, 0.1, MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F) * 1.5F);
        }
        return flag;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float f) {
        if (canEntityBeSeen(target) && !chargingBeam && beamCharge > 0) {
            beamCharge -= 15 + rand.nextInt(5);
            getLookHelper().setLookPosition(target.posX, target.getEntityBoundingBox().minY + target.height / 2.0F, target.posZ, 30.0F, 30.0F);
            Vec3d v = getLook(1.0F);
            EntityGolemOrb blast = new EntityGolemOrb(world, this, target, false);
            blast.setPosition(blast.posX + v.x, blast.posY, blast.posZ + v.z);
            blast.shoot(target.posX + target.motionX - posX, target.posY - posY - target.height / 2.0F, target.posZ + target.motionZ - posZ, 0.66F, 5.0F);
            TC4Sounds.atEntity(this, "egattack", 1.0F, 1.0F + rand.nextFloat() * 0.1F);
            world.spawnEntity(blast);
        }
    }

    @Override
    public void handleStatusUpdate(byte b) {
        if (b == 4) {
            attackTimer = 10;
            playSound(SoundEvents.ENTITY_IRONGOLEM_ATTACK, 1.0F, 1.0F);
        } else if (b == 18) {
            spawnTimer = 150;
        } else if (b == 19) {
            if (arcing == 0) {
                float radius = 2.0F + rand.nextFloat() * 2.0F;
                double radians = Math.toRadians(rand.nextInt(360));
                int bx = MathHelper.floor(posX + radius * Math.cos(radians)), by = MathHelper.floor(posY), bz = MathHelper.floor(posZ + radius * Math.sin(radians));
                for (int c = 0; c < 5 && world.isAirBlock(new BlockPos(bx, by, bz)); by--) c++;
                if (world.isAirBlock(new BlockPos(bx, by + 1, bz)) && !world.isAirBlock(new BlockPos(bx, by, bz))) {
                    ax = bx; ay = by; az = bz;
                    arcing = 8 + rand.nextInt(5);
                    SoundEvent s = TC4Sounds.get("jacobs");
                    if (s != null) world.playSound(posX, posY, posZ, s, net.minecraft.util.SoundCategory.HOSTILE, 0.8F, 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.05F, false);
                }
            }
        } else super.handleStatusUpdate(b);
    }

    @Override
    public void onUpdate() {
        if (getSpawnTimer() == 150) world.setEntityState(this, (byte) 18);
        if (getSpawnTimer() > 0) heal(2.0F);
        super.onUpdate();
        if (world.isRemote) {
            if (isHeadless()) {
                float yaw = -renderYawOffset * (float) (Math.PI / 180.0) - (float) Math.PI;
                Vec3d v = new Vec3d(MathHelper.sin(yaw) * -1, 0, MathHelper.cos(yaw) * -1);
                if (rand.nextInt(20) == 0)
                    world.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK, posX + v.x + (rand.nextFloat() - rand.nextFloat()) / 2.0F, posY + getEyeHeight() - 0.25F, posZ + v.z + (rand.nextFloat() - rand.nextFloat()) / 2.0F, 0, 0, 0);
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, posX + v.x * 0.66, posY + getEyeHeight() - 0.75F, posZ + v.z * 0.66, 0.0, 0.01, 0.0);
                if (arcing > 0) {
                    double sx = posX, sy = posY + height / 2.0F, sz = posZ, tx = ax + 0.5, ty = ay + 1, tz = az + 0.5;
                    for (int i = 0; i <= 8; i++) {
                        double t = i / 8.0;
                        world.spawnParticle(EnumParticleTypes.CRIT_MAGIC, sx + (tx - sx) * t + (rand.nextFloat() - 0.5) * 0.4, sy + (ty - sy) * t + (rand.nextFloat() - 0.5) * 0.4, sz + (tz - sz) * t + (rand.nextFloat() - 0.5) * 0.4, 0, 0, 0);
                    }
                    arcing--;
                }
            }
        } else {
            if (isHeadless() && beamCharge <= 0) chargingBeam = true;
            if (isHeadless() && chargingBeam) {
                beamCharge++;
                world.setEntityState(this, (byte) 19);
                if (beamCharge == 150) chargingBeam = false;
            }
        }
    }

    public int getAttackTimer() { return attackTimer; }
}
