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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ContainerTravelingTrunk extends Container {
   private InventoryTrunk mobInv;
   private EntityTravelingTrunk trunk;
   private int numRows;

   public ContainerTravelingTrunk(IInventory iinventory, World par3World, EntityTravelingTrunk trunk) {
      this.trunk = trunk;
      this.mobInv = trunk.inventory;
      this.numRows = trunk.getRows();

      for (int j = 0; j < this.numRows; j++) {
         for (int i1 = 0; i1 < 9; i1++) {
            this.addSlotToContainer(new Slot(this.mobInv, i1 + j * 9, 8 + i1 * 18, 15 + j * 23));
         }
      }

      for (int k = 0; k < 3; k++) {
         for (int j1 = 0; j1 < 9; j1++) {
            this.addSlotToContainer(new Slot(iinventory, j1 + k * 9 + 9, 8 + j1 * 18, 118 + k * 18));
         }
      }

      for (int l = 0; l < 9; l++) {
         this.addSlotToContainer(new Slot(iinventory, l, 8 + l * 18, 176));
      }

      trunk.setOpen(true);
      LegacySounds.playSoundAtEntity(trunk.world, trunk, "random.chestopen", 0.5F, trunk.world.rand.nextFloat() * 0.1F + 0.9F);
   }

   public boolean enchantItem(EntityPlayer par1EntityPlayer, int button) {
      if (button == 1) {
         this.trunk.setStay(!this.trunk.getStay());
         return true;
      } else {
         return false;
      }
   }

   public ItemStack transferStackInSlot(EntityPlayer par1EntityPlayer, int par2) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.inventorySlots.get(par2);
      if (slot != null && slot.getHasStack()) {
         ItemStack itemstack1 = slot.getStack();
         itemstack = itemstack1.copy();
         if (par2 < this.numRows * 9) {
            if (!this.mergeItemStack(itemstack1, this.numRows * 9, this.inventorySlots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.mergeItemStack(itemstack1, 0, this.numRows * 9, false)) {
            return ItemStack.EMPTY;
         }

         if (itemstack1.getCount() == 0) {
            slot.putStack(ItemStack.EMPTY);
         } else {
            slot.onSlotChanged();
         }
      }

      return itemstack;
   }

   public boolean canInteractWith(EntityPlayer entityplayer) {
      return true;
   }

   public void onContainerClosed(EntityPlayer par1EntityPlayer) {
      super.onContainerClosed(par1EntityPlayer);
      this.trunk.setOpen(false);
      LegacySounds.playSoundAtEntity(this.trunk.world, this.trunk, "random.chestclosed", 0.5F, this.trunk.world.rand.nextFloat() * 0.1F + 0.9F);
   }
}
