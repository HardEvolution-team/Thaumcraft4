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
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.math.BlockPos;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;

public class AIEmptyDrop extends EntityAIBase {
   private EntityGolemBase theGolem;
   int count = 0;

   public AIEmptyDrop(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (this.theGolem.itemCarried != null && this.theGolem.getNavigator().noPath()) {
         BlockPos home = this.theGolem.getHomePosition();

         for (byte color : this.theGolem.getColorsMatching(this.theGolem.itemCarried)) {
            for (BlockPos cc : GolemHelper.getMarkedBlocksAdjacentToGolem(this.theGolem.world, this.theGolem, color)) {
               if (cc != home) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return this.count > 0 && this.shouldExecute();
   }

   public void resetTask() {
   }

   public void updateTask() {
      this.count--;
      super.updateTask();
   }

   public void startExecuting() {
      this.count = 200;
      BlockPos home = this.theGolem.getHomePosition();

      label24:
      for (byte color : this.theGolem.getColorsMatching(this.theGolem.itemCarried)) {
         for (BlockPos cc : GolemHelper.getMarkedBlocksAdjacentToGolem(this.theGolem.world, this.theGolem, color)) {
            if (cc != home) {
               EntityItem item = new EntityItem(
                  this.theGolem.world,
                  this.theGolem.posX,
                  this.theGolem.posY + this.theGolem.height / 2.0F,
                  this.theGolem.posZ,
                  this.theGolem.itemCarried.copy()
               );
               if (item != null) {
                  double distance = this.theGolem.getDistance(cc.getX() + 0.5, cc.getY() + 0.5, cc.getZ() + 0.5);
                  item.motionX = (cc.getX() + 0.5 - this.theGolem.posX) * (distance / 3.0);
                  item.motionY = 0.1 + (cc.getY() + 0.5 - (this.theGolem.posY + this.theGolem.height / 2.0F)) * (distance / 3.0);
                  item.motionZ = (cc.getZ() + 0.5 - this.theGolem.posZ) * (distance / 3.0);
                  item.setPickupDelay(10);
                  this.theGolem.world.spawnEntity(item);
                  this.theGolem.itemCarried = null;
                  this.theGolem.startActionTimer();
                  break label24;
               }
            }
         }
      }

      this.theGolem.updateCarried();
   }
}
