package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.container.ContainerPech;
import com.electrifiedded.thaumcraft4.entities.monster.EntityPech;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.io.IOException;

/** TC4 GuiPech: offering slot, the dice button (lit when the offering is valued and the outputs are empty). */
public class GuiPech extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_pech.png");
    private final EntityPech pech;

    public GuiPech(InventoryPlayer inv, World world, EntityPech pech) {
        super(new ContainerPech(inv, world, pech));
        xSize = 175;
        ySize = 232;
        this.pech = pech;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
    }

    private boolean canRoll() {
        if (inventorySlots.getSlot(0).getStack().isEmpty() || !pech.isValued(inventorySlots.getSlot(0).getStack())) return false;
        for (int i = 1; i < 5; i++) if (!inventorySlots.getSlot(i).getStack().isEmpty()) return false;
        return true;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.color(1, 1, 1, 1);
        int x = (width - xSize) / 2, y = (height - ySize) / 2;
        GlStateManager.enableBlend();
        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);
        if (canRoll()) drawTexturedModalRect(x + 67, y + 24, 176, 0, 25, 25);
        GlStateManager.disableBlend();
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        super.mouseClicked(mx, my, button);
        int gx = (width - xSize) / 2, gy = (height - ySize) / 2;
        int a = mx - (gx + 67), b = my - (gy + 24);
        if (a >= 0 && b >= 0 && a < 25 && b < 25 && canRoll()) {
            mc.playerController.sendEnchantPacket(inventorySlots.windowId, 0);
            Entity v = mc.getRenderViewEntity();
            if (v != null) TC4Sounds.local(v.world, v.posX, v.posY, v.posZ, "pech_dice", 0.5F, 0.95F + v.world.rand.nextFloat() * 0.1F);
        }
    }
}
