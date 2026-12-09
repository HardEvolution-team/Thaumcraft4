package com.electrifiedded.thaumcraft4.client.model.gear;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** TC4 ModelHoverHarness: chest band + the engine on the back (hoverharness.obj). The lightning rings that flash while hovering are FX (stage 14.3). */
public class ModelHoverHarness extends ModelBiped {
    private static final ResourceLocation HARNESS = new ResourceLocation("thaumcraft4", "textures/models/hoverharness.obj");
    private static final ResourceLocation TEX2 = new ResourceLocation("thaumcraft4", "textures/models/hoverharness2.png");
    private LegacyObjModel back;

    public ModelHoverHarness() {
        bipedBody = new ModelRenderer(this, 16, 16);
        bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, 0.6F);
    }

    @Override
    public void render(Entity entity, float f1, float f2, float f3, float f4, float f5, float scale) {
        if (back == null) back = LegacyObjModel.load(HARNESS);
        GlStateManager.pushMatrix();
        GlStateManager.pushMatrix();
        if (entity != null && entity.isSneaking()) GlStateManager.rotate(28.64789F, 1, 0, 0);
        bipedBody.render(scale);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.scale(0.1F, 0.1F, 0.1F);
        GlStateManager.rotate(90.0F, -1, 0, 0);
        if (entity != null && entity.isSneaking()) GlStateManager.rotate(28.64789F, 1, 0, 0);
        GlStateManager.translate(0.0F, 0.33F, -3.7F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX2);
        back.renderAll();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        GlStateManager.popMatrix();
    }
}
