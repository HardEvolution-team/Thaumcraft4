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

/** TC4 ItemElementalAxe (Axe of the Stream): fells trees from the top, right click pulls items in. */
public class ItemElementalAxe extends ItemAxe implements IRepairable {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public ItemElementalAxe(ToolMaterial m) { super(m, 3.0F, -3.0F); setCreativeTab(TC4Tab.TAB); }
    public IIcon icon;

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:elementalaxe"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.RARE; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(2);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }
    @Override public EnumAction getItemUseAction(ItemStack s) { return EnumAction.BOW; }
    @Override public int getMaxItemUseDuration(ItemStack s) { return 72000; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase player, int count) {
        for (EntityItem e : player.world.getEntitiesWithinAABB(EntityItem.class, player.getEntityBoundingBox().grow(10.0))) {
            if (e.isDead || e.getDistanceSq(player) > 100.0) continue;
            double dx = e.posX - player.posX, dy = e.posY - player.posY + player.height / 2.0F, dz = e.posZ - player.posZ;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < 1.0E-4) continue;
            e.motionX = MathHelper.clamp(e.motionX - dx / d * 0.3, -0.35, 0.35);
            e.motionY = MathHelper.clamp(e.motionY - dy / d * 0.3, -0.35, 0.35);
            e.motionZ = MathHelper.clamp(e.motionZ - dz / d * 0.3, -0.35, 0.35);
            if (player.world.isRemote) player.world.spawnParticle(EnumParticleTypes.WATER_BUBBLE, e.posX, e.posY, e.posZ, 0, 0, 0);
        }
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, EntityPlayer player) {
        World world = player.world;
        if (!player.isSneaking() && !ToolUtils.isHarvesting() && com.electrifiedded.thaumcraft4.world.WorldUtils.isWoodLog(world, pos.getX(), pos.getY(), pos.getZ())) {
            if (!world.isRemote) {
                ToolUtils.breakFurthestBlock(world, pos, player, 10);
                TC4Sounds.atEntityPos(world, pos, "bubble", 0.15F, 1.0F);
                stack.damageItem(1, player);
            }
            return true;
        }
        return super.onBlockStartBreak(stack, pos, player);
    }
}
