package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.container.ContainerThaumatorium;
import com.electrifiedded.thaumcraft4.tiles.TileThaumatorium;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 GuiThaumatorium: pages through the recipes the catalyst allows; clicking the output toggles it for the machine. */
public class GuiThaumatorium extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_thaumatorium.png");
    private final TileThaumatorium inventory;
    private final ContainerThaumatorium container;
    private int index = 0, lastSize = 0, startAspect = 0;

    public GuiThaumatorium(InventoryPlayer inv, TileThaumatorium te) {
        super(new ContainerThaumatorium(inv, te));
        inventory = te;
        container = (ContainerThaumatorium) inventorySlots;
        container.updateRecipes();
        lastSize = container.recipes.size();
        refreshIndex();
    }

    void refreshIndex() {
        for (int a = 0; a < container.recipes.size(); a++) if (inventory.recipeHash.contains(container.recipes.get(a).hash)) { index = a; break; }
        startAspect = 0;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
        if (!container.recipes.isEmpty() && index >= 0 && index < container.recipes.size()) {
            int xx = mx - (guiLeft + 112), yy = my - (guiTop + 16);
            if (xx >= 0 && yy >= 0 && xx < 16 && yy < 16) renderToolTip(container.recipes.get(index).getRecipeOutput(), mx, my);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX);
        int k = guiLeft, l = guiTop;
        GlStateManager.enableBlend();
        drawTexturedModalRect(k, l, 0, 0, xSize, ySize);
        if (index >= container.recipes.size()) index = container.recipes.size() - 1;
        if (!container.recipes.isEmpty()) {
            if (lastSize != container.recipes.size()) { lastSize = container.recipes.size(); refreshIndex(); }
            if (index < 0) index = 0;
            var recipe = container.recipes.get(index);
            if (container.recipes.size() > 1) {
                drawTexturedModalRect(k + 128, l + 16, index > 0 ? 192 : 176, 16, 16, 8);
                drawTexturedModalRect(k + 128, l + 24, index < container.recipes.size() - 1 ? 192 : 176, 24, 16, 8);
            }
            if (recipe.aspects.size() > 6) {
                drawTexturedModalRect(k + 32, l + 40, startAspect > 0 ? 192 : 176, 32, 8, 16);
                drawTexturedModalRect(k + 136, l + 40, startAspect < recipe.aspects.size() - 1 ? 200 : 184, 32, 8, 16);
            } else startAspect = 0;
            if (!inventory.recipeHash.isEmpty()) {
                int x = mx - (k + 112), y = my - (l + 16);
                if (x >= 0 && y >= 0 && x < 16 && y < 16 || inventory.recipeHash.contains(recipe.hash)) drawTexturedModalRect(k + 104, l + 8, 176, 96, 48, 48);
                float alpha = 0.6F + MathHelper.sin(mc.player.ticksExisted / 5.0F) * 0.4F + 0.4F;
                GlStateManager.color(1, 1, 1, alpha);
                drawTexturedModalRect(k + 88, l + 16, 176, 56, 24, 24);
                GlStateManager.color(1, 1, 1, 1);
            }
            drawAspects(k, l);
            drawOutput(k, l);
            if (inventory.maxRecipes > 1) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(k + 136, l + 33, 0.0F);
                GlStateManager.scale(0.5F, 0.5F, 1.0F);
                String text = inventory.recipeHash.size() + "/" + inventory.maxRecipes;
                fontRenderer.drawString(text, -fontRenderer.getStringWidth(text) / 2, 0, 16777215);
                GlStateManager.popMatrix();
            }
        }
        GlStateManager.disableBlend();
    }

    private void drawAspects(int k, int l) {
        var recipe = container.recipes.get(index);
        int count = 0, pos = 0;
        mc.getTextureManager().bindTexture(TEX);
        if (inventory.recipeHash.contains(recipe.hash)) {
            for (Aspect aspect : recipe.aspects.getAspectsSorted()) {
                if (count >= startAspect) {
                    GlStateManager.color(1, 1, 1, 1);
                    drawTexturedModalRect(k + 41 + 16 * pos, l + 57, 176, 8, 14, 6);
                    int i1 = (int) ((float) inventory.essentia.getAmount(aspect) / recipe.aspects.getAmount(aspect) * 12.0F);
                    int c = aspect.getColor();
                    GlStateManager.color((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, 1.0F);
                    drawTexturedModalRect(k + 42 + 16 * pos, l + 58, 176, 0, i1, 4);
                    pos++;
                }
                if (++count >= 6 + startAspect) break;
            }
        }
        GlStateManager.color(1, 1, 1, 1);
        count = 0;
        pos = 0;
        for (Aspect aspect : recipe.aspects.getAspectsSorted()) {
            if (count >= startAspect) {
                AspectRender.drawTag(k + 40 + 16 * pos, l + 40, aspect, recipe.aspects.getAmount(aspect), 0, zLevel, 771, 1.0F, false);
                pos++;
            }
            if (++count >= 6 + startAspect) break;
        }
    }

    private void drawOutput(int x, int y) {
        var recipe = container.recipes.get(index);
        boolean dull = inventory.recipeHash.size() < inventory.maxRecipes || inventory.recipeHash.contains(recipe.hash);
        ItemStack out = recipe.getRecipeOutput();
        GlStateManager.pushMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(out, x + 112, y + 16);
        itemRender.renderItemOverlays(fontRenderer, out, x + 112, y + 16);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
        if (!dull) {
            GlStateManager.disableDepth();
            drawRect(x + 112, y + 16, x + 128, y + 32, 0x80444444);
            GlStateManager.enableDepth();
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws java.io.IOException {
        super.mouseClicked(mx, my, btn);
        int gx = guiLeft, gy = guiTop;
        if (container.recipes.isEmpty() || index < 0 || index >= container.recipes.size()) return;
        var recipe = container.recipes.get(index);
        int x = mx - (gx + 112), y = my - (gy + 16);
        if (x >= 0 && y >= 0 && x < 16 && y < 16 && (inventory.recipeHash.size() < inventory.maxRecipes || inventory.recipeHash.contains(recipe.hash))) {
            mc.playerController.sendEnchantPacket(inventorySlots.windowId, index);
            click("hhon", 0.3F);
        }
        if (container.recipes.size() > 1) {
            if (index > 0 && in(mx - (gx + 128), my - (gy + 16), 16, 8)) { index--; click("cameraclack", 0.4F); }
            if (index < container.recipes.size() - 1 && in(mx - (gx + 128), my - (gy + 24), 16, 8)) { index++; click("cameraclack", 0.4F); }
        }
        if (recipe.aspects.size() > 6) {
            if (startAspect > 0 && in(mx - (gx + 32), my - (gy + 40), 8, 16)) { startAspect--; click("cameraclack", 0.4F); }
            if (startAspect < recipe.aspects.size() - 1 && in(mx - (gx + 136), my - (gy + 40), 8, 16)) { startAspect++; click("cameraclack", 0.4F); }
        }
    }

    private static boolean in(int x, int y, int w, int h) { return x >= 0 && y >= 0 && x < w && y < h; }

    private void click(String sound, float vol) {
        com.electrifiedded.thaumcraft4.util.TC4Sounds.local(mc.world, mc.player.posX, mc.player.posY, mc.player.posZ, sound, vol, 1.0F);
    }
}
