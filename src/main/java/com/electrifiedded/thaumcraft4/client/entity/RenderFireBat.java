package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.client.model.entity.ModelFireBat;
import com.electrifiedded.thaumcraft4.entities.monster.EntityFireBat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 RenderFireBat: firebat / vampire bat skins, devil and vampire bats drawn bigger, bobbing in flight. */
public class RenderFireBat extends RenderLiving<EntityFireBat> {
    private static final ResourceLocation RL = new ResourceLocation("thaumcraft4", "textures/models/firebat.png");
    private static final ResourceLocation RL2 = new ResourceLocation("thaumcraft4", "textures/models/vampirebat.png");

    public RenderFireBat(RenderManager rm) {
        super(rm, new ModelFireBat(), 0.25F);
    }

    @Override
    protected void preRenderCallback(EntityFireBat e, float pt) {
        float s = !e.getIsDevil() && !e.getIsVampire() ? 0.35F : 0.6F;
        GlStateManager.scale(s, s, s);
    }

    @Override
    protected void applyRotations(EntityFireBat e, float age, float yaw, float pt) {
        if (!e.getIsBatHanging()) GlStateManager.translate(0.0F, MathHelper.cos(age * 0.3F) * 0.1F, 0.0F);
        else GlStateManager.translate(0.0F, -0.1F, 0.0F);
        super.applyRotations(e, age, yaw, pt);
    }

    @Override protected ResourceLocation getEntityTexture(EntityFireBat e) { return e.getIsVampire() ? RL2 : RL; }
}
