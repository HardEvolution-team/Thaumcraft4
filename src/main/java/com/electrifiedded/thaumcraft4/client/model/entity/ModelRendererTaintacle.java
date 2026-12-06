package com.electrifiedded.thaumcraft4.client.model.entity;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/** TC4 ModelRendererTaintacle (1.7 box model). */
public class ModelRendererTaintacle extends ModelRenderer {
   private int textureOffsetX;
   private int textureOffsetY;
   private boolean compiled;
   private int displayList;
   private ModelBase baseModel;

   public ModelRendererTaintacle(ModelBase par1ModelBase) {
      super(par1ModelBase);
   }

   public ModelRendererTaintacle(ModelBase par1ModelBase, int par2, int par3) {
      this(par1ModelBase);
      this.setTextureOffset(par2, par3);
   }

   @SideOnly(Side.CLIENT)
   public void render(float par1, float scale) {
      if (!this.isHidden && this.showModel) {
         if (!this.compiled) {
            this.compileDisplayList(par1);
         }

         GL11.glTranslatef(this.offsetX, this.offsetY, this.offsetZ);
         if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
            if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
               if (this.childModels == null) {
                  int j = 15728880;
                  int k = j % 65536;
                  int l = j / 65536;
                  OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, k / 1.0F, l / 1.0F);
               }

               GL11.glCallList(this.displayList);
               if (this.childModels != null) {
                  for (int i = 0; i < this.childModels.size(); i++) {
                     GL11.glPushMatrix();
                     GL11.glScalef(scale, scale, scale);
                     ((ModelRendererTaintacle)this.childModels.get(i)).render(par1, scale);
                     GL11.glPopMatrix();
                  }
               }
            } else {
               GL11.glTranslatef(this.rotationPointX * par1, this.rotationPointY * par1, this.rotationPointZ * par1);
               if (this.childModels == null) {
                  int j = 15728880;
                  int k = j % 65536;
                  int l = j / 65536;
                  OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, k / 1.0F, l / 1.0F);
               }

               GL11.glCallList(this.displayList);
               if (this.childModels != null) {
                  for (int i = 0; i < this.childModels.size(); i++) {
                     GL11.glPushMatrix();
                     GL11.glScalef(scale, scale, scale);
                     ((ModelRendererTaintacle)this.childModels.get(i)).render(par1, scale);
                     GL11.glPopMatrix();
                  }
               }

               GL11.glTranslatef(-this.rotationPointX * par1, -this.rotationPointY * par1, -this.rotationPointZ * par1);
            }
         } else {
            GL11.glPushMatrix();
            GL11.glTranslatef(this.rotationPointX * par1, this.rotationPointY * par1, this.rotationPointZ * par1);
            if (this.rotateAngleZ != 0.0F) {
               GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
            }

            if (this.rotateAngleY != 0.0F) {
               GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            }

            if (this.rotateAngleX != 0.0F) {
               GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            }

            if (this.childModels == null) {
               int j = 15728880;
               int k = j % 65536;
               int l = j / 65536;
               OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, k / 1.0F, l / 1.0F);
            }

            GL11.glCallList(this.displayList);
            if (this.childModels != null) {
               for (int i = 0; i < this.childModels.size(); i++) {
                  GL11.glPushMatrix();
                  GL11.glScalef(scale, scale, scale);
                  ((ModelRendererTaintacle)this.childModels.get(i)).render(par1, scale);
                  GL11.glPopMatrix();
               }
            }

            GL11.glPopMatrix();
         }

         GL11.glTranslatef(-this.offsetX, -this.offsetY, -this.offsetZ);
      }
   }

   @SideOnly(Side.CLIENT)
   private void compileDisplayList(float par1) {
      this.displayList = GLAllocation.generateDisplayLists(1);
      GL11.glNewList(this.displayList, 4864);
      net.minecraft.client.renderer.BufferBuilder tessellator = Tessellator.getInstance().getBuffer();

      for (int i = 0; i < this.cubeList.size(); i++) {
         ((ModelBox)this.cubeList.get(i)).render(tessellator, par1);
      }

      GL11.glEndList();
      this.compiled = true;
   }
}
