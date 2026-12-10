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

/** TC4 ItemElementalPickaxe (Pickaxe of the Core): sets targets on fire; right click = ore scan. */
public class ItemElementalPickaxe extends ItemPickaxe implements IRepairable {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public ItemElementalPickaxe(ToolMaterial m) { super(m); setCreativeTab(TC4Tab.TAB); }
    public IIcon icon;

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:elementalpick"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.RARE; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(2);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }
    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
        if (!player.world.isRemote && ItemVoidSword.pvp(entity, player)) entity.setFire(2);
        return super.onLeftClickEntity(stack, player, entity);
    }

    /** TC4: costs 5 durability; the client starts the ore scan overlay (scan FX: stage 14.3). */
    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        player.getHeldItem(hand).damageItem(5, player);
        if (!world.isRemote) {
            TC4Sounds.atEntityPos(world, pos, "wandfail", 0.2F, 0.2F + world.rand.nextFloat() * 0.2F);
        } else {
            scanHook.accept(player, pos);
            player.swingArm(hand);
        }
        return EnumActionResult.SUCCESS;
    }

    /** client ore-scan renderer (TC4 renderEventHandler.startScan(player, x, y, z, now + 5000, 8)) */
    public static java.util.function.BiConsumer<EntityPlayer, BlockPos> scanHook = (p, b) -> {};
}
