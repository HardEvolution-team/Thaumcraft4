package com.electrifiedded.thaumcraft4.items.equipment;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.IRepairable;
import com.electrifiedded.thaumcraft4.items.armor.TC4Armor;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.util.ToolUtils;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.*;

/** TC4 ItemElementalSword (Sword of the Zephyr): sweeping hits, hold right click to rise on an updraft. */
public class ItemElementalSword extends ItemSword implements IRepairable {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public ItemElementalSword(ToolMaterial m) { super(m); setCreativeTab(TC4Tab.TAB); }
    public IIcon icon;

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:elementalsword"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.RARE; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(2);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }
    @Override public EnumAction getItemUseAction(ItemStack s) { return EnumAction.BLOCK; }
    @Override public int getMaxItemUseDuration(ItemStack s) { return 72000; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase player, int count) {
        int ticks = getMaxItemUseDuration(stack) - count;
        if (player.motionY < 0.0) { player.motionY /= 1.2F; player.fallDistance /= 1.2F; }
        player.motionY += 0.08F;
        if (player.motionY > 0.5) player.motionY = 0.2F;
        if (player instanceof EntityPlayerMP) ToolUtils.resetFloatCounter((EntityPlayerMP) player);
        for (Entity e : player.world.getEntitiesWithinAABBExcludingEntity(player, player.getEntityBoundingBox().grow(2.5))) {
            if (e instanceof EntityPlayer || e.isDead || player.getRidingEntity() == e) continue;
            Vec3d r = e.getPositionVector().subtract(player.getPositionVector());
            double dist = r.length() + 0.1;
            e.motionX += r.x / 2.5 / dist;
            e.motionY += r.y / 2.5 / dist;
            e.motionZ += r.z / 2.5 / dist;
        }
        if (player.world.isRemote) {
            for (int a = 0; a < 5; a++) {
                double ang = player.world.rand.nextDouble() * Math.PI * 2;
                player.world.spawnParticle(EnumParticleTypes.CLOUD, player.posX + Math.cos(ang) * 1.5, player.getEntityBoundingBox().minY + player.world.rand.nextDouble() * player.height,
                        player.posZ + Math.sin(ang) * 1.5, 0, 0.05, 0);
            }
            if (player.onGround) {
                float r1 = player.world.rand.nextFloat() * 360.0F;
                player.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, player.posX, player.getEntityBoundingBox().minY + 0.1, player.posZ,
                        -MathHelper.sin(r1 / 180.0F * (float) Math.PI) / 5.0F, 0.0, MathHelper.cos(r1 / 180.0F * (float) Math.PI) / 5.0F);
            }
        } else if (ticks == 0 || ticks % 20 == 0) {
            TC4Sounds.atEntity(player, "wind", 0.5F, 0.9F + player.world.rand.nextFloat() * 0.2F);
        }
        if (ticks % 20 == 0) stack.damageItem(1, player);
    }

    /** TC4: every other living mob around the target is hit too (not tamed/owned by the player). */
    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
        if (entity.isEntityAlive() && !player.world.isRemote) {
            int count = 0;
            for (Entity e : player.world.getEntitiesWithinAABBExcludingEntity(player, entity.getEntityBoundingBox().grow(1.2, 1.1, 1.2))) {
                if (e == entity || e.isDead || !(e instanceof EntityLiving) || !e.isEntityAlive()) continue;
                if (e instanceof EntityTameable && player.getUniqueID().equals(((EntityTameable) e).getOwnerId())) continue;
                if (ownedGolem.test(e, player)) continue;
                e.attackEntityFrom(DamageSource.causePlayerDamage(player),
                        (float) player.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
                count++;
            }
            if (count > 0) TC4Sounds.atEntity(entity, "swing", 1.0F, 0.9F + player.world.rand.nextFloat() * 0.2F);
        }
        return super.onLeftClickEntity(stack, player, entity);
    }

    /** golems of the player are spared (stage 11 sets this) */
    public static java.util.function.BiPredicate<Entity, EntityPlayer> ownedGolem = (e, p) -> false;
}
