package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemBucketDeath: a bucket of Liquid Death, placed like a water bucket (does not pick liquids up). */
public class ItemBucketDeath extends Item {
    public IIcon icon;
    public ItemBucketDeath() { setCreativeTab(TC4Tab.TAB); setHasSubtypes(false); setMaxStackSize(1); setContainerItem(Items.BUCKET); }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:bucket_death"); }
    public IIcon getIconFromDamage(int meta) { return icon; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        RayTraceResult hit = rayTrace(world, player, true);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) return new ActionResult<>(EnumActionResult.PASS, stack);
        BlockPos target = hit.getBlockPos().offset(hit.sideHit);
        if (!player.canPlayerEdit(target, hit.sideHit, stack)) return new ActionResult<>(EnumActionResult.FAIL, stack);
        IBlockState st = world.getBlockState(target);
        Material m = st.getMaterial();
        boolean replaceable = !m.isSolid();
        if (!world.isAirBlock(target) && !replaceable) return new ActionResult<>(EnumActionResult.FAIL, stack);
        if (!world.isRemote && replaceable && !m.isLiquid()) world.destroyBlock(target, true);
        world.setBlockState(target, ConfigBlocks.blockFluidDeath.getDefaultState(), 3);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.capabilities.isCreativeMode ? stack : new ItemStack(Items.BUCKET));
    }
}
