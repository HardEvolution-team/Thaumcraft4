package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.client.model.entity.ModelEldritchCrab;
import com.electrifiedded.thaumcraft4.entities.monster.EntityEldritchCrab;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.util.ResourceLocation;

/** TC4 RenderEldritchCrab: crab skin + a bright overlay pass (craboverlay.png at light 200). */
public class RenderEldritchCrab extends RenderLiving<EntityEldritchCrab> {
    private static final ResourceLocation SKIN = new ResourceLocation("thaumcraft4", "textures/models/crab.png");
    private static final ResourceLocation OVERLAY = new ResourceLocation("thaumcraft4", "textures/models/craboverlay.png");

    public RenderEldritchCrab(RenderManager rm) {
        super(rm, new ModelEldritchCrab(), 1.0F);
        ModelBase pass = new ModelEldritchCrab();
        addLayer(new LayerRenderer<EntityEldritchCrab>() {
            @Override
            public void doRenderLayer(EntityEldritchCrab e, float ls, float lsa, float pt, float age, float yaw, float pitch, float scale) {
                bindTexture(OVERLAY);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.depthMask(!e.isInvisible());
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 200.0F, 0.0F);
                GlStateManager.color(1, 1, 1, 1);
                pass.setModelAttributes(getMainModel());
                pass.render(e, ls, lsa, age, yaw, pitch, scale);
                setLightmap(e);
                GlStateManager.depthMask(true);
                GlStateManager.disableBlend();
            }

            @Override public boolean shouldCombineTextures() { return false; }
        });
    }

    @Override protected ResourceLocation getEntityTexture(EntityEldritchCrab e) { return SKIN; }
}
