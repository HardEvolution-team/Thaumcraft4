package com.electrifiedded.thaumcraft4.entities.monster.boss;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.entities.IEldritchMob;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.entities.IArmLift;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AIAttackOnCollide;
import com.electrifiedded.thaumcraft4.entities.ai.combat.AILongRangeAttack;
import com.electrifiedded.thaumcraft4.entities.mods.ChampionEvents;
import com.electrifiedded.thaumcraft4.entities.mods.ChampionModifier;
import com.electrifiedded.thaumcraft4.entities.monster.EntityCultist;
import com.electrifiedded.thaumcraft4.entities.monster.EntityEldritchGuardian;
import com.electrifiedded.thaumcraft4.entities.projectile.EntityEldritchOrb;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

import javax.annotation.Nullable;

/** TC4 EntityEldritchWarden: 3.5-block boss; orb volleys, a wither screech, and the Field Frenzy (invulnerable teleport home + expanding discharge rings) once its shield is gone. */
public class EntityEldritchWarden extends EntityThaumcraftBoss implements IRangedAttackMob, IEldritchMob, IArmLift {
    private static final DataParameter<Byte> TITLE = EntityDataManager.createKey(EntityEldritchWarden.class, DataSerializers.BYTE);
    private static final String[] TITLES = {"Aphoom-Zhah", "Basatan", "Chaugnar Faugn", "Mnomquah", "Nyogtha", "Oorn", "Shaikorth", "Rhan-Tegoth", "Rhogog",
            "Shudde M'ell", "Vulthoom", "Yag-Kosha", "Yibb-Tstll", "Zathog", "Zushakon"};
    boolean fieldFrenzy = false;
    int fieldFrenzyCounter = 0;
    boolean lastBlast = false;
    public float armLiftL = 0.0F, armLiftR = 0.0F;

    public EntityEldritchWarden(World world) {
        super(world);
        if (getNavigator() instanceof PathNavigateGround) ((PathNavigateGround) getNavigator()).setBreakDoors(true);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new AILongRangeAttack(this, 3.0, 1.0, 20, 40, 24.0F));
        tasks.addTask(3, new AIAttackOnCollide(this, EntityLivingBase.class, 1.1, false));
        tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 0.8));
        tasks.addTask(7, new EntityAIWander(this, 1.0));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityCultist.class, true));
        setSize(1.5F, 3.5F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(TITLE, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(200.0);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.33);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(10.0);
    }

    @Override
    public void generateName() {
        int t = (int) getEntityAttribute(ChampionEvents.CHAMPION_MOD).getAttributeValue();
        if (t >= 0 && t < ChampionModifier.mods.length) {
            try {
                setCustomNameTag(String.format(I18n.translateToLocal("entity.thaumcraft4.EldritchWarden.name").replace("%d", "%s"), getTitle(), ChampionModifier.mods[t].getModNameLocalized()));
            } catch (RuntimeException ignored) { }
        }
    }

    public String getTitle() { return TITLES[Math.floorMod(dataManager.get(TITLE), TITLES.length)]; }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) { super.writeEntityToNBT(nbt); nbt.setByte("title", dataManager.get(TITLE)); }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) { super.readEntityFromNBT(nbt); dataManager.set(TITLE, nbt.getByte("title")); }

    @Override public int getTotalArmorValue() { return super.getTotalArmorValue() + 4; }
    @Override public float getEyeHeight() { return 3.1F; }
    @Override public int getTalkInterval() { return 500; }
    @Override public float armLiftL() { return armLiftL; }
    @Override public float armLiftR() { return armLiftR; }
    @Override public boolean glowingHood() { return true; }
    @Override protected SoundEvent getAmbientSound() { return TC4Sounds.get("egidle"); }
    @Override protected SoundEvent getDeathSound() { return TC4Sounds.get("egdeath"); }
    @Override public boolean canAttackClass(Class<? extends EntityLivingBase> c) { return c != EntityEldritchGuardian.class && super.canAttackClass(c); }
    @Override public void setSwingingArms(boolean swing) {}

    @Override
    protected void updateAITasks() {
        if (fieldFrenzyCounter == 0) super.updateAITasks();
        else bossInfo.setPercent(getHealth() / getMaxHealth());
        if (hurtResistantTime <= 0 && ticksExisted % 25 == 0) {
            int bh = (int) (getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() * 0.66);
            if (getAbsorptionAmount() < bh) setAbsorptionAmount(getAbsorptionAmount() + 1.0F);
        }
    }

    @Override
    public void onUpdate() {
        if (getSpawnTimer() == 150) world.setEntityState(this, (byte) 18);
        super.onUpdate();
        if (world.isRemote) {
            if (armLiftL > 0.0F) armLiftL -= 0.05F;
            if (armLiftR > 0.0F) armLiftR -= 0.05F;
            MobFX.wisp(world, posX + (rand.nextFloat() - rand.nextFloat()) * 0.2F, posY + 0.25 * height, posZ + (rand.nextFloat() - rand.nextFloat()) * 0.2F, 0.4F, 0.1F, 0.6F);
            if (spawnTimer > 0) {
                float he = Math.max(1.0F, height * ((150 - spawnTimer) / 150.0F));
                for (int a = 0; a < 6; a++) {
                    double ang = rand.nextInt(360) * Math.PI / 180.0;
                    world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, posX + Math.cos(ang) * 1.2, getEntityBoundingBox().minY + rand.nextFloat() * he, posZ + Math.sin(ang) * 1.2, 0, 0.05, 0);
                }
            }
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        for (int l = 0; l < 4; l++) {
            int i = MathHelper.floor(posX + (l % 2 * 2 - 1) * 0.25F), j = MathHelper.floor(posY), k = MathHelper.floor(posZ + (l / 2 % 2 * 2 - 1) * 0.25F);
            if (world.isAirBlock(new BlockPos(i, j, k))) LegacyWorld.setBlock(world, i, j, k, ConfigBlocks.blockAiry, 11, 3);
        }
        if (!world.isRemote && fieldFrenzyCounter > 0) {
            if (fieldFrenzyCounter == 150) teleportHome();
            performFieldFrenzy();
        }
    }

    private void performFieldFrenzy() {
        if (fieldFrenzyCounter < 121 && fieldFrenzyCounter % 10 == 0) {
            world.setEntityState(this, (byte) 17);
            double radius = (150 - fieldFrenzyCounter) / 8.0;
            int d = 1 + fieldFrenzyCounter / 8;
            int i = MathHelper.floor(posX), j = MathHelper.floor(posY), k = MathHelper.floor(posZ);
            for (int q = 0; q < 180 / d; q++) {
                double radians = Math.toRadians(q * 2 * d);
                int dx = (int) (radius * Math.cos(radians)), dz = (int) (radius * Math.sin(radians));
                BlockPos p = new BlockPos(i + dx, j, k + dz);
                if (world.isAirBlock(p) && world.getBlockState(p.down()).isNormalCube()) {
                    LegacyWorld.setBlock(world, p.getX(), p.getY(), p.getZ(), ConfigBlocks.blockAiry, 11, 3);
                    world.scheduleUpdate(p, ConfigBlocks.blockAiry, 250 + rand.nextInt(150));
                    MsgBlockSparkle.send(world, p, 8388736);
                }
            }
            TC4Sounds.atEntity(this, "zap", 1.0F, 0.9F + rand.nextFloat() * 0.1F);
        }
        fieldFrenzyCounter--;
    }

    protected void teleportHome() {
        BlockPos h = getHomePosition();
        EnderTeleportEvent event = new EnderTeleportEvent(this, h.getX(), h.getY(), h.getZ(), 0.0F);
        if (MinecraftForge.EVENT_BUS.post(event)) return;
        double ox = posX, oy = posY, oz = posZ;
        int i = MathHelper.floor(event.getTargetX()), j = MathHelper.floor(event.getTargetY()), k = MathHelper.floor(event.getTargetZ());
        boolean ok = false;
        if (world.isBlockLoaded(new BlockPos(i, j, k))) {
            boolean good = false;
            int tries = 20;
            while (!good && tries > 0) {
                if (world.getBlockState(new BlockPos(i, j - 1, k)).getMaterial().blocksMovement() && !world.getBlockState(new BlockPos(i, j, k)).getMaterial().blocksMovement()) good = true;
                else { i = MathHelper.floor(event.getTargetX()) + rand.nextInt(8) - rand.nextInt(8); k = MathHelper.floor(event.getTargetZ()) + rand.nextInt(8) - rand.nextInt(8); tries--; }
            }
            if (good) {
                setPosition(i + 0.5, j + 0.1, k + 0.5);
                if (world.getCollisionBoxes(this, getEntityBoundingBox()).isEmpty()) ok = true;
            }
        }
        if (!ok) { setPosition(ox, oy, oz); return; }
        for (int l = 0; l < 128; l++) {
            double t = l / 127.0;
            world.spawnParticle(EnumParticleTypes.PORTAL, ox + (posX - ox) * t + (rand.nextDouble() - 0.5) * width * 2.0, oy + (posY - oy) * t + rand.nextDouble() * height,
                    oz + (posZ - oz) * t + (rand.nextDouble() - 0.5) * width * 2.0, (rand.nextFloat() - 0.5F) * 0.2F, (rand.nextFloat() - 0.5F) * 0.2F, (rand.nextFloat() - 0.5F) * 0.2F);
        }
        playSound(net.minecraft.init.SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
    }

    @Override public boolean isEntityInvulnerable(DamageSource src) { return fieldFrenzyCounter > 0 || super.isEntityInvulnerable(src); }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (isEntityInvulnerable(source) || source == DamageSource.DROWN || source == DamageSource.WITHER) return false;
        boolean aef = super.attackEntityFrom(source, damage);
        if (!world.isRemote && aef && !fieldFrenzy && getAbsorptionAmount() <= 0.0F) {
            fieldFrenzy = true;
            fieldFrenzyCounter = 150;
        }
        return aef;
    }

    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        spawnTimer = 150;
        dataManager.set(TITLE, (byte) rand.nextInt(TITLES.length));
        setAbsorptionAmount((float) (getAbsorptionAmount() + getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() * 0.66));
        return super.onInitialSpawn(difficulty, data);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float f) {
        if (rand.nextFloat() > 0.2F) {
            EntityEldritchOrb blast = new EntityEldritchOrb(world, this);
            lastBlast = !lastBlast;
            world.setEntityState(this, (byte) (lastBlast ? 16 : 15));
            int rr = lastBlast ? 90 : 180;
            double xx = MathHelper.cos((rotationYaw + rr) % 360.0F / 180.0F * (float) Math.PI) * 0.5F;
            double zz = MathHelper.sin((rotationYaw + rr) % 360.0F / 180.0F * (float) Math.PI) * 0.5F;
            blast.setPosition(blast.posX - xx, blast.posY - 0.13, blast.posZ - zz);
            blast.shoot(target.posX + target.motionX - posX, target.posY - posY - target.height / 2.0F, target.posZ + target.motionZ - posZ, 1.0F, 2.0F);
            TC4Sounds.atEntity(this, "egattack", 2.0F, 1.0F + rand.nextFloat() * 0.1F);
            world.spawnEntity(blast);
        } else if (canEntityBeSeen(target)) {
            world.setEntityState(this, (byte) 19);
            target.addVelocity(-MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F) * 1.5F, 0.1, MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F) * 1.5F);
            target.addPotionEffect(new PotionEffect(MobEffects.WITHER, 400, 0));
            target.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 400, 0));
            if (target instanceof EntityPlayer p) ThaumcraftApiHelper.addWarpToPlayer(p, 3 + world.rand.nextInt(3), true);
            TC4Sounds.atEntity(this, "egscreech", 4.0F, 1.0F + rand.nextFloat() * 0.1F);
        }
    }

    @Override
    public void handleStatusUpdate(byte b) {
        if (b == 15) armLiftL = 0.5F;
        else if (b == 16) armLiftR = 0.5F;
        else if (b == 17) { armLiftL = 0.9F; armLiftR = 0.9F; }
        else if (b == 18) spawnTimer = 150;
        else if (b == 19) {
            for (int i = 0; i < 30; i++) world.spawnParticle(EnumParticleTypes.SPELL_WITCH, posX + (rand.nextFloat() - 0.5) * 3, posY + 2 + rand.nextFloat(), posZ + (rand.nextFloat() - 0.5) * 3, 0, 0, 0);
        } else super.handleStatusUpdate(b);
    }
}
