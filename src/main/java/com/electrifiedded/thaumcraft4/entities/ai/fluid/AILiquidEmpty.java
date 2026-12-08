package com.electrifiedded.thaumcraft4.entities.ai.fluid;
import com.electrifiedded.thaumcraft4.entities.golems.FluidCompat;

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
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fluids.FluidStack;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;

public class AILiquidEmpty extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int waterX;
   private int waterY;
   private int waterZ;
   private EnumFacing markerOrientation;
   private World world;

   public AILiquidEmpty(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      BlockPos home = this.theGolem.getHomePosition();
      if (this.theGolem.getNavigator().noPath()
         && this.theGolem.fluidCarried != null
         && this.theGolem.fluidCarried.amount != 0
         && !(this.theGolem.getDistanceSq(home.getX() + 0.5F, home.getY() + 0.5F, home.getZ() + 0.5F) > 5.0)) {
         ArrayList<FluidStack> fluids = GolemHelper.getMissingLiquids(this.theGolem);
         if (fluids == null) {
            return false;
         } else {
            for (FluidStack fluid : fluids) {
               if (fluid.isFluidEqual(this.theGolem.fluidCarried)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return false;
   }

   public void startExecuting() {
      EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
      BlockPos home = this.theGolem.getHomePosition();
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      TileEntity tile = LegacyWorld.getTileEntity(this.world, cX, cY, cZ);
      if (tile != null && FluidCompat.has(tile)) {
         FluidCompat.FH fh = FluidCompat.of(tile);
         int amt = fh.fill(EnumFacing.byIndex(this.theGolem.homeFacing), this.theGolem.fluidCarried, true);
         this.theGolem.fluidCarried.amount -= amt;
         if (this.theGolem.fluidCarried.amount <= 0) {
            this.theGolem.fluidCarried = null;
         }

         if (amt > 200) {
            LegacySounds.playSoundAtEntity(this.world, 
                  this.theGolem,
                  "game.neutral.swim",
                  Math.min(0.2F, 0.2F * ((float)amt / this.theGolem.getFluidCarryLimit())),
                  1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
               );
         }

         this.theGolem.updateCarried();
         LegacyWorld.markBlockForUpdate(this.world, cX, cY, cZ);
         this.theGolem.itemWatched = null;
      }
   }
}
