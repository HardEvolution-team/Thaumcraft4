package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.container.ContainerAlchemyFurnace;
import com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

/** TC4 GuiAlchemyFurnace: flame, cook bar and the essentia level tube. */
public class GuiAlchemyFurnace extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_alchemyfurnace.png");
    private final TileAlchemyFurnace furnace;

    public GuiAlchemyFurnace(InventoryPlayer inv, TileAlchemyFurnace te) {
        super(new ContainerAlchemyFurnace(inv, te));
        furnace = te;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX);
        int k = (width - xSize) / 2, l = (height - ySize) / 2;
        GlStateManager.enableBlend();
        drawTexturedModalRect(k, l, 0, 0, xSize, ySize);
        if (furnace.isBurning()) {
            int i1 = furnace.getBurnTimeRemainingScaled(20);
            drawTexturedModalRect(k + 80, l + 26 + 20 - i1, 176, 20 - i1, 16, i1);
        }
        int i1 = furnace.getCookProgressScaled(46);
        drawTexturedModalRect(k + 106, l + 13 + 46 - i1, 216, 46 - i1, 9, i1);
        i1 = furnace.getContentsScaled(48);
        drawTexturedModalRect(k + 61, l + 12 + 48 - i1, 200, 48 - i1, 8, i1);
        drawTexturedModalRect(k + 60, l + 8, 232, 0, 10, 55);
        GlStateManager.disableBlend();
    }
}
