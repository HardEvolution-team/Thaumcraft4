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

public class AISortingPlace extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int countChest = 0;
   private IInventory inv;
   private int xx;
   private int yy;
   private int zz;
   int count = 0;

   public AISortingPlace(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (this.theGolem.itemCarried != null && this.theGolem.getNavigator().noPath()) {
         BlockPos home = this.theGolem.getHomePosition();
         EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
         int cX = home.getX() - facing.getXOffset();
         int cY = home.getY() - facing.getYOffset();
         int cZ = home.getZ() - facing.getZOffset();

         for (IInventory te : GolemHelper.getMarkedContainersAdjacentToGolem(this.theGolem.world, this.theGolem)) {
            TileEntity tile = (TileEntity)te;
            if (tile != null && (tile.getPos().getX() != cX || tile.getPos().getY() != cY || tile.getPos().getZ() != cZ)) {
               for (Integer side : GolemHelper.getMarkedSides(this.theGolem, tile, (byte)-1)) {
                  ItemStack is = InventoryUtils.placeItemStackIntoInventory(this.theGolem.itemCarried, te, side, false);
                  if (!InventoryUtils.stacksEqual(is, this.theGolem.itemCarried)
                     && InventoryUtils.inventoryContains(
                        te, this.theGolem.itemCarried, side, this.theGolem.checkOreDict(), this.theGolem.ignoreDamage(), this.theGolem.ignoreNBT()
                     )) {
                     this.xx = tile.getPos().getX();
                     this.yy = tile.getPos().getY();
                     this.zz = tile.getPos().getZ();
                     return true;
                  }
               }

               if (InventoryUtils.getDoubleChest(tile) != null) {
                  for (Integer sidex : GolemHelper.getMarkedSides(this.theGolem, tile, (byte)-1)) {
                     ItemStack is = InventoryUtils.placeItemStackIntoInventory(this.theGolem.itemCarried, InventoryUtils.getDoubleChest(tile), sidex, false);
                     if (!InventoryUtils.stacksEqual(is, this.theGolem.itemCarried)
                        && InventoryUtils.inventoryContains(
                           te, this.theGolem.itemCarried, sidex, this.theGolem.checkOreDict(), this.theGolem.ignoreDamage(), this.theGolem.ignoreNBT()
                        )) {
                        this.xx = tile.getPos().getX();
                        this.yy = tile.getPos().getY();
                        this.zz = tile.getPos().getZ();
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return this.count > 0 && (this.shouldExecute() || this.countChest > 0);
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
      this.count--;
      super.updateTask();
   }

   public void startExecuting() {
      this.count = 200;
      BlockPos home = this.theGolem.getHomePosition();
      EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      TileEntity tile = LegacyWorld.getTileEntity(this.theGolem.world, this.xx, this.yy, this.zz);
      if (tile != null && (tile.getPos().getX() != cX || tile.getPos().getY() != cY || tile.getPos().getZ() != cZ)) {
         IInventory te = (IInventory)tile;

         for (byte color : this.theGolem.getColorsMatching(this.theGolem.itemCarried)) {
            for (Integer side : GolemHelper.getMarkedSides(this.theGolem, tile, color)) {
               this.theGolem.itemCarried = InventoryUtils.placeItemStackIntoInventory(this.theGolem.itemCarried, te, side, true);
               this.countChest = 5;
               this.inv = (IInventory)tile;
               if (this.theGolem.itemCarried == null) {
                  break;
               }
            }

            if (InventoryUtils.getDoubleChest(tile) != null && this.theGolem.itemCarried != null) {
               for (Integer sidex : GolemHelper.getMarkedSides(this.theGolem, tile, color)) {
                  ItemStack is = InventoryUtils.placeItemStackIntoInventory(this.theGolem.itemCarried, InventoryUtils.getDoubleChest(tile), sidex, false);
                  if (!InventoryUtils.stacksEqual(is, this.theGolem.itemCarried)) {
                     this.theGolem.itemCarried = InventoryUtils.placeItemStackIntoInventory(
                        this.theGolem.itemCarried, InventoryUtils.getDoubleChest(tile), sidex, true
                     );
                     this.countChest = 5;
                     this.inv = InventoryUtils.getDoubleChest(tile);
                     if (this.theGolem.itemCarried == null) {
                        break;
                     }
                  }
               }
            }

            if (this.countChest == 5) {
               try {
                  if (TC4Config.golemChestInteract) {
                     ((IInventory)tile).openInventory(null);
                  }
               } catch (Exception var14) {
               }
               break;
            }
         }
      }

      this.theGolem.updateCarried();
   }
}
