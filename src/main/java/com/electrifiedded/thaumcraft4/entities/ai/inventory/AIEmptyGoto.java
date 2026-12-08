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
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.EnumFacing;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;
import com.electrifiedded.thaumcraft4.entities.golems.Marker;

public class AIEmptyGoto extends EntityAIBase {
   private EntityGolemBase theGolem;
   private double movePosX;
   private double movePosY;
   private double movePosZ;
   private BlockPos dest = null;
   int count = 0;
   int prevX = 0;
   int prevY = 0;
   int prevZ = 0;

   public AIEmptyGoto(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (this.theGolem.itemCarried != null && this.theGolem.ticksExisted % TC4Config.golemDelay <= 0) {
         ArrayList<Byte> matchingColors = this.theGolem.getColorsMatching(this.theGolem.itemCarried);

         for (byte color : matchingColors) {
            ArrayList<IInventory> results = GolemHelper.getContainersWithRoom(this.theGolem.world, this.theGolem, color);
            if (results.size() != 0) {
               EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
               BlockPos home = this.theGolem.getHomePosition();
               int cX = home.getX() - facing.getXOffset();
               int cY = home.getY() - facing.getYOffset();
               int cZ = home.getZ() - facing.getZOffset();
               int tX = 0;
               int tY = 0;
               int tZ = 0;
               double range = Double.MAX_VALUE;
               float dmod = this.theGolem.getRange();

               for (IInventory te : results) {
                  double distance = this.theGolem
                     .getDistanceSq(((TileEntity)te).getPos().getX() + 0.5, ((TileEntity)te).getPos().getY() + 0.5, ((TileEntity)te).getPos().getZ() + 0.5);
                  if (distance < range
                     && distance <= dmod * dmod
                     && (((TileEntity)te).getPos().getX() != cX || ((TileEntity)te).getPos().getY() != cY || ((TileEntity)te).getPos().getZ() != cZ)) {
                     range = distance;
                     tX = ((TileEntity)te).getPos().getX();
                     tY = ((TileEntity)te).getPos().getY();
                     tZ = ((TileEntity)te).getPos().getZ();
                     this.dest = new BlockPos(tX, tY, tZ);
                  }
               }

               if (this.dest != null) {
                  this.movePosX = tX;
                  this.movePosY = tY;
                  this.movePosZ = tZ;
                  return true;
               }
            }
         }

         for (byte colorx : matchingColors) {
            for (Marker marker : this.theGolem.getMarkers()) {
               if ((marker.color == colorx || colorx == -1)
                  && (
                     LegacyWorld.getTileEntity(this.theGolem.world, marker.x, marker.y, marker.z) == null
                        || !(LegacyWorld.getTileEntity(this.theGolem.world, marker.x, marker.y, marker.z) instanceof IInventory)
                  )) {
                  this.movePosX = marker.x;
                  this.movePosY = marker.y;
                  this.movePosZ = marker.z;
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
      return this.count > 0 && !this.theGolem.getNavigator().noPath();
   }

   public void updateTask() {
      this.count--;
      if (this.count == 0
         && this.prevX == MathHelper.floor(this.theGolem.posX)
         && this.prevY == MathHelper.floor(this.theGolem.posY)
         && this.prevZ == MathHelper.floor(this.theGolem.posZ)) {
         Vec3d var2 = RandomPositionGenerator.findRandomTarget(this.theGolem, 2, 1);
         if (var2 != null) {
            this.count = 20;
            this.theGolem.getNavigator().tryMoveToXYZ(var2.x, var2.y, var2.z, this.theGolem.getAIMoveSpeed());
         }
      }

      super.updateTask();
   }

   public void resetTask() {
      this.count = 0;
      this.dest = null;
   }

   public void startExecuting() {
      this.count = 200;
      this.prevX = MathHelper.floor(this.theGolem.posX);
      this.prevY = MathHelper.floor(this.theGolem.posY);
      this.prevZ = MathHelper.floor(this.theGolem.posZ);
      this.theGolem.getNavigator().tryMoveToXYZ(this.movePosX, this.movePosY, this.movePosZ, this.theGolem.getAIMoveSpeed());
   }
}
