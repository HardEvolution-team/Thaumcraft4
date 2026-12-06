package com.electrifiedded.thaumcraft4.entities;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

import java.util.List;

/** TC4 EntityAspectOrb: a floating primal aspect mote (unstable nodes, primal charm) that flies into the nearest hotbar wand with room. */
public class EntityAspectOrb extends Entity implements IEntityAdditionalSpawnData {
    public int orbAge = 0;
    public int orbMaxAge = 150;
    public int orbCooldown;
    private int orbHealth = 5;
    private Aspect aspect;
    private int aspectValue;
    private EntityPlayer closestPlayer;

    public EntityAspectOrb(World world, double x, double y, double z, Aspect aspect, int value) {
        super(world);
        setSize(0.125F, 0.125F);
        setPosition(x, y, z);
        rotationYaw = (float) (Math.random() * 360.0);
        motionX = (float) (Math.random() * 0.2F - 0.1F) * 2.0F;
        motionY = (float) (Math.random() * 0.2) * 2.0F;
        motionZ = (float) (Math.random() * 0.2F - 0.1F) * 2.0F;
        aspectValue = value;
        this.aspect = aspect;
    }

    public EntityAspectOrb(World world) {
        super(world);
        setSize(0.125F, 0.125F);
    }

    @Override protected void entityInit() {}
    @Override protected boolean canTriggerWalking() { return false; }

    @Override
    public boolean isInRangeToRenderDist(double d) {
        double d1 = 0.5 * 64.0 * getRenderDistanceWeight();
        return d < d1 * d1;
    }

    @Override
    public int getBrightnessForRender() {
        int i = super.getBrightnessForRender();
        int j = i & 0xFF, k = i >> 16 & 0xFF;
        j += (int) (0.5F * 15.0F * 16.0F);
        if (j > 240) j = 240;
        return j | k << 16;
    }

    /** TC4 InventoryUtils.isWandInHotbarWithRoom */
    public static int wandSlotWithRoom(Aspect aspect, int amount, EntityPlayer player) {
        for (int i = 0; i < InventoryPlayer.getHotbarSize(); i++) {
            ItemStack s = player.inventory.mainInventory.get(i);
            if (!s.isEmpty() && s.getItem() instanceof ItemWandCasting && ((ItemWandCasting) s.getItem()).addVis(s, aspect, amount, false) < amount) return i;
        }
        return -1;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (orbCooldown > 0) orbCooldown--;
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        motionY -= 0.03F;
        if (world.getBlockState(new BlockPos(this)).getMaterial() == Material.LAVA) {
            motionY = 0.2F;
            motionX = (rand.nextFloat() - rand.nextFloat()) * 0.2F;
            motionZ = (rand.nextFloat() - rand.nextFloat()) * 0.2F;
            playSound(SoundEvents.BLOCK_FIRE_EXTINGUISH, 0.4F, 2.0F + rand.nextFloat() * 0.4F);
        }
        pushOutOfBlocks(posX, (getEntityBoundingBox().minY + getEntityBoundingBox().maxY) / 2.0, posZ);
        double range = 8.0;
        if (ticksExisted % 5 == 0 && closestPlayer == null && aspect != null) {
            List<EntityPlayer> targets = world.getEntitiesWithinAABB(EntityPlayer.class, getEntityBoundingBox().grow(range));
            double dist = Double.MAX_VALUE;
            for (EntityPlayer t : targets) {
                double d = t.getDistanceSq(this);
                if (d < dist && wandSlotWithRoom(aspect, aspectValue, t) >= 0) {
                    dist = d;
                    closestPlayer = t;
                }
            }
        }
        if (closestPlayer != null) {
            double d1 = (closestPlayer.posX - posX) / range, d2 = (closestPlayer.posY + closestPlayer.getEyeHeight() - posY) / range, d3 = (closestPlayer.posZ - posZ) / range;
            double d4 = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
            double d5 = 1.0 - d4;
            if (d5 > 0.0) {
                d5 *= d5;
                motionX += d1 / d4 * d5 * 0.1;
                motionY += d2 / d4 * d5 * 0.1;
                motionZ += d3 / d4 * d5 * 0.1;
            }
        }
        move(net.minecraft.entity.MoverType.SELF, motionX, motionY, motionZ);
        float f = 0.98F;
        if (onGround) {
            f = 0.58800006F;
            BlockPos below = new BlockPos(MathHelper.floor(posX), MathHelper.floor(getEntityBoundingBox().minY) - 1, MathHelper.floor(posZ));
            net.minecraft.block.state.IBlockState st = world.getBlockState(below);
            if (!st.getBlock().isAir(st, world, below)) f = st.getBlock().slipperiness * 0.98F;
        }
        motionX *= f;
        motionY *= 0.98F;
        motionZ *= f;
        if (onGround) motionY *= -0.9F;
        orbAge++;
        if (orbAge >= orbMaxAge) setDead();
    }

    @Override public boolean handleWaterMovement() { return world.handleMaterialAcceleration(getEntityBoundingBox(), Material.WATER, this); }
    @Override protected void dealFireDamage(int amount) { attackEntityFrom(DamageSource.IN_FIRE, amount); }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable(source)) return false;
        markVelocityChanged();
        orbHealth = (int) (orbHealth - amount);
        if (orbHealth <= 0) setDead();
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setShort("Health", (byte) orbHealth);
        nbt.setShort("Age", (short) orbAge);
        nbt.setShort("Value", (short) aspectValue);
        if (aspect != null) nbt.setString("Aspect", aspect.getTag());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        orbHealth = nbt.getShort("Health") & 255;
        orbAge = nbt.getShort("Age");
        aspectValue = nbt.getShort("Value");
        aspect = Aspect.getAspect(nbt.getString("Aspect"));
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (world.isRemote || aspect == null) return;
        int slot = wandSlotWithRoom(aspect, aspectValue, player);
        if (orbCooldown == 0 && player.xpCooldown == 0 && aspect.isPrimal() && slot >= 0) {
            ItemStack s = player.inventory.mainInventory.get(slot);
            ((ItemWandCasting) s.getItem()).addVis(s, aspect, aspectValue, true);
            player.xpCooldown = 2;
            world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.1F, 0.5F * ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.8F));
            setDead();
        }
    }

    @Override
    public void writeSpawnData(ByteBuf data) {
        byte[] b = (aspect == null ? "" : aspect.getTag()).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        data.writeShort(b.length);
        data.writeBytes(b);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        try {
            byte[] b = new byte[data.readShort()];
            data.readBytes(b);
            aspect = Aspect.getAspect(new String(b, java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }

    public int getAspectValue() { return aspectValue; }
    public Aspect getAspect() { return aspect; }
    public void setAspect(Aspect a) { aspect = a; }
    @Override public boolean canBeAttackedWithItem() { return false; }
}
