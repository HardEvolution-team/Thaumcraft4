package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;

/** TC4 GuiResearchPopup: achievement-style "Research Completed!" toast, top left. */
@SideOnly(Side.CLIENT)
public class GuiResearchPopup extends Gui {
    private static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "textures/gui/toasts.png"); // 1.12 has no achievement_background
    private final Minecraft mc;
    private final ArrayList<ResearchItem> research = new ArrayList<>();
    private long researchTime;

    public GuiResearchPopup(Minecraft mc) { this.mc = mc; }

    public void queueResearchInformation(ResearchItem ri) {
        if (researchTime == 0L) researchTime = Minecraft.getSystemTime();
        research.add(ri);
        GuiResearchBrowser.lastX = ri.displayColumn;
        GuiResearchBrowser.lastY = ri.displayRow;
    }

    public void updateResearchWindow(int sw, int sh) {
        if (research.isEmpty() || researchTime == 0L) return;
        double t = (Minecraft.getSystemTime() - researchTime) / 3000.0;
        if (t < 0.0 || t > 1.0) {
            research.remove(0);
            researchTime = research.isEmpty() ? 0L : Minecraft.getSystemTime();
            return;
        }
        double v = t * 2.0;
        if (v > 1.0) v = 2.0 - v;
        v = Math.max(0.0, 1.0 - v * 4.0);
        v *= v; v *= v;
        int x = 0, y = -(int) (v * 36.0);
        ResearchItem ri = research.get(0);
        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(x, y, 0, 0, 160, 32);
        mc.fontRenderer.drawString("Research Completed!", x + 30, y + 7, -256);
        String name = ri.getName();
        int w = mc.fontRenderer.getStringWidth(name);
        if (w <= 125) mc.fontRenderer.drawString(name, x + 30, y + 18, -1);
        else {
            float s = 125.0F / w;
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 30, y + 16 + 2.0F / s, 0.0F);
            GlStateManager.scale(s, s, s);
            mc.fontRenderer.drawString(name, 0, 0, -1);
            GlStateManager.popMatrix();
        }
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        if (ri.icon_item != null && !ri.icon_item.isEmpty()) {
            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.enableRescaleNormal();
            mc.getRenderItem().renderItemAndEffectIntoGUI(GuiResearchBrowser.cycleIcon(ri.icon_item), x + 8, y + 8);
            RenderHelper.disableStandardItemLighting();
        } else if (ri.icon_resource != null) {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            mc.getTextureManager().bindTexture(ri.icon_resource);
            NotifyHud.quad(x + 8, y + 8, 16, 16, 0, 0, 256, 256, zLevel);
            GlStateManager.disableBlend();
        }
        GlStateManager.disableLighting();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }
}
