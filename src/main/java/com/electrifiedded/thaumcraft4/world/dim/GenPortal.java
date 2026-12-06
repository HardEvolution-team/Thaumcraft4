package com.electrifiedded.thaumcraft4.world.dim;

import com.electrifiedded.archaiclib.legacy.world.LegacyWorld;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.EntityPermanentItem;
import com.electrifiedded.thaumcraft4.entities.monster.EntityEldritchGuardian;
import com.electrifiedded.thaumcraft4.tiles.*;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.*;



public class GenPortal extends GenCommon {
   static void generatePortal(World world, Random random, int cx, int cz, int y, Cell cell) {
      int x = cx * 16;
      int z = cz * 16;

      for (int a = 1; a <= 15; a++) {
         for (int b = 1; b <= 15; b++) {
            for (int c = 0; c < 13; c++) {
               if (a == 1 || a == 15 || b == 1 || b == 15) {
                  placeBlock(world, x + a, y + c, z + b, 1, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 14; a++) {
         for (int b = 2; b <= 14; b++) {
            for (int cxx = 1; cxx < 12; cxx++) {
               if ((a == 2 || a == 14 || b == 2 || b == 14)
                  && (a != 2 || b <= 3 || b >= 12 || !cell.west || cxx >= 10)
                  && (a != 14 || b <= 3 || b >= 12 || !cell.east || cxx >= 10)
                  && (b != 2 || a <= 3 || a >= 12 || !cell.north || cxx >= 10)
                  && (b != 14 || a <= 3 || a >= 12 || !cell.south || cxx >= 10)) {
                  placeBlock(world, x + a, y + cxx, z + b, 8, cell);
               }
            }
         }
      }

      for (int a = 3; a <= 13; a++) {
         for (int b = 3; b <= 13; b++) {
            for (int cxxx = 2; cxxx < 11; cxxx++) {
               if ((a == 3 || a == 13 || b == 3 || b == 13) && (a > 4 || b > 4) && (a > 4 || b < 12) && (a < 12 || b > 4) && (a < 12 || b < 12)) {
                  placeBlock(world, x + a, y + cxxx, z + b, 2, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 14; a++) {
         for (int b = 2; b <= 14; b++) {
            placeBlock(world, x + a, y - 1, z + b, 1, cell);
            placeBlock(world, x + a, y, z + b, 8, cell);
            placeBlock(world, x + a, y + 1, z + b, 19, cell);
            placeBlock(world, x + a, y + 13, z + b, 1, cell);
            placeBlock(world, x + a, y + 12, z + b, 8, cell);
            placeBlock(world, x + a, y + 11, z + b, 2, cell);
            if (a > 1 && a < 15 && b > 1 && b < 15) {
               int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));

               for (int g = 0; g < q - 1; g++) {
                  placeBlock(world, x + a, y + 1 + g, z + b, 19, cell);
               }
            }

            if (a > 3 && a < 13 && b > 3 && b < 13) {
               int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));

               for (int g = 0; g < q; g++) {
                  placeBlock(world, x + a, y + 11 - g, z + b, 19, cell);
               }
            }
         }
      }

      for (int g = 0; g < 5; g++) {
         placeBlock(world, x + 6 + g, y + 2, z + 4, 10, ForgeDirection.NORTH, cell);
         placeBlock(world, x + 6 + g, y + 2, z + 12, 10, ForgeDirection.SOUTH, cell);
         placeBlock(world, x + 12, y + 2, z + 6 + g, 10, ForgeDirection.EAST, cell);
         placeBlock(world, x + 4, y + 2, z + 6 + g, 10, ForgeDirection.WEST, cell);
      }

      GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);

      for (int a = 3; a <= 13; a++) {
         for (int b = 3; b <= 13; b++) {
            for (int cxxxx = 1; cxxxx < 12; cxxxx++) {
               if (a <= 4 && b <= 4 || a <= 4 && b >= 12 || a >= 12 && b <= 4 || a >= 12 && b >= 12) {
                  placeBlock(world, x + a, y + cxxxx, z + b, 9, cell);
                  world.notifyNeighborsOfStateChange(new BlockPos(x + a, y + cxxxx, z + b), Blocks.AIR, true);
               }
            }
         }
      }

      placeBlock(world, x + 5, y + 3, z + 5, 10, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 4, y + 3, z + 5, 10, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 5, y + 3, z + 4, 10, ForgeDirection.WEST, cell);
      placeBlock(world, x + 5, y + 8, z + 5, 11, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 4, y + 8, z + 5, 11, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 5, y + 8, z + 4, 11, ForgeDirection.WEST, cell);
      placeBlock(world, x + 12, y + 3, z + 5, 10, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 11, y + 3, z + 5, 10, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 11, y + 3, z + 4, 10, ForgeDirection.EAST, cell);
      placeBlock(world, x + 12, y + 8, z + 5, 11, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 11, y + 8, z + 5, 11, ForgeDirection.NORTH, cell);
      placeBlock(world, x + 11, y + 8, z + 4, 11, ForgeDirection.EAST, cell);
      placeBlock(world, x + 5, y + 3, z + 11, 10, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 4, y + 3, z + 11, 10, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 5, y + 3, z + 12, 10, ForgeDirection.WEST, cell);
      placeBlock(world, x + 5, y + 8, z + 11, 11, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 4, y + 8, z + 11, 11, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 5, y + 8, z + 12, 11, ForgeDirection.WEST, cell);
      placeBlock(world, x + 12, y + 3, z + 11, 10, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 11, y + 3, z + 11, 10, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 11, y + 3, z + 12, 10, ForgeDirection.EAST, cell);
      placeBlock(world, x + 12, y + 8, z + 11, 11, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 11, y + 8, z + 11, 11, ForgeDirection.SOUTH, cell);
      placeBlock(world, x + 11, y + 8, z + 12, 11, ForgeDirection.EAST, cell);
      LegacyWorld.setBlock(world, x + 8, y + 2, z + 8, ConfigBlocks.blockEldritch, 3, 3);
      LegacyWorld.setBlock(world, x + 8, y + 3, z + 8, ConfigBlocks.blockEldritchPortal);
      genObelisk(world, x + 8, y + 4, z + 8);
   }
}
