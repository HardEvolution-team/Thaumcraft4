package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.thaumcraft4.client.model.entity.ModelPech;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.monster.EntityPech;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 RenderPech: three skins; the held item hangs from the right arm (TC4 renderEquippedItems as a layer). */
public class RenderPech extends RenderLiving<EntityPech> {
    private static final ResourceLocation[] SKIN = {
            new ResourceLocation("thaumcraft4", "textures/models/pech_forage.png"),
            new ResourceLocation("thaumcraft4", "textures/models/pech_thaum.png"),
            new ResourceLocation("thaumcraft4", "textures/models/pech_stalker.png")};

    public RenderPech(RenderManager rm) {
        super(rm, new ModelPech(), 0.25F);
        addLayer(new LayerRenderer<EntityPech>() {
            @Override
            public void doRenderLayer(EntityPech e, float ls, float lsa, float pt, float age, float yaw, float pitch, float scale) {
                ItemStack s = e.getHeldItemMainhand();
                if (s.isEmpty()) return;
                GlStateManager.pushMatrix();
                ((ModelPech) getMainModel()).RightArm.postRender(0.0625F);
                GlStateManager.translate(-0.0625F, 0.3375F, 0.0625F);
                if (s.getItem() == ConfigItems.itemWandCasting) GlStateManager.translate(0.0F, -0.125F, 0.0F);
                if (s.getItem() == Items.BOW) GlStateManager.translate(0.0F, 0.05F, 0.0F);
                // 1.12 THIRD_PERSON_RIGHT_HAND transforms expect the biped arm frame (1.7: rotate -100 X, 45 Y around a 0.625 scale)
                GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.translate(0.0F, 0.0F, -0.1F);
                Minecraft.getMinecraft().getItemRenderer().renderItemSide(e, s, ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, false);
                GlStateManager.popMatrix();
            }

            @Override public boolean shouldCombineTextures() { return false; }
        });
    }

    @Override protected ResourceLocation getEntityTexture(EntityPech e) { return SKIN[Math.max(0, Math.min(2, e.getPechType()))]; }
}
