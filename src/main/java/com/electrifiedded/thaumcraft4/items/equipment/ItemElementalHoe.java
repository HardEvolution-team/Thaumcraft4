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

/** TC4 ItemElementalHoe (Hoe of Growth): tills 3x3, bonemeal, grows greatwood/silverwood saplings. */
public class ItemElementalHoe extends ItemHoe implements IRepairable {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public ItemElementalHoe(ToolMaterial m) { super(m); setCreativeTab(TC4Tab.TAB); }
    public IIcon icon;

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:elementalhoe"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.RARE; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(2);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }
    @Override public int getItemEnchantability() { return 5; }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing face, float hx, float hy, float hz) {
        if (player.isSneaking()) return super.onItemUse(player, world, pos, hand, face, hx, hy, hz);
        ItemStack stack = player.getHeldItem(hand);
        boolean did = false;
        for (int xx = -1; xx <= 1; xx++) for (int zz = -1; zz <= 1; zz++) {
            BlockPos p = pos.add(xx, 0, zz);
            if (super.onItemUse(player, world, p, hand, face, hx, hy, hz) == EnumActionResult.SUCCESS) {
                if (!world.isRemote) MsgBlockSparkle.send(world, p, 8401408);
                did = true;
            }
        }
        if (!did) {
            ItemStack meal = new ItemStack(Items.DYE, 1, 15);
            did = ItemDye.applyBonemeal(meal, world, pos, player, hand);
            if (!did) {
                IBlockState s = world.getBlockState(pos);
                Block bi = s.getBlock();
                int md = bi.getMetaFromState(s);
                if (bi == com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockCustomPlant && bi instanceof com.electrifiedded.thaumcraft4.blocks.BlockCustomPlant) {
                    com.electrifiedded.thaumcraft4.blocks.BlockCustomPlant plant = (com.electrifiedded.thaumcraft4.blocks.BlockCustomPlant) bi;
                    if (md == 0 && stack.getItemDamage() + 20 <= stack.getMaxDamage()) {
                        if (!world.isRemote) plant.growGreatTree(world, pos.getX(), pos.getY(), pos.getZ(), world.rand);
                        stack.damageItem(5, player);
                        did = true;
                    } else if (md == 1 && stack.getItemDamage() + 150 <= stack.getMaxDamage()) {
                        if (!world.isRemote) plant.growSilverTree(world, pos.getX(), pos.getY(), pos.getZ(), world.rand);
                        stack.damageItem(25, player);
                        did = true;
                    }
                    if (did && !world.isRemote) MsgBlockSparkle.send(world, pos, 0);
                }
            } else {
                stack.damageItem(1, player);
                if (!world.isRemote) MsgBlockSparkle.send(world, pos, 0);
            }
            if (did && !world.isRemote) TC4Sounds.atEntityPos(world, pos, "wand", 0.75F, 0.9F + world.rand.nextFloat() * 0.2F);
        }
        return did ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }
}
