package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.entities.monster.EntityGiantBrainyZombie;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;

/** TC4 RenderBrainyZombie / RenderInhabitedZombie: zombie model with the TC4 skin; the giant scales with its anger. */
public class RenderBrainyZombie extends RenderZombie {
    public static final ResourceLocation BRAINY = new ResourceLocation("thaumcraft4", "textures/models/bzombie.png");
    public static final ResourceLocation INHABITED = new ResourceLocation("thaumcraft4", "textures/models/czombie.png");
    private final ResourceLocation tex;

    public RenderBrainyZombie(RenderManager rm, ResourceLocation tex) {
        super(rm);
        this.tex = tex;
    }

    @Override
    protected void preRenderCallback(EntityZombie e, float pt) {
        super.preRenderCallback(e, pt);
        if (e instanceof EntityGiantBrainyZombie) {
            float a = ((EntityGiantBrainyZombie) e).getAnger();
            GlStateManager.scale(a, a, a);
        }
    }

    @Override protected ResourceLocation getEntityTexture(EntityZombie e) { return tex; }
}
