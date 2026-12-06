package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import com.electrifiedded.thaumcraft4.container.ContainerDeconstructionTable;
import com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Arrays;

/** TC4 GuiDeconstructionTable: progress bar and the floating aspect (click = into the pool). */
public class GuiDeconstructionTable extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_decontable.png");
    private final TileDeconstructionTable table;

    public GuiDeconstructionTable(InventoryPlayer inv, TileDeconstructionTable te) {
        super(new ContainerDeconstructionTable(inv, te));
        table = te;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
        if (table.aspect != null) {
            int dx = mx - (guiLeft + 64), dy = my - (guiTop + 48);
            if (dx >= 0 && dy >= 0 && dx < 16 && dy < 16)
                drawHoveringText(Arrays.asList(table.aspect.getName(), "§b" + table.aspect.getLocalizedDescription()), mx, my - 8);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.enableBlend();
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        if (table.breaktime > 0) {
            int i1 = table.getBreakTimeScaled(46);
            drawTexturedModalRect(guiLeft + 93, guiTop + 15 + 46 - i1, 176, 46 - i1, 9, i1);
        }
        if (table.aspect != null) {
            AspectRender.drawTag(guiLeft + 64, guiTop + 48, table.aspect, 0, 0, zLevel, 771, 1.0F, false);
            GlStateManager.color(1, 1, 1, 1);
            RenderHelper.disableStandardItemLighting();
        }
        GlStateManager.disableBlend();
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        super.mouseClicked(mx, my, button);
        int dx = mx - (guiLeft + 64), dy = my - (guiTop + 48);
        if (dx >= 0 && dy >= 0 && dx < 16 && dy < 16 && table.aspect != null) {
            mc.playerController.sendEnchantPacket(inventorySlots.windowId, 1);
            TC4Sounds.local(mc.world, mc.player.posX, mc.player.posY, mc.player.posZ, "hhoff", 0.2F, 1.0F + mc.world.rand.nextFloat() * 0.1F);
        }
    }
}
