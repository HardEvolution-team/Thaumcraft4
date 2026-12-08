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
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.util.EnumFacing;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.tiles.TileAlembic;
import com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;

public class AIEssentiaGather extends EntityAIBase {
   private EntityGolemBase theGolem;
   private double crucX;
   private double crucY;
   private double crucZ;
   private World world;
   private long delay = 0L;
   int start = 0;

   public AIEssentiaGather(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (this.theGolem.getNavigator().noPath() && this.delay <= System.currentTimeMillis()) {
         BlockPos home = this.theGolem.getHomePosition();
         EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
         int cX = home.getX() - facing.getXOffset();
         int cY = home.getY() - facing.getYOffset();
         int cZ = home.getZ() - facing.getZOffset();
         if (this.theGolem.getDistanceSq(cX + 0.5F, cY + 0.5F, cZ + 0.5F) > 6.0) {
            return false;
         } else {
            this.start = 0;
            TileEntity te = LegacyWorld.getTileEntity(this.world, cX, cY, cZ);
            if (te != null) {
               if (te instanceof IEssentiaTransport) {
                  IEssentiaTransport etrans = (IEssentiaTransport)te;
                  if ((te instanceof TileJarFillable || te instanceof TileEssentiaReservoir || etrans.canOutputTo(facing))
                     && etrans.getEssentiaAmount(facing) > 0
                     && (
                        this.theGolem.essentiaAmount == 0
                           || (
                                 this.theGolem.essentia == null
                                    || this.theGolem.essentia.equals(etrans.getEssentiaType(facing))
                                    || this.theGolem.essentia.equals(etrans.getEssentiaType(null))
                              )
                              && this.theGolem.essentiaAmount < this.theGolem.getCarryLimit()
                     )) {
                     this.delay = System.currentTimeMillis() + 1000L;
                     this.start = 0;
                     return true;
                  }
               } else {
                  int a = 5;
                  this.start = -1;

                  for (int prevTot = -1; a >= 0; a--) {
                     te = LegacyWorld.getTileEntity(this.world, cX, cY + a, cZ);
                     if (te != null && te instanceof TileAlembic) {
                        TileAlembic ta = (TileAlembic)te;
                        if ((
                              this.theGolem.essentiaAmount == 0
                                 || (this.theGolem.essentia == null || this.theGolem.essentia.equals(ta.aspect))
                                    && this.theGolem.essentiaAmount < this.theGolem.getCarryLimit()
                           )
                           && ta.amount > prevTot) {
                           this.delay = System.currentTimeMillis() + 1000L;
                           this.start = a;
                           prevTot = ta.amount;
                        }
                     }
                  }

                  if (this.start >= 0) {
                     return true;
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public void startExecuting() {
      BlockPos home = this.theGolem.getHomePosition();
      EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      TileEntity te = LegacyWorld.getTileEntity(this.world, cX, cY + this.start, cZ);
      if (te != null && te instanceof IEssentiaTransport) {
         if (te instanceof TileAlembic || te instanceof TileJarFillable) {
            facing = EnumFacing.UP;
         }

         if (te instanceof TileEssentiaReservoir) {
            facing = ((TileEssentiaReservoir)te).facing;
         }

         IEssentiaTransport ta = (IEssentiaTransport)te;
         if (ta.getEssentiaAmount(facing) == 0) {
            return;
         }

         if (ta.canOutputTo(facing)
            && ta.getEssentiaAmount(facing) > 0
            && (
               this.theGolem.essentiaAmount == 0
                  || (
                        this.theGolem.essentia == null
                           || this.theGolem.essentia.equals(ta.getEssentiaType(facing))
                           || this.theGolem.essentia.equals(ta.getEssentiaType(null))
                     )
                     && this.theGolem.essentiaAmount < this.theGolem.getCarryLimit()
            )) {
            Aspect a = ta.getEssentiaType(facing);
            if (a == null) {
               a = ta.getEssentiaType(null);
            }

            int qq = ta.getEssentiaAmount(facing);
            if (te instanceof TileEssentiaReservoir) {
               qq = ((TileEssentiaReservoir)te).containerContains(a);
            }

            int am = Math.min(qq, this.theGolem.getCarryLimit() - this.theGolem.essentiaAmount);
            this.theGolem.essentia = a;
            int taken = ta.takeEssentia(a, am, facing);
            if (taken > 0) {
               this.theGolem.essentiaAmount += taken;
               LegacySounds.playSoundAtEntity(this.world, 
                     this.theGolem,
                     "game.neutral.swim",
                     0.05F,
                     1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
                  );
               this.theGolem.updateCarried();
            } else {
               this.theGolem.essentia = null;
            }

            this.delay = System.currentTimeMillis() + 100L;
         }
      }
   }
}
