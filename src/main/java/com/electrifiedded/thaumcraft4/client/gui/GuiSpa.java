package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.container.ContainerSpa;
import com.electrifiedded.thaumcraft4.tiles.TileSpa;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/** TC4 GuiSpa: bath salts slot, mix toggle, fluid tank bar. */
public class GuiSpa extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_spa.png");
    private final TileSpa spa;

    public GuiSpa(InventoryPlayer inv, TileSpa te) {
        super(new ContainerSpa(inv, te));
        spa = te;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
        int rx = mx - (guiLeft + 104), ry = my - (guiTop + 10);
        FluidStack f = spa.tank.getFluid();
        if (rx >= 0 && ry >= 0 && rx < 10 && ry < 55 && f != null) {
            List<String> l = new ArrayList<>();
            l.add(f.getLocalizedName());
            l.add(f.amount + " mb");
            drawHoveringText(l, mx, my);
        }
        rx = mx - (guiLeft + 88);
        ry = my - (guiTop + 34);
        if (rx >= 0 && ry >= 0 && rx < 10 && ry < 10) {
            List<String> l = new ArrayList<>();
            l.add(I18n.format(spa.getMix() ? "text.spa.mix.true" : "text.spa.mix.false"));
            drawHoveringText(l, mx, my);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX);
        int k = (width - xSize) / 2, l = (height - ySize) / 2;
        GlStateManager.enableBlend();
        drawTexturedModalRect(k, l, 0, 0, xSize, ySize);
        drawTexturedModalRect(k + 89, l + 35, 208, spa.getMix() ? 16 : 32, 8, 8);
        FluidStack f = spa.tank.getFluid();
        if (f != null && spa.tank.getFluidAmount() > 0) {
            TextureAtlasSprite sp = mc.getTextureMapBlocks().getAtlasSprite(f.getFluid().getStill(f).toString());
            mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            float bar = (float) spa.tank.getFluidAmount() / spa.tank.getCapacity();
            int h = (int) (48.0F * bar);
            for (int y = 0; y < h; y += 16) drawTexturedModalRect(k + 107, l + 15 + 48 - h + y, sp, 8, Math.min(16, h - y));
            mc.getTextureManager().bindTexture(TEX);
        }
        drawTexturedModalRect(k + 106, l + 11, 232, 0, 10, 55);
        GlStateManager.disableBlend();
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws java.io.IOException {
        super.mouseClicked(mx, my, btn);
        int rx = mx - (guiLeft + 89), ry = my - (guiTop + 35);
        if (rx >= 0 && ry >= 0 && rx < 8 && ry < 8) {
            mc.playerController.sendEnchantPacket(inventorySlots.windowId, 1);
            com.electrifiedded.thaumcraft4.util.TC4Sounds.local(mc.world, mc.player.posX, mc.player.posY, mc.player.posZ, "cameraclack", 0.4F, 1.0F);
        }
    }
}
