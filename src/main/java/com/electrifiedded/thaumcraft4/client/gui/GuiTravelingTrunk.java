package com.electrifiedded.thaumcraft4.client.gui;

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
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.translation.I18n;
import org.lwjgl.opengl.GL11;
import com.electrifiedded.thaumcraft4.entities.golems.ContainerTravelingTrunk;
import com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk;

public class GuiTravelingTrunk extends GuiContainer {
   private EntityPlayer theplayer;
   private EntityTravelingTrunk themob;
   private int inventoryRows;

   public GuiTravelingTrunk(EntityPlayer p, EntityTravelingTrunk m) {
      super(new ContainerTravelingTrunk(p.inventory, p.world, m));
      this.theplayer = p;
      this.themob = m;
      this.inventoryRows = m.inventory.slotCount / 9;
      this.ySize = 200;
   }

   @Override
   public void drawScreen(int mx, int my, float pt) {
      this.drawDefaultBackground();
      super.drawScreen(mx, my, pt);
      this.renderHoveredToolTip(mx, my);
   }

   protected void drawGuiContainerForegroundLayer(int par1, int par2) {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      this.fontRenderer.drawString(this.themob.getOwnerName() + I18n.translateToLocal("entity.trunk.guiname"), 8, 4, 12624112);
      GL11.glPopMatrix();
   }

   protected void drawGuiContainerBackgroundLayer(float f, int ii, int jj) {
      if (this.themob.isDead) {
         this.mc.player.closeScreen();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      com.electrifiedded.thaumcraft4.client.entity.GolemFX.bind("textures/gui/guitrunkbase.png");
      GL11.glEnable(3042);
      int j = (this.width - this.xSize) / 2;
      int k = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(j, k, 0, 0, this.xSize, this.ySize);
      int hp = Math.round(this.themob.getHealth() / this.themob.getMaxHealth() * 39.0F);
      this.drawTexturedModalRect(j + 134, k + 2, 176, 16, hp, 6);
      if (this.themob.getUpgrade() == 1) {
         this.drawTexturedModalRect(j, k + 80, 0, 206, this.xSize, 27);
      }

      if (this.themob.getStay()) {
         this.drawTexturedModalRect(j + 112, k, 176, 0, 10, 10);
      }

      GL11.glDisable(3042);
   }

   protected void mouseClicked(int i, int j, int k) throws java.io.IOException {
      super.mouseClicked(i, j, k);
      int sx = (this.width - this.xSize) / 2;
      int sy = (this.height - this.ySize) / 2;
      int k1 = i - (sx + 112);
      int l1 = j - (sy + 0);
      if (k1 >= 0 && l1 >= 0 && k1 < 10 && l1 <= 10) {
         this.mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 0.6F + (this.themob.getStay() ? 0.0F : 0.2F)));
         if (this.themob.getStay()) {
            this.theplayer.sendMessage(new TextComponentTranslation("entity.trunk.move", new Object[0]));
         } else {
            this.theplayer.sendMessage(new TextComponentTranslation("entity.trunk.stay", new Object[0]));
         }

         this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 1);
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      this.themob.setOpen(false);
      super.onGuiClosed();
   }
}
