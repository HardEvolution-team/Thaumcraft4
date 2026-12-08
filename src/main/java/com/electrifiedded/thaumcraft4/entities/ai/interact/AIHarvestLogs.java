package com.electrifiedded.thaumcraft4.entities.ai.interact;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.entities.golems.GolemUtils;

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
import com.mojang.authlib.GameProfile;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;

public class AIHarvestLogs extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int xx;
   private int yy;
   private int zz;
   private float movementSpeed;
   private float distance;
   private World world;
   private Block block = Blocks.AIR;
   private int blockMd = 0;
   private int delay = -1;
   private int maxDelay = 1;
   private int mod = 1;
   FakePlayer player;
   private int count = 0;

   public AIHarvestLogs(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
      this.distance = MathHelper.ceil(this.theGolem.getRange() / 3.0F);
      if (this.world instanceof WorldServer) {
         this.player = FakePlayerFactory.get((WorldServer)this.world, new GameProfile((UUID)null, "FakeThaumcraftGolem"));
      }
   }

   public boolean shouldExecute() {
      if (this.delay < 0 && this.theGolem.ticksExisted % TC4Config.golemDelay <= 0 && this.theGolem.getNavigator().noPath()) {
         Vec3d var1 = this.findLog();
         if (var1 == null) {
            return false;
         } else {
            this.xx = (int)var1.x;
            this.yy = (int)var1.y;
            this.zz = (int)var1.z;
            this.block = LegacyWorld.getBlock(this.world, this.xx, this.yy, this.zz);
            this.blockMd = LegacyWorld.getBlockMetadata(this.world, this.xx, this.yy, this.zz);
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return LegacyWorld.getBlock(this.world, this.xx, this.yy, this.zz) == this.block
         && LegacyWorld.getBlockMetadata(this.world, this.xx, this.yy, this.zz) == this.blockMd
         && this.count-- > 0
         && (this.delay > 0 || WorldUtils.isWoodLog(this.world, this.xx, this.yy, this.zz) || !this.theGolem.getNavigator().noPath());
   }

   public void updateTask() {
      double dist = this.theGolem.getDistanceSq(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5);
      this.theGolem.getLookHelper().setLookPosition(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5, 30.0F, 30.0F);
      if (dist <= 4.0) {
         if (this.delay < 0) {
            this.delay = (int)Math.max(
               5.0F, (20.0F - this.theGolem.getGolemStrength() * 3.0F) * this.block.getDefaultState().getBlockHardness(this.world, new BlockPos(this.xx, this.yy, this.zz))
            );
            this.maxDelay = this.delay;
            this.mod = this.delay / Math.round(this.delay / 6.0F);
         }

         if (this.delay > 0) {
            if (--this.delay > 0 && this.delay % this.mod == 0 && this.theGolem.getNavigator().noPath()) {
               this.theGolem.startActionTimer();
               this.world.playSound(null, this.xx + 0.5F, this.yy + 0.5F, this.zz + 0.5F, this.block.getSoundType().getBreakSound(), net.minecraft.util.SoundCategory.BLOCKS,
                     (this.block.getSoundType().getVolume() + 0.7F) / 8.0F,
                     this.block.getSoundType().getPitch() * 0.5F
                  );
               GolemUtils.destroyBlockPartially(
                  this.world, this.theGolem.getEntityId(), this.xx, this.yy, this.zz, (int)(9.0F * (1.0F - (float)this.delay / this.maxDelay))
               );
            }

            if (this.delay == 0) {
               this.harvest();
               if (WorldUtils.isWoodLog(this.world, this.xx, this.yy, this.zz)) {
                  this.delay = -1;
                  this.block = LegacyWorld.getBlock(this.world, this.xx, this.yy, this.zz);
                  this.blockMd = LegacyWorld.getBlockMetadata(this.world, this.xx, this.yy, this.zz);
                  this.startExecuting();
               } else {
                  this.checkAdjacent();
               }
            }
         }
      }
   }

   private void checkAdjacent() {
      for (int x2 = -1; x2 <= 1; x2++) {
         for (int z2 = -1; z2 <= 1; z2++) {
            for (int y2 = -1; y2 <= 1; y2++) {
               int x = this.xx + x2;
               int y = this.yy + y2;
               int z = this.zz + z2;
               if (!(Math.abs(this.theGolem.getHomePosition().getX() - x) > this.distance)
                  && !(Math.abs(this.theGolem.getHomePosition().getY() - y) > this.distance)
                  && !(Math.abs(this.theGolem.getHomePosition().getZ() - z) > this.distance)
                  && WorldUtils.isWoodLog(this.world, x, y, z)) {
                  Vec3d var1 = new Vec3d(x, y, z);
                  if (var1 != null) {
                     this.xx = (int)var1.x;
                     this.yy = (int)var1.y;
                     this.zz = (int)var1.z;
                     this.block = LegacyWorld.getBlock(this.world, this.xx, this.yy, this.zz);
                     this.blockMd = LegacyWorld.getBlockMetadata(this.world, this.xx, this.yy, this.zz);
                     this.delay = -1;
                     this.startExecuting();
                     return;
                  }
               }
            }
         }
      }
   }

   public void resetTask() {
      GolemUtils.destroyBlockPartially(this.world, this.theGolem.getEntityId(), this.xx, this.yy, this.zz, -1);
      this.delay = -1;
   }

   public void startExecuting() {
      this.count = 200;
      this.theGolem.getNavigator().tryMoveToXYZ(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5, this.theGolem.getAIMoveSpeed());
   }

   void harvest() {
      this.count = 200;
      this.world.playEvent(2001, new BlockPos(this.xx, this.yy, this.zz), Block.getIdFromBlock(this.block) + (this.blockMd << 12));
      com.electrifiedded.thaumcraft4.util.ToolUtils.breakFurthestBlock(this.world, new BlockPos(this.xx, this.yy, this.zz), this.player, 24);
      this.theGolem.startActionTimer();
   }

   private Vec3d findLog() {
      Random rand = this.theGolem.getRNG();

      for (int var2 = 0; var2 < this.distance * 4.0F; var2++) {
         int x = (int)(this.theGolem.getHomePosition().getX() + rand.nextInt((int)(1.0F + this.distance * 2.0F)) - this.distance);
         int y = (int)(this.theGolem.getHomePosition().getY() + rand.nextInt((int)(1.0F + this.distance)) - this.distance / 2.0F);
         int z = (int)(this.theGolem.getHomePosition().getZ() + rand.nextInt((int)(1.0F + this.distance * 2.0F)) - this.distance);
         if (WorldUtils.isWoodLog(this.world, x, y, z)) {
            Vec3d v = new Vec3d(x, y, z);
            double dist = this.theGolem.getDistanceSq(x + 0.5, y + 0.5, z + 0.5);

            for (int yy = 1; WorldUtils.isWoodLog(this.world, x, y - yy, z) && this.theGolem.getDistanceSq(x + 0.5, y - yy + 0.5, z + 0.5) < dist; yy++) {
               v = new Vec3d(x, y - yy, z);
               dist = this.theGolem.getDistanceSq(x + 0.5, y - yy + 0.5, z + 0.5);
            }

            return v;
         }
      }

      return null;
   }
}
