package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.container.ContainerHoverHarness;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** TC4 GuiHoverHarness: the held slot is marked, the screen closes if the harness leaves the hotbar. */
public class GuiHoverHarness extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/guihoverharness.png");
    private final int blockSlot;

    public GuiHoverHarness(InventoryPlayer inv, World world) {
        super(new ContainerHoverHarness(inv, world));
        blockSlot = inv.currentItem;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        mc.getTextureManager().bindTexture(TEX);
        float t = zLevel;
        zLevel = 200.0F;
        GlStateManager.enableBlend();
        drawTexturedModalRect(8 + blockSlot * 18, 142, 240, 0, 16, 16);
        GlStateManager.disableBlend();
        zLevel = t;
    }

    @Override protected boolean checkHotbarKeys(int key) { return false; }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        if (mc.player.inventory.mainInventory.get(blockSlot).isEmpty()) mc.player.closeScreen();
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.color(1, 1, 1, 1);
        drawTexturedModalRect((width - xSize) / 2, (height - ySize) / 2, 0, 0, xSize, ySize);
    }
}
