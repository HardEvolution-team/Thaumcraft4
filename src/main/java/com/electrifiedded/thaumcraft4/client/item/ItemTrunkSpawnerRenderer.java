package com.electrifiedded.thaumcraft4.client.item;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 ItemTrunkSpawnerRenderer: the Traveling Trunk item is a chest model with the trunk texture (its icon is blank). */
public class ItemTrunkSpawnerRenderer implements IItemRenderer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/trunk.png");
    private final ModelChest chest = new ModelChest();

    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(1.0F, -1.0F, -1.0F);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        chest.renderAll();
        GlStateManager.popMatrix();
    }
}
