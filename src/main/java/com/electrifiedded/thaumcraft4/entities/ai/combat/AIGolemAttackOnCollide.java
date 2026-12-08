package com.electrifiedded.thaumcraft4.entities.ai.combat;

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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.world.World;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;

public class AIGolemAttackOnCollide extends EntityAIBase {
   World world;
   EntityGolemBase theGolem;
   EntityLivingBase entityTarget;
   int attackTick = 0;
   Path entityPath;
   private int counter;

   public AIGolemAttackOnCollide(EntityGolemBase par1EntityLiving) {
      this.theGolem = par1EntityLiving;
      this.world = par1EntityLiving.world;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.theGolem.getAttackTarget();
      if (var1 == null) {
         return false;
      } else if (!this.theGolem.isValidTarget(var1)) {
         this.theGolem.setAttackTarget(null);
         return false;
      } else {
         this.entityTarget = var1;
         this.entityPath = this.theGolem.getNavigator().getPathToEntityLiving(this.entityTarget);
         return this.entityPath != null;
      }
   }

   public boolean shouldContinueExecuting() {
      return this.shouldExecute() && !this.theGolem.getNavigator().noPath();
   }

   public void startExecuting() {
      this.theGolem.getNavigator().setPath(this.entityPath, this.theGolem.getAIMoveSpeed());
      this.counter = 0;
   }

   public void resetTask() {
      this.entityTarget = null;
      this.theGolem.getNavigator().clearPath();
   }

   public void updateTask() {
      this.theGolem.getLookHelper().setLookPositionWithEntity(this.entityTarget, 30.0F, 30.0F);
      if (this.theGolem.getEntitySenses().canSee(this.entityTarget) && --this.counter <= 0) {
         this.counter = 4 + this.theGolem.getRNG().nextInt(7);
         this.theGolem.getNavigator().tryMoveToEntityLiving(this.entityTarget, this.theGolem.getAIMoveSpeed());
      }

      this.attackTick = Math.max(this.attackTick - 1, 0);
      double attackRange = this.entityTarget.width * 2.0F * this.entityTarget.width * 2.0F + 1.0;
      if (this.theGolem.getDistanceSq(this.entityTarget.posX, this.entityTarget.getEntityBoundingBox().minY, this.entityTarget.posZ)
            <= attackRange
         && this.attackTick <= 0) {
         this.attackTick = this.theGolem.getAttackSpeed();
         if (!this.theGolem.getHeldItemMainhand().isEmpty()) {
            this.theGolem.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
         } else {
            this.theGolem.startActionTimer();
         }

         this.theGolem.attackEntityAsMob(this.entityTarget);
      }
   }
}
