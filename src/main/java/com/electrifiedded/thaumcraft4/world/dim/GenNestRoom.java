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



public class GenNestRoom extends GenCommon {
   static void generateRoom(World world, Random random, int cx, int cz, int y, Cell cell) {
      int x = cx * 16;
      int z = cz * 16;

      for (int a = 1; a <= 15; a++) {
         for (int b = 1; b <= 15; b++) {
            for (int c = 0; c < 11; c++) {
               if (a == 1 || a == 15 || b == 1 || b == 15) {
                  placeBlock(world, x + a, y + c, z + b, 1, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 14; a++) {
         for (int b = 2; b <= 14; b++) {
            for (int cxx = 1; cxx < 10; cxx++) {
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
            for (int cxxx = 2; cxxx < 9; cxxx++) {
               if (a == 3 || a == 13 || b == 3 || b == 13) {
                  placeBlock(world, x + a, y + cxxx, z + b, 21, cell);
               }

               if ((a == 4 && !cell.west || a == 12 && !cell.east || b == 4 && !cell.north || b == 12 && !cell.south) && random.nextBoolean()) {
                  placeBlock(world, x + a, y + cxxx, z + b, 21, cell);
               }
            }
         }
      }

      for (int a = 2; a <= 14; a++) {
         for (int b = 2; b <= 14; b++) {
            placeBlock(world, x + a, y - 1, z + b, 1, cell);
            placeBlock(world, x + a, y, z + b, 8, cell);
            placeBlock(world, x + a, y + 1, z + b, 21, cell);
            placeBlock(world, x + a, y + 11, z + b, 1, cell);
            placeBlock(world, x + a, y + 10, z + b, 8, cell);
            placeBlock(world, x + a, y + 9, z + b, 21, cell);
            if (random.nextBoolean()) {
               placeBlock(world, x + a, y + 8, z + b, 21, cell);
            } else if (random.nextBoolean() && LegacyWorld.isAirBlock(world, x + a, y + 8, z + b)) {
               LegacyWorld.setBlock(world, x + a, y + 8, z + b, ConfigBlocks.blockCrystal, 7, 3);
               TileCrystal te = (TileCrystal)LegacyWorld.getTileEntity(world, x + a, y + 8, z + b);
               te.orientation = (short)ForgeDirection.DOWN.ordinal();
            }
         }
      }

      placeBlock(world, x + 8, y + 2, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 3, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 4, z + 8, 21, cell);
      placeBlock(world, x + 7, y + 2, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 2, z + 7, 21, cell);
      placeBlock(world, x + 9, y + 2, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 2, z + 9, 21, cell);
      if (random.nextBoolean()) {
         placeBlock(world, x + 7, y + 3, z + 8, 21, cell);
      }

      if (random.nextBoolean()) {
         placeBlock(world, x + 8, y + 3, z + 7, 21, cell);
      }

      if (random.nextBoolean()) {
         placeBlock(world, x + 9, y + 3, z + 8, 21, cell);
      }

      if (random.nextBoolean()) {
         placeBlock(world, x + 8, y + 3, z + 9, 21, cell);
      }

      if (random.nextBoolean()) {
         placeBlock(world, x + 8, y + 5, z + 8, 7, cell);
      }

      placeBlock(world, x + 8, y + 8, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 7, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 6, z + 8, 21, cell);
      placeBlock(world, x + 7, y + 8, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 8, z + 7, 21, cell);
      placeBlock(world, x + 9, y + 8, z + 8, 21, cell);
      placeBlock(world, x + 8, y + 8, z + 9, 21, cell);
      if (random.nextBoolean()) {
         placeBlock(world, x + 7, y + 7, z + 8, 21, cell);
      }

      if (random.nextBoolean()) {
         placeBlock(world, x + 8, y + 7, z + 7, 21, cell);
      }

      if (random.nextBoolean()) {
         placeBlock(world, x + 9, y + 7, z + 8, 21, cell);
      }

      if (random.nextBoolean()) {
         placeBlock(world, x + 8, y + 7, z + 9, 21, cell);
      }

      GenCommon.generateConnections(world, random, cx, cz, y, cell, 3, true);

      for (int a = -5; a <= 5; a++) {
         for (int bx = -5; bx <= 5; bx++) {
            if (random.nextFloat() < 0.15F && LegacyWorld.isAirBlock(world, x + 8 + a, y + 2, z + 8 + bx)) {
               float rr = random.nextFloat();
               int md = rr < 0.15F ? 2 : (rr < 0.4F ? 1 : 0);
               LegacyWorld.setBlock(world, x + 8 + a, y + 2, z + 8 + bx, random.nextFloat() < 0.2F ? ConfigBlocks.blockLootCrate : ConfigBlocks.blockLootUrn, md, 3);
            }
         }
      }
   }
}
