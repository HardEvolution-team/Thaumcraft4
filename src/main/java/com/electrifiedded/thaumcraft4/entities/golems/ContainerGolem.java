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
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import com.electrifiedded.thaumcraft4.container.ContainerGhostSlots;
import com.electrifiedded.thaumcraft4.container.SlotGhost;
import com.electrifiedded.thaumcraft4.container.SlotGhostFluid;
import com.electrifiedded.thaumcraft4.entities.InventoryMob;

public class ContainerGolem extends ContainerGhostSlots {
   public InventoryMob mobInv;
   public InventoryPlayer playerInv;
   public int currentScroll = 0;
   public int maxScroll = 0;

   public ContainerGolem(InventoryPlayer iinventory, InventoryMob iinventory1) {
      this.mobInv = iinventory1;
      this.playerInv = iinventory;
      ((EntityGolemBase)this.mobInv.ent).paused = true;
      if (ItemGolemCore.hasInventory(((EntityGolemBase)this.mobInv.ent).getCore())) {
         this.bindGolemInventory();
      }

      this.bindPlayerInventory();
   }

   public void onContainerClosed(EntityPlayer par1EntityPlayer) {
      ((EntityGolemBase)this.mobInv.ent).paused = false;
   }

   protected void bindGolemInventory() {
      int slots = this.mobInv.slotCount;
      this.maxScroll = slots / 6 - 1;

      for (int a = 0; a < Math.min(6, slots); a++) {
         if (((EntityGolemBase)this.mobInv.ent).getCore() == 0) {
            this.addSlotToContainer(new SlotGhost(this.mobInv, a + this.currentScroll * 6, 100 + a / 2 * 28, 16 + a % 2 * 31));
         }

         if (((EntityGolemBase)this.mobInv.ent).getCore() == 5) {
            this.addSlotToContainer(new SlotGhostFluid(this.mobInv, a + this.currentScroll * 6, 100 + a / 2 * 28, 16 + a % 2 * 31));
         } else {
            this.addSlotToContainer(new SlotGhost(this.mobInv, a + this.currentScroll * 6, 100 + a / 2 * 28, 16 + a % 2 * 31, 1));
         }
      }
   }

   public void refreshInventory() {
      this.inventoryItemStacks.clear();
      this.inventorySlots.clear();
      if (ItemGolemCore.hasInventory(((EntityGolemBase)this.mobInv.ent).getCore())) {
         this.bindGolemInventory();
      }

      this.bindPlayerInventory();
   }

   protected void bindPlayerInventory() {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(this.playerInv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(this.playerInv, i, 8 + i * 18, 142));
      }
   }

   public boolean enchantItem(EntityPlayer par1EntityPlayer, int button) {
      if (button == 66 && this.currentScroll > 0) {
         this.currentScroll--;
         this.refreshInventory();
      }

      if (button == 67 && this.currentScroll < this.maxScroll) {
         this.currentScroll++;
         this.refreshInventory();
      }

      if (button >= 50 && button <= 57) {
         ((EntityGolemBase)this.mobInv.ent).setToggle(button - 50, !((EntityGolemBase)this.mobInv.ent).getToggles()[button - 50]);
      }

      int slots = this.mobInv.slotCount;
      if (button >= 0 && button < slots) {
         int c = ((EntityGolemBase)this.mobInv.ent).getColors(button) - 1;
         if (c < -1) {
            c = 15;
         }

         ((EntityGolemBase)this.mobInv.ent).setColors(button, c);
      }

      if (button >= slots && button < slots * 2) {
         int c = ((EntityGolemBase)this.mobInv.ent).getColors(button - slots) + 1;
         if (c > 15) {
            c = -1;
         }

         ((EntityGolemBase)this.mobInv.ent).setColors(button - slots, c);
      }

      this.mobInv.ent.world.playSound(null, this.mobInv.ent.posX, this.mobInv.ent.posY, this.mobInv.ent.posZ, net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, net.minecraft.util.SoundCategory.NEUTRAL, 0.2F, 0.8F);
      return true;
   }

   /** TC4 merged real items into the filter slots on shift-click; ghost filters only take copies here. */
   public ItemStack transferStackInSlot(EntityPlayer par1EntityPlayer, int slot) {
      return ItemStack.EMPTY;
   }
   @Override
   public boolean canInteractWith(EntityPlayer var1) {
      return this.mobInv.isUsableByPlayer(var1);
   }
}
