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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import com.electrifiedded.archaiclib.legacy.util.LegacyFacing;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

public class ItemGolemPlacer extends Item {
   public IIcon[] iconGolem = new IIcon[8];
   public IIcon iconAdvanced;
   public IIcon iconCore;
   private IIcon iconBlank;

   public ItemGolemPlacer() {
      this.setHasSubtypes(true);
      this.setCreativeTab(com.electrifiedded.thaumcraft4.TC4Tab.TAB);
      this.setMaxStackSize(1);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister ir) {
      this.iconGolem[0] = ir.registerIcon("thaumcraft4:golem_straw");
      this.iconGolem[1] = ir.registerIcon("thaumcraft4:golem_wood");
      this.iconGolem[2] = ir.registerIcon("thaumcraft4:golem_tallow");
      this.iconGolem[3] = ir.registerIcon("thaumcraft4:golem_clay");
      this.iconGolem[4] = ir.registerIcon("thaumcraft4:golem_flesh");
      this.iconGolem[5] = ir.registerIcon("thaumcraft4:golem_stone");
      this.iconGolem[6] = ir.registerIcon("thaumcraft4:golem_iron");
      this.iconGolem[7] = ir.registerIcon("thaumcraft4:golem_thaumium");
      this.iconAdvanced = ir.registerIcon("thaumcraft4:golem_over_adv");
      this.iconCore = ir.registerIcon("thaumcraft4:golem_over_core");
      this.iconBlank = ir.registerIcon("thaumcraft4:blank");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int par1) {
      return this.iconGolem[Math.max(0, Math.min(7, par1))];
   }

   public String getTranslationKey(ItemStack par1ItemStack) {
      return super.getTranslationKey() + "." + par1ItemStack.getMetadata();
   }

   public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
      if (stack.hasTagCompound()) {
         if (stack.getTagCompound().hasKey("core")) {
            list.add(
               I18n.translateToLocal("item.ItemGolemCore.name")
                  + ": §6"
                  + I18n.translateToLocal("item.ItemGolemCore." + stack.getTagCompound().getByte("core") + ".name")
            );
         }

         if (stack.getTagCompound().hasKey("advanced")) {
            list.add(I18n.translateToLocal("tc.adv"));
         }

         if (stack.getTagCompound().hasKey("upgrades")) {
            byte[] ba = stack.getTagCompound().getByteArray("upgrades");
            String text = "§9";

            for (byte b : ba) {
               if (b > -1) {
                  text = text + I18n.translateToLocal("item.ItemGolemUpgrade." + b + ".name") + " ";
               }
            }

            list.add(text);
         }

         if (stack.getTagCompound().hasKey("markers")) {
            NBTTagList tl = stack.getTagCompound().getTagList("markers", 10);
            list.add("§5" + tl.tagCount() + " " + I18n.translateToLocal("tc.markedloc"));
         }

         if (stack.getTagCompound().hasKey("deco")) {
            String decoDesc = "§2";
            String deco = stack.getTagCompound().getString("deco");
            if (deco.contains("H")) {
               decoDesc = decoDesc + I18n.translateToLocal("item.ItemGolemDecoration.0.name") + " ";
            }

            if (deco.contains("G")) {
               decoDesc = decoDesc + I18n.translateToLocal("item.ItemGolemDecoration.1.name") + " ";
            }

            if (deco.contains("B")) {
               decoDesc = decoDesc + I18n.translateToLocal("item.ItemGolemDecoration.2.name") + " ";
            }

            if (deco.contains("F")) {
               decoDesc = decoDesc + I18n.translateToLocal("item.ItemGolemDecoration.3.name") + " ";
            }

            if (deco.contains("R")) {
               decoDesc = decoDesc + I18n.translateToLocal("item.ItemGolemDecoration.4.name") + " ";
            }

            if (deco.contains("V")) {
               decoDesc = decoDesc + I18n.translateToLocal("item.ItemGolemDecoration.5.name") + " ";
            }

            if (deco.contains("P")) {
               decoDesc = decoDesc + I18n.translateToLocal("item.ItemGolemDecoration.6.name") + " ";
            }

            list.add(decoDesc);
         }
      }
   }


   @Override
   public net.minecraft.util.EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, net.minecraft.util.EnumFacing facing, float hitX, float hitY, float hitZ, net.minecraft.util.EnumHand hand) {
      if (world.isRemote || player.isSneaking()) return net.minecraft.util.EnumActionResult.PASS;
      ItemStack stack = player.getHeldItem(hand);
      Block var11 = world.getBlockState(pos).getBlock();
      BlockPos p = pos.offset(facing);
      double var12 = 0.0;
      if (facing == net.minecraft.util.EnumFacing.UP && var11 instanceof net.minecraft.block.BlockFence) var12 = 0.5;
      if (this.spawnCreature(world, p.getX() + 0.5, p.getY() + var12, p.getZ() + 0.5, facing.getIndex(), stack, player) && !player.capabilities.isCreativeMode) {
         stack.shrink(1);
      }
      return net.minecraft.util.EnumActionResult.SUCCESS;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(CreativeTabs par2CreativeTabs, net.minecraft.util.NonNullList<ItemStack> par3List) {
        if (!this.isInCreativeTab(par2CreativeTabs)) return; Item par1 = this;
      for (int a = 0; a <= 7; a++) {
         par3List.add(new ItemStack(this, 1, a));
      }
   }

   public boolean spawnCreature(World par0World, double par2, double par4, double par6, int side, ItemStack stack, EntityPlayer player) {
      boolean adv = false;
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey("advanced")) {
         adv = true;
      }

      EntityGolemBase golem = new EntityGolemBase(par0World, EnumGolemType.getType(stack.getMetadata()), adv);
      if (golem != null) {
         golem.setLocationAndAngles(par2, par4, par6, par0World.rand.nextFloat() * 360.0F, 0.0F);
         golem.playLivingSound();
         golem.setHomePosAndDistance(new BlockPos(MathHelper.floor(par2), MathHelper.floor(par4), MathHelper.floor(par6)), 32);
         if (stack.hasTagCompound() && stack.getTagCompound().hasKey("core")) {
            golem.setCore(stack.getTagCompound().getByte("core"));
         }

         if (stack.hasTagCompound() && stack.getTagCompound().hasKey("upgrades")) {
            int ul = golem.upgrades.length;
            golem.upgrades = stack.getTagCompound().getByteArray("upgrades");
            if (ul != golem.upgrades.length) {
               byte[] tt = new byte[ul];

               for (int a = 0; a < ul; a++) {
                  tt[a] = -1;
               }

               for (int a = 0; a < golem.upgrades.length; a++) {
                  if (a < ul) {
                     tt[a] = golem.upgrades[a];
                  }
               }

               golem.upgrades = tt;
            }
         }

         String deco = "";
         if (stack.hasTagCompound() && stack.getTagCompound().hasKey("deco")) {
            deco = stack.getTagCompound().getString("deco");
            golem.decoration = deco;
         }

         golem.setup(side);
         par0World.spawnEntity(golem);
         golem.setGolemDecoration(deco);
         golem.setOwner(player.getName());
         golem.setMarkers(ItemGolemBell.getMarkers(stack));
         int ax = 0;

         for (byte b : golem.upgrades) {
            golem.setUpgrade(ax, b);
            ax++;
         }

         if (stack.hasDisplayName()) {
            golem.setCustomNameTag(stack.getDisplayName());
            golem.enablePersistence();
         }

         if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Inventory")) {
            NBTTagList nbttaglist2 = stack.getTagCompound().getTagList("Inventory", 10);
            golem.inventory.readFromNBT(nbttaglist2);
         }
      }

      return golem != null;
   }
}
