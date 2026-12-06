package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.client.tile.TileNodeRenderer;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.network.MsgPlayerCompleteToServer;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.function.Predicate;
import java.util.function.ToIntBiFunction;

/**
 * TC4 GuiResearchBrowser (Thaumonomicon map): category tabs (9 per side), draggable parallax map, parent/sibling
 * lines, node states (complete / unlockable pulse / locked dark / hidden / concealed / lost / virtual), warp aura,
 * tooltips with RP cost, purchase (type 0) and research-note request (type 1).
 */
@SideOnly(Side.CLIENT)
public class GuiResearchBrowser extends GuiScreen {
    public static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_research.png");
    public static final ResourceLocation PARTICLES = new ResourceLocation("thaumcraft4", "textures/misc/particles.png");
    public static final ResourceLocation UNKNOWN = new ResourceLocation("thaumcraft4", "textures/aspects/_unknown.png");

    /** opens a completed research's pages (stage 5.4 GuiResearchRecipe) */
    public interface RecipeOpener { void open(ResearchItem ri, double mapX, double mapY); }
    public static RecipeOpener openRecipe = (ri, x, y) -> { };
    /** TC4 ResearchManager.consumeInkFromPlayer(p,false) && has paper (stage 5.5) */
    public static Predicate<EntityPlayer> hasScribeStuff = p -> false;
    /** TC4 ResearchManager.getResearchSlot: inventory slot of a note for the key, -1 if none (stage 5.5) */
    public static ToIntBiFunction<EntityPlayer, String> researchSlot = (p, k) -> -1;

    private static int guiMapTop, guiMapLeft, guiMapBottom, guiMapRight;
    protected int paneWidth = 256, paneHeight = 230;
    protected int mouseX, mouseY;
    protected double prevMapX, prevMapY, guiMapX, guiMapY, targetX, targetY;
    private int isMouseButtonDown = 0;
    public static int lastX = -5, lastY = -6;
    private final LinkedList<ResearchItem> research = new LinkedList<>();
    public static final ArrayList<String> highlightedItem = new ArrayList<>();
    private static String selectedCategory = null;
    private ResearchItem currentHighlight = null;
    long popuptime = 0L;
    String popupmessage = "";
    public boolean hasScribestuff = false;

    public GuiResearchBrowser() {
        this(lastX * 24 - 141 / 2 - 12, lastY * 24 - 141 / 2);
    }

    public GuiResearchBrowser(double x, double y) {
        prevMapX = guiMapX = targetX = x;
        prevMapY = guiMapY = targetY = y;
        mc = Minecraft.getMinecraft();
        updateResearch();
    }

    private PlayerKnowledge know() { return KnowledgeCap.get(mc.player); }

    private static boolean visibleCategory(String cat, PlayerKnowledge k) {
        return !cat.equals("ELDRITCH") || k.isResearchComplete("ELDRITCHMINOR");
    }

    public void updateResearch() {
        if (mc == null) mc = Minecraft.getMinecraft();
        research.clear();
        if (ResearchCategories.researchCategories.isEmpty()) return;
        if (selectedCategory == null || ResearchCategories.getResearchList(selectedCategory) == null)
            selectedCategory = ResearchCategories.researchCategories.keySet().iterator().next();
        ResearchCategoryList rcl = ResearchCategories.getResearchList(selectedCategory);
        research.addAll(rcl.research.values());
        hasScribestuff = hasScribeStuff.test(mc.player);
        guiMapTop = rcl.minDisplayColumn * 24 - 85;
        guiMapLeft = rcl.minDisplayRow * 24 - 112;
        guiMapBottom = rcl.maxDisplayColumn * 24 - 112;
        guiMapRight = rcl.maxDisplayRow * 24 - 61;
    }

    @Override
    public void onGuiClosed() {
        lastX = (int) ((guiMapX + 141 / 2 + 12.0) / 24.0);
        lastY = (int) ((guiMapY + 141 / 2) / 24.0);
        super.onGuiClosed();
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == mc.gameSettings.keyBindInventory.getKeyCode()) {
            highlightedItem.clear();
            mc.displayGuiScreen(null);
            mc.setIngameFocus();
        } else {
            if (key == 1) highlightedItem.clear();
            super.keyTyped(c, key);
        }
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        int left = (width - paneWidth) / 2, top = (height - paneHeight) / 2;
        if (Mouse.isButtonDown(0)) {
            int x0 = left + 8, y0 = top + 17;
            if ((isMouseButtonDown == 0 || isMouseButtonDown == 1) && mx >= x0 && mx < x0 + 224 && my >= y0 && my < y0 + 196) {
                if (isMouseButtonDown == 0) isMouseButtonDown = 1;
                else {
                    guiMapX -= mx - mouseX;
                    guiMapY -= my - mouseY;
                    targetX = prevMapX = guiMapX;
                    targetY = prevMapY = guiMapY;
                }
                mouseX = mx;
                mouseY = my;
            }
            if (targetX < guiMapTop) targetX = guiMapTop;
            if (targetY < guiMapLeft) targetY = guiMapLeft;
            if (targetX >= guiMapBottom) targetX = guiMapBottom - 1;
            if (targetY >= guiMapRight) targetY = guiMapRight - 1;
        } else isMouseButtonDown = 0;

        drawDefaultBackground();
        if (selectedCategory != null) genResearchBackground(mx, my, pt);
        if (popuptime > System.currentTimeMillis()) {
            int xq = left + 128, yq = top + 128;
            int h = fontRenderer.getWordWrappedHeight(popupmessage, 150) / 2;
            drawGradientRect(xq - 78, yq - h - 3, xq + 78, yq + h + 3, 0xC0000000, 0xC0000000);
            fontRenderer.drawSplitString(popupmessage, xq - 75, yq - h, 150, 0xFF9090FF);
        }
        int count = 0;
        boolean swop = false;
        PlayerKnowledge k = know();
        for (String cat : ResearchCategories.researchCategories.keySet()) {
            if (!visibleCategory(cat, k)) continue;
            if (count == 9) { count = 0; swop = true; }
            int px = mx - (left - 24 + (swop ? 280 : 0)), py = my - (top + count * 24);
            if (px >= 0 && px < 24 && py >= 0 && py < 24)
                fontRenderer.drawStringWithShadow(ResearchCategories.getCategoryName(cat), mx, my - 8, 0xFFFFFF);
            count++;
        }
    }

    @Override
    public void updateScreen() {
        prevMapX = guiMapX;
        prevMapY = guiMapY;
        double dx = targetX - guiMapX, dy = targetY - guiMapY;
        if (dx * dx + dy * dy < 4.0) { guiMapX += dx; guiMapY += dy; }
        else { guiMapX += dx * 0.85; guiMapY += dy * 0.85; }
    }

    protected void genResearchBackground(int mx, int my, float pt) {
        long t = System.nanoTime() / 50000000L;
        int mapX = MathHelper.floor(prevMapX + (guiMapX - prevMapX) * pt);
        int mapY = MathHelper.floor(prevMapY + (guiMapY - prevMapY) * pt);
        if (mapX < guiMapTop) mapX = guiMapTop;
        if (mapY < guiMapLeft) mapY = guiMapLeft;
        if (mapX >= guiMapBottom) mapX = guiMapBottom - 1;
        if (mapY >= guiMapRight) mapY = guiMapRight - 1;
        int left = (width - paneWidth) / 2, top = (height - paneHeight) / 2;
        int x0 = left + 16, y0 = top + 17;
        PlayerKnowledge k = know();
        zLevel = 0.0F;

        // parallax background (TC4 draws it at double scale from a 512-wide sheet)
        GlStateManager.depthFunc(GL11.GL_GEQUAL);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, -200);
        GlStateManager.enableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.pushMatrix();
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        int vx = (int) ((float) (mapX - guiMapTop) / Math.max(1, Math.abs(guiMapTop - guiMapBottom)) * 288.0F);
        int vy = (int) ((float) (mapY - guiMapLeft) / Math.max(1, Math.abs(guiMapLeft - guiMapRight)) * 316.0F);
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(ResearchCategories.getResearchList(selectedCategory).background);
        drawTexturedModalRect(x0 / 2, y0 / 2, vx / 2, vy / 2, 112, 98);
        GlStateManager.popMatrix();
        GlStateManager.enableDepth();
        GlStateManager.depthFunc(GL11.GL_LEQUAL);

        // connection lines
        for (ResearchItem ri : research) {
            if (ri.parents != null) for (String pk : ri.parents) {
                ResearchItem parent = ResearchCategories.getResearch(pk);
                if (parent == null || !parent.category.equals(selectedCategory) || parent.isVirtual()) continue;
                lineFor(ri, parent, mapX, mapY, x0, y0, pt, k, false);
            }
            if (ri.siblings != null) for (String sk : ri.siblings) {
                ResearchItem sib = ResearchCategories.getResearch(sk);
                if (sib == null || !sib.category.equals(selectedCategory) || sib.isVirtual()) continue;
                if (sib.parents != null && Arrays.asList(sib.parents).contains(ri.key)) continue;
                lineFor(ri, sib, mapX, mapY, x0, y0, pt, k, true);
            }
        }

        // nodes
        currentHighlight = null;
        for (ResearchItem ri : research) {
            int rx = ri.displayColumn * 24 - mapX, ry = ri.displayRow * 24 - mapY;
            if (ri.isVirtual() || rx < -24 || ry < -24 || rx > 224 || ry > 196) continue;
            int x = x0 + rx, y = y0 + ry;
            boolean complete = k.isResearchComplete(ri.key);
            boolean unlock = canUnlockResearch(ri, k);
            if (!complete && !k.isResearchComplete("@" + ri.key)
                    && (ri.isLost() || ri.isHidden() || ri.isConcealed() && !unlock)) continue;
            if (ThaumcraftApi.getWarp(ri.key) > 0) drawForbidden(x + 11, y + 11);
            float c = complete ? 1.0F : unlock ? (float) Math.sin(Minecraft.getSystemTime() % 600L / 600.0 * Math.PI * 2.0) * 0.25F + 0.75F : 0.3F;
            GlStateManager.color(c, c, c, 1.0F);
            mc.getTextureManager().bindTexture(TEX);
            GlStateManager.enableCull();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            boolean primaryLook = TC4Config.researchDifficulty != -1 && (TC4Config.researchDifficulty != 0 || !ri.isSecondary());
            if (ri.isRound()) drawTexturedModalRect(x - 2, y - 2, 54, 230, 26, 26);
            else if (ri.isHidden()) drawTexturedModalRect(x - 2, y - 2, primaryLook ? 86 : 230, 230, 26, 26);
            else drawTexturedModalRect(x - 2, y - 2, primaryLook ? 0 : 110, 230, 26, 26);
            if (ri.isSpecial()) drawTexturedModalRect(x - 2, y - 2, 26, 230, 26, 26);
            GlStateManager.disableBlend();
            if (highlightedItem.contains(ri.key)) {
                GlStateManager.enableBlend();
                GlStateManager.color(1, 1, 1, 1);
                mc.getTextureManager().bindTexture(PARTICLES);
                drawTexturedQuad(x - 5, y - 5, (int) (t % 16L) * 16, 80, 16, 16, 0);
                GlStateManager.disableBlend();
            }
            GlStateManager.color(1, 1, 1, 1);
            boolean hasItem = ri.icon_item != null && !ri.icon_item.isEmpty();
            if (hasItem) {
                RenderHelper.enableGUIStandardItemLighting();
                GlStateManager.enableRescaleNormal();
                GlStateManager.enableDepth();
                mc.getRenderItem().renderItemAndEffectIntoGUI(cycleItemStack(ri.icon_item), x + 3, y + 3);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.disableLighting();
            } else if (ri.icon_resource != null) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                mc.getTextureManager().bindTexture(ri.icon_resource);
                if (!unlock) GlStateManager.color(0.2F, 0.2F, 0.2F, 1.0F);
                drawFullQuad(x + 3, y + 3, zLevel);
                GlStateManager.color(1, 1, 1, 1);
            }
            if (!unlock && hasItem) {
                // TC4 rendered locked item icons at 0.1 brightness; 1.12 items ignore glColor -> dark overlay
                GlStateManager.pushMatrix();
                GlStateManager.translate(0, 0, 200);
                GlStateManager.disableDepth();
                drawRect(x + 3, y + 3, x + 19, y + 19, 0xD0000000);
                GlStateManager.enableDepth();
                GlStateManager.popMatrix();
            }
            if (mx >= x0 && my >= y0 && mx < x0 + 224 && my < y0 + 196 && mx >= x && mx <= x + 22 && my >= y && my <= y + 22)
                currentHighlight = ri;
            GlStateManager.color(1, 1, 1, 1);
        }

        // category tabs
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        int count = 0;
        boolean swop = false;
        for (String cat : ResearchCategories.researchCategories.keySet()) {
            if (!visibleCategory(cat, k)) continue;
            ResearchCategoryList rcl = ResearchCategories.getResearchList(cat);
            if (count == 9) { count = 0; swop = true; }
            int s0 = swop ? 264 : 0, s1 = 0, s2 = swop ? 14 : 0;
            boolean sel = selectedCategory.equals(cat);
            if (!sel) { s1 = 24; s2 = swop ? 6 : 8; }
            mc.getTextureManager().bindTexture(TEX);
            GlStateManager.color(1, 1, 1, 1);
            if (swop) drawTexturedModalRectReversed(left + s0 - 8, top + count * 24, 176 + s1, 232, 24, 24);
            else drawTexturedModalRect(left - 24 + s0, top + count * 24, 152 + s1, 232, 24, 24);
            if (highlightedItem.contains(cat)) {
                mc.getTextureManager().bindTexture(PARTICLES);
                drawTexturedQuad(left - 27 + s2 + s0, top - 4 + count * 24, (int) (16L * (t % 16L)), 80, 16, 16, -90);
            }
            if (rcl.icon != null) {
                mc.getTextureManager().bindTexture(rcl.icon);
                GlStateManager.color(1, 1, 1, 1);
                drawFullQuad(left - 19 + s2 + s0, top + 4 + count * 24, -80);
            }
            if (!sel) {
                mc.getTextureManager().bindTexture(TEX);
                if (swop) drawTexturedModalRectReversed(left + s0 - 8, top + count * 24, 224, 232, 24, 24);
                else drawTexturedModalRect(left - 24 + s0, top + count * 24, 200, 232, 24, 24);
            }
            count++;
        }

        // frame
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.color(1, 1, 1, 1);
        drawTexturedModalRect(left, top, 0, 0, paneWidth, paneHeight);
        GlStateManager.popMatrix();
        zLevel = 0.0F;
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.disableDepth();
        GlStateManager.enableTexture2D();
        super.drawScreen(mx, my, pt);
        if (currentHighlight != null) drawTooltip(mx, my, k);
        GlStateManager.enableDepth();
        RenderHelper.disableStandardItemLighting();
    }

    private void lineFor(ResearchItem ri, ResearchItem other, int mapX, int mapY, int x0, int y0, float pt, PlayerKnowledge k, boolean sibling) {
        int x1 = ri.displayColumn * 24 - mapX + 11 + x0, y1 = ri.displayRow * 24 - mapY + 11 + y0;
        int x2 = other.displayColumn * 24 - mapX + 11 + x0, y2 = other.displayRow * 24 - mapY + 11 + y0;
        boolean c1 = k.isResearchComplete(ri.key), c2 = k.isResearchComplete(other.key);
        if (c1) {
            drawLine(x1, y1, x2, y2, 0.1F, 0.1F, sibling ? 0.2F : 0.1F, pt, false);
        } else if (!ri.isLost() && (!ri.isHidden() || k.isResearchComplete("@" + ri.key)) && (!ri.isConcealed() || canUnlockResearch(ri, k))) {
            if (c2) drawLine(x1, y1, x2, y2, 0.0F, 1.0F, 0.0F, pt, true);
            else if ((!other.isHidden() || k.isResearchComplete("@" + other.key)) && (!other.isConcealed() || canUnlockResearch(other, k)))
                drawLine(x1, y1, x2, y2, 0.0F, 0.0F, 1.0F, pt, true);
        }
    }

    private void drawTooltip(int mx, int my, PlayerKnowledge k) {
        ResearchItem h = currentHighlight;
        String name = h.getName();
        int x = mx + 6, y = my - 4;
        int extra = 0;
        boolean complete = k.isResearchComplete(h.key);
        boolean unlock = canUnlockResearch(h, k);
        FontRenderer fr = !complete && !unlock ? mc.standardGalacticFontRenderer : fontRenderer;
        if (!unlock) {
            String miss = I18n.format("tc.researchmissing");
            int w = (int) Math.max((float) fr.getStringWidth(name), fr.getStringWidth(miss) / 1.5F);
            int hh = fr.getWordWrappedHeight(miss, w * 2);
            drawGradientRect(x - 3, y - 3, x + w + 3, y + hh + 10, 0xC0000000, 0xC0000000);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y + 12, 0);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            fontRenderer.drawSplitString(miss, 0, 0, w * 2, 0xFF6F4F50);
            GlStateManager.popMatrix();
        } else {
            boolean secondary = !complete && h.tags != null && h.tags.size() > 0
                    && (TC4Config.researchDifficulty == -1 || TC4Config.researchDifficulty == 0 && h.isSecondary());
            boolean primary = !secondary && !complete;
            int w = (int) Math.max((float) fr.getStringWidth(name), fr.getStringWidth(h.getText()) / 1.9F);
            int nameH = fr.getWordWrappedHeight(name, w) + 5;
            if (primary) { extra += 9; w = (int) Math.max(w, fr.getStringWidth(I18n.format("tc.research.shortprim")) / 1.9F); }
            if (secondary) { extra += 29; w = (int) Math.max(w, fr.getStringWidth(I18n.format("tc.research.short")) / 1.9F); }
            int warp = Math.min(5, ThaumcraftApi.getWarp(h.key));
            String wte = I18n.format("tc.forbidden").replaceAll("%n", I18n.format("tc.forbidden.level." + warp));
            if (warp > 0) { extra += 9; w = (int) Math.max(w, fr.getStringWidth(wte) / 1.9F); }
            drawGradientRect(x - 3, y - 3, x + w + 3, y + nameH + 6 + extra, 0xC0000000, 0xC0000000);
            small(h.getText(), x, y + nameH - 1, 0xFF90A0FF);
            if (warp > 0) { small(wte, x, y + nameH + 8, 0xFFFFFF); nameH += 9; }
            if (primary) {
                String s;
                int col;
                if (researchSlot.applyAsInt(mc.player, h.key) >= 0) { s = I18n.format("tc.research.hasnote"); col = 0xFFA500; }
                else if (hasScribestuff) { s = I18n.format("tc.research.getprim"); col = 0x87CEEB; }
                else { s = I18n.format("tc.research.shortprim"); col = 0xDC143C; }
                small(s, x, y + nameH + 8, col);
            } else if (secondary) {
                boolean enough = true;
                int cc = 0;
                for (Aspect a : h.tags.getAspectsSortedAmount()) {
                    if (k.hasDiscoveredAspect(a)) {
                        if (k.getAspectPool(a) < h.tags.getAmount(a)) enough = false;
                        AspectRender.drawTag(x + cc * 16, y + nameH + 8, a, h.tags.getAmount(a), true);
                    } else {
                        enough = false;
                        GlStateManager.enableBlend();
                        mc.getTextureManager().bindTexture(UNKNOWN);
                        GlStateManager.color(0.5F, 0.5F, 0.5F, 0.5F);
                        AspectRender.quad(x + cc * 16, y + nameH + 8, 16, 16);
                        GlStateManager.color(1, 1, 1, 1);
                    }
                    cc++;
                }
                small(enough ? I18n.format("tc.research.purchase") : I18n.format("tc.research.short"), x, y + nameH + 27, enough ? 0x87CEEB : 0xDC143C);
            }
        }
        fr.drawStringWithShadow(name, x, y, unlock ? (h.isSpecial() ? 0xFFFFFF80 : 0xFFFFFFFF) : (h.isSpecial() ? 0xFF808040 : 0xFF808080));
    }

    private void small(String s, int x, int y, int col) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        fontRenderer.drawStringWithShadow(s, 0, 0, col);
        GlStateManager.popMatrix();
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        popuptime = System.currentTimeMillis() - 1L;
        PlayerKnowledge k = know();
        if (currentHighlight != null && !k.isResearchComplete(currentHighlight.key) && canUnlockResearch(currentHighlight, k)) {
            updateResearch();
            ResearchItem h = currentHighlight;
            boolean secondary = h.tags != null && h.tags.size() > 0
                    && (TC4Config.researchDifficulty == -1 || TC4Config.researchDifficulty == 0 && h.isSecondary());
            if (secondary) {
                boolean enough = true;
                for (Aspect a : h.tags.getAspects()) if (k.getAspectPool(a) < h.tags.getAmount(a)) { enough = false; break; }
                if (enough) TC4Network.CHANNEL.sendToServer(new MsgPlayerCompleteToServer(h.key, (byte) 0));
            } else if (hasScribestuff && researchSlot.applyAsInt(mc.player, h.key) == -1) {
                TC4Network.CHANNEL.sendToServer(new MsgPlayerCompleteToServer(h.key, (byte) 1));
                popuptime = System.currentTimeMillis() + 3000L;
                popupmessage = I18n.format("tc.research.popup", h.getName());
            }
        } else if (currentHighlight != null && k.isResearchComplete(currentHighlight.key)) {
            openRecipe.open(currentHighlight, guiMapX, guiMapY);
        } else {
            int left = (width - paneWidth) / 2, top = (height - paneHeight) / 2;
            int count = 0;
            boolean swop = false;
            for (String cat : ResearchCategories.researchCategories.keySet()) {
                if (!visibleCategory(cat, k)) continue;
                if (count == 9) { count = 0; swop = true; }
                int px = mx - (left - 24 + (swop ? 280 : 0)), py = my - (top + count * 24);
                if (px >= 0 && px < 24 && py >= 0 && py < 24) {
                    selectedCategory = cat;
                    updateResearch();
                    playButtonClick();
                    break;
                }
                count++;
            }
        }
        super.mouseClicked(mx, my, button);
    }

    /** test/automation: select a category by key before opening */
    public static void selectCategory(String cat) { selectedCategory = cat; }

    private static boolean canUnlockResearch(ResearchItem res, PlayerKnowledge k) {
        for (String[] arr : new String[][]{res.parents, res.parentsHidden})
            if (arr != null) for (String pt : arr) {
                ResearchItem parent = ResearchCategories.getResearch(pt);
                if (parent != null && !k.isResearchComplete(parent.key)) return false;
            }
        return true;
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }

    private void playButtonClick() {
        SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "cameraclack"));
        if (s != null) mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(s, 1.0F));
    }

    /** TC4 InventoryUtils.cycleItemStack: wildcard-meta icons cycle through the sub-items once per second. */
    public static ItemStack cycleIcon(ItemStack in) { return cycleItemStack(in); }

    static ItemStack cycleItemStack(ItemStack in) {
        if (in.getMetadata() != Short.MAX_VALUE) return in;
        NonNullList<ItemStack> subs = NonNullList.create();
        in.getItem().getSubItems(net.minecraft.creativetab.CreativeTabs.SEARCH, subs);
        if (subs.isEmpty()) { ItemStack c = in.copy(); c.setItemDamage(0); return c; }
        return subs.get((int) (System.currentTimeMillis() / 1000L % subs.size()));
    }

    public void drawTexturedModalRectReversed(int x, int y, int u, int v, int w, int h) {
        float f = 0.00390625F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(x, y + h, zLevel).tex(u * f, (v + h) * f).endVertex();
        b.pos(x + w, y + h, zLevel).tex((u - w) * f, (v + h) * f).endVertex();
        b.pos(x + w, y, zLevel).tex((u - w) * f, v * f).endVertex();
        b.pos(x, y, zLevel).tex(u * f, v * f).endVertex();
        t.draw();
    }

    /** TC4 UtilsFX.drawTexturedQuad on a 256 sheet */
    static void drawTexturedQuad(int x, int y, int u, int v, int w, int h, double z) {
        float f = 0.00390625F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(x, y + h, z).tex(u * f, (v + h) * f).endVertex();
        b.pos(x + w, y + h, z).tex((u + w) * f, (v + h) * f).endVertex();
        b.pos(x + w, y, z).tex((u + w) * f, v * f).endVertex();
        b.pos(x, y, z).tex(u * f, v * f).endVertex();
        t.draw();
    }

    /** TC4 UtilsFX.drawTexturedQuadFull: whole texture, 16x16 */
    static void drawFullQuad(int x, int y, double z) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(x, y + 16, z).tex(0, 1).endVertex();
        b.pos(x + 16, y + 16, z).tex(1, 1).endVertex();
        b.pos(x + 16, y, z).tex(1, 0).endVertex();
        b.pos(x, y, z).tex(0, 0).endVertex();
        t.draw();
    }

    private void drawLine(int x, int y, int x2, int y2, float r, float g, float b, float te, boolean wiggle) {
        float count = mc.player.ticksExisted + te;
        GlStateManager.pushMatrix();
        GlStateManager.alphaFunc(516, 0.003921569F);
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        double d3 = x - x2, d4 = y - y2;
        float dist = MathHelper.sqrt(d3 * d3 + d4 * d4);
        int inc = Math.max(1, (int) (dist / 2.0F));
        float dx = (float) (d3 / inc), dy = (float) (d4 / inc);
        if (Math.abs(d3) > Math.abs(d4)) dx *= 2.0F; else dy *= 2.0F;
        GlStateManager.glLineWidth(3.0F);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();
        buf.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (int a = 0; a <= inc; a++) {
            float r2 = r, g2 = g, b2 = b, mxo = 0, myo = 0, op = 0.6F;
            if (wiggle) {
                float phase = (float) a / inc;
                mxo = MathHelper.sin((count + a) / 7.0F) * 5.0F * (1.0F - phase);
                myo = MathHelper.sin((count + a) / 5.0F) * 5.0F * (1.0F - phase);
                r2 = r * (1.0F - phase); g2 = g * (1.0F - phase); b2 = b * (1.0F - phase);
                op *= phase;
            }
            buf.pos(x - dx * a + mxo, y - dy * a + myo, 0).color(r2, g2, b2, op).endVertex();
            if (Math.abs(d3) > Math.abs(d4)) dx *= 1.0F - 1.0F / (inc * 3.0F / 2.0F);
            else dy *= 1.0F - 1.0F / (inc * 3.0F / 2.0F);
        }
        t.draw();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.popMatrix();
    }

    /** warp aura behind forbidden research: TC4 node sheet strip 5, animated */
    private void drawForbidden(double x, double y) {
        int frames = 32, frame = frames - 1 - mc.player.ticksExisted % frames, strip = 5;
        float scale = 80.0F;
        int color = 4456533;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        mc.getTextureManager().bindTexture(TileNodeRenderer.NODETEX);
        GlStateManager.translate(x, y, 0);
        float f2 = (float) frame / frames, f3 = (frame + 1.0F) / frames, f4 = (float) strip / frames, f5 = (strip + 1.0F) / frames;
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255, a = (int) (0.66F * 255);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder buf = t.getBuffer();
        buf.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        buf.pos(-0.5 * scale, 0.5 * scale, 0).tex(f2, f5).color(r, g, b, a).endVertex();
        buf.pos(0.5 * scale, 0.5 * scale, 0).tex(f3, f5).color(r, g, b, a).endVertex();
        buf.pos(0.5 * scale, -0.5 * scale, 0).tex(f3, f4).color(r, g, b, a).endVertex();
        buf.pos(-0.5 * scale, -0.5 * scale, 0).tex(f2, f4).color(r, g, b, a).endVertex();
        t.draw();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
