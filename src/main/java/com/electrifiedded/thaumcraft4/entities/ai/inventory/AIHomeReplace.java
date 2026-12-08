package com.electrifiedded.thaumcraft4.entities.ai.inventory;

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
import java.util.ArrayList;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumFacing;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;

public class AIHomeReplace extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int countChest = 0;
   private IInventory inv;

   public AIHomeReplace(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      BlockPos home = this.theGolem.getHomePosition();
      if (this.theGolem.getCarried() != null
         && this.theGolem.ticksExisted % TC4Config.golemDelay <= 0
         && this.theGolem.getNavigator().noPath()
         && !(this.theGolem.getDistanceSq(home.getX() + 0.5F, home.getY() + 0.5F, home.getZ() + 0.5F) > 5.0)) {
         EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
         int cX = home.getX() - facing.getXOffset();
         int cY = home.getY() - facing.getYOffset();
         int cZ = home.getZ() - facing.getZOffset();
         if (GolemHelper.isOnTimeOut(this.theGolem, this.theGolem.getCarried())) {
            return true;
         } else {
            switch (this.theGolem.getCore()) {
               case 1:
                  return !GolemHelper.findSomethingEmptyCore(this.theGolem, this.theGolem.getCarried());
               case 8:
                  return !GolemHelper.findSomethingUseCore(this.theGolem, this.theGolem.getCarried());
               case 10:
                  return !GolemHelper.findSomethingSortCore(this.theGolem, this.theGolem.getCarried());
               default:
                  TileEntity tile = LegacyWorld.getTileEntity(this.theGolem.world, cX, cY, cZ);
                  ArrayList<ItemStack> neededList = GolemHelper.getItemsNeeded(this.theGolem, this.theGolem.getUpgradeAmount(5) > 0);
                  if (neededList != null && neededList.size() > 0) {
                     for (ItemStack stack : neededList) {
                        if (InventoryUtils.areItemStacksEqual(
                           stack, this.theGolem.itemCarried, this.theGolem.checkOreDict(), this.theGolem.ignoreDamage(), this.theGolem.ignoreNBT()
                        )) {
                           return false;
                        }
                     }

                     return true;
                  } else {
                     return false;
                  }
            }
         }
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return this.shouldExecute() || this.countChest > 0;
   }

   public void resetTask() {
      try {
         if (this.inv != null && TC4Config.golemChestInteract) {
            this.inv.closeInventory(null);
         }
      } catch (Exception var2) {
      }
   }

   public void updateTask() {
      this.countChest--;
      super.updateTask();
   }

   public void startExecuting() {
      BlockPos home = this.theGolem.getHomePosition();
      EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      TileEntity tile = LegacyWorld.getTileEntity(this.theGolem.world, cX, cY, cZ);
      boolean repeat = true;
      boolean didRepeat = false;

      while (repeat) {
         if (didRepeat) {
            repeat = false;
         }

         if (tile != null && tile instanceof IInventory) {
            ItemStack result = InventoryUtils.placeItemStackIntoInventory(this.theGolem.getCarried(), (IInventory)tile, facing.ordinal(), true);
            if (!InventoryUtils.stacksEqual(result, this.theGolem.itemCarried)) {
               this.theGolem.setCarried(result);

               try {
                  if (TC4Config.golemChestInteract) {
                     ((IInventory)tile).openInventory(null);
                  }
               } catch (Exception var11) {
               }

               this.countChest = 5;
               this.inv = (IInventory)tile;
               break;
            }
         }

         if (!didRepeat && InventoryUtils.getDoubleChest(tile) != null) {
            tile = InventoryUtils.getDoubleChest(tile);
            didRepeat = true;
         } else {
            repeat = false;
         }
      }
   }
}
