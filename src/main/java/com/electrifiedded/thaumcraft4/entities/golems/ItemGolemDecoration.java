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
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import net.minecraft.util.text.translation.I18n;

public class ItemGolemDecoration extends Item {
   public IIcon[] icon = new IIcon[8];

   public ItemGolemDecoration() {
      this.setMaxStackSize(64);
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(com.electrifiedded.thaumcraft4.TC4Tab.TAB);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister ir) {
      this.icon[0] = ir.registerIcon("thaumcraft4:golemdecotophat");
      this.icon[1] = ir.registerIcon("thaumcraft4:golemdecoglasses");
      this.icon[2] = ir.registerIcon("thaumcraft4:golemdecobowtie");
      this.icon[3] = ir.registerIcon("thaumcraft4:golemdecofez");
      this.icon[4] = ir.registerIcon("thaumcraft4:golemdecodart");
      this.icon[5] = ir.registerIcon("thaumcraft4:golemdecovisor");
      this.icon[6] = ir.registerIcon("thaumcraft4:golemdecoarmor");
      this.icon[7] = ir.registerIcon("thaumcraft4:golemdecomace");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int d) {
      return this.icon[d];
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        if (!this.isInCreativeTab(par2CreativeTabs)) return; Item par1 = this;
      for (int a = 0; a <= 7; a++) {
         par3List.add(new ItemStack(this, 1, a));
      }
   }

   public static String getDecoChar(int md) {
      switch (md) {
         case 0:
            return "H";
         case 1:
            return "G";
         case 2:
            return "B";
         case 3:
            return "F";
         case 4:
            return "R";
         case 5:
            return "V";
         case 6:
            return "P";
         case 7:
            return "M";
         default:
            return "";
      }
   }

   public String getItemStackDisplayName(ItemStack stack) {
      return I18n.translateToLocal("item.ItemGolemDecoration.name") + ": " + super.getItemStackDisplayName(stack);
   }

   public String getTranslationKey(ItemStack par1ItemStack) {
      return super.getTranslationKey() + "." + par1ItemStack.getMetadata();
   }
}
