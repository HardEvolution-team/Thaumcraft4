package com.electrifiedded.thaumcraft4.entities.ai.interact;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;
import com.electrifiedded.archaiclib.legacy.entity.LegacyEquipment;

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
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraft.util.EnumFacing;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemHelper;
import com.electrifiedded.thaumcraft4.entities.golems.Marker;

public class AIUseItem extends EntityAIBase {
   private EntityGolemBase theGolem;
   private int xx;
   private int yy;
   private int zz;
   private float movementSpeed;
   private float distance;
   private World world;
   private Block block = Blocks.AIR;
   private int blockMd = 0;
   FakePlayer player;
   private int count = 0;
   private int color = -1;
   int nextTick = 0;

   public AIUseItem(EntityGolemBase par1EntityCreature) {
      this.theGolem = par1EntityCreature;
      this.world = par1EntityCreature.world;
      this.setMutexBits(3);
      this.distance = MathHelper.ceil(this.theGolem.getRange() / 3.0F);
      if (this.world instanceof WorldServer) {
         this.player = FakePlayerFactory.get((WorldServer)this.world, new GameProfile((UUID)null, "FakeThaumcraftGolem"));
      }

      try {
         this.nextTick = this.theGolem.ticksExisted + this.world.rand.nextInt(6);
      } catch (Exception var3) {
      }
   }

   public boolean shouldExecute() {
      boolean ignoreItem = false;
      BlockPos home = this.theGolem.getHomePosition();
      EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      TileEntity tile = LegacyWorld.getTileEntity(this.theGolem.world, cX, cY, cZ);
      if (tile == null || !(tile instanceof IInventory)) {
         ignoreItem = true;
      }

      int d = 5 - this.theGolem.ticksExisted;
      if (d < 1) {
         d = 1;
      }

      if ((this.theGolem.itemCarried != null || ignoreItem) && this.theGolem.ticksExisted >= this.nextTick && this.theGolem.getNavigator().noPath()) {
         this.nextTick = this.theGolem.ticksExisted + d * 3;
         return this.findSomething();
      } else {
         return false;
      }
   }

   public boolean shouldContinueExecuting() {
      return LegacyWorld.getBlock(this.world, this.xx, this.yy, this.zz) == this.block
         && LegacyWorld.getBlockMetadata(this.world, this.xx, this.yy, this.zz) == this.blockMd
         && this.count-- > 0
         && !this.theGolem.getNavigator().noPath();
   }

   public void updateTask() {
      this.theGolem.getLookHelper().setLookPosition(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5, 30.0F, 30.0F);
      double dist = this.theGolem.getDistanceSq(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5);
      if (dist <= 4.0) {
         this.click();
      }
   }

   public void resetTask() {
      this.count = 0;
      this.theGolem.getNavigator().clearPath();
   }

   public void startExecuting() {
      this.count = 200;
      this.theGolem.getNavigator().tryMoveToXYZ(this.xx + 0.5, this.yy + 0.5, this.zz + 0.5, this.theGolem.getAIMoveSpeed());
   }

   void click() {
      BlockPos home = this.theGolem.getHomePosition();
      boolean ignoreItem = false;
      EnumFacing facing = EnumFacing.byIndex(this.theGolem.homeFacing);
      int cX = home.getX() - facing.getXOffset();
      int cY = home.getY() - facing.getYOffset();
      int cZ = home.getZ() - facing.getZOffset();
      TileEntity tile = LegacyWorld.getTileEntity(this.theGolem.world, cX, cY, cZ);
      if (tile == null || !(tile instanceof IInventory)) {
         ignoreItem = true;
      }

      this.player
         .setPositionAndRotation(
            this.theGolem.posX, this.theGolem.posY, this.theGolem.posZ, this.theGolem.rotationYaw, this.theGolem.rotationPitch
         );
      this.player.inventory.currentItem = 0;
      this.player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, InventoryUtils.e(this.theGolem.itemCarried));
      this.player.setSneaking(this.theGolem.getToggles()[2]);
      Iterator i$ = GolemHelper.getMarkedSides(
            this.theGolem, this.xx, this.yy, this.zz, this.theGolem.world.provider.getDimension(), (byte)this.color
         )
         .iterator();
      if (i$.hasNext()) {
         Integer side = (Integer)i$.next();
         int x = 0;
         int y = 0;
         int z = 0;
         if (LegacyWorld.isAirBlock(this.theGolem.world, this.xx, this.yy, this.zz)) {
            x = EnumFacing.byIndex(side).getOpposite().getXOffset();
            y = EnumFacing.byIndex(side).getOpposite().getYOffset();
            z = EnumFacing.byIndex(side).getOpposite().getZOffset();
         }


         if (this.theGolem.itemCarried == null && !ignoreItem) {
            this.resetTask();
         } else {
            try {
               if (this.theGolem.getToggles()[1]) {
                  this.theGolem.startLeftArmTimer();
                  this.player.interactionManager.onBlockClicked(new BlockPos(this.xx + x, this.yy + y, this.zz + z), EnumFacing.byIndex(side));
               } else if (this.player.interactionManager.processRightClickBlock(this.player, this.theGolem.world, this.player.getHeldItemMainhand(), net.minecraft.util.EnumHand.MAIN_HAND, new BlockPos(this.xx + x, this.yy + y, this.zz + z), EnumFacing.byIndex(side), 0.5F, 0.5F, 0.5F) == net.minecraft.util.EnumActionResult.SUCCESS) {
                  this.theGolem.startRightArmTimer();
               }

               this.theGolem.itemCarried = InventoryUtils.n(this.player.getHeldItemMainhand());
               if (this.theGolem.itemCarried != null && this.theGolem.itemCarried.getCount() <= 0) {
                  this.theGolem.itemCarried = null;
               }

               this.player.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND, net.minecraft.item.ItemStack.EMPTY);
               for (int a = 1; a < this.player.inventory.mainInventory.size(); a++) {
                  if (InventoryUtils.slot(this.player.inventory, a) != null) {
                     if (this.theGolem.itemCarried == null) {
                        this.theGolem.itemCarried = InventoryUtils.slot(this.player.inventory, a).copy();
                     } else {
                        this.player.dropItem(InventoryUtils.slot(this.player.inventory, a), false);
                     }

                     InventoryUtils.setSlot(this.player.inventory, a, null);
                  }
               }

               this.theGolem.updateCarried();
               this.resetTask();
            } catch (Exception var14) {
               this.resetTask();
            }
         }
      }
   }

   boolean findSomething() {
      for (byte col : this.theGolem.getColorsMatching(this.theGolem.itemCarried)) {
         for (Marker marker : this.theGolem.getMarkers()) {
            if ((marker.color == col || col == -1)
               && (!this.theGolem.getToggles()[0] || LegacyWorld.isAirBlock(this.theGolem.world, marker.x, marker.y, marker.z))
               && (this.theGolem.getToggles()[0] || !LegacyWorld.isAirBlock(this.theGolem.world, marker.x, marker.y, marker.z))) {
               EnumFacing opp = EnumFacing.byIndex(marker.side);
               if (LegacyWorld.isAirBlock(this.theGolem.world, marker.x + opp.getXOffset(), marker.y + opp.getYOffset(), marker.z + opp.getZOffset())) {
                  this.color = col;
                  this.xx = marker.x;
                  this.yy = marker.y;
                  this.zz = marker.z;
                  this.block = LegacyWorld.getBlock(this.world, this.xx, this.yy, this.zz);
                  this.blockMd = LegacyWorld.getBlockMetadata(this.world, this.xx, this.yy, this.zz);
                  return true;
               }
            }
         }
      }

      return false;
   }
}
