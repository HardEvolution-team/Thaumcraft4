package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.container.ContainerArcaneWorkbench;
import com.electrifiedded.thaumcraft4.crafting.ArcaneCrafting;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;


/** TC4 GuiArcaneWorkbench: vis cost shown as primal aspects around the grid; dimmed result when the wand lacks vis. */
public class GuiArcaneWorkbench extends GuiContainer {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_arcaneworkbench.png");
    private final TileArcaneWorkbench tile;
    private final InventoryPlayer ip;
    private final int[][] aspectLocs = {{72, 21}, {24, 43}, {24, 102}, {72, 124}, {120, 102}, {120, 43}};
    private final java.util.List<Aspect> primals = Aspect.getPrimalAspects();

    public GuiArcaneWorkbench(InventoryPlayer inv, TileArcaneWorkbench te) {
        super(new ContainerArcaneWorkbench(inv, te));
        this.tile = te;
        this.ip = inv;
        this.ySize = 234;
        this.xSize = 190;
    }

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
        GlStateManager.enableBlend();
        int x = (width - xSize) / 2, y = (height - ySize) / 2;
        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);
        GlStateManager.disableBlend();
        ItemStack wandStack = tile.getStackInSlot(10);
        ItemWandCasting wand = wandStack.getItem() instanceof ItemWandCasting w ? w : null;
        AspectList cost = null;
        if (!ArcaneCrafting.result(tile, ip.player).isEmpty()) {
            cost = ArcaneCrafting.aspects(tile, ip.player);
            int count = 0;
            for (Aspect primal : primals) {
                float amt = cost.getAmount(primal);
                if (amt > 0) {
                    float alpha = 0.5F + (MathHelper.sin((ip.player.ticksExisted + count * 10) / 2.0F) * 0.2F - 0.2F);
                    if (wand != null) {
                        amt *= wand.getConsumptionModifier(wandStack, ip.player, primal, true);
                        if (amt * 100.0F <= wand.getVis(wandStack, primal)) alpha = 1.0F;
                    }
                    AspectRender.drawTag(x + aspectLocs[count][0] - 8, y + aspectLocs[count][1] - 8, primal, amt, 0, zLevel, 771, alpha, false);
                }
                if (++count > 5) break;
            }
        }
        if (wand != null && cost != null && !wand.consumeAllVisCrafting(wandStack, ip.player, cost, false)) {
            ItemStack res = ArcaneCrafting.result(tile, ip.player);
            GlStateManager.pushMatrix();
            RenderHelper.enableGUIStandardItemLighting();
            itemRender.renderItemIntoGUI(res, x + 160, y + 64);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableDepth();
            drawRect(x + 160, y + 64, x + 176, y + 80, 0xAA555555);
            GlStateManager.enableDepth();
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 168, y + 46, 0);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            String text = "Insufficient vis";
            fontRenderer.drawString(text, -fontRenderer.getStringWidth(text) / 2, 0, 15625838);
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1, 1, 1, 1);
    }
}
