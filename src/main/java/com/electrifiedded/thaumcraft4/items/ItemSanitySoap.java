package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.*;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import net.minecraft.util.math.BlockPos;

/** TC4 ItemSanitySoap: hold use for 10 s; 33% (+25% warp ward, +25% in Purifying Fluid) to drop 1 sticky warp, and always clears temporary warp. */
public class ItemSanitySoap extends Item {
    @SideOnly(Side.CLIENT) public IIcon icon;
    public ItemSanitySoap() { setCreativeTab(TC4Tab.TAB); setHasSubtypes(false); }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:soap"); }
    @SideOnly(Side.CLIENT) public IIcon getIconFromDamage(int meta) { return icon; }

    @Override public int getMaxItemUseDuration(ItemStack stack) { return 200; }
    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.BLOCK; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public void onUsingTick(ItemStack stack, net.minecraft.entity.EntityLivingBase living, int count) {
        if (!(living instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) living;
        if (getMaxItemUseDuration(stack) - count > 195) player.stopActiveHand();
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, net.minecraft.entity.EntityLivingBase living, int timeLeft) {
        if (!(living instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) living;
        if (getMaxItemUseDuration(stack) - timeLeft <= 195) return;
        if (!player.capabilities.isCreativeMode) stack.shrink(1);
        if (world.isRemote || !(player instanceof EntityPlayerMP)) return;
        float chance = 0.33F;
        if (player.isPotionActive(TC4Potions.WARP_WARD)) chance += 0.25F;
        if (world.getBlockState(new BlockPos(player.posX, player.posY, player.posZ)).getBlock() == ConfigBlocks.blockFluidPure) chance += 0.25F;
        PlayerKnowledge k = KnowledgeCap.get(player);
        if (world.rand.nextFloat() < chance && k.warpSticky > 0) ThaumcraftApiHelper.addStickyWarpToPlayer(player, -1);
        if (k.warpTemp > 0) ThaumcraftApiHelper.addWarpToPlayer(player, -k.warpTemp, true);
    }
}
