package com.electrifiedded.thaumcraft4.entities.golems;

import net.minecraft.init.MobEffects;
import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import com.electrifiedded.archaiclib.legacy.registry.LegacyRecipes;
import com.electrifiedded.archaiclib.legacy.sound.LegacySounds;
import com.electrifiedded.archaiclib.legacy.world.LegacyParticles;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import com.electrifiedded.archaiclib.legacy.util.LegacyFacing;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

public class ItemTrunkSpawner extends Item {
   private IIcon icon;

   public ItemTrunkSpawner() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(com.electrifiedded.thaumcraft4.TC4Tab.TAB);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister par1IconRegister) {
      this.icon = par1IconRegister.registerIcon("thaumcraft4:blank");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int par1) {
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        if (!this.isInCreativeTab(par2CreativeTabs)) return; Item par1 = this;
      par3List.add(new ItemStack(this, 1, 0));
   }

   public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
      if (stack.hasTagCompound()) {
         if (stack.getTagCompound().hasKey("upgrade")) {
            byte ba = stack.getTagCompound().getByte("upgrade");
            String text = "§9";
            if (ba > -1) {
               text = text + I18n.translateToLocal("item.ItemGolemUpgrade." + ba + ".name") + " ";
            }

            list.add(text);
         }

         if (stack.getTagCompound().hasKey("inventory")) {
            list.add(I18n.translateToLocal("item.TrunkSpawner.text.1"));
         }
      }

      super.addInformation(stack, worldIn, list, flagIn);
   }

   public EnumActionResult onItemUse(EntityPlayer par2EntityPlayer, World par3World, BlockPos pos__, EnumHand hand__, EnumFacing facing__, float par8, float par9, float par10) {
        ItemStack stack = par2EntityPlayer.getHeldItem(hand__);
        int par4 = pos__.getX(), par5 = pos__.getY(), par6 = pos__.getZ(), par7 = facing__.getIndex();
      if (par3World.isRemote) {
         return EnumActionResult.SUCCESS;
      } else {
         Block i1 = LegacyWorld.getBlock(par3World, par4, par5, par6);
         par4 += LegacyFacing.offsetsXForSide[par7];
         par5 += LegacyFacing.offsetsYForSide[par7];
         par6 += LegacyFacing.offsetsZForSide[par7];
         double d0 = 0.0;
         if (par7 == 1 && i1 instanceof net.minecraft.block.BlockFence) {
            d0 = 0.5;
         }

         Entity entity = new EntityTravelingTrunk(par3World);
         if (entity != null && entity instanceof EntityLivingBase) {
            EntityLiving entityliving = (EntityLiving)entity;
            entity.setLocationAndAngles(par4, par5 + d0, par6, MathHelper.wrapDegrees(par3World.rand.nextFloat() * 360.0F), 0.0F);
            entityliving.rotationYawHead = entityliving.rotationYaw;
            entityliving.renderYawOffset = entityliving.rotationYaw;
            ((EntityTravelingTrunk)entity).setOwner(par2EntityPlayer.getName());
            if (stack.hasDisplayName()) {
               ((EntityLiving)entity).setCustomNameTag(stack.getDisplayName());
            }

            if (stack.hasTagCompound() && stack.getTagCompound().hasKey("upgrade")) {
               ((EntityTravelingTrunk)entity).setUpgrade(stack.getTagCompound().getByte("upgrade"));
               ((EntityTravelingTrunk)entity).setInvSize();
            }

            if (stack.hasTagCompound() && stack.getTagCompound().hasKey("inventory")) {
               NBTTagList nbttaglist = stack.getTagCompound().getTagList("inventory", 10);
               ((EntityTravelingTrunk)entity).inventory.readFromNBT(nbttaglist);
            }

            entityliving.onInitialSpawn(entityliving.world.getDifficultyForLocation(new BlockPos(entityliving)), (IEntityLivingData)null);
            par3World.spawnEntity(entity);
            entityliving.playLivingSound();
            if (!par2EntityPlayer.capabilities.isCreativeMode) {
               stack.shrink(1);
            }
         }

         return EnumActionResult.SUCCESS;
      }
   }
}
