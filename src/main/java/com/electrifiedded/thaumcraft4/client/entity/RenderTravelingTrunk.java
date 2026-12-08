package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.client.model.entity.ModelTrunk;
import com.electrifiedded.thaumcraft4.entities.golems.EntityTravelingTrunk;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

/** TC4 RenderTravelingTrunk: squash-and-stretch hop, lid opens with lidrot, angry skin. */
public class RenderTravelingTrunk extends RenderLiving<EntityTravelingTrunk> {
    private static final ResourceLocation RL = new ResourceLocation("thaumcraft4", "textures/models/trunk.png");
    private static final ResourceLocation RL_A = new ResourceLocation("thaumcraft4", "textures/models/trunkangry.png");

    public RenderTravelingTrunk(RenderManager rm) { super(rm, new ModelTrunk(), 0.5F); }

    @Override
    protected void preRenderCallback(EntityTravelingTrunk e, float pt) {
        int i = 2;
        float f1 = (e.field_767_b + (e.field_768_a - e.field_767_b) * pt) / (i * 0.5F + 1.0F);
        float f2 = 1.0F / (f1 + 1.0F) / 1.4F;
        float f3 = e.getUpgrade() == 1 ? i / 1.33F : i / 1.5F;
        GlStateManager.scale(f2 * f3, 0.5F / f2 * f3, f2 * f3);
        GlStateManager.translate(-0.5F, 0.5F, -0.5F);
        float l = 1.0F - e.lidrot;
        l = 1.0F - l * l * l;
        ((ModelTrunk) mainModel).chestLid.rotateAngleX = -(l * (float) Math.PI / 2.0F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityTravelingTrunk e) { return e.getAnger() > 0 ? RL_A : RL; }
}
