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
import com.electrifiedded.thaumcraft4.api.IWarpingGear;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.material.Material;

/** TC4 ItemPrimalCrusher: pickaxe + shovel, 3x3 mining, self repair, 2 warp. */
public class ItemPrimalCrusher extends ItemTool implements IRepairable, IWarpingGear {
    /** 1.7 tools were held like tools (1.12 only picks item/handheld for isFull3D). */
    @Override public boolean isFull3D() { return true; }

    public static final ToolMaterial material = net.minecraftforge.common.util.EnumHelper.addToolMaterial("PRIMALVOID", 5, 500, 8.0F, 4.0F, 20);
    private static Set<Block> effective;
    public IIcon icon;
    int side = 0;

    private static Set<Block> effective() {
        if (effective == null) {
            effective = new HashSet<>(Arrays.asList(Blocks.COBBLESTONE, Blocks.DOUBLE_STONE_SLAB, Blocks.STONE_SLAB, Blocks.STONE, Blocks.SANDSTONE,
                    Blocks.MOSSY_COBBLESTONE, Blocks.IRON_ORE, Blocks.IRON_BLOCK, Blocks.COAL_ORE, Blocks.GOLD_BLOCK, Blocks.GOLD_ORE, Blocks.DIAMOND_ORE,
                    Blocks.DIAMOND_BLOCK, Blocks.ICE, Blocks.NETHERRACK, Blocks.LAPIS_ORE, Blocks.LAPIS_BLOCK, Blocks.REDSTONE_ORE, Blocks.LIT_REDSTONE_ORE,
                    Blocks.RAIL, Blocks.DETECTOR_RAIL, Blocks.GOLDEN_RAIL, Blocks.ACTIVATOR_RAIL, Blocks.GRASS, Blocks.DIRT, Blocks.SAND, Blocks.GRAVEL,
                    Blocks.SNOW_LAYER, Blocks.SNOW, Blocks.CLAY, Blocks.FARMLAND, Blocks.SOUL_SAND, Blocks.MYCELIUM, Blocks.OBSIDIAN));
            if (ConfigBlocks.blockTaint != null) effective.add(ConfigBlocks.blockTaint);
            if (ConfigBlocks.blockTaintFibres != null) effective.add(ConfigBlocks.blockTaintFibres);
        }
        return effective;
    }

    public ItemPrimalCrusher(ToolMaterial m) {
        super(3.5F, -2.8F, m, new HashSet<>());
        setCreativeTab(TC4Tab.TAB);
        setHarvestLevel("pickaxe", m.getHarvestLevel());
        setHarvestLevel("shovel", m.getHarvestLevel());
    }

    @Override
    public boolean canHarvestBlock(IBlockState s) {
        Material mat = s.getMaterial();
        return mat != Material.WOOD && mat != Material.LEAVES && mat != Material.PLANTS;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState s) {
        Material mat = s.getMaterial();
        if (mat == Material.IRON || mat == Material.ANVIL || mat == Material.ROCK || effective().contains(s.getBlock())) return efficiency;
        return super.getDestroySpeed(stack, s);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:primal_crusher"); }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public EnumRarity getRarity(ItemStack s) { return EnumRarity.EPIC; }
    @Override public int getItemEnchantability() { return 20; }
    @Override public int getWarp(ItemStack s, EntityPlayer p) { return 2; }

    @Override
    public boolean getIsRepairable(ItemStack a, ItemStack b) {
        ItemStack r = TC4Armor.resource(15);
        return !r.isEmpty() && r.isItemEqual(b) || super.getIsRepairable(a, b);
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, EntityPlayer player) {
        if (!ToolUtils.isHarvesting()) side = ToolUtils.lookSide(player);
        return super.onBlockStartBreak(stack, pos, player);
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos, EntityLivingBase ent) {
        if (ent.isSneaking() || ToolUtils.isHarvesting()) return super.onBlockDestroyed(stack, world, state, pos, ent);
        if (!world.isRemote && ent instanceof EntityPlayer
                && (net.minecraftforge.common.ForgeHooks.isToolEffective(world, pos, stack) || effective().contains(state.getBlock()))) {
            ToolUtils.areaHarvest(stack, world, pos, side, (EntityPlayer) ent, effective());
        }
        return super.onBlockDestroyed(stack, world, state, pos, ent);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean sel) {
        super.onUpdate(stack, world, entity, slot, sel);
        if (stack.isItemDamaged() && entity != null && entity.ticksExisted % 20 == 0 && entity instanceof EntityLivingBase) {
            stack.damageItem(-1, (EntityLivingBase) entity);
        }
    }
}
