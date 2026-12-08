package com.electrifiedded.thaumcraft4.entities.golems;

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
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;
import com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillableVoid;

public class GolemHelper {
   public static final double ADJACENT_RANGE = 4.0;
   static HashMap<String, TileJarFillable> jarlist = new HashMap<>();
   static ArrayList<GolemHelper.SortingItemTimeout> itemTimeout = new ArrayList<>();

   public static ArrayList<IInventory> getMarkedContainers(World world, EntityGolemBase golem) {
      ArrayList<IInventory> results = new ArrayList<>();

      for (Marker marker : golem.getMarkers()) {
         TileEntity te = LegacyWorld.getTileEntity(world, marker.x, marker.y, marker.z);
         if (marker.dim == world.provider.getDimension() && te != null && te instanceof IInventory) {
            results.add((IInventory)te);
            if (InventoryUtils.getDoubleChest(te) != null) {
               results.add(InventoryUtils.getDoubleChest(te));
            }
         }
      }

      return results;
   }

   public static ArrayList<IInventory> getMarkedContainersAdjacentToGolem(World world, EntityGolemBase golem) {
      ArrayList<IInventory> results = new ArrayList<>();

      for (IInventory inventory : getMarkedContainers(world, golem)) {
         TileEntity te = (TileEntity)inventory;
         if (golem.getDistanceSq(te.getPos().getX() + 0.5, te.getPos().getY() + 0.5, te.getPos().getZ() + 0.5) < 4.0) {
            results.add(inventory);
            if (InventoryUtils.getDoubleChest(te) != null) {
               results.add(InventoryUtils.getDoubleChest(te));
            }
         }
      }

      return results;
   }

   public static ArrayList<BlockPos> getMarkedBlocksAdjacentToGolem(World world, EntityGolemBase golem, byte color) {
      ArrayList<BlockPos> results = new ArrayList<>();

      for (Marker marker : golem.getMarkers()) {
         if ((marker.color == color || color == -1)
            && (
               LegacyWorld.getTileEntity(golem.world, marker.x, marker.y, marker.z) == null
                  || !(LegacyWorld.getTileEntity(golem.world, marker.x, marker.y, marker.z) instanceof IInventory)
            )
            && golem.getDistanceSq(marker.x + 0.5, marker.y + 0.5, marker.z + 0.5) < 4.0) {
            results.add(new BlockPos(marker.x, marker.y, marker.z));
         }
      }

      return results;
   }

   public static ArrayList<IInventory> getContainersWithRoom(World world, EntityGolemBase golem, byte color) {
      ArrayList<IInventory> results = new ArrayList<>();

      for (IInventory inventory : getMarkedContainers(world, golem)) {
         boolean hasRoom = false;

         for (Integer side : getMarkedSides(golem, (TileEntity)inventory, color)) {
            ItemStack result = InventoryUtils.placeItemStackIntoInventory(golem.getCarried(), inventory, side, false);
            if (!InventoryUtils.stacksEqual(result, golem.itemCarried)) {
               results.add(inventory);
               break;
            }

            if (InventoryUtils.getDoubleChest((TileEntity)inventory) != null) {
               result = InventoryUtils.placeItemStackIntoInventory(golem.getCarried(), InventoryUtils.getDoubleChest((TileEntity)inventory), side, false);
               if (!InventoryUtils.stacksEqual(result, golem.itemCarried)) {
                  results.add(InventoryUtils.getDoubleChest((TileEntity)inventory));
               }
            }
         }
      }

      return results;
   }

   public static ArrayList<IInventory> getContainersWithRoom(World world, EntityGolemBase golem, byte color, ItemStack itemToMatch) {
      ArrayList<IInventory> results = new ArrayList<>();

      for (IInventory inventory : getMarkedContainers(world, golem)) {
         boolean hasRoom = false;

         for (Integer side : getMarkedSides(golem, (TileEntity)inventory, color)) {
            ItemStack result = InventoryUtils.placeItemStackIntoInventory(itemToMatch, inventory, side, false);
            if (!InventoryUtils.stacksEqual(result, itemToMatch)) {
               results.add(inventory);
               break;
            }

            if (InventoryUtils.getDoubleChest((TileEntity)inventory) != null) {
               result = InventoryUtils.placeItemStackIntoInventory(itemToMatch, InventoryUtils.getDoubleChest((TileEntity)inventory), side, false);
               if (!InventoryUtils.stacksEqual(result, itemToMatch)) {
                  results.add(InventoryUtils.getDoubleChest((TileEntity)inventory));
               }
            }
         }
      }

      return results;
   }

   public static List<Integer> getMarkedSides(EntityGolemBase golem, TileEntity tile, byte color) {
      return getMarkedSides(golem, tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ(), tile.getWorld().provider.getDimension(), color);
   }

   public static List<Integer> getMarkedSides(EntityGolemBase golem, int x, int y, int z, int dim, byte color) {
      List<Integer> out = new ArrayList<>();
      ArrayList<Marker> gm = golem.getMarkers();
      if (gm != null && gm.size() != 0) {
         for (int a = 0; a < 6; a++) {
            Marker marker = new Marker(x, y, z, dim, (byte)a, color);
            if (contained(gm, marker)) {
               out.add(a);
            }
         }

         return out;
      } else {
         return out;
      }
   }

   public static boolean contained(ArrayList<Marker> l, Marker m) {
      for (Marker mark : l) {
         if (m.equalsFuzzy(mark)) {
            return true;
         }
      }

      return false;
   }

   public static ArrayList<IInventory> getContainersWithGoods(World world, EntityGolemBase golem, ItemStack goods, byte color) {
      ArrayList<IInventory> results = new ArrayList<>();

      for (IInventory inventory : getMarkedContainers(world, golem)) {
         try {
            for (Integer side : getMarkedSides(golem, (TileEntity)inventory, color)) {
               if (InventoryUtils.extractStack(inventory, goods, side, golem.checkOreDict(), golem.ignoreDamage(), golem.ignoreNBT(), false) != null) {
                  results.add(inventory);
                  break;
               }

               if (InventoryUtils.getDoubleChest((TileEntity)inventory) != null
                  && InventoryUtils.extractStack(
                        InventoryUtils.getDoubleChest((TileEntity)inventory), goods, side, golem.checkOreDict(), golem.ignoreDamage(), golem.ignoreNBT(), false
                     )
                     != null) {
                  results.add(InventoryUtils.getDoubleChest((TileEntity)inventory));
                  break;
               }
            }
         } catch (Exception var9) {
         }
      }

      return results;
   }

   public static ArrayList<ItemStack> getMissingItems(EntityGolemBase golem) {
      EnumFacing facing = EnumFacing.byIndex(golem.homeFacing);
      BlockPos home = golem.getHomePosition();
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      int slotCount = golem.inventory.slotCount;
      if (golem.getToggles()[0]) {
         ArrayList<ItemStack> qr = new ArrayList<>();

         for (int q = 0; q < slotCount; q++) {
            ItemStack toCheck = golem.inventory.inventory[q];
            if (toCheck != null) {
               ItemStack ret = toCheck.copy();
               qr.add(ret);
            }
         }

         return qr;
      } else {
         TileEntity tile = LegacyWorld.getTileEntity(golem.world, cX, cY, cZ);
         if (tile == null) {
            return null;
         } else {
            ArrayList<ItemStack> qr = new ArrayList<>();

            label105:
            for (int qx = 0; qx < slotCount; qx++) {
               ItemStack toCheck = golem.inventory.inventory[qx];
               if (toCheck != null) {
                  int foundAmount = 0;
                  boolean repeat = true;
                  boolean didRepeat = false;

                  while (repeat) {
                     if (didRepeat) {
                        repeat = false;
                     }

                     if (tile instanceof ISidedInventory && facing.ordinal() > -1) {
                        ISidedInventory isidedinventory = (ISidedInventory)tile;
                        int[] aint = isidedinventory.getSlotsForFace(EnumFacing.byIndex(facing.ordinal()));

                        for (int j = 0; j < aint.length; j++) {
                           if (InventoryUtils.areItemStacksEqual(
                              InventoryUtils.slot(((ISidedInventory)tile), aint[j]), toCheck, golem.checkOreDict(), golem.ignoreDamage(), golem.ignoreNBT()
                           )) {
                              foundAmount += InventoryUtils.slot(((ISidedInventory)tile), aint[j]).getCount();
                              if (foundAmount
                                 >= golem.inventory.getAmountNeededSmart(InventoryUtils.slot(((ISidedInventory)tile), aint[j]), golem.getUpgradeAmount(5) > 0)) {
                                 continue label105;
                              }
                           }
                        }
                     } else {
                        if (!(tile instanceof IInventory)) {
                           break;
                        }

                        int k = ((IInventory)tile).getSizeInventory();

                        for (int l = 0; l < k; l++) {
                           if (InventoryUtils.areItemStacksEqual(
                              InventoryUtils.slot(((IInventory)tile), l), toCheck, golem.checkOreDict(), golem.ignoreDamage(), golem.ignoreNBT()
                           )) {
                              foundAmount += InventoryUtils.slot(((IInventory)tile), l).getCount();
                              if (foundAmount >= golem.inventory.getAmountNeededSmart(InventoryUtils.slot(((IInventory)tile), l), golem.getUpgradeAmount(5) > 0)) {
                                 continue label105;
                              }
                           }
                        }
                     }

                     if (!didRepeat && InventoryUtils.getDoubleChest(tile) != null) {
                        tile = InventoryUtils.getDoubleChest(tile);
                        didRepeat = true;
                     } else {
                        repeat = false;
                     }
                  }

                  ItemStack ret = toCheck.copy();
                  ret.shrink(foundAmount);
                  qr.add(ret);
               }
            }

            return qr;
         }
      }
   }

   public static BlockPos findJarWithRoom(EntityGolemBase golem) {
      BlockPos dest = null;
      World world = golem.world;
      float dmod = golem.getRange();
      dmod *= dmod;
      ArrayList<TileEntity> jars = new ArrayList<>();
      ArrayList<TileEntity> others = new ArrayList<>();

      for (Marker marker : golem.getMarkers()) {
         TileEntity te = LegacyWorld.getTileEntity(world, marker.x, marker.y, marker.z);
         if (marker.dim == world.provider.getDimension() && te != null && te instanceof TileJarFillable) {
            if (te.getDistanceSq(golem.getHomePosition().getX(), golem.getHomePosition().getY(), golem.getHomePosition().getZ()) <= dmod) {
               jars.add((TileJarFillable)te);
            }
         } else if (marker.dim == world.provider.getDimension() && te != null && te instanceof TileEssentiaReservoir) {
            TileEssentiaReservoir res = (TileEssentiaReservoir)te;
            if (res.getSuctionAmount(res.facing) > 0
               && (res.getSuctionType(res.facing) == null || res.getSuctionType(res.facing) == golem.essentia)
               && te.getDistanceSq(golem.getHomePosition().getX(), golem.getHomePosition().getY(), golem.getHomePosition().getZ()) <= dmod) {
               others.add(te);
            }
         } else if (marker.dim == world.provider.getDimension() && te != null && te instanceof IEssentiaTransport) {
            IEssentiaTransport trans = (IEssentiaTransport)te;
            if (golem.essentia != null
               && golem.essentiaAmount > 0
               && trans.canInputFrom(EnumFacing.byIndex(marker.side))
               && trans.getSuctionAmount(EnumFacing.byIndex(marker.side)) > 0
               && (
                  trans.getSuctionType(EnumFacing.byIndex(marker.side)) == null
                     || trans.getSuctionType(EnumFacing.byIndex(marker.side)) == golem.essentia
               )
               && te.getDistanceSq(golem.getHomePosition().getX(), golem.getHomePosition().getY(), golem.getHomePosition().getZ()) <= dmod) {
               others.add(te);
            }
         }
      }

      if (jars.size() > 0) {
         jarlist.clear();

         for (TileEntity jar : jars) {
            jarlist.put(jar.getPos().getX() + ":" + jar.getPos().getY() + ":" + jar.getPos().getZ(), (TileJarFillable)jar);
            getConnectedJars((TileJarFillable)jar);
         }
      } else if (others.size() == 0) {
         return null;
      }

      jars = new ArrayList<>();

      for (TileEntity te : others) {
         jars.add(te);
      }

      for (TileJarFillable jar : jarlist.values()) {
         if (jar.aspect != null
            && jar.amount > 0
            && jar.amount < jar.maxAmount
            && jar.aspectFilter != null
            && golem.essentia != null
            && golem.essentiaAmount > 0
            && jar.aspect.equals(golem.essentia)
            && jar.doesContainerAccept(golem.essentia)) {
            jars.add(jar);
         }
      }

      if (jars.size() == 0) {
         for (TileJarFillable jarx : jarlist.values()) {
            if ((jarx.aspect == null || jarx.amount == 0) && jarx.aspectFilter != null && jarx.doesContainerAccept(golem.essentia)) {
               jars.add(jarx);
            }
         }
      }

      if (jars.size() == 0) {
         for (TileJarFillable jarxx : jarlist.values()) {
            if (jarxx.aspect != null
               && jarxx.amount >= jarxx.maxAmount
               && jarxx instanceof TileJarFillableVoid
               && jarxx.aspectFilter != null
               && golem.essentia != null
               && golem.essentiaAmount > 0
               && jarxx.aspect.equals(golem.essentia)
               && jarxx.doesContainerAccept(golem.essentia)) {
               jars.add(jarxx);
            }
         }
      }

      if (jars.size() == 0) {
         for (TileJarFillable jarxxx : jarlist.values()) {
            if (jarxxx.aspect != null
               && jarxxx.amount > 0
               && jarxxx.amount < jarxxx.maxAmount
               && jarxxx.aspectFilter == null
               && golem.essentia != null
               && golem.essentiaAmount > 0
               && jarxxx.aspect.equals(golem.essentia)
               && jarxxx.doesContainerAccept(golem.essentia)) {
               jars.add(jarxxx);
            }
         }
      }

      if (jars.size() == 0) {
         for (TileJarFillable jarxxxx : jarlist.values()) {
            if ((jarxxxx.aspect == null || jarxxxx.amount == 0)
               && jarxxxx.aspectFilter == null
               && !(jarxxxx instanceof TileJarFillableVoid)
               && jarxxxx.doesContainerAccept(golem.essentia)) {
               jars.add(jarxxxx);
            }
         }
      }

      if (jars.size() == 0) {
         for (TileJarFillable jarxxxxx : jarlist.values()) {
            if (jarxxxxx.aspect != null
               && jarxxxxx instanceof TileJarFillableVoid
               && jarxxxxx.aspectFilter == null
               && golem.essentia != null
               && golem.essentiaAmount > 0
               && jarxxxxx.aspect.equals(golem.essentia)
               && jarxxxxx.doesContainerAccept(golem.essentia)) {
               jars.add(jarxxxxx);
            }
         }
      }

      if (jars.size() == 0) {
         for (TileJarFillable jarxxxxxx : jarlist.values()) {
            if ((jarxxxxxx.aspect == null || jarxxxxxx.amount == 0)
               && jarxxxxxx.aspectFilter == null
               && jarxxxxxx instanceof TileJarFillableVoid
               && jarxxxxxx.doesContainerAccept(golem.essentia)) {
               jars.add(jarxxxxxx);
            }
         }
      }

      double dist = Double.MAX_VALUE;

      for (TileEntity jarxxxxxxx : jars) {
         double d = jarxxxxxxx.getDistanceSq(golem.getHomePosition().getX(), golem.getHomePosition().getY(), golem.getHomePosition().getZ());
         if (jarxxxxxxx instanceof TileJarFillableVoid) {
            d += dmod;
         }

         if (d < dist) {
            dist = d;
            dest = new BlockPos(jarxxxxxxx.getPos().getX(), jarxxxxxxx.getPos().getY(), jarxxxxxxx.getPos().getZ());
         }
      }

      jarlist.clear();
      return dest;
   }

   private static void getConnectedJars(TileJarFillable jar) {
      World world = jar.getWorld();

      for (int dir = 0; dir < 6; dir++) {
         EnumFacing fd = EnumFacing.byIndex(dir);
         int xx = jar.getPos().getX() + fd.getXOffset();
         int yy = jar.getPos().getY() + fd.getYOffset();
         int zz = jar.getPos().getZ() + fd.getZOffset();
         if (!jarlist.containsKey(xx + ":" + yy + ":" + zz)) {
            TileEntity te = LegacyWorld.getTileEntity(world, xx, yy, zz);
            if (te != null && te instanceof TileJarFillable) {
               jarlist.put(te.getPos().getX() + ":" + te.getPos().getY() + ":" + te.getPos().getZ(), (TileJarFillable)te);
               getConnectedJars((TileJarFillable)te);
            }
         }
      }
   }

   /** TC4 getReggedLiquids/getMissingLiquids: fluids the home tank (side homeFacing) accepts, filtered by the golem's filter slots. */
   public static ArrayList<FluidStack> getMissingLiquids(EntityGolemBase golem) {
      ArrayList<FluidStack> out = new ArrayList<>();
      EnumFacing facing = EnumFacing.byIndex(golem.homeFacing);
      BlockPos home = golem.getHomePosition();
      TileEntity tile = golem.world.getTileEntity(home.offset(facing.getOpposite()));
      if (!FluidCompat.has(tile)) return out;
      FluidCompat.FH fh = FluidCompat.of(tile);
      for (net.minecraftforge.fluids.Fluid fluid : FluidRegistry.getRegisteredFluids().values()) {
         if (golem.fluidCarried != null && golem.fluidCarried.amount > 0 && golem.fluidCarried.getFluid() != fluid) continue;
         if (!fh.canFill(facing, fluid)) continue;
         FluidStack fs = new FluidStack(fluid, Integer.MAX_VALUE);
         if (golem.inventory.hasSomething()) {
            boolean found = false;
            for (int a = 0; a < golem.inventory.slotCount; a++) {
               ItemStack s = golem.inventory.inventory[a];
               FluidStack fis = s == null ? null : net.minecraftforge.fluids.FluidUtil.getFluidContained(s);
               if (fis != null && fis.isFluidEqual(fs)) {
                  found = true;
                  break;
               }
            }
            if (!found) continue;
         }
         out.add(fs);
      }
      return out;
   }

   public static Vec3d findPossibleLiquid(FluidStack ls, EntityGolemBase golem) {
      EnumFacing facing = EnumFacing.byIndex(golem.homeFacing);
      BlockPos home = golem.getHomePosition();
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      float dmod = golem.getRange();
      BlockPos v = null;
      ArrayList<FluidCompat.FH> fluidhandlers = getMarkedFluidHandlers(ls, golem.world, golem);
      double dd = Double.MAX_VALUE;
      if (fluidhandlers != null) {
         for (FluidCompat.FH fluidhandler : fluidhandlers) {
            if (fluidhandler != null) {
               TileEntity tile = fluidhandler.te;
               double d = golem.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5);
               if (d <= dmod * dmod && d < dd) {
                  dd = d;
                  v = new BlockPos(tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ());
               }
            }
         }
      }

      if (v == null) {
         ArrayList<BlockPos> inworld = getMarkedFluidBlocks(ls, golem.world, golem);
         dd = Double.MAX_VALUE;
         if (inworld != null) {
            for (BlockPos coord : inworld) {
               if (coord != null) {
                  double d = golem.getDistanceSq(coord.getX() + 0.5, coord.getY() + 0.5, coord.getZ() + 0.5);
                  if (d <= dmod * dmod && d < dd) {
                     dd = d;
                     v = new BlockPos(coord.getX(), coord.getY(), coord.getZ());
                  }
               }
            }
         }
      }

      return v != null ? new Vec3d(v.getX(), v.getY(), v.getZ()) : null;
   }

   public static ArrayList<Marker> getMarkedFluidHandlersAdjacentToGolem(FluidStack ls, World world, EntityGolemBase golem) {
      ArrayList<Marker> results = new ArrayList<>();

      for (Marker marker : golem.getMarkers()) {
         TileEntity te = LegacyWorld.getTileEntity(world, marker.x, marker.y, marker.z);
         if (marker.dim == world.provider.getDimension()
            && te != null
            && FluidCompat.has(te)
            && golem.getDistanceSq(te.getPos().getX() + 0.5, te.getPos().getY() + 0.5, te.getPos().getZ() + 0.5) < 4.0) {
            FluidStack fs = FluidCompat.of(te).drain(EnumFacing.byIndex(marker.side), new FluidStack(ls.getFluid(), 1), false);
            if (fs != null && fs.amount > 0) {
               results.add(marker);
            }
         }
      }

      return results;
   }

   public static ArrayList<FluidCompat.FH> getMarkedFluidHandlers(FluidStack ls, World world, EntityGolemBase golem) {
      ArrayList<FluidCompat.FH> results = new ArrayList<>();

      for (Marker marker : golem.getMarkers()) {
         TileEntity te = LegacyWorld.getTileEntity(world, marker.x, marker.y, marker.z);
         if (marker.dim == world.provider.getDimension() && te != null && FluidCompat.has(te)) {
            FluidStack fs = FluidCompat.of(te).drain(EnumFacing.byIndex(marker.side), new FluidStack(ls.getFluid(), 1), false);
            if (fs != null && fs.amount > 0) {
               results.add(FluidCompat.of(te));
            }
         }
      }

      return results;
   }

   public static ArrayList<BlockPos> getMarkedFluidBlocks(FluidStack ls, World world, EntityGolemBase golem) {
      ArrayList<BlockPos> results = new ArrayList<>();

      for (Marker marker : golem.getMarkers()) {
         Block bi = LegacyWorld.getBlock(world, marker.x, marker.y, marker.z);
         if (marker.dim == world.provider.getDimension() && ls.getFluid().getBlock() == bi) {
            if (bi instanceof BlockFluidBase && ((BlockFluidBase)bi).canDrain(world, new BlockPos(marker.x, marker.y, marker.z))) {
               results.add(new BlockPos(marker.x, marker.y, marker.z));
            } else if (ls.getFluid() == FluidRegistry.WATER || ls.getFluid() == FluidRegistry.LAVA) {
               int wmd = LegacyWorld.getBlockMetadata(world, marker.x, marker.y, marker.z);
               if ((
                     FluidRegistry.lookupFluidForBlock(bi) == FluidRegistry.WATER && ls.getFluid() == FluidRegistry.WATER
                        || FluidRegistry.lookupFluidForBlock(bi) == FluidRegistry.LAVA && ls.getFluid() == FluidRegistry.LAVA
                  )
                  && wmd == 0) {
                  results.add(new BlockPos(marker.x, marker.y, marker.z));
               }
            }
         }
      }

      return results;
   }

   public static ArrayList<ItemStack> getItemsNeeded(EntityGolemBase golem, boolean fuzzy) {
      ArrayList<ItemStack> needed = null;
      switch (golem.getCore()) {
         case 1:
            needed = golem.inventory.getItemsNeeded(golem.getUpgradeAmount(5) > 0);
            if (needed.size() == 0) {
               return null;
            }

            return filterEmptyCore(golem, needed);
         case 8:
            needed = golem.inventory.getItemsNeeded(golem.getUpgradeAmount(5) > 0);
            if (needed.size() == 0) {
               return null;
            }

            return filterUseCore(golem, needed);
         case 10:
            needed = getItemsInHomeContainer(golem);
            return filterSortCore(golem, needed);
         default:
            return needed;
      }
   }

   private static ArrayList<ItemStack> filterEmptyCore(EntityGolemBase golem, ArrayList<ItemStack> in) {
      ArrayList<ItemStack> out = new ArrayList<>();

      for (ItemStack itemToMatch : in) {
         if (!isOnTimeOut(golem, itemToMatch) && findSomethingEmptyCore(golem, itemToMatch)) {
            out.add(itemToMatch);
         }
      }

      return out;
   }

   private static ArrayList<ItemStack> filterUseCore(EntityGolemBase golem, ArrayList<ItemStack> in) {
      ArrayList<ItemStack> out = new ArrayList<>();

      for (ItemStack itemToMatch : in) {
         if (!isOnTimeOut(golem, itemToMatch) && findSomethingUseCore(golem, itemToMatch)) {
            out.add(itemToMatch);
         }
      }

      return out;
   }

   private static ArrayList<ItemStack> filterSortCore(EntityGolemBase golem, ArrayList<ItemStack> in) {
      ArrayList<ItemStack> out = new ArrayList<>();

      for (ItemStack itemToMatch : in) {
         if (!isOnTimeOut(golem, itemToMatch) && findSomethingSortCore(golem, itemToMatch)) {
            out.add(itemToMatch);
         }
      }

      return out;
   }

   public static boolean findSomethingUseCore(EntityGolemBase golem, ItemStack itemToMatch) {
      for (byte col : golem.getColorsMatching(itemToMatch)) {
         for (Marker marker : golem.getMarkers()) {
            if ((marker.color == col || col == -1)
               && (!golem.getToggles()[0] || LegacyWorld.isAirBlock(golem.world, marker.x, marker.y, marker.z))
               && (golem.getToggles()[0] || !LegacyWorld.isAirBlock(golem.world, marker.x, marker.y, marker.z))) {
               EnumFacing opp = EnumFacing.byIndex(marker.side);
               if (LegacyWorld.isAirBlock(golem.world, marker.x + opp.getXOffset(), marker.y + opp.getYOffset(), marker.z + opp.getZOffset())) {
                  return true;
               }
            }
         }
      }

      itemTimeout.add(
         new GolemHelper.SortingItemTimeout(golem.getEntityId(), itemToMatch.copy(), System.currentTimeMillis() + TC4Config.golemIgnoreDelay)
      );
      return false;
   }

   public static boolean findSomethingEmptyCore(EntityGolemBase golem, ItemStack itemToMatch) {
      ArrayList<Byte> matchingColors = golem.getColorsMatching(itemToMatch);

      for (byte color : matchingColors) {
         ArrayList<IInventory> markers = getContainersWithRoom(golem.world, golem, color, itemToMatch);
         if (markers.size() != 0) {
            EnumFacing i$1 = EnumFacing.byIndex(golem.homeFacing);
            BlockPos marker = golem.getHomePosition();
            int cX = marker.getX() - i$1.getXOffset();
            int cY = marker.getY() - i$1.getYOffset();
            int cZ = marker.getZ() - i$1.getZOffset();
            double range = Double.MAX_VALUE;
            float dmod = golem.getRange();

            for (IInventory te : markers) {
               double distance = golem.getDistanceSq(
                  ((TileEntity)te).getPos().getX() + 0.5, ((TileEntity)te).getPos().getY() + 0.5, ((TileEntity)te).getPos().getZ() + 0.5
               );
               if (distance < range
                  && distance <= dmod * dmod
                  && (((TileEntity)te).getPos().getX() != cX || ((TileEntity)te).getPos().getY() != cY || ((TileEntity)te).getPos().getZ() != cZ)) {
                  return true;
               }
            }
         }
      }

      for (byte colorx : matchingColors) {
         for (Marker marker1 : golem.getMarkers()) {
            if ((marker1.color == colorx || colorx == -1)
               && (
                  LegacyWorld.getTileEntity(golem.world, marker1.x, marker1.y, marker1.z) == null
                     || !(LegacyWorld.getTileEntity(golem.world, marker1.x, marker1.y, marker1.z) instanceof IInventory)
               )) {
               return true;
            }
         }
      }

      itemTimeout.add(
         new GolemHelper.SortingItemTimeout(golem.getEntityId(), itemToMatch.copy(), System.currentTimeMillis() + TC4Config.golemIgnoreDelay)
      );
      return false;
   }

   public static boolean findSomethingSortCore(EntityGolemBase golem, ItemStack itemToMatch) {
      ArrayList<IInventory> markers = getContainersWithRoom(golem.world, golem, (byte)-1, itemToMatch);
      if (markers.size() != 0) {
         EnumFacing i$1 = EnumFacing.byIndex(golem.homeFacing);
         BlockPos marker = golem.getHomePosition();
         int cX = marker.getX() - i$1.getXOffset();
         int cY = marker.getY() - i$1.getYOffset();
         int cZ = marker.getZ() - i$1.getZOffset();
         double range = Double.MAX_VALUE;
         float dmod = golem.getRange();

         for (IInventory te : markers) {
            double distance = golem.getDistanceSq(
               ((TileEntity)te).getPos().getX() + 0.5, ((TileEntity)te).getPos().getY() + 0.5, ((TileEntity)te).getPos().getZ() + 0.5
            );
            if (distance < range
               && distance <= dmod * dmod
               && (((TileEntity)te).getPos().getX() != cX || ((TileEntity)te).getPos().getY() != cY || ((TileEntity)te).getPos().getZ() != cZ)) {
               for (int side : getMarkedSides(golem, (TileEntity)te, (byte)-1)) {
                  if (InventoryUtils.inventoryContains(te, itemToMatch, side, golem.checkOreDict(), golem.ignoreDamage(), golem.ignoreNBT())) {
                     return true;
                  }
               }
            }
         }
      }

      itemTimeout.add(
         new GolemHelper.SortingItemTimeout(golem.getEntityId(), itemToMatch.copy(), System.currentTimeMillis() + TC4Config.golemIgnoreDelay)
      );
      return false;
   }

   public static boolean isOnTimeOut(EntityGolemBase golem, ItemStack stack) {
      GolemHelper.SortingItemTimeout tos = new GolemHelper.SortingItemTimeout(golem.getEntityId(), stack, 0L);
      if (itemTimeout.contains(tos)) {
         int q = itemTimeout.indexOf(tos);
         GolemHelper.SortingItemTimeout tos2 = itemTimeout.get(q);
         if (System.currentTimeMillis() < tos2.time) {
            return true;
         }

         itemTimeout.remove(q);
      }

      return false;
   }

   public static boolean validTargetForItem(EntityGolemBase golem, ItemStack stack) {
      if (isOnTimeOut(golem, stack)) {
         return false;
      } else {
         EnumFacing facing = EnumFacing.byIndex(golem.homeFacing);
         BlockPos home = golem.getHomePosition();
         int cX = home.getX() - facing.getXOffset();
         int cY = home.getY() - facing.getYOffset();
         int cZ = home.getZ() - facing.getZOffset();
         switch (golem.getCore()) {
            case 1:
               return findSomethingEmptyCore(golem, stack);
            case 8:
               return findSomethingUseCore(golem, stack);
            case 10:
               return findSomethingSortCore(golem, stack);
            default:
               TileEntity tile = LegacyWorld.getTileEntity(golem.world, cX, cY, cZ);
               ArrayList<ItemStack> neededList = getItemsNeeded(golem, golem.getUpgradeAmount(5) > 0);
               if (neededList != null && neededList.size() > 0) {
                  for (ItemStack ss : neededList) {
                     if (InventoryUtils.areItemStacksEqual(ss, golem.itemCarried, golem.checkOreDict(), golem.ignoreDamage(), golem.ignoreNBT())) {
                        return true;
                     }
                  }
               }

               itemTimeout.add(
                  new GolemHelper.SortingItemTimeout(golem.getEntityId(), stack.copy(), System.currentTimeMillis() + TC4Config.golemIgnoreDelay)
               );
               return false;
         }
      }
   }

   public static ItemStack getFirstItemUsingTimeout(EntityGolemBase golem, IInventory inventory, int side, boolean doit) {
      ItemStack stack1 = null;
      if (inventory instanceof ISidedInventory && side > -1) {
         ISidedInventory isidedinventory = (ISidedInventory)inventory;
         int[] aint = isidedinventory.getSlotsForFace(EnumFacing.byIndex(side));

         for (int j = 0; j < aint.length; j++) {
            if (stack1 == null && InventoryUtils.slot(inventory, aint[j]) != null) {
               if (isOnTimeOut(golem, InventoryUtils.slot(inventory, aint[j]))) {
                  continue;
               }

               stack1 = InventoryUtils.slot(inventory, aint[j]).copy();
               stack1.setCount(golem.getCarrySpace());
            }

            if (stack1 != null) {
               stack1 = InventoryUtils.attemptExtraction(inventory, stack1, aint[j], side, false, false, false, doit);
            }

            if (stack1 != null) {
               break;
            }
         }
      } else {
         int k = inventory.getSizeInventory();

         for (int l = 0; l < k; l++) {
            if (stack1 == null && InventoryUtils.slot(inventory, l) != null) {
               if (isOnTimeOut(golem, InventoryUtils.slot(inventory, l))) {
                  continue;
               }

               stack1 = InventoryUtils.slot(inventory, l).copy();
               stack1.setCount(golem.getCarrySpace());
            }

            if (stack1 != null) {
               stack1 = InventoryUtils.attemptExtraction(inventory, stack1, l, side, false, false, false, doit);
            }

            if (stack1 != null) {
               break;
            }
         }
      }

      if (stack1 != null && stack1.getCount() != 0) {
         return stack1.copy();
      } else {
         if (doit) {
            inventory.markDirty();
         }

         return null;
      }
   }

   public static ArrayList<ItemStack> getItemsInHomeContainer(EntityGolemBase golem) {
      EnumFacing facing = EnumFacing.byIndex(golem.homeFacing);
      BlockPos home = golem.getHomePosition();
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      TileEntity tile = LegacyWorld.getTileEntity(golem.world, cX, cY, cZ);
      if (tile != null && tile instanceof IInventory) {
         int[] aint = null;
         ArrayList<ItemStack> out = new ArrayList<>();
         IInventory inv = (IInventory)tile;
         if (tile instanceof ISidedInventory && facing.ordinal() > -1) {
            aint = ((ISidedInventory)inv).getSlotsForFace(EnumFacing.byIndex(facing.ordinal()));
         } else {
            aint = new int[inv.getSizeInventory()];
            int a = 0;

            while (a < inv.getSizeInventory()) {
               aint[a] = a++;
            }
         }

         if (aint != null && aint.length > 0) {
            for (int j = 0; j < aint.length; j++) {
               if (InventoryUtils.slot(inv, aint[j]) != null) {
                  out.add(InventoryUtils.slot(inv, aint[j]).copy());
               }
            }
         }

         return out;
      } else {
         return null;
      }
   }

   public static class SortingItemTimeout implements Comparable {
      ItemStack stack = null;
      int golemId = 0;
      long time = 0L;

      public SortingItemTimeout(int golemId, ItemStack stack, long time) {
         this.stack = stack;
         this.golemId = golemId;
         this.time = time;
      }

      @Override
      public int compareTo(Object arg0) {
         return this.equals(arg0) ? 0 : -1;
      }

      @Override
      public boolean equals(Object obj) {
         if (obj instanceof GolemHelper.SortingItemTimeout) {
            GolemHelper.SortingItemTimeout t = (GolemHelper.SortingItemTimeout)obj;
            if (this.golemId != t.golemId) {
               return false;
            }

            if (!this.stack.isItemEqual(t.stack)) {
               return false;
            }

            if (!ItemStack.areItemStackTagsEqual(this.stack, t.stack)) {
               return false;
            }
         }

         return true;
      }
   }
}
