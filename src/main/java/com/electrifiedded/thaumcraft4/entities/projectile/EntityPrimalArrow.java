package com.electrifiedded.thaumcraft4.entities.projectile;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/**
 * TC4 EntityPrimalArrow (arrows of the Primal Crusher/bow upgrades): type 0 air (bypasses armour), 1 fire, 2 water (slow),
 * 3 earth (x1.5), 4 order (weakness, bypasses armour), 5 entropy (wither). Flight/sticking is the vanilla arrow's.
 */
public class EntityPrimalArrow extends EntityArrow implements IEntityAdditionalSpawnData {
    public int type = 0;

    public EntityPrimalArrow(World world) { super(world); setSize(0.5F, 0.5F); }

    public EntityPrimalArrow(World world, double x, double y, double z) { super(world, x, y, z); }

    public EntityPrimalArrow(World world, EntityLivingBase shooter, float velocity, int type) {
        super(world, shooter);
        this.type = type;
        pickupStatus = PickupStatus.DISALLOWED;
        setDamage(2.1);
        shoot(shooter, shooter.rotationPitch, shooter.rotationYaw, 0.0F, velocity * 1.5F, 1.0F);
    }

    @Override protected ItemStack getArrowStack() { return ItemStack.EMPTY; }

    @Override
    public void writeSpawnData(ByteBuf data) {
        data.writeByte(type);
    }

    @Override
    public void readSpawnData(ByteBuf data) {
        type = data.readByte();
    }

    @Override public void onCollideWithPlayer(EntityPlayer player) {}

    private double typeDamage() {
        switch (type) {
            case 3: return getDamage() * 1.5;
            case 4: case 5: return getDamage() * 0.8;
            default: return getDamage();
        }
    }

    private static DamageSource src(String name, Entity arrow, Entity owner, boolean bypass, boolean magic, boolean fire) {
        EntityDamageSourceIndirect d = new EntityDamageSourceIndirect(name, arrow, owner) {{ if (bypass) setDamageBypassesArmor(); }};
        if (magic) d.setMagicDamage();
        if (fire) d.setFireDamage();
        d.setProjectile();
        return d;
    }

    @Override
    protected void onHit(RayTraceResult mop) {
        if (mop.entityHit == null) { super.onHit(mop); return; }
        Entity hit = mop.entityHit;
        if (hit instanceof EntityPlayer && (((EntityPlayer) hit).capabilities.disableDamage
                || shootingEntity instanceof EntityPlayer && !((EntityPlayer) shootingEntity).canAttackPlayer((EntityPlayer) hit))) return;
        float speed = MathHelper.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
        int dmg = MathHelper.ceil(speed * typeDamage());
        int fire = isBurning() && type != 2 ? 5 : 0;
        if (getIsCritical()) dmg += rand.nextInt(dmg / 2 + 2);
        Entity owner = shootingEntity == null ? this : shootingEntity;
        DamageSource ds;
        switch (type) {
            case 0: ds = src("airarrow", this, owner, true, true, false); break;
            case 1: fire += 5; ds = src("firearrow", this, owner, false, false, true); break;
            case 4:
                ds = src("orderarrow", this, owner, true, true, false);
                if (hit instanceof EntityLivingBase) ((EntityLivingBase) hit).addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 200, 4));
                break;
            default:
                if (type == 2 && hit instanceof EntityLivingBase) ((EntityLivingBase) hit).addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 200, 4));
                if (type == 5 && hit instanceof EntityLivingBase) ((EntityLivingBase) hit).addPotionEffect(new PotionEffect(MobEffects.WITHER, 100));
                ds = src("arrow", this, owner, false, false, false);
        }
        if (fire > 0 && !(hit instanceof EntityEnderman)) hit.setFire(fire);
        if (hit.attackEntityFrom(ds, dmg)) {
            if (hit instanceof EntityLivingBase && shootingEntity instanceof EntityLivingBase) {
                net.minecraft.enchantment.EnchantmentHelper.applyThornEnchantments((EntityLivingBase) hit, shootingEntity);
                net.minecraft.enchantment.EnchantmentHelper.applyArthropodEnchantments((EntityLivingBase) shootingEntity, hit);
            }
            playSound(net.minecraft.init.SoundEvents.ENTITY_ARROW_HIT, 1.0F, 1.2F / (rand.nextFloat() * 0.2F + 0.9F));
            if (!(hit instanceof EntityEnderman)) setDead();
        } else {
            motionX *= -0.1F;
            motionY *= -0.1F;
            motionZ *= -0.1F;
            rotationYaw += 180.0F;
            prevRotationYaw += 180.0F;
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("type", (byte) type);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        type = nbt.getByte("type");
    }
}
