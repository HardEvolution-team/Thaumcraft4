package com.electrifiedded.thaumcraft4.client.entity;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** TC4 renderers that draw nothing themselves (RenderPechBlast: the projectile is all particles). */
public class RenderNothing<T extends Entity> extends Render<T> {
    public RenderNothing(RenderManager rm) {
        super(rm);
        shadowSize = 0.1F;
    }

    @Override public void doRender(T e, double x, double y, double z, float yaw, float pt) {}
    @Override protected ResourceLocation getEntityTexture(T e) { return null; }
}
