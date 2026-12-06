package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.entities.monster.EntityThaumicSlime;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;

/** TC4 RenderThaumicSlime: slime inner model + translucent outer gel (vanilla LayerSlimeGel way), squish scale. */
public class RenderThaumicSlime extends RenderLiving<EntityThaumicSlime> {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/tslime.png");

    public RenderThaumicSlime(RenderManager rm) {
        super(rm, new ModelSlime(16), 0.25F);
        ModelBase outer = new ModelSlime(0);
        addLayer(new LayerRenderer<EntityThaumicSlime>() {
            @Override
            public void doRenderLayer(EntityThaumicSlime e, float limbSwing, float limbSwingAmount, float pt, float age, float yaw, float pitch, float scale) {
                if (e.isInvisible()) return;
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.enableNormalize();
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                outer.setModelAttributes(getMainModel());
                outer.render(e, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
                GlStateManager.disableBlend();
                GlStateManager.disableNormalize();
            }

            @Override public boolean shouldCombineTextures() { return true; }
        });
    }

    @Override
    protected void preRenderCallback(EntityThaumicSlime e, float pt) {
        float f1 = (float) Math.sqrt(e.getSlimeSize());
        float f2 = (e.prevSquishFactor + (e.squishFactor - e.prevSquishFactor) * pt) / (f1 * 0.25F + 1.0F);
        float f3 = 1.0F / (f2 + 1.0F);
        GlStateManager.scale(f3 * f1 + 0.1F, 1.0F / f3 * f1 + 0.1F, f3 * f1 + 0.1F);
    }

    @Override protected ResourceLocation getEntityTexture(EntityThaumicSlime e) { return TEX; }
}
