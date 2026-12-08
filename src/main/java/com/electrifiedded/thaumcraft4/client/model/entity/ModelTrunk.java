package com.electrifiedded.thaumcraft4.client.model.entity;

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
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import org.lwjgl.opengl.GL11;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk;

public class ModelTrunk extends ModelBase {
   public ModelRenderer chestLid = new ModelRenderer(this, 0, 0).setTextureSize(64, 64);
   public ModelRenderer chestBelow;
   public ModelRenderer chestKnob;

   public ModelTrunk() {
      this.chestLid.addBox(0.0F, -5.0F, -14.0F, 14, 5, 14, 0.0F);
      this.chestLid.rotationPointX = 1.0F;
      this.chestLid.rotationPointY = 7.0F;
      this.chestLid.rotationPointZ = 15.0F;
      this.chestKnob = new ModelRenderer(this, 0, 0).setTextureSize(64, 64);
      this.chestKnob.addBox(-1.0F, -2.0F, -15.0F, 2, 4, 1, 0.0F);
      this.chestKnob.rotationPointX = 8.0F;
      this.chestKnob.rotationPointY = 7.0F;
      this.chestKnob.rotationPointZ = 15.0F;
      this.chestBelow = new ModelRenderer(this, 0, 19).setTextureSize(64, 64);
      this.chestBelow.addBox(0.0F, 0.0F, 0.0F, 14, 10, 14, 0.0F);
      this.chestBelow.rotationPointX = 1.0F;
      this.chestBelow.rotationPointY = 6.0F;
      this.chestBelow.rotationPointZ = 1.0F;
   }

   public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      this.chestKnob.rotateAngleX = this.chestLid.rotateAngleX;
      this.chestLid.render(0.0625F);
      this.chestBelow.render(0.0625F);
      this.chestKnob.render(0.0625F);
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glPushMatrix();
      GL11.glTranslatef(this.chestKnob.rotationPointX * 0.0625F, this.chestKnob.rotationPointY * 0.0625F, this.chestKnob.rotationPointZ * 0.0625F);
      if (this.chestKnob.rotateAngleZ != 0.0F) {
         GL11.glRotatef(this.chestKnob.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
      }

      if (this.chestKnob.rotateAngleY != 0.0F) {
         GL11.glRotatef(this.chestKnob.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
      }

      if (this.chestKnob.rotateAngleX != 0.0F) {
         GL11.glRotatef(this.chestKnob.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
      }

      GL11.glTranslatef(-0.075F, -0.115F, -0.94301F);
      GL11.glScaled(0.15, 0.15, 0.15);
      int up = ((EntityTravelingTrunk)entity).getUpgrade();
      if (up >= 0) com.electrifiedded.thaumcraft4.client.entity.GolemFX.quad(com.electrifiedded.thaumcraft4.client.entity.GolemFX.icon(ConfigItems.itemGolemUpgrade, up));
      GL11.glPopMatrix();
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }
}
