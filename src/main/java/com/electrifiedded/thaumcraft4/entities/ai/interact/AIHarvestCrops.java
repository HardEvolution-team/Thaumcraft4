package com.electrifiedded.thaumcraft4.entities.ai.interact;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockLog;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemSeedFood;
import net.minecraft.item.ItemStack;
import com.electrifiedded.archaiclib.legacy.util.LegacyDirection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraft.util.EnumFacing;
import net.minecraft.block.state.IBlockState;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.util.CropUtils;
import com.electrifiedded.thaumcraft4.entities.EntityUtils;

public class AIHarvestCrops extends EntityAIBase {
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
   private int count = 0;
   ArrayList<BlockPos> checklist = new ArrayList<>();

   public AIHarvestCrops(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
      this.distance = MathHelper.ceil(this.theGolem.getRange() / 4.0F);
   }

   public boolean shouldExecute() {
      if (this.delay < 0 && this.theGolem.ticksExisted % TC4Config.golemDelay <= 0 && this.theGolem.getNavigator().noPath()) {
         Vec3d var1 = this.findGrownCrop();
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
         && (this.delay > 0 || !this.theGolem.getNavigator().noPath());
   }

   public void updateTask() {
      double dist = this.theGolem.getDistanceSq(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5);
      this.theGolem.getLookHelper().setLookPosition(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5, 30.0F, 30.0F);
      if (dist <= 4.0) {
         if (this.delay < 0) {
            this.delay = (int)Math.max(
               10.0F, (20.0F - this.theGolem.getGolemStrength() * 2.0F) * this.block.getDefaultState().getBlockHardness(this.world, new BlockPos(this.xx, this.yy, this.zz))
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
               this.checkAdjacent();
            }
         }
      }
   }

   private void checkAdjacent() {
      for (int x2 = -2; x2 <= 2; x2++) {
         for (int z2 = -2; z2 <= 2; z2++) {
            for (int y2 = -1; y2 <= 1; y2++) {
               int x = this.xx + x2;
               int y = this.yy + y2;
               int z = this.zz + z2;
               if (!(Math.abs(this.theGolem.getHomePosition().getX() - x) > this.distance)
                  && !(Math.abs(this.theGolem.getHomePosition().getY() - y) > this.distance)
                  && !(Math.abs(this.theGolem.getHomePosition().getZ() - z) > this.distance)
                  && CropUtils.isGrownCrop(this.world, new BlockPos(x, y, z))) {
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

   private Vec3d findGrownCrop() {
      Random rand = this.theGolem.getRNG();
      if (this.checklist.size() == 0) {
         for (int a = (int)(-this.distance); a <= this.distance; a++) {
            for (int b = (int)(-this.distance); b <= this.distance; b++) {
               this.checklist.add(new BlockPos(this.theGolem.getHomePosition().getX() + a, 0, this.theGolem.getHomePosition().getZ() + b));
            }
         }

         Collections.shuffle(this.checklist, rand);
      }

      int x = this.checklist.get(0).getX();
      int z = this.checklist.get(0).getZ();
      this.checklist.remove(0);

      for (int y = this.theGolem.getHomePosition().getY() - 3; y <= this.theGolem.getHomePosition().getY() + 3; y++) {
         if (CropUtils.isGrownCrop(this.world, new BlockPos(x, y, z))) {
            return new Vec3d(x, y, z);
         }
      }

      return null;
   }

   private boolean useOn(FakePlayer fp, ItemStack st, BlockPos pos, EnumFacing side) {
      fp.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, st.copy());
      net.minecraft.util.EnumActionResult r = fp.getHeldItemMainhand().onItemUse(fp, this.world, pos, net.minecraft.util.EnumHand.MAIN_HAND, side, 0.5F, 0.5F, 0.5F);
      fp.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, ItemStack.EMPTY);
      return r == net.minecraft.util.EnumActionResult.SUCCESS;
   }

   void harvest() {
      this.count = 200;
      BlockPos pos = new BlockPos(this.xx, this.yy, this.zz);
      IBlockState old = this.world.getBlockState(pos);
      FakePlayer fp = FakePlayerFactory.get((WorldServer)this.world, new GameProfile((UUID)null, "FakeThaumcraftGolem"));
      fp.setPosition(this.theGolem.posX, this.theGolem.posY, this.theGolem.posZ);
      if (CropUtils.clickableCrops.contains(this.block.getTranslationKey() + this.blockMd)) {
         this.block.onBlockActivated(this.world, pos, old, fp, net.minecraft.util.EnumHand.MAIN_HAND, EnumFacing.DOWN, 0.0F, 0.0F, 0.0F);
      } else {
         this.world.destroyBlock(pos, true);
         if (this.theGolem.getUpgradeAmount(4) > 0) {
            for (EntityItem item : this.world.getEntitiesWithinAABB(EntityItem.class, this.theGolem.getEntityBoundingBox().grow(6.0))) {
               if (item.ticksExisted < 2) {
                  Vec3d v = new Vec3d(item.posX - this.theGolem.posX, item.posY - this.theGolem.posY, item.posZ - this.theGolem.posZ).normalize();
                  item.motionX = -v.x / 4.0;
                  item.motionY = 0.075;
                  item.motionZ = -v.z / 4.0;
               }
               boolean done = false;
               ItemStack st = item.getItem().copy();
               if (st.getItem() == Items.DYE && st.getMetadata() == 3 && old.getBlock() == Blocks.COCOA) {
                  EnumFacing f = old.getValue(net.minecraft.block.BlockCocoa.FACING);
                  IBlockState log = this.world.getBlockState(pos.offset(f));
                  if (log.getBlock() == Blocks.LOG && log.getValue(net.minecraft.block.BlockOldLog.VARIANT) == net.minecraft.block.BlockPlanks.EnumType.JUNGLE) {
                     st.shrink(1);
                     this.world.setBlockState(pos, Blocks.COCOA.getDefaultState().withProperty(net.minecraft.block.BlockCocoa.FACING, f), 3);
                  }
                  done = true;
               } else if (st.getItem() == ConfigItems.itemManaBean) {
                  if (this.world.isAirBlock(pos)) {
                     st.shrink(1);
                     if (!useOn(fp, new ItemStack(ConfigItems.itemManaBean), pos.up(), EnumFacing.DOWN)) {
                        this.world.setBlockState(pos, ConfigBlocks.blockManaPod.getDefaultState(), 3);
                     }
                  }
                  done = true;
               } else {
                  int[] xm = new int[]{0, 0, 1, 1, -1, 0, -1, -1, 1};
                  int[] zm = new int[]{0, 1, 0, 1, 0, -1, -1, 1, -1};
                  for (int c = 0; st.getCount() > 0 && c < 9; c++) {
                     if ((st.getItem() instanceof IPlantable || st.getItem() instanceof ItemSeedFood)
                        && useOn(fp, st, new BlockPos(this.xx + xm[c], this.yy - 1, this.zz + zm[c]), EnumFacing.UP)) {
                        st.shrink(1);
                     }
                  }
               }
               if (st.getCount() <= 0) item.setDead(); else item.setItem(st);
               if (done) break;
            }
         }
      }
      this.theGolem.startActionTimer();
   }
}
