package com.electrifiedded.thaumcraft4.entities.ai.fluid;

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
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;

public class AILiquidGoto extends EntityAIBase {
   private EntityGolemBase theGolem;
   private double waterX;
   private double waterY;
   private double waterZ;
   private World world;
   int count = 0;
   int prevX = 0;
   int prevY = 0;
   int prevZ = 0;

   public AILiquidGoto(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (this.theGolem.ticksExisted % TC4Config.golemDelay <= 0
         && (this.theGolem.fluidCarried == null || this.theGolem.fluidCarried.amount <= this.theGolem.getFluidCarryLimit() - 1000)) {
         for (FluidStack fluid : GolemHelper.getMissingLiquids(this.theGolem)) {
            Vec3d var1 = GolemHelper.findPossibleLiquid(fluid, this.theGolem);
            if (var1 != null) {
               this.theGolem.itemWatched = net.minecraftforge.fluids.FluidUtil.getFilledBucket(new FluidStack(fluid.getFluid(), 1000));
               this.waterX = var1.x;
               this.waterY = var1.y;
               this.waterZ = var1.z;
               double dd = this.theGolem.getDistance(this.waterX, this.waterY, this.waterZ);

               for (int xx = -1; xx <= 1; xx++) {
                  for (int zz = -1; zz <= 1; zz++) {
                     double dd2 = this.theGolem.getDistance(var1.x + xx, this.waterY, var1.z + zz);
                     if (dd2 < dd
                        && this.theGolem.world.isBlockNormalCube(new BlockPos((int)var1.x + xx, (int)this.waterY, (int)var1.z + zz), true)) {
                        this.waterX = var1.x + xx;
                        this.waterZ = var1.z + zz;
                        dd = dd2;
                     }
                  }
               }

               return true;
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

   public void resetTask() {
      this.count = 0;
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

   public void startExecuting() {
      this.count = 200;
      this.prevX = MathHelper.floor(this.theGolem.posX);
      this.prevY = MathHelper.floor(this.theGolem.posY);
      this.prevZ = MathHelper.floor(this.theGolem.posZ);
      this.theGolem.getNavigator().tryMoveToXYZ(this.waterX, this.waterY, this.waterZ, this.theGolem.getAIMoveSpeed());
   }
}
