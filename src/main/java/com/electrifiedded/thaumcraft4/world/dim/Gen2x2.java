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



public class Gen2x2 extends GenCommon {
   static void generateUpperLeft(World world, Random random, int cx, int cz, int y, Cell cell) {
      int x = cx * 16;
      int z = cz * 16;

      for (int a = 1; a <= 15; a++) {
         for (int b = 1; b <= 15; b++) {
            for (int c = 0; c < 13; c++) {
               if (a == 1 || b == 1) {
                  placeBlock(world, x + a, y + c, z + b, 1, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 15; a++) {
         for (int b = 2; b <= 15; b++) {
            for (int cxx = 1; cxx < 12; cxx++) {
               if ((a == 2 || b == 2) && (a != 2 || b <= 4 || b >= 12 || !cell.west || cxx >= 10) && (b != 2 || a <= 4 || a >= 12 || !cell.north || cxx >= 10)) {
                  placeBlock(world, x + a, y + cxx, z + b, 8, cell);
               }
            }
         }
      }

      for (int a = 3; a <= 15; a++) {
         for (int b = 3; b <= 15; b++) {
            for (int cxxx = 2; cxxx < 11; cxxx++) {
               if (a == 3 || b == 3) {
                  placeBlock(world, x + a, y + cxxx, z + b, 18, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 15; a++) {
         for (int b = 2; b <= 15; b++) {
            placeBlock(world, x + a, y - 1, z + b, 1, cell);
            placeBlock(world, x + a, y, z + b, 8, cell);
            placeBlock(world, x + a, y + 1, z + b, 19, cell);
            placeBlock(world, x + a, y + 13, z + b, 1, cell);
            placeBlock(world, x + a, y + 12, z + b, 8, cell);
            placeBlock(world, x + a, y + 11, z + b, 2, cell);
         }
      }

      for (int g = 4; g <= 15; g++) {
         placeBlock(world, x + g, y + 2, z + 4, 10, ForgeDirection.NORTH, cell);
         placeBlock(world, x + g, y + 10, z + 4, 11, ForgeDirection.NORTH, cell);
      }

      for (int g = 4; g <= 15; g++) {
         placeBlock(world, x + 4, y + 2, z + g, 10, ForgeDirection.WEST, cell);
         placeBlock(world, x + 4, y + 10, z + g, 11, ForgeDirection.WEST, cell);
      }

      GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
   }

   static void generateUpperRight(World world, Random random, int cx, int cz, int y, Cell cell) {
      int x = cx * 16;
      int z = cz * 16;

      for (int a = 0; a <= 15; a++) {
         for (int b = 1; b <= 15; b++) {
            for (int c = 0; c < 13; c++) {
               if (a == 15 || b == 1) {
                  placeBlock(world, x + a, y + c, z + b, 1, cell);
               }
            }
         }
      }

      for (int a = 0; a <= 14; a++) {
         for (int b = 2; b <= 15; b++) {
            for (int cxx = 1; cxx < 12; cxx++) {
               if ((a == 14 || b == 2)
                  && (a != 14 || b <= 4 || b >= 12 || !cell.east || cxx >= 10)
                  && (b != 2 || a <= 4 || a >= 12 || !cell.north || cxx >= 10)) {
                  placeBlock(world, x + a, y + cxx, z + b, 8, cell);
               }
            }
         }
      }

      for (int a = 0; a <= 13; a++) {
         for (int b = 3; b <= 15; b++) {
            for (int cxxx = 2; cxxx < 11; cxxx++) {
               if (a == 13 || b == 3) {
                  placeBlock(world, x + a, y + cxxx, z + b, 18, cell);
               }
            }
         }
      }

      for (int a = 0; a <= 14; a++) {
         for (int b = 2; b <= 15; b++) {
            placeBlock(world, x + a, y - 1, z + b, 1, cell);
            placeBlock(world, x + a, y, z + b, 8, cell);
            placeBlock(world, x + a, y + 1, z + b, 19, cell);
            placeBlock(world, x + a, y + 13, z + b, 1, cell);
            placeBlock(world, x + a, y + 12, z + b, 8, cell);
            placeBlock(world, x + a, y + 11, z + b, 2, cell);
         }
      }

      for (int g = 0; g <= 11; g++) {
         placeBlock(world, x + g, y + 2, z + 4, 10, ForgeDirection.NORTH, cell);
         placeBlock(world, x + g, y + 10, z + 4, 11, ForgeDirection.NORTH, cell);
      }

      for (int g = 4; g <= 15; g++) {
         placeBlock(world, x + 12, y + 2, z + g, 10, ForgeDirection.EAST, cell);
         placeBlock(world, x + 12, y + 10, z + g, 11, ForgeDirection.EAST, cell);
      }

      GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
   }

   static void generateLowerLeft(World world, Random random, int cx, int cz, int y, Cell cell) {
      int x = cx * 16;
      int z = cz * 16;

      for (int a = 1; a <= 15; a++) {
         for (int b = 0; b <= 15; b++) {
            for (int c = 0; c < 13; c++) {
               if (a == 1 || b == 15) {
                  placeBlock(world, x + a, y + c, z + b, 1, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 15; a++) {
         for (int b = 0; b <= 14; b++) {
            for (int cxx = 1; cxx < 12; cxx++) {
               if ((a == 2 || b == 14)
                  && (a != 2 || b <= 4 || b >= 12 || !cell.west || cxx >= 10)
                  && (b != 14 || a <= 4 || a >= 12 || !cell.south || cxx >= 10)) {
                  placeBlock(world, x + a, y + cxx, z + b, 8, cell);
               }
            }
         }
      }

      for (int a = 3; a <= 15; a++) {
         for (int b = 0; b <= 13; b++) {
            for (int cxxx = 2; cxxx < 11; cxxx++) {
               if (a == 3 || b == 13) {
                  placeBlock(world, x + a, y + cxxx, z + b, 18, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 15; a++) {
         for (int b = 0; b <= 14; b++) {
            placeBlock(world, x + a, y - 1, z + b, 1, cell);
            placeBlock(world, x + a, y, z + b, 8, cell);
            placeBlock(world, x + a, y + 1, z + b, 19, cell);
            placeBlock(world, x + a, y + 13, z + b, 1, cell);
            placeBlock(world, x + a, y + 12, z + b, 8, cell);
            placeBlock(world, x + a, y + 11, z + b, 2, cell);
         }
      }

      for (int g = 4; g <= 15; g++) {
         placeBlock(world, x + g, y + 2, z + 12, 10, ForgeDirection.SOUTH, cell);
         placeBlock(world, x + g, y + 10, z + 12, 11, ForgeDirection.SOUTH, cell);
      }

      for (int g = 0; g <= 11; g++) {
         placeBlock(world, x + 4, y + 2, z + g, 10, ForgeDirection.WEST, cell);
         placeBlock(world, x + 4, y + 10, z + g, 11, ForgeDirection.WEST, cell);
      }

      GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
   }

   static void generateLowerRight(World world, Random random, int cx, int cz, int y, Cell cell) {
      int x = cx * 16;
      int z = cz * 16;

      for (int a = 0; a <= 15; a++) {
         for (int b = 0; b <= 15; b++) {
            for (int c = 0; c < 13; c++) {
               if (a == 15 || b == 15) {
                  placeBlock(world, x + a, y + c, z + b, 1, cell);
               }
            }
         }
      }

      for (int a = 0; a <= 14; a++) {
         for (int b = 0; b <= 14; b++) {
            for (int cxx = 1; cxx < 12; cxx++) {
               if ((a == 14 || b == 14)
                  && (a != 14 || b <= 4 || b >= 12 || !cell.east || cxx >= 10)
                  && (b != 14 || a <= 4 || a >= 12 || !cell.south || cxx >= 10)) {
                  placeBlock(world, x + a, y + cxx, z + b, 8, cell);
               }
            }
         }
      }

      for (int a = 0; a <= 13; a++) {
         for (int b = 0; b <= 13; b++) {
            for (int cxxx = 2; cxxx < 11; cxxx++) {
               if (a == 13 || b == 13) {
                  placeBlock(world, x + a, y + cxxx, z + b, 18, cell);
               }
            }
         }
      }

      for (int a = 0; a <= 14; a++) {
         for (int b = 0; b <= 14; b++) {
            placeBlock(world, x + a, y - 1, z + b, 1, cell);
            placeBlock(world, x + a, y, z + b, 8, cell);
            placeBlock(world, x + a, y + 1, z + b, 19, cell);
            placeBlock(world, x + a, y + 13, z + b, 1, cell);
            placeBlock(world, x + a, y + 12, z + b, 8, cell);
            placeBlock(world, x + a, y + 11, z + b, 2, cell);
         }
      }

      for (int g = 0; g <= 11; g++) {
         placeBlock(world, x + g, y + 2, z + 12, 10, ForgeDirection.SOUTH, cell);
         placeBlock(world, x + g, y + 10, z + 12, 11, ForgeDirection.SOUTH, cell);
      }

      for (int g = 0; g <= 12; g++) {
         placeBlock(world, x + 12, y + 2, z + g, 10, ForgeDirection.EAST, cell);
         placeBlock(world, x + 12, y + 10, z + g, 11, ForgeDirection.EAST, cell);
      }

      GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);
   }
}
