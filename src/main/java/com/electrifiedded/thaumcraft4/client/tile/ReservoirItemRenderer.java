package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;

/** TC4 BlockEssentiaReservoirRenderer.renderInventoryBlock: glass body + the model TESR with an empty tile. */
public class ReservoirItemRenderer implements IItemRenderer {
    private static TileEssentiaReservoir dummy;
    @Override public boolean handleRenderType(ItemStack item, ItemRenderType type) { return true; }
    @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) { return true; }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (dummy == null) dummy = new TileEssentiaReservoir();
        GlStateManager.pushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer r = TileEntityRendererDispatcher.instance.getRenderer(dummy);
        if (r != null) r.render(dummy, 0, 0, 0, 0.0F, -1, 1.0F);
        GlStateManager.enableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
