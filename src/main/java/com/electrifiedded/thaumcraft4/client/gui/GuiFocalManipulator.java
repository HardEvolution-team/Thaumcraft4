package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.container.ContainerFocalManipulator;
import com.electrifiedded.thaumcraft4.research.AspectMath;
import com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/** TC4 GuiFocalManipulator: applied upgrades row, pick one of the possible upgrades for the next rank, pay (vis + levels). */
public class GuiFocalManipulator extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_wandtable.png");
    private final TileFocalManipulator table;
    private int selected = -1, rank = 0;
    private final ArrayList<FocusUpgradeType> possible = new ArrayList<>(), applied = new ArrayList<>();
    private AspectList aspects = new AspectList();
    private final DecimalFormat fmt = new DecimalFormat("#######.#");

    public GuiFocalManipulator(InventoryPlayer inv, TileFocalManipulator te) {
        super(new ContainerFocalManipulator(inv, te));
        table = te;
        xSize = 192;
        ySize = 233;
        if (te.size > 0) { gather(); selected = te.upgrade; }
    }

    private void gather() {
        possible.clear();
        applied.clear();
        aspects = new AspectList();
        ItemStack st = table.getStackInSlot(0);
        if (!(st.getItem() instanceof ItemFocusBasic focus)) return;
        short[] s = focus.getAppliedUpgrades(st);
        rank = 1;
        int n = 0;
        while (rank <= 5 && s[rank - 1] != -1) { applied.add(FocusUpgradeType.types[s[rank - 1]]); rank++; n++; }
        if (n == 5) rank = -1;
        else {
            FocusUpgradeType[] ut = focus.getPossibleUpgradesByRank(st, rank);
            if (ut == null) return;
            for (FocusUpgradeType u : ut) if (focus.canApplyUpgrade(st, mc.player, u, rank)) possible.add(u);
        }
        if (table.size > 0) selected = table.upgrade;
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        int dx = mx - (guiLeft + x), dy = my - (guiTop + y);
        return dx >= 0 && dy >= 0 && dx < w && dy < h;
    }

    private void tip(FocusUpgradeType u, int mx, int my) {
        List<String> l = new ArrayList<>();
        l.add(TextFormatting.DARK_PURPLE + "" + TextFormatting.UNDERLINE + u.getLocalizedName());
        for (String s : fontRenderer.listFormattedStringToWidth(u.getLocalizedText().trim(), 140)) l.add(s);
        drawHoveringText(l, mx, my);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
        if (rank > 0) for (int a = 0; a < possible.size(); a++) if (in(mx, my, 48 + a * 16, 104, 16, 16)) tip(possible.get(a), mx, my);
        for (int a = 0; a < applied.size(); a++) if (in(mx, my, 56 + a * 16, 32, 16, 16)) tip(applied.get(a), mx, my);
        if (selected >= 0) {
            if (in(mx, my, 48, 48, 36, 36)) drawHoveringText(java.util.Collections.singletonList(I18n.format("wandtable.text1")), mx, my);
            if (in(mx, my, 108, 58, 36, 16)) drawHoveringText(java.util.Collections.singletonList(I18n.format("wandtable.text2")), mx, my);
            if (table.size == 0 && rank * 8 <= mc.player.experienceLevel && in(mx, my, 48, 88, 96, 8))
                drawHoveringText(java.util.Collections.singletonList(I18n.format("wandtable.text3")), mx, my);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX);
        int k = guiLeft, l = guiTop;
        GlStateManager.enableBlend();
        drawTexturedModalRect(k, l, 0, 0, xSize, ySize);
        if (table.getStackInSlot(0).isEmpty() || table.rank < 0 || table.reset) {
            rank = 0; selected = -1;
            possible.clear(); applied.clear();
            aspects = new AspectList();
            table.reset = false;
            table.rank = 0;
        }
        if (rank > 0) for (int a = 0; a < possible.size(); a++)
            if (selected == possible.get(a).id) drawTexturedModalRect(k + 48 + a * 16, l + 104, 200, 0, 16, 16);

        if (rank > 0 && selected >= 0 && !table.getStackInSlot(0).isEmpty()) {
            int xp = rank * 8;
            if (table.size == 0 && xp <= mc.player.experienceLevel) drawTexturedModalRect(k + 48, l + 88, 8, 240, 96, 8);
            drawTexturedModalRect(k + 108, l + 59, 200, 16, 16, 16);
            int start = 0;
            if (table.size > 0 && table.aspects.size() > 0) {
                for (Aspect a : table.aspects.getAspectsSorted()) {
                    if (a == null || table.aspects.getAmount(a) == 0) continue;
                    int size = (int) (table.aspects.getAmount(a) / (float) table.size * 96.0F);
                    Color c = new Color(a.getColor());
                    GlStateManager.color(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, 0.9F);
                    drawTexturedModalRect(k + 48 + start, l + 88, 112 + start, 240, size, 8);
                    start += size;
                }
                GlStateManager.color(1, 1, 1, 1);
            }
            fontRenderer.drawStringWithShadow("" + xp, k + 125, l + 64, xp > mc.player.experienceLevel ? 16151160 : 10092429);
            AspectList al = table.size > 0 ? table.aspects : aspects;
            int q = 0;
            for (Aspect a : al.getAspectsSorted()) {
                if (a == null) continue;
                GlStateManager.pushMatrix();
                GlStateManager.translate(k + 49, l + 68 - al.size() * 2.5, 0.0);
                GlStateManager.scale(0.5, 0.5, 0.5);
                fontRenderer.drawStringWithShadow(a.getName(), 0, q * 10, a.getColor());
                fontRenderer.drawStringWithShadow(fmt.format(al.getAmount(a) / 100.0F), 48, q * 10, a.getColor());
                GlStateManager.popMatrix();
                q++;
            }
        }
        if (rank > 0) {
            GlStateManager.color(1, 1, 1, 1);
            for (int a = 0; a < possible.size(); a++) icon(possible.get(a), k + 48 + a * 16, l + 104);
        } else if (rank == 0 && !table.getStackInSlot(0).isEmpty()) {
            try { gather(); } catch (Exception ignored) {}
        }
        GlStateManager.color(1, 1, 1, 1);
        for (int a = 0; a < applied.size(); a++) icon(applied.get(a), k + 56 + a * 16, l + 32);
        GlStateManager.disableBlend();
    }

    private void icon(FocusUpgradeType u, int x, int y) {
        mc.getTextureManager().bindTexture(u.icon);
        GlStateManager.enableBlend();
        AspectRender.quad(x, y, 16, 16);
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws java.io.IOException {
        super.mouseClicked(mx, my, button);
        if (table.size == 0 && selected >= 0 && rank * 8 <= mc.player.experienceLevel && in(mx, my, 48, 88, 96, 8)) {
            mc.playerController.sendEnchantPacket(inventorySlots.windowId, selected);
            click();
        } else if (table.size == 0) {
            for (int a = 0; a < possible.size(); a++) {
                if (!in(mx, my, 48 + a * 16, 104, 16, 16)) continue;
                FocusUpgradeType u = possible.get(a);
                aspects = new AspectList();
                if (selected == u.id) selected = -1;
                else {
                    selected = u.id;
                    aspects = AspectMath.reduceToPrimals(TileFocalManipulator.upgradeCost(selected, rank));
                }
                click();
                return;
            }
        }
    }

    private void click() {
        net.minecraft.entity.Entity e = mc.getRenderViewEntity();
        com.electrifiedded.thaumcraft4.util.TC4Sounds.local(e.world, e.posX, e.posY, e.posZ, "cameraclack", 0.4F, 1.0F);
    }
}
