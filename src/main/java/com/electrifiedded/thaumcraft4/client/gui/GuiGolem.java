package com.electrifiedded.thaumcraft4.client.gui;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;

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
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import com.electrifiedded.thaumcraft4.container.SlotGhostFluid;
import com.electrifiedded.thaumcraft4.client.model.entity.ModelGolem;
import com.electrifiedded.thaumcraft4.entities.golems.ContainerGolem;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.ItemGolemCore;

@SideOnly(Side.CLIENT)
public class GuiGolem extends GuiContainer {
   private float xSize_lo;
   private float ySize_lo;
   private EntityGolemBase golem;
   private int threat = -1;

   public GuiGolem(EntityPlayer player, EntityGolemBase e) {
      super(new ContainerGolem(player.inventory, e.inventory));
      this.golem = e;
      if (this.golem.advanced && this.golem.world.rand.nextInt(4) == 0) {
         this.threat = this.golem.world.rand.nextInt(9);
      }
   }

   protected void drawGuiContainerForegroundLayer(int par1, int par2) {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      if (this.threat >= 0) {
         this.fontRenderer.drawSplitString(I18n.translateToLocal("golemthreat." + this.threat + ".text"), 80, 22, 110, 14540253);
      } else {
         this.fontRenderer.drawSplitString(I18n.translateToLocal("golemblurb." + this.golem.getCore() + ".text"), 80, 22, 110, 14540253);
      }

      if (((ContainerGolem)this.inventorySlots).maxScroll > 0) {
         this.fontRenderer
            .drawString(
               ((ContainerGolem)this.inventorySlots).currentScroll + 1 + "/" + (((ContainerGolem)this.inventorySlots).maxScroll + 1), 323, 140, 14540253
            );
      }

      GL11.glPopMatrix();
   }

   public void drawScreen(int par1, int par2, float par3) {
      this.drawDefaultBackground();
      super.drawScreen(par1, par2, par3);
      this.renderHoveredToolTip(par1, par2);
      this.xSize_lo = par1;
      this.ySize_lo = par2;
      int baseX = this.guiLeft;
      int baseY = this.guiTop;
      int slots = this.golem.inventory.slotCount;
      int typeLoc = this.golem.getGolemType().ordinal() * 24;
      if (this.golem.getCore() > -1 && ItemGolemCore.hasInventory(this.golem.getCore()) && this.golem.getUpgradeAmount(5) > 0) {
         for (int a = 0; a < Math.min(6, slots); a++) {
            int mposx = par1 - (baseX + 96 + a / 2 * 28);
            int mposy = par2 - (baseY + 4 + a % 2 * 31);
            if (mposx >= 0 && mposy >= 0 && mposx < 24 && mposy < 12) {
               String text = "Any color";
               if (this.golem.getColors(a + ((ContainerGolem)this.inventorySlots).currentScroll * 6) >= 0) {
                  text = com.electrifiedded.thaumcraft4.entities.golems.GolemUtils.colorNames[this.golem.getColors(a + ((ContainerGolem)this.inventorySlots).currentScroll * 6)];
               }

               int size = this.fontRenderer.getStringWidth(text);
               this.fontRenderer.drawString(text, baseX + 133 - size / 2, baseY - 6, 16645629);
            }
         }
      }
   }

   protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3) {
      int baseX = this.guiLeft;
      int baseY = this.guiTop;
      int mposx = par2 - (baseX + 139);
      int mposy = par3 - (baseY + 10);
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      com.electrifiedded.thaumcraft4.client.entity.GolemFX.bind("textures/gui/guigolem.png");
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawTexturedModalRect(baseX, baseY, 0, 0, this.xSize, this.ySize);
      int slots = this.golem.inventory.slotCount;
      int typeLoc = this.golem.getGolemType().ordinal() * 24;
            if (this.golem.getCore() > -1 && ItemGolemCore.hasInventory(this.golem.getCore())) {
         for (int a = 0; a < Math.min(6, slots); a++) {
            this.drawTexturedModalRect(baseX + 96 + a / 2 * 28, baseY + 12 + a % 2 * 31, 184, typeLoc, 24, 24);
            if (this.golem.getUpgradeAmount(4) > 0) {
               this.drawTexturedModalRect(baseX + 96 + a / 2 * 28, baseY + 4 + a % 2 * 31, 72, 168, 24, 12);
               int color = this.golem.getColors(a + ((ContainerGolem)this.inventorySlots).currentScroll * 6);
               if (color > -1) {
                  Color c = new Color(com.electrifiedded.thaumcraft4.entities.golems.GolemUtils.colors[color]);
                  float r = c.getRed() / 255.0F;
                  float g = c.getGreen() / 255.0F;
                  float b = c.getBlue() / 255.0F;
                  GL11.glColor4f(r, g, b, 1.0F);
                  this.drawTexturedModalRect(baseX + 105 + a / 2 * 28, baseY + 7 + a % 2 * 31, 0, 176, 6, 6);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               }
            }

            if (this.golem.getCore() == 5) {
               FluidStack fluid = net.minecraftforge.fluids.FluidUtil.getFluidContained(
                  InventoryUtils.slot(this.golem.inventory, a + ((ContainerGolem)this.inventorySlots).currentScroll * 6)
               );
               if (fluid != null) {
                  {
                     net.minecraft.client.renderer.texture.TextureAtlasSprite sp = this.mc.getTextureMapBlocks().getAtlasSprite(fluid.getFluid().getStill(fluid).toString());
                     this.mc.getTextureManager().bindTexture(net.minecraft.client.renderer.texture.TextureMap.LOCATION_BLOCKS_TEXTURE);
                     int col = fluid.getFluid().getColor(fluid);
                     GL11.glColor4f((col >> 16 & 255) / 255.0F, (col >> 8 & 255) / 255.0F, (col & 255) / 255.0F, 1.0F);
                     this.drawTexturedModalRect(baseX + 100 + a / 2 * 28, baseY + 16 + a % 2 * 31, sp, 16, 16);
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     com.electrifiedded.thaumcraft4.client.entity.GolemFX.bind("textures/gui/guigolem.png");
                  }
               }
            }
         }

         if (slots > 6) {
            if (((ContainerGolem)this.inventorySlots).currentScroll > 0) {
               this.drawTexturedModalRect(baseX + 111, baseY + 68, 0, 200, 24, 8);
            } else {
               this.drawTexturedModalRect(baseX + 111, baseY + 68, 0, 208, 24, 8);
            }

            if (((ContainerGolem)this.inventorySlots).currentScroll < ((ContainerGolem)this.inventorySlots).maxScroll) {
               this.drawTexturedModalRect(baseX + 135, baseY + 68, 24, 200, 24, 8);
            } else {
               this.drawTexturedModalRect(baseX + 135, baseY + 68, 24, 208, 24, 8);
            }
         }
      }

      if (this.golem.getCore() == 4 && this.golem.getUpgradeAmount(4) > 0) {
         this.drawTexturedModalRect(baseX + 104, baseY + 5, 8, 168, 8, 8);
         this.drawTexturedModalRect(baseX + 104, baseY + 21, 8, 168, 8, 8);
         this.drawTexturedModalRect(baseX + 104, baseY + 37, 8, 168, 8, 8);
         this.drawTexturedModalRect(baseX + 104, baseY + 53, 8, 168, 8, 8);
         if (this.golem.canAttackHostiles()) {
            this.drawTexturedModalRect(baseX + 104, baseY + 5, 8, 176, 8, 8);
         }

         if (this.golem.canAttackAnimals()) {
            this.drawTexturedModalRect(baseX + 104, baseY + 21, 8, 176, 8, 8);
         }

         if (this.golem.canAttackPlayers()) {
            this.drawTexturedModalRect(baseX + 104, baseY + 37, 8, 176, 8, 8);
         }

         if (this.golem.canAttackCreepers()) {
            this.drawTexturedModalRect(baseX + 104, baseY + 53, 8, 176, 8, 8);
         }

         this.fontRenderer.drawString("Monsters", baseX + 122, baseY + 6, 16764108);
         this.fontRenderer.drawString("Animals", baseX + 122, baseY + 22, 16777164);
         this.fontRenderer.drawString("Players", baseX + 122, baseY + 38, 13421823);
         this.fontRenderer.drawString("Creepers", baseX + 122, baseY + 54, 13434828);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (this.golem.getCore() == 0) {
         this.drawTexturedModalRect(baseX + 62, baseY + 54, 8, 168, 8, 8);
         String text = "Precise amount";
         if (!this.golem.getToggles()[0]) {
            this.drawTexturedModalRect(baseX + 62, baseY + 54, 8, 176, 8, 8);
         } else {
            text = "Any amount";
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(baseX + 66, baseY + 48, 0.0F);
         GL11.glScalef(0.5F, 0.5F, 0.0F);
         int size = this.fontRenderer.getStringWidth(text);
         this.fontRenderer.drawString(text, -size / 2, 0, 16645629);
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      if (this.golem.getCore() == 8) {
         this.drawTexturedModalRect(baseX + 42, baseY + 40, 8, 168, 8, 8);
         String text1 = "Block";
         if (!this.golem.getToggles()[0]) {
            this.drawTexturedModalRect(baseX + 42, baseY + 40, 8, 176, 8, 8);
         } else {
            text1 = "Empty space";
         }

         this.drawTexturedModalRect(baseX + 42, baseY + 50, 8, 168, 8, 8);
         String text2 = "Right click";
         if (!this.golem.getToggles()[1]) {
            this.drawTexturedModalRect(baseX + 42, baseY + 50, 8, 176, 8, 8);
         } else {
            text2 = "Left click";
         }

         this.drawTexturedModalRect(baseX + 42, baseY + 60, 8, 168, 8, 8);
         String text3 = "Not sneaking";
         if (!this.golem.getToggles()[2]) {
            this.drawTexturedModalRect(baseX + 42, baseY + 60, 8, 176, 8, 8);
         } else {
            text3 = "Sneaking";
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(baseX + 53, baseY + 42, 0.0F);
         GL11.glScalef(0.5F, 0.5F, 0.0F);
         this.fontRenderer.drawString(text1, 0, 0, 16645629);
         this.fontRenderer.drawString(text2, 0, 20, 16645629);
         this.fontRenderer.drawString(text3, 0, 40, 16645629);
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      if (this.golem.getUpgradeAmount(5) > 0 && ItemGolemCore.canSort(this.golem.getCore())) {
         int shiftx = this.golem.getCore() == 10 ? 66 : 180;
         int shifty = this.golem.getCore() == 10 ? 12 : 0;
         this.drawTexturedModalRect(baseX + shiftx, baseY + 24 + shifty, 8, 168, 8, 8);
         String text1x = "Use Ore dictionary";
         if (this.golem.checkOreDict()) {
            this.drawTexturedModalRect(baseX + shiftx, baseY + 24 + shifty, 8, 176, 8, 8);
         }

         this.drawTexturedModalRect(baseX + shiftx, baseY + 34 + shifty, 8, 168, 8, 8);
         String text2x = "Ignore item damage";
         if (this.golem.ignoreDamage()) {
            this.drawTexturedModalRect(baseX + shiftx, baseY + 34 + shifty, 8, 176, 8, 8);
         }

         this.drawTexturedModalRect(baseX + shiftx, baseY + 44 + shifty, 8, 168, 8, 8);
         String text3 = "Ignore NBT values";
         if (this.golem.ignoreNBT()) {
            this.drawTexturedModalRect(baseX + shiftx, baseY + 44 + shifty, 8, 176, 8, 8);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(baseX + shiftx + 10, baseY + 26 + shifty, 0.0F);
         GL11.glScalef(0.5F, 0.5F, 0.0F);
         this.fontRenderer.drawString(text1x, 0, 0, this.golem.checkOreDict() ? 16645629 : 6710886);
         this.fontRenderer.drawString(text2x, 0, 20, this.golem.ignoreDamage() ? 16645629 : 6710886);
         this.fontRenderer.drawString(text3, 0, 40, this.golem.ignoreNBT() ? 16645629 : 6710886);
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      GL11.glDisable(3042);
      GL11.glPopMatrix();
      this.drawGolem(this.mc, baseX + 51, baseY + 75, 30, baseX + 51 - this.xSize_lo, baseY + 75 - 50 - this.ySize_lo);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void drawGolem(Minecraft mc, int x, int y, int scale, float mx, float my) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      net.minecraft.client.gui.inventory.GuiInventory.drawEntityOnScreen(x, y, scale, mx, my, this.golem);
   }

   protected void mouseClicked(int par1, int par2, int par3) throws java.io.IOException {
      super.mouseClicked(par1, par2, par3);
      int baseX = (this.width - this.xSize) / 2;
      int baseY = (this.height - this.ySize) / 2;
      int slots = this.golem.inventory.slotCount;
      int typeLoc = this.golem.getGolemType().ordinal() * 24;
      if (this.golem.getCore() > -1 && ItemGolemCore.hasInventory(this.golem.getCore())) {
         for (int a = 0; a < Math.min(6, slots); a++) {
            if (this.golem.getUpgradeAmount(4) > 0) {
               int var7 = par1 - (baseX + 96 + a / 2 * 28);
               int var8 = par2 - (baseY + 4 + a % 2 * 31);
               if (var7 >= 0 && var8 >= 0 && var7 < 8 && var8 < 12) {
                  this.mc
                     .playerController
                     .sendEnchantPacket(this.inventorySlots.windowId, a + ((ContainerGolem)this.inventorySlots).currentScroll * 6);
                  return;
               }

               var7 = par1 - (baseX + 96 + 16 + a / 2 * 28);
               var8 = par2 - (baseY + 4 + a % 2 * 31);
               if (var7 >= 0 && var8 >= 0 && var7 < 8 && var8 < 12) {
                  this.mc
                     .playerController
                     .sendEnchantPacket(this.inventorySlots.windowId, a + slots + ((ContainerGolem)this.inventorySlots).currentScroll * 6);
                  return;
               }
            }
         }

         if (slots > 6) {
            int var7x = par1 - (baseX + 111);
            int var8x = par2 - (baseY + 68);
            if (var7x >= 0 && var8x >= 0 && var7x < 24 && var8x < 8 && ((ContainerGolem)this.inventorySlots).currentScroll > 0) {
               this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 66);
               ((ContainerGolem)this.inventorySlots).currentScroll--;
               ((ContainerGolem)this.inventorySlots).refreshInventory();
               return;
            }

            var7x = par1 - (baseX + 135);
            var8x = par2 - (baseY + 68);
            if (var7x >= 0
               && var8x >= 0
               && var7x < 24
               && var8x < 8
               && ((ContainerGolem)this.inventorySlots).currentScroll < ((ContainerGolem)this.inventorySlots).maxScroll) {
               this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 67);
               ((ContainerGolem)this.inventorySlots).currentScroll++;
               ((ContainerGolem)this.inventorySlots).refreshInventory();
               return;
            }
         }
      }

      if (this.golem.getCore() == 4) {
         for (int ax = 0; ax < 4; ax++) {
            int var7xx = par1 - (baseX + 104);
            int var8xx = par2 - (baseY + 5 + 16 * ax);
            if (var7xx >= 0 && var8xx >= 0 && var7xx < 8 && var8xx < 8) {
               this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 51 + ax);
               return;
            }
         }
      }

      if (this.golem.getCore() == 0) {
         int var7xx = par1 - (baseX + 62);
         int var8xx = par2 - (baseY + 54);
         if (var7xx >= 0 && var8xx >= 0 && var7xx < 8 && var8xx < 8) {
            this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 50);
            return;
         }
      }

      if (this.golem.getCore() == 8) {
         int var7xx = par1 - (baseX + 42);
         int var8xx = par2 - (baseY + 40);
         if (var7xx >= 0 && var8xx >= 0 && var7xx < 8 && var8xx < 8) {
            this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 50);
            return;
         }

         var7xx = par1 - (baseX + 42);
         var8xx = par2 - (baseY + 50);
         if (var7xx >= 0 && var8xx >= 0 && var7xx < 8 && var8xx < 8) {
            this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 51);
            return;
         }

         var7xx = par1 - (baseX + 42);
         var8xx = par2 - (baseY + 60);
         if (var7xx >= 0 && var8xx >= 0 && var7xx < 8 && var8xx < 8) {
            this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 52);
            return;
         }
      }

      if (this.golem.getUpgradeAmount(5) > 0 && ItemGolemCore.canSort(this.golem.getCore())) {
         int shiftx = this.golem.getCore() == 10 ? 66 : 180;
         int shifty = this.golem.getCore() == 10 ? 12 : 0;

         for (int axx = 0; axx < 3; axx++) {
            int var7xxx = par1 - (baseX + shiftx);
            int var8xxx = par2 - (baseY + 24 + axx * 10 + shifty);
            if (var7xxx >= 0 && var8xxx >= 0 && var7xxx < 64 && var8xxx < 8) {
               this.mc.playerController.sendEnchantPacket(this.inventorySlots.windowId, 55 + axx);
               return;
            }
         }
      }
   }

   protected void renderToolTip(ItemStack par1ItemStack, int par2, int par3) {
      if (this.golem.getCore() == 5 && this.getSlotUnderMouse() instanceof SlotGhostFluid) {
         List list = new ArrayList();
         FluidStack fluid = net.minecraftforge.fluids.FluidUtil.getFluidContained(par1ItemStack);
         if (fluid != null) {
            list.add(fluid.getFluid().getLocalizedName(fluid));
            FontRenderer font = par1ItemStack.getItem().getFontRenderer(par1ItemStack);
            this.drawHoveringText(list, par2, par3, font == null ? this.fontRenderer : font);
         }
      } else {
         super.renderToolTip(par1ItemStack, par2, par3);
      }
   }
}
