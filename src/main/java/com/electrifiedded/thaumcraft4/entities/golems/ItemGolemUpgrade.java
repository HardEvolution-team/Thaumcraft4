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

public class ItemGolemUpgrade extends Item {
   public IIcon[] icon = new IIcon[6];
   public IIcon iconEmpty;

   public ItemGolemUpgrade() {
      this.setMaxStackSize(64);
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(com.electrifiedded.thaumcraft4.TC4Tab.TAB);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister ir) {
      this.iconEmpty = ir.registerIcon("thaumcraft4:golem_upgrade_empty");
      this.icon[0] = ir.registerIcon("thaumcraft4:golem_upgrade_air");
      this.icon[1] = ir.registerIcon("thaumcraft4:golem_upgrade_earth");
      this.icon[2] = ir.registerIcon("thaumcraft4:golem_upgrade_fire");
      this.icon[3] = ir.registerIcon("thaumcraft4:golem_upgrade_water");
      this.icon[4] = ir.registerIcon("thaumcraft4:golem_upgrade_order");
      this.icon[5] = ir.registerIcon("thaumcraft4:golem_upgrade_entropy");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int d) {
      return d < 0 ? this.iconEmpty : this.icon[d];
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        if (!this.isInCreativeTab(par2CreativeTabs)) return; Item par1 = this;
      for (int a = 0; a <= 5; a++) {
         par3List.add(new ItemStack(this, 1, a));
      }
   }

   public String getTranslationKey(ItemStack par1ItemStack) {
      return super.getTranslationKey() + "." + par1ItemStack.getMetadata();
   }

   public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
      list.add(I18n.translateToLocal("item.ItemGolemUpgrade." + stack.getMetadata() + ".desc"));
   }

   public EnumRarity getRarity(ItemStack itemstack) {
      return EnumRarity.UNCOMMON;
   }
}
