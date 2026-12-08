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
import java.util.Collections;
import java.util.HashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidBlock;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;
import com.electrifiedded.thaumcraft4.entities.golems.Marker;

public class AILiquidGather extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int waterX;
   private int waterY;
   private int waterZ;
   private EnumFacing markerOrientation;
   private World world;
   private float pumpDist = 0.0F;
   int count = 0;
   HashMap<BlockPos, ArrayList<AILiquidGather.SourceBlock>> queue = new HashMap<>();
   ArrayList<BlockPos> cache = new ArrayList<>();
   BlockPos origin = null;

   public AILiquidGather(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      ArrayList<FluidStack> fluids = GolemHelper.getMissingLiquids(this.theGolem);
      if (fluids == null) {
         return false;
      } else if (this.theGolem.itemWatched != null && fluids.size() != 0 && this.theGolem.getNavigator().noPath()) {
         EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
         BlockPos home = this.theGolem.getHomePosition();
         int cX = home.getX() - facing.getXOffset();
         int cY = home.getY() - facing.getYOffset();
         int cZ = home.getZ() - facing.getZOffset();
         int camt = 0;
         if (this.theGolem.fluidCarried != null) {
            camt = this.theGolem.fluidCarried.amount;
         }

         int max = this.theGolem.getFluidCarryLimit();

         for (FluidStack fluid : fluids) {
            for (Marker marker : GolemHelper.getMarkedFluidHandlersAdjacentToGolem(fluid, this.world, this.theGolem)) {
               TileEntity te = LegacyWorld.getTileEntity(this.world, marker.x, marker.y, marker.z);
               if (te != null && FluidCompat.has(te)) {
                  FluidStack fs = FluidCompat.of(te).drain(EnumFacing.byIndex(marker.side), new FluidStack(fluid.getFluid(), max - camt), false);
                  if (fs != null && fs.amount > 0) {
                     return true;
                  }
               }
            }

            for (BlockPos loc : GolemHelper.getMarkedBlocksAdjacentToGolem(this.world, this.theGolem, (byte)-1)) {
               Block bi = LegacyWorld.getBlock(this.world, loc.getX(), loc.getY(), loc.getZ());
               if (fluid.getFluid().getBlock() == bi) {
                  if (bi instanceof IFluidBlock && ((IFluidBlock)bi).canDrain(this.world, loc)) {
                     FluidStack fs = ((IFluidBlock)bi).drain(this.world, loc, false);
                     return fs != null && fs.amount <= max - camt;
                  }

                  if (fluid.getFluid() == FluidRegistry.WATER || fluid.getFluid() == FluidRegistry.LAVA) {
                     return LegacyWorld.getBlockMetadata(this.world, loc.getX(), loc.getY(), loc.getZ()) == 0;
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
      return this.count < 20 && this.theGolem.itemWatched != null;
   }

   public boolean isInterruptible() {
      return false;
   }

   public void startExecuting() {
      this.count = 0;
   }

   public void resetTask() {
      this.count = 0;
      this.theGolem.itemWatched = null;
      super.resetTask();
   }

   public void updateTask() {
      this.count++;
      if (this.count >= 10) {
         EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
         BlockPos home = this.theGolem.getHomePosition();
         int cX = home.getX() - facing.getXOffset();
         int cY = home.getY() - facing.getYOffset();
         int cZ = home.getZ() - facing.getZOffset();
         int camt = 0;
         if (this.theGolem.fluidCarried != null) {
            camt = this.theGolem.fluidCarried.amount;
         }

         int max = this.theGolem.getFluidCarryLimit();
         ArrayList<FluidStack> fluids = GolemHelper.getMissingLiquids(this.theGolem);
         if (fluids != null) {
            for (FluidStack fluidstack : fluids) {
               for (Marker marker : GolemHelper.getMarkedFluidHandlersAdjacentToGolem(fluidstack, this.world, this.theGolem)) {
                  TileEntity te = LegacyWorld.getTileEntity(this.world, marker.x, marker.y, marker.z);
                  if (te != null && FluidCompat.has(te)) {
                     FluidStack fs = FluidCompat.of(te)
                        .drain(EnumFacing.byIndex(marker.side), new FluidStack(fluidstack.getFluid(), max - camt), true);
                     if (fs != null && fs.amount > 0) {
                        if (this.theGolem.fluidCarried != null) {
                           this.theGolem.fluidCarried.amount = this.theGolem.fluidCarried.amount + fs.amount;
                        } else {
                           this.theGolem.fluidCarried = fs.copy();
                        }

                        if (fs.amount > 200) {
                           LegacySounds.playSoundAtEntity(this.world, 
                                 this.theGolem,
                                 "game.neutral.swim",
                                 0.2F * ((float)fs.amount / max),
                                 1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
                              );
                        }

                        this.theGolem.updateCarried();
                        if (this.theGolem.fluidCarried.amount >= this.theGolem.getFluidCarryLimit()) {
                           this.theGolem.itemWatched = null;
                        }

                        this.count = 0;
                     }
                  }
               }

               for (BlockPos loc : GolemHelper.getMarkedBlocksAdjacentToGolem(this.world, this.theGolem, (byte)-1)) {
                  Block bi = LegacyWorld.getBlock(this.world, loc.getX(), loc.getY(), loc.getZ());
                  int md = LegacyWorld.getBlockMetadata(this.world, loc.getX(), loc.getY(), loc.getZ());
                  int i = loc.getX();
                  int j = loc.getY();
                  int k = loc.getZ();
                  if (this.theGolem.getUpgradeAmount(5) > 0) {
                     if (!this.queue.containsKey(loc) || this.queue.get(loc).size() == 0) {
                        this.rebuildQueue(loc, fluidstack.getFluid());
                     }

                     if (this.queue.containsKey(loc) && this.queue.get(loc).size() > 0) {
                        ArrayList<AILiquidGather.SourceBlock> t = this.queue.get(loc);

                        do {
                           BlockPos current = t.get(0).loc;
                           i = current.getX();
                           j = current.getY();
                           k = current.getZ();
                           t.remove(0);
                        } while (t.size() > 0 && !this.validFluidBlock(fluidstack.getFluid(), i, j, k));

                        this.queue.put(loc, t);
                     }
                  }

                  if (fluidstack.getFluid().getBlock() == bi) {
                     if (bi instanceof BlockFluidBase && ((IFluidBlock)bi).canDrain(this.world, new BlockPos(i, j, k))) {
                        FluidStack fs = ((IFluidBlock)bi).drain(this.world, new BlockPos(i, j, k), false);
                        if (fs != null && fs.amount <= max - camt) {
                           ((IFluidBlock)bi).drain(this.world, new BlockPos(i, j, k), true);
                           if (this.theGolem.fluidCarried != null) {
                              this.theGolem.fluidCarried.amount = this.theGolem.fluidCarried.amount + fs.amount;
                           } else {
                              this.theGolem.fluidCarried = fs.copy();
                           }

                           LegacyWorld.setBlockToAir(this.world, i, j, k);
                           LegacySounds.playSoundAtEntity(this.world, 
                                 this.theGolem,
                                 "game.neutral.swim",
                                 0.2F,
                                 1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
                              );
                           this.theGolem.updateCarried();
                           if (this.theGolem.fluidCarried.amount > this.theGolem.getFluidCarryLimit() - 1000) {
                              this.theGolem.itemWatched = null;
                           }

                           this.count = 0;
                        }
                     } else if (fluidstack.getFluid() == FluidRegistry.WATER || fluidstack.getFluid() == FluidRegistry.LAVA) {
                        int wmd = LegacyWorld.getBlockMetadata(this.world, i, j, k);
                        if ((
                              FluidRegistry.lookupFluidForBlock(bi) == FluidRegistry.WATER && fluidstack.getFluid() == FluidRegistry.WATER
                                 || FluidRegistry.lookupFluidForBlock(bi) == FluidRegistry.LAVA && fluidstack.getFluid() == FluidRegistry.LAVA
                           )
                           && wmd == 0) {
                           FluidStack fs = new FluidStack(fluidstack.getFluid(), 1000);
                           if (this.theGolem.fluidCarried != null) {
                              this.theGolem.fluidCarried.amount = this.theGolem.fluidCarried.amount + fs.amount;
                           } else {
                              this.theGolem.fluidCarried = fs.copy();
                           }

                           LegacyWorld.setBlockToAir(this.world, i, j, k);
                           LegacySounds.playSoundAtEntity(this.world, 
                                 this.theGolem,
                                 "game.neutral.swim",
                                 0.2F,
                                 1.0F + (this.world.rand.nextFloat() - this.world.rand.nextFloat()) * 0.3F
                              );
                           this.theGolem.updateCarried();
                           if (this.theGolem.fluidCarried.amount > this.theGolem.getFluidCarryLimit() - 1000) {
                              this.theGolem.itemWatched = null;
                           }

                           this.count = 0;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean validFluidBlock(Fluid fluid, int i, int j, int k) {
      Block bi = LegacyWorld.getBlock(this.world, i, j, k);
      if (FluidRegistry.lookupFluidForBlock(bi) != fluid) {
         return false;
      } else {
         if (bi instanceof BlockFluidBase && ((IFluidBlock)bi).canDrain(this.world, new BlockPos(i, j, k))) {
            FluidStack fs = ((IFluidBlock)bi).drain(this.world, new BlockPos(i, j, k), false);
            if (fs != null) {
               return true;
            }
         }

         return (
               FluidRegistry.lookupFluidForBlock(bi) == FluidRegistry.WATER && fluid == FluidRegistry.WATER
                  || FluidRegistry.lookupFluidForBlock(bi) == FluidRegistry.LAVA && fluid == FluidRegistry.LAVA
            )
            && LegacyWorld.getBlockMetadata(this.world, i, j, k) == 0;
      }
   }

   private void rebuildQueue(BlockPos loc, Fluid fluid) {
      this.pumpDist = this.theGolem.getRange() * this.theGolem.getRange();
      this.cache.clear();
      this.origin = loc;
      ArrayList<AILiquidGather.SourceBlock> sources = new ArrayList<>();
      this.getConnectedFluidBlocks(this.world, loc.getX(), loc.getY(), loc.getZ(), fluid, sources);
      Collections.sort(sources, Collections.reverseOrder());
      this.queue.put(loc, sources);
   }

   private void getConnectedFluidBlocks(World world, int x, int y, int z, Fluid fluid, ArrayList<AILiquidGather.SourceBlock> sources) {
      try {
         if (this.cache.contains(new BlockPos(x, y, z))) {
            return;
         }

         this.cache.add(new BlockPos(x, y, z));

         for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
               for (int c = -1; c <= 1; c++) {
                  if (a != 0 || b != 0 || c != 0) {
                     int xx = x + a;
                     int yy = y + b;
                     int zz = z + c;
                     BlockPos cc = new BlockPos(xx, yy, zz);
                     float dist = (float)cc.distanceSq(this.origin);
                     if (!(dist > this.pumpDist)) {
                        Block bi = LegacyWorld.getBlock(world, xx, yy, zz);
                        if (bi == Blocks.FLOWING_LAVA) {
                           bi = Blocks.LAVA;
                        }

                        if (bi == Blocks.FLOWING_WATER) {
                           bi = Blocks.WATER;
                        }

                        Fluid fi = FluidRegistry.lookupFluidForBlock(bi);
                        if (fi != null && fi == fluid) {
                           if (this.validFluidBlock(fluid, xx, yy, zz)) {
                              sources.add(new AILiquidGather.SourceBlock(cc, dist));
                           }

                           this.getConnectedFluidBlocks(world, xx, yy, zz, fluid, sources);
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception var17) {
      }
   }

   private class SourceBlock implements Comparable {
      BlockPos loc;
      float dist;

      public SourceBlock(BlockPos loc, float dist) {
         this.loc = loc;
         this.dist = dist;
      }

      public int compareTo(AILiquidGather.SourceBlock target) {
         return target.dist < this.dist ? 1 : (target.dist > this.dist ? -1 : 0);
      }

      @Override
      public int compareTo(Object target) {
         return this.compareTo((AILiquidGather.SourceBlock)target);
      }
   }
}
