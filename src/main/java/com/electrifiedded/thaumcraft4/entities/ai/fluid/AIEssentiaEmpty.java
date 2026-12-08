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
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;
import com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;

public class AIEssentiaEmpty extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int jarX;
   private int jarY;
   private int jarZ;
   private EnumFacing markerOrientation;
   private World world;

   public AIEssentiaEmpty(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      BlockPos home = this.theGolem.getHomePosition();
      if (this.theGolem.getNavigator().noPath() && this.theGolem.essentia != null && this.theGolem.essentiaAmount != 0) {
         BlockPos jarloc = GolemHelper.findJarWithRoom(this.theGolem);
         if (jarloc == null) {
            return false;
         } else if (this.theGolem.getDistanceSq(jarloc.getX() + 0.5, jarloc.getY() + 0.5, jarloc.getZ() + 0.5) > 4.0) {
            return false;
         } else {
            this.jarX = jarloc.getX();
            this.jarY = jarloc.getY();
            this.jarZ = jarloc.getZ();
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return false;
   }

   public void startExecuting() {
      TileEntity tile = LegacyWorld.getTileEntity(this.world, this.jarX, this.jarY, this.jarZ);
      if (tile != null && tile instanceof TileJarFillable) {
         TileJarFillable jar = (TileJarFillable)tile;
         this.theGolem.essentiaAmount = jar.addToContainer(this.theGolem.essentia, this.theGolem.essentiaAmount);
         if (this.theGolem.essentiaAmount == 0) {
            this.theGolem.essentia = null;
         }

         LegacySounds.playSoundAtEntity(this.world, 
               this.theGolem, "game.neutral.swim", 0.2F, 1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
            );
         this.theGolem.updateCarried();
         LegacyWorld.markBlockForUpdate(this.world, this.jarX, this.jarY, this.jarZ);
      } else if (tile != null && tile instanceof TileEssentiaReservoir) {
         TileEssentiaReservoir trans = (TileEssentiaReservoir)tile;
         if (trans.getSuctionAmount(trans.facing) > 0
            && (trans.getSuctionType(trans.facing) == null || trans.getSuctionType(trans.facing) == this.theGolem.essentia)) {
            int added = trans.addEssentia(this.theGolem.essentia, this.theGolem.essentiaAmount, trans.facing);
            if (added > 0) {
               this.theGolem.essentiaAmount -= added;
               if (this.theGolem.essentiaAmount == 0) {
                  this.theGolem.essentia = null;
               }

               LegacySounds.playSoundAtEntity(this.world, 
                     this.theGolem,
                     "game.neutral.swim",
                     0.2F,
                     1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
                  );
               this.theGolem.updateCarried();
               LegacyWorld.markBlockForUpdate(this.world, this.jarX, this.jarY, this.jarZ);
            }
         }
      } else if (tile != null && tile instanceof IEssentiaTransport) {
         for (Integer side : GolemHelper.getMarkedSides(this.theGolem, tile, (byte)-1)) {
            IEssentiaTransport trans = (IEssentiaTransport)tile;
            if (trans.canInputFrom(EnumFacing.byIndex(side))
               && trans.getSuctionAmount(EnumFacing.byIndex(side)) > 0
               && (
                  trans.getSuctionType(EnumFacing.byIndex(side)) == null
                     || trans.getSuctionType(EnumFacing.byIndex(side)) == this.theGolem.essentia
               )) {
               int added = trans.addEssentia(this.theGolem.essentia, this.theGolem.essentiaAmount, EnumFacing.byIndex(side));
               if (added > 0) {
                  this.theGolem.essentiaAmount -= added;
                  if (this.theGolem.essentiaAmount == 0) {
                     this.theGolem.essentia = null;
                  }

                  LegacySounds.playSoundAtEntity(this.world, 
                        this.theGolem,
                        "game.neutral.swim",
                        0.2F,
                        1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
                     );
                  this.theGolem.updateCarried();
                  LegacyWorld.markBlockForUpdate(this.world, this.jarX, this.jarY, this.jarZ);
                  break;
               }
            }
         }
      }
   }
}
