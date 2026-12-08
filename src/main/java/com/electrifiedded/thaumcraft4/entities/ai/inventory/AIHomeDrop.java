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
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumFacing;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;

public class AIHomeDrop extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int countChest = 0;
   private IInventory inv;
   int count = 0;

   public AIHomeDrop(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      BlockPos home = this.theGolem.getHomePosition();
      if (this.theGolem.getCarried() != null
         && this.theGolem.getNavigator().noPath()
         && !(this.theGolem.getDistanceSq(home.getX() + 0.5F, home.getY() + 0.5F, home.getZ() + 0.5F) > 5.0)) {
         EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
         int cX = home.getX() - facing.getXOffset();
         int cY = home.getY() - facing.getYOffset();
         int cZ = home.getZ() - facing.getZOffset();
         TileEntity tile = LegacyWorld.getTileEntity(this.theGolem.world, cX, cY, cZ);
         return tile == null || !(tile instanceof IInventory);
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
      EntityItem item = new EntityItem(
         this.theGolem.world,
         this.theGolem.posX,
         this.theGolem.posY + this.theGolem.height / 2.0F,
         this.theGolem.posZ,
         this.theGolem.itemCarried.copy()
      );
      if (item != null) {
         double distance = this.theGolem.getDistance(cX + 0.5, cY + 0.5, cZ + 0.5);
         item.motionX = (cX + 0.5 - this.theGolem.posX) * (distance / 3.0);
         item.motionY = 0.1 + (cY + 0.5 - (this.theGolem.posY + this.theGolem.height / 2.0F)) * (distance / 3.0);
         item.motionZ = (cZ + 0.5 - this.theGolem.posZ) * (distance / 3.0);
         item.setPickupDelay(10);
         this.theGolem.world.spawnEntity(item);
         this.theGolem.itemCarried = null;
         this.theGolem.startActionTimer();
         this.theGolem.updateCarried();
      }
   }
}
