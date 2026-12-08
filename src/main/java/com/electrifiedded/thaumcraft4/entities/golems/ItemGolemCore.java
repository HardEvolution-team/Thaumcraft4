package com.electrifiedded.thaumcraft4.entities.golems;
import net.minecraft.world.World;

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
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import net.minecraft.util.text.translation.I18n;

public class ItemGolemCore extends Item {
   public IIcon[] icon = new IIcon[12];
   public IIcon blankIcon;

   public ItemGolemCore() {
      this.setMaxStackSize(64);
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(com.electrifiedded.thaumcraft4.TC4Tab.TAB);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister ir) {
      this.icon[0] = ir.registerIcon("thaumcraft4:golem_core_fill");
      this.icon[1] = ir.registerIcon("thaumcraft4:golem_core_empty");
      this.icon[2] = ir.registerIcon("thaumcraft4:golem_core_gather");
      this.icon[3] = ir.registerIcon("thaumcraft4:golem_core_harvest");
      this.icon[4] = ir.registerIcon("thaumcraft4:golem_core_guard");
      this.icon[5] = ir.registerIcon("thaumcraft4:golem_core_liquid");
      this.icon[6] = ir.registerIcon("thaumcraft4:golem_core_essentia");
      this.icon[7] = ir.registerIcon("thaumcraft4:golem_core_lumber");
      this.icon[8] = ir.registerIcon("thaumcraft4:golem_core_use");
      this.icon[9] = ir.registerIcon("thaumcraft4:golem_core_butcher");
      this.icon[10] = ir.registerIcon("thaumcraft4:golem_core_sorting");
      this.icon[11] = ir.registerIcon("thaumcraft4:golem_core_fish");
      this.blankIcon = ir.registerIcon("thaumcraft4:golem_core_blank");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int d) {
      return d == 100 ? this.blankIcon : this.icon[d];
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        if (!this.isInCreativeTab(par2CreativeTabs)) return; Item par1 = this;
      par3List.add(new ItemStack(this, 1, 100));

      for (int a = 0; a <= 11; a++) {
         par3List.add(new ItemStack(this, 1, a));
      }
   }

   public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
      list.add(I18n.translateToLocal("item.ItemGolemCore." + stack.getMetadata() + ".name"));
   }

   public EnumRarity getRarity(ItemStack itemstack) {
      return itemstack.getMetadata() == 100 ? EnumRarity.COMMON : EnumRarity.UNCOMMON;
   }

   public static boolean hasGUI(int core) {
      switch (core) {
         case 0:
         case 1:
         case 2:
         case 4:
         case 5:
         case 8:
         case 10:
            return true;
         case 3:
         case 6:
         case 7:
         case 9:
         default:
            return false;
      }
   }

   public static boolean canSort(int core) {
      switch (core) {
         case 0:
         case 1:
         case 2:
         case 8:
         case 10:
            return true;
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 9:
         default:
            return false;
      }
   }

   public static boolean hasInventory(int core) {
      switch (core) {
         case 0:
         case 1:
         case 2:
         case 5:
         case 8:
            return true;
         case 3:
         case 4:
         case 6:
         case 7:
         default:
            return false;
      }
   }
}
