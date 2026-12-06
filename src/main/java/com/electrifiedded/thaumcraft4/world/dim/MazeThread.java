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



public class MazeThread implements Runnable {
   int x;
   int z;
   int w;
   int h = 0;
   long seed = 0L;

   public MazeThread(int x, int z, int w, int h, long seed) {
      this.x = x;
      this.z = z;
      this.w = w;
      this.h = h;
      this.seed = seed;
   }

   @Override
   public void run() {
      MazeHandler.putToHashMapRaw(new CellLoc(this.x, this.z), (short)0);
      MazeHandler.putToHashMapRaw(new CellLoc(this.x - this.w, this.z - this.h), (short)0);
      MazeHandler.putToHashMapRaw(new CellLoc(this.x + this.w, this.z + this.h), (short)0);
      MazeHandler.putToHashMapRaw(new CellLoc(this.x - this.w, this.z + this.h), (short)0);
      MazeHandler.putToHashMapRaw(new CellLoc(this.x + this.w, this.z - this.h), (short)0);
      MazeGenerator gen = new MazeGenerator(this.w, this.h, this.seed++);

      while (!gen.generate()) {
         gen = new MazeGenerator(this.w, this.h, this.seed++);
      }

      int col = this.x - (1 + this.w / 2);
      int row = this.z - (1 + this.h / 2);
      List<Integer> directions = Arrays.asList(1, 2, 4, 8);

      for (int a = 0; a < this.w; a++) {
         for (int b = 0; b < this.h; b++) {
            if (gen.grid[b][a] > 0) {
               CellLoc loc = new CellLoc(a + col, b + row);
               MazeHandler.putToHashMapRaw(loc, (short)gen.grid[b][a]);
            }
         }
      }

      if (MazeHandler.getFromHashMapRaw(new CellLoc(this.x, this.z)) == 0) {
         MazeHandler.removeFromHashMap(new CellLoc(this.x, this.z));
      }

      if (MazeHandler.getFromHashMapRaw(new CellLoc(this.x - this.w, this.z - this.h)) == 0) {
         MazeHandler.removeFromHashMap(new CellLoc(this.x - this.w, this.z - this.h));
      }

      if (MazeHandler.getFromHashMapRaw(new CellLoc(this.x + this.w, this.z + this.h)) == 0) {
         MazeHandler.removeFromHashMap(new CellLoc(this.x + this.w, this.z + this.h));
      }

      if (MazeHandler.getFromHashMapRaw(new CellLoc(this.x - this.w, this.z + this.h)) == 0) {
         MazeHandler.removeFromHashMap(new CellLoc(this.x - this.w, this.z + this.h));
      }

      if (MazeHandler.getFromHashMapRaw(new CellLoc(this.x + this.w, this.z - this.h)) == 0) {
         MazeHandler.removeFromHashMap(new CellLoc(this.x + this.w, this.z - this.h));
      }
   }
}
