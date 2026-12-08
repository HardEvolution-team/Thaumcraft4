package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.container.ContainerHandMirror;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** TC4 GuiHandMirror */
public class GuiHandMirror extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/guihandmirror.png");

    public GuiHandMirror(InventoryPlayer inv, World world) { super(new ContainerHandMirror(inv, world)); }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.color(1, 1, 1, 1);
        drawTexturedModalRect((width - xSize) / 2, (height - ySize) / 2, 0, 0, xSize, ySize);
    }
}
