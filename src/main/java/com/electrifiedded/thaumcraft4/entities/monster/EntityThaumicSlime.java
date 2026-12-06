package com.electrifiedded.thaumcraft4.entities.monster;

import com.electrifiedded.thaumcraft4.api.entities.ITaintedMob;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.util.MobFX;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** TC4 EntityThaumicSlime: taint slime that merges with others while idle and spits pieces of itself at players. */
public class EntityThaumicSlime extends EntityMob implements IMob, ITaintedMob {
    private static final DataParameter<Byte> SIZE = EntityDataManager.createKey(EntityThaumicSlime.class, DataSerializers.BYTE);

    public float squishAmount, squishFactor, prevSquishFactor;
    private int slimeJumpDelay;
    int launched = 10;
    int spitCounter = 100;

    public EntityThaumicSlime(World world) {
        super(world);
        moveHelper = new com.electrifiedded.thaumcraft4.entities.LegacyMove(this);
        int i = 1 << rand.nextInt(3);
        slimeJumpDelay = rand.nextInt(20) + 10;
        setSlimeSize(i);
    }

    /** a size-1 slime spat from {@code from} towards {@code to} */
    public EntityThaumicSlime(World world, EntityLivingBase from, EntityLivingBase to) {
        super(world);
        moveHelper = new com.electrifiedded.thaumcraft4.entities.LegacyMove(this);
        setSlimeSize(1);
        posY = (from.getEntityBoundingBox().minY + from.getEntityBoundingBox().maxY) / 2.0;
        double dx = to.posX - from.posX;
        double dy = to.getEntityBoundingBox().minY + to.height / 3.0F - posY;
        double dz = to.posZ - from.posZ;
        double h = MathHelper.sqrt(dx * dx + dz * dz);
        if (h >= 1.0E-7) {
            float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            float pitch = (float) (-(Math.atan2(dy, h) * 180.0 / Math.PI));
            setLocationAndAngles(from.posX + dx / h, posY, from.posZ + dz / h, yaw, pitch);
            setThrowableHeading(dx, dy + h * 0.2F, dz, 1.5F, 1.0F);
        }
    }

    public void setThrowableHeading(double x, double y, double z, float speed, float spread) {
        float f = MathHelper.sqrt(x * x + y * y + z * z);
        x = x / f + rand.nextGaussian() * 0.0075F * spread;
        y = y / f + rand.nextGaussian() * 0.0075F * spread;
        z = z / f + rand.nextGaussian() * 0.0075F * spread;
        motionX = x * speed;
        motionY = y * speed;
        motionZ = z * speed;
        float h = MathHelper.sqrt(motionX * motionX + motionZ * motionZ);
        prevRotationYaw = rotationYaw = (float) (Math.atan2(motionX, motionZ) * 180.0 / Math.PI);
        prevRotationPitch = rotationPitch = (float) (Math.atan2(motionY, h) * 180.0 / Math.PI);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(SIZE, (byte) 1);
    }

    public void setSlimeSize(int size) {
        dataManager.set(SIZE, (byte) size);
        float ss = (float) Math.sqrt(size);
        setSize(0.25F * ss + 0.25F, 0.25F * ss + 0.25F);
        setPosition(posX, posY, posZ);
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(size);
        setHealth(getMaxHealth());
        experienceValue = (int) ss;
    }

    protected int getAttackStrength() { return getSlimeSize(); }
    public int getSlimeSize() { return dataManager.get(SIZE); }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (SIZE.equals(key) && world.isRemote) {
            float ff = (float) Math.sqrt(getSlimeSize());
            setSize(0.6F * ff, 0.6F * ff);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("Size", getSlimeSize() - 1);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        setSlimeSize(nbt.getInteger("Size") + 1);
    }

    protected SoundEvent getJumpSound() {
        return getSlimeSize() > 3 ? SoundEvents.ENTITY_SLIME_JUMP : SoundEvents.ENTITY_SMALL_SLIME_JUMP;
    }

    @Override
    public void onUpdate() {
        if (!world.isRemote && world.getDifficulty() == EnumDifficulty.PEACEFUL && getSlimeSize() > 0) isDead = true;
        squishFactor += (squishAmount - squishFactor) * 0.5F;
        prevSquishFactor = squishFactor;
        boolean flag = onGround;
        super.onUpdate();
        int i = (int) Math.sqrt(getSlimeSize());
        if (launched > 0) {
            launched--;
            if (world.isRemote) for (int j = 0; j < i * (launched + 1); j++) MobFX.slimeJump(this, i);
        }
        if (onGround && !flag) {
            if (world.isRemote) for (int j = 0; j < i * 8; j++) MobFX.slimeJump(this, i);
            if (makesSoundOnLand())
                playSound(getJumpSound(), getSoundVolume(), ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            squishAmount = -0.5F;
        } else if (!onGround && flag) {
            squishAmount = 1.0F;
        }
        squishAmount *= 0.6F;
    }

    protected EntityThaumicSlime getClosestMergableSlime() {
        EntityThaumicSlime closest = null;
        double distance = Double.MAX_VALUE;
        List<EntityThaumicSlime> ents = world.getEntitiesWithinAABB(EntityThaumicSlime.class, getEntityBoundingBox().grow(16.0, 8.0, 16.0));
        for (EntityThaumicSlime slime : ents) {
            // TC4 quirk kept: distance is overwritten after every candidate
            if (slime.getEntityId() != getEntityId() && slime.ticksExisted > 100 && slime.getSlimeSize() < 100 && getDistanceSq(slime) < distance)
                closest = slime;
            distance = getDistanceSq(slime);
        }
        return closest;
    }

    /** TC4 updateEntityActionState (1.12: inside the final EntityLiving one, after despawn checks). */
    @Override
    protected void updateAITasks() {
        EntityPlayer player = world.getNearestAttackablePlayer(this, 16.0, 16.0);
        if (player != null) {
            if (spitCounter > 0) spitCounter--;
            faceEntity(player, 10.0F, 20.0F);
            if (getDistance(player) > 4.0F && spitCounter <= 0 && getSlimeSize() > 3) {
                spitCounter = 101;
                world.spawnEntity(new EntityThaumicSlime(world, this, player));
                TC4Sounds.atEntity(this, "gore", 1.0F, ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F) * 0.8F);
                setSlimeSize(getSlimeSize() - 1);
            }
        } else {
            EntityThaumicSlime slime = getClosestMergableSlime();
            if (slime != null) {
                faceEntity(slime, 10.0F, 20.0F);
                if (getDistance(slime) < width + slime.width) {
                    slime.setSlimeSize(Math.min(100, slime.getSlimeSize() + getSlimeSize()));
                    setDead();
                }
            }
        }
        if (onGround && slimeJumpDelay-- <= 0) {
            slimeJumpDelay = rand.nextInt(16) + 8;
            if (player != null) slimeJumpDelay /= 3;
            isJumping = true;
            if (getSlimeSize() > 3) playSound(getJumpSound(), getSoundVolume(), ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F) * 0.8F);
            moveStrafing = 1.0F - rand.nextFloat() * 2.0F;
            moveForward = (float) Math.sqrt(getSlimeSize());
        } else {
            isJumping = false;
            if (onGround) moveStrafing = moveForward = 0.0F;
        }
    }

    @Override
    public void setDead() {
        int i = (int) Math.sqrt(getSlimeSize());
        if (!world.isRemote && i > 1 && getHealth() <= 0.0F) {
            for (int k = 0; k < i; k++) {
                float f = (k % 2 - 0.5F) * i / 4.0F;
                float f1 = (k / 2 - 0.5F) * i / 4.0F;
                EntityThaumicSlime s = new EntityThaumicSlime(world);
                s.setSlimeSize(1);
                s.setLocationAndAngles(posX + f, posY + 0.5, posZ + f1, rand.nextFloat() * 360.0F, 0.0F);
                world.spawnEntity(s);
            }
        }
        super.setDead();
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer p) {
        if (getSlimeSize() > 0) {
            int i = (int) Math.max(1.0, Math.sqrt(getSlimeSize()));
            if (launched > 0 && i == 2) i = 3;
            if (canEntityBeSeen(p) && getDistanceSq(p) < 0.8 * i * 0.8 * i && p.attackEntityFrom(DamageSource.causeMobDamage(this), getAttackStrength()))
                playSound(SoundEvents.ENTITY_SLIME_ATTACK, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        }
    }

    /** slimes do not melee through the EntityMob path */
    @Override public boolean attackEntityAsMob(net.minecraft.entity.Entity e) { return false; }

    @Override protected SoundEvent getHurtSound(DamageSource src) { return getSlimeSize() > 3 ? SoundEvents.ENTITY_SLIME_HURT : SoundEvents.ENTITY_SMALL_SLIME_HURT; }
    @Override protected SoundEvent getDeathSound() { return getSlimeSize() > 3 ? SoundEvents.ENTITY_SLIME_DEATH : SoundEvents.ENTITY_SMALL_SLIME_DEATH; }
    @Override @Nullable protected ResourceLocation getLootTable() { return null; }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        if (getSlimeSize() < 3 && rand.nextInt(3) == 0) entityDropItem(new ItemStack(ConfigItems.itemResource, 1, 11), height / 2.0F);
    }

    @Override protected float getSoundVolume() { return 0.1F * (float) Math.sqrt(getSlimeSize()); }
    @Override public int getVerticalFaceSpeed() { return 0; }
    protected boolean makesSoundOnLand() { return getSlimeSize() > 5; }

    /** 1.7 speed of non-AI mobs */
    @Override public float getAIMoveSpeed() { return 0.1F; }
}
