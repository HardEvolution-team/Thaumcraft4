package com.electrifiedded.thaumcraft4.client.tile;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/** TC4 ModelBrain (brain in a jar). */
public class ModelBrain extends ModelBase {
    private final ModelRenderer shape1, shape2, shape3;

    public ModelBrain() {
        textureWidth = 128;
        textureHeight = 64;
        shape1 = new ModelRenderer(this, 0, 0);
        shape1.addBox(0, 0, 0, 12, 10, 16);
        shape1.setRotationPoint(-6, 8, -8);
        shape1.mirror = true;
        shape2 = new ModelRenderer(this, 64, 0);
        shape2.addBox(0, 0, 0, 8, 3, 7);
        shape2.setRotationPoint(-4, 18, 0);
        shape2.mirror = true;
        shape3 = new ModelRenderer(this, 0, 32);
        shape3.addBox(0, 0, 0, 2, 6, 2);
        shape3.setRotationPoint(-1, 18, -2);
        shape3.mirror = true;
        shape3.rotateAngleX = 0.4089647F;
    }

    public void render() {
        shape1.render(0.0625F);
        shape2.render(0.0625F);
        shape3.render(0.0625F);
    }
}
