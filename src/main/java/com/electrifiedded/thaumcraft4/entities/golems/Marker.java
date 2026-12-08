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
public class Marker {
   public int x;
   public int y;
   public int z;
   public int dim;
   public byte side;
   public byte color;

   public Marker(int x, int y, int z, int dim, byte side, byte color) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.dim = dim;
      this.side = side;
      this.color = color;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof Marker) {
         Marker marker = (Marker)obj;
         return this.x == marker.x
            && this.y == marker.y
            && this.z == marker.z
            && this.dim == marker.dim
            && this.side == marker.side
            && this.color == marker.color;
      } else {
         return false;
      }
   }

   public boolean equalsFuzzy(Object obj) {
      if (!(obj instanceof Marker)) {
         return false;
      } else {
         Marker marker = (Marker)obj;
         return this.x == marker.x
            && this.y == marker.y
            && this.z == marker.z
            && this.dim == marker.dim
            && this.side == marker.side
            && (this.color == marker.color || this.color == -1);
      }
   }
}
