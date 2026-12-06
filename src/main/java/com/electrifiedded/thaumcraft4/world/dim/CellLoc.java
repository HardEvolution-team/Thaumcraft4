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


public class CellLoc implements Comparable {
   public int x;
   public int z;

   public CellLoc() {
   }

   public CellLoc(int x, int z) {
      this.x = x;
      this.z = z;
   }

   public CellLoc(CellLoc c) {
      this.x = c.x;
      this.z = c.z;
   }

   @Override
   public boolean equals(Object o) {
      if (!(o instanceof CellLoc)) {
         return false;
      } else {
         CellLoc chunkcoordinates = (CellLoc)o;
         return this.x == chunkcoordinates.x && this.z == chunkcoordinates.z;
      }
   }

   @Override
   public int hashCode() {
      return this.x + this.z << 8;
   }

   public int compareTo(CellLoc c) {
      return this.z == c.z ? this.x - c.x : this.z - c.z;
   }

   public void set(int x, int z) {
      this.x = x;
      this.z = z;
   }

   public float getDistanceSquared(int x, int z) {
      float f = this.x - x;
      float f2 = this.z - z;
      return f * f + f2 * f2;
   }

   public float getDistanceSquaredToChunkCoordinates(CellLoc c) {
      return this.getDistanceSquared(c.x, c.z);
   }

   @Override
   public String toString() {
      return "Pos{x=" + this.x + ", z=" + this.z + '}';
   }

   @Override
   public int compareTo(Object o) {
      return this.compareTo((CellLoc)o);
   }
}
