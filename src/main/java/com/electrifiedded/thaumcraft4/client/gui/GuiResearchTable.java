package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.container.ContainerResearchTable;
import com.electrifiedded.thaumcraft4.network.MsgResearchTable;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import com.electrifiedded.thaumcraft4.research.HexUtils;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import com.electrifiedded.thaumcraft4.research.ResearchNoteData;
import com.electrifiedded.thaumcraft4.research.ResearchNotes;
import com.electrifiedded.thaumcraft4.tiles.TileResearchTable;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * TC4 GuiResearchTable: aspect palette (5x5, paged), two combine slots, hex-grid notes on parchment with drag &amp; drop
 * placement, click-to-erase, connection lines, fading runes, shift-click split (RESEARCHER2) and copying (RESEARCHDUPE).
 */
public class GuiResearchTable extends GuiContainer {
    private static final ResourceLocation BG = tex("textures/gui/guiresearchtable2.png");
    private static final ResourceLocation HEX1 = tex("textures/gui/hex1.png");
    private static final ResourceLocation HEX2 = tex("textures/gui/hex2.png");
    private static final ResourceLocation PARCHMENT = tex("textures/misc/parchment3.png");
    private static final ResourceLocation SCRIPT = tex("textures/misc/script.png");
    private static final ResourceLocation BACK = tex("textures/aspects/_back.png");
    private static final ResourceLocation UNKNOWN = tex("textures/aspects/_unknown.png");
    private static final int HEX = 9;

    private static ResourceLocation tex(String p) { return new ResourceLocation("thaumcraft4", p); }

    private final boolean researcher1, researcher2, researchDupe;
    private long butcount1 = 0L, butcount2 = 0L;
    private int page = 0, lastPage = 0, isMouseButtonDown = 0;
    private final TileResearchTable tileEntity;
    private final EntityPlayer player;
    public Aspect select1 = null, select2 = null;
    private final HashMap<String, Rune> runes = new HashMap<>();
    private Aspect draggedAspect;
    public ResearchNoteData note = null;
    private long lastRuneCheck = 0L;
    private final HashMap<String, HexUtils.Hex[]> lines = new HashMap<>();
    private final List<String> checked = new ArrayList<>(), highlight = new ArrayList<>();

    public GuiResearchTable(EntityPlayer player, TileResearchTable te) {
        super(new ContainerResearchTable(player.inventory, te));
        this.tileEntity = te;
        this.player = player;
        this.xSize = 255;
        this.ySize = 255;
        PlayerKnowledge k = KnowledgeCap.get(player);
        researcher1 = k.isResearchComplete("RESEARCHER1");
        researcher2 = k.isResearchComplete("RESEARCHER2");
        researchDupe = k.isResearchComplete("RESEARCHDUPE");
    }

    private PlayerKnowledge k() { return KnowledgeCap.get(player); }

    private AspectList discovered() { return k().getAspectsDiscovered(); }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        com.electrifiedded.thaumcraft4.client.lib.NotifyHud.render(mc, width, height);
        int gx = guiLeft, gy = guiTop;
        if (note != null && researchDupe && note.isComplete()) {
            int dx = mx - (gx + 37), dy = my - (gy + 5);
            if (dx >= 0 && dy >= 0 && dx < 24 && dy < 24) {
                ResearchItem rr = ResearchCategories.getResearch(note.key);
                if (rr != null && rr.tags != null) {
                    GlStateManager.color(1, 1, 1, 1);
                    GlStateManager.enableBlend();
                    mc.getTextureManager().bindTexture(BG);
                    drawTexturedModalRect(gx + 100, gy + 21, 184, 224, 48, 16);
                    AspectList al = rr.tags.copy();
                    for (Aspect a : al.getAspects()) al.add(a, note.copies);
                    int count = 0;
                    for (Aspect a : al.getAspectsSorted()) {
                        AspectRender.drawTag(gx + 100 + 48 + count * 16, gy + 21, a, al.getAmount(a), 0, zLevel, 771, 1.0F, false);
                        count++;
                    }
                    fontRenderer.drawStringWithShadow(I18n.format("tc.research.copy"), gx + 100, gy + 12, -1);
                }
            }
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.color(1, 1, 1, 1);
        if (Mouse.isButtonDown(0)) {
            int sx = gx + 10, sy = gy + 40;
            if (isMouseButtonDown == 0 && mx >= sx && mx < sx + 80 && my >= sy && my < sy + 80) {
                Aspect a = getClickedAspect(mx, my, gx, gy, false);
                if (a != null) {
                    playButtonAspect();
                    isMouseButtonDown = 1;
                    draggedAspect = a;
                }
            } else if (isMouseButtonDown == 1 && draggedAspect != null) {
                GlStateManager.enableBlend();
                drawOrb(mx - 8, my - 8, draggedAspect.getColor());
                GlStateManager.disableBlend();
            }
        } else {
            if (isMouseButtonDown == 1 && draggedAspect != null) {
                if (note != null) {
                    HexUtils.Hex hp = new HexUtils.Pixel(mx - (gx + 169), my - (gy + 83)).toHex(HEX);
                    ResearchNoteData.HexEntry he = note.hexEntries.get(hp.toString());
                    if (he != null && he.type == 0 && !note.isComplete()) {
                        playButtonCombine();
                        playButtonWrite();
                        TC4Network.CHANNEL.sendToServer(MsgResearchTable.place(tileEntity.getPos(), hp.q, hp.r, draggedAspect));
                        draggedAspect = null;
                    }
                }
                if (draggedAspect != null) {
                    boolean skip = false;
                    int dx = mx - (gx + 20), dy = my - (gy + 146);
                    if (dx >= -16 && dy >= -16 && dx < 16 && dy < 16) {
                        playButtonAspect();
                        select1 = draggedAspect;
                        skip = true;
                    }
                    dx = mx - (gx + 79);
                    if (!skip && dx >= -16 && dy >= -16 && dx < 16 && dy < 16) {
                        playButtonAspect();
                        select2 = draggedAspect;
                        skip = true;
                    }
                    if (!skip && getClickedAspect(mx, my, gx, gy, false) == draggedAspect) {
                        if (select1 == null) select1 = draggedAspect;
                        else if (select2 == null) select2 = draggedAspect;
                    }
                }
            }
            isMouseButtonDown = 0;
            draggedAspect = null;
        }
        drawAspectText(gx + 10, gy + 40, mx, my);
        ItemStack tools = tileEntity.getStackInSlot(0);
        if (note != null && (tools.isEmpty() || tools.getItemDamage() >= tools.getMaxDamage())) {
            List<String> l = Arrays.asList(I18n.format("tile.researchtable.noink.0"), "§b" + I18n.format("tile.researchtable.noink.1"));
            int sx = Math.max(fontRenderer.getStringWidth(l.get(0)), fontRenderer.getStringWidth(l.get(1))) / 2;
            drawHoveringText(l, gx + 157 - sx, gy + 84);
        }
        renderHoveredToolTip(mx, my);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        int x = guiLeft, y = guiTop;
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        mc.getTextureManager().bindTexture(BG);
        drawTexturedModalRect(x, y, 0, 0, 255, 167);
        drawTexturedModalRect(x + 40, y + 167, 0, 166, 184, 88);
        if (page < lastPage) drawTexturedModalRect(x + 51, y + 121, 208, 208, 24, 8);
        if (page > 0) drawTexturedModalRect(x + 27, y + 121, 184, 208, 24, 8);
        if (select1 != null && select2 != null) {
            drawTexturedModalRect(x + 35, y + 139, 184, 184, 32, 16);
            if (butcount2 < System.nanoTime()) drawOrb(x + 43, y + 139);
            else {
                mc.getTextureManager().bindTexture(BG);
                drawTexturedModalRect(x + 35, y + 139, 184, 168, 32, 16);
            }
        }
        if (researchDupe && note != null && note.isComplete()) {
            mc.getTextureManager().bindTexture(BG);
            drawTexturedModalRect(x + 37, y + 5, 232, 200, 24, 24);
        }
        drawAspects(x + 10, y + 40);
        GlStateManager.color(1, 1, 1, 1);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        drawSheet(x, y, mx, my);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    private void drawAspects(int x, int y) {
        AspectList aspects = discovered();
        int count = aspects.size();
        lastPage = Math.max(0, (count - 20) / 5);
        count = 0;
        int drawn = 0;
        for (Aspect a : aspects.getAspectsSorted()) {
            if (++count - 1 >= page * 5 && drawn < 25) {
                boolean faded = aspects.getAmount(a) <= 0 && tileEntity.bonusAspects.getAmount(a) <= 0;
                AspectRender.drawTag(x + drawn / 5 * 16, y + drawn % 5 * 16, a, aspects.getAmount(a), tileEntity.bonusAspects.getAmount(a), zLevel, 771, faded ? 0.33F : 1.0F, false);
                drawn++;
            }
        }
        if (select1 != null && k().getAspectPool(select1) <= 0 && tileEntity.bonusAspects.getAmount(select1) <= 0) select1 = null;
        if (select2 != null && k().getAspectPool(select2) <= 0 && tileEntity.bonusAspects.getAmount(select2) <= 0) select2 = null;
        if (select1 != null) AspectRender.drawTag(x + 3, y + 99, select1, 0, 0, zLevel, 771, 1.0F, false);
        if (select2 != null) AspectRender.drawTag(x + 61, y + 99, select2, 0, 0, zLevel, 771, 1.0F, false);
    }

    private void tooltip(Aspect a, int mx, int my) {
        drawHoveringText(Arrays.asList(a.getName(), "§b" + a.getLocalizedDescription()), mx, my - 8);
    }

    private void drawAspectText(int x, int y, int mx, int my) {
        AspectList aspects = discovered();
        int count = 0, drawn = 0;
        for (Aspect a : aspects.getAspectsSorted()) {
            if (++count - 1 >= page * 5 && drawn < 25) {
                int dx = mx - (x + drawn / 5 * 16), dy = my - (y + drawn % 5 * 16);
                if (dx >= 0 && dy >= 0 && dx < 16 && dy < 16) {
                    tooltip(a, mx, my);
                    if (researcher1 && !a.isPrimal()) {
                        GlStateManager.pushMatrix();
                        GlStateManager.translate(0, 0, 400);
                        GlStateManager.enableBlend();
                        GlStateManager.blendFunc(770, 771);
                        mc.getTextureManager().bindTexture(BACK);
                        GlStateManager.color(1, 1, 1, 1);
                        AspectRender.quad(mx + 6, my + 6, 20, 20);
                        AspectRender.quad(mx + 24, my + 6, 20, 20);
                        AspectRender.drawTag(mx + 26, my + 8, a.getComponents()[1], 0, 0, 0, 771, 1.0F, false);
                        AspectRender.drawTag(mx + 8, my + 8, a.getComponents()[0], 0, 0, 0, 771, 1.0F, false);
                        GlStateManager.popMatrix();
                    }
                    return;
                }
                drawn++;
            }
        }
        if (select1 != null && mx - (x + 3) >= 0 && my - (y + 99) >= 0 && mx - (x + 3) < 16 && my - (y + 99) < 16) { tooltip(select1, mx, my); return; }
        if (select2 != null && mx - (x + 61) >= 0 && my - (y + 99) >= 0 && mx - (x + 61) < 16 && my - (y + 99) < 16) tooltip(select2, mx, my);
    }

    private void texQuad(double cx, double cy, double half, float r, float g, float b, float a) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        bb.pos(cx - half, cy + half, zLevel).tex(0, 1).color(r, g, b, a).endVertex();
        bb.pos(cx + half, cy + half, zLevel).tex(1, 1).color(r, g, b, a).endVertex();
        bb.pos(cx + half, cy - half, zLevel).tex(1, 0).color(r, g, b, a).endVertex();
        bb.pos(cx - half, cy - half, zLevel).tex(0, 0).color(r, g, b, a).endVertex();
        t.draw();
    }

    private void drawHex(HexUtils.Hex hex, int x, int y) {
        GlStateManager.alphaFunc(516, 0.003921569F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        mc.getTextureManager().bindTexture(HEX1);
        HexUtils.Pixel pix = hex.toPixel(HEX);
        texQuad(x + pix.x, y + pix.y, 8, 1, 1, 1, 0.25F);
        GlStateManager.alphaFunc(516, 0.1F);
    }

    private void drawHexHighlight(HexUtils.Hex hex, int x, int y) {
        GlStateManager.alphaFunc(516, 0.003921569F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        mc.getTextureManager().bindTexture(HEX2);
        HexUtils.Pixel pix = hex.toPixel(HEX);
        texQuad(x + pix.x, y + pix.y, 8, 1, 1, 1, 1);
        GlStateManager.blendFunc(770, 771);
        GlStateManager.alphaFunc(516, 0.1F);
    }

    private void drawLine(double x, double y, double x2, double y2) {
        int count = mc.player.ticksExisted;
        float alpha = 0.3F + MathHelper.sin((float) (count + x)) * 0.3F + 0.3F;
        GlStateManager.pushMatrix();
        GlStateManager.glLineWidth(3.0F);
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(3, DefaultVertexFormats.POSITION_COLOR);
        bb.pos(x, y, 0).color(0.0F, 0.6F, 0.8F, alpha).endVertex();
        bb.pos(x2, y2, 0).color(0.0F, 0.6F, 0.8F, alpha).endVertex();
        t.draw();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawSheet(int x, int y, int mx, int my) {
        note = ResearchNotes.getData(tileEntity.getStackInSlot(1));
        if (note == null || note.key == null || note.key.isEmpty()) {
            runes.clear();
            return;
        }
        PlayerKnowledge k = k();
        mc.getTextureManager().bindTexture(PARCHMENT);
        GlStateManager.color(1, 1, 1, 1);
        drawModalRectWithCustomSizedTexture(x + 94, y + 8, 0, 0, 150, 150, 256, 256);
        long time = System.currentTimeMillis();
        if (lastRuneCheck < time) {
            lastRuneCheck = time + 250L;
            HexUtils.Hex hp = new HexUtils.Pixel(mc.world.rand.nextInt(120) - 60, mc.world.rand.nextInt(120) - 60).toHex(HEX);
            if (!runes.containsKey(hp.toString()) && !note.hexes.containsKey(hp.toString()))
                runes.put(hp.toString(), new Rune(hp.q, hp.r, time, lastRuneCheck + 15000L + mc.world.rand.nextInt(10000), mc.world.rand.nextInt(16)));
        }
        for (Rune rune : runes.values().toArray(new Rune[0])) {
            if (rune.decay < time) runes.remove(rune.q + ":" + rune.r);
            else {
                HexUtils.Pixel pix = new HexUtils.Hex(rune.q, rune.r).toPixel(HEX);
                float progress = (float) (time - rune.start) / (float) (rune.decay - rune.start);
                float alpha = progress < 0.25F ? progress * 2.0F : progress > 0.5F ? 1.0F - progress : 0.5F;
                drawRune(x + 169 + pix.x, y + 83 + pix.y, rune.rune, alpha * 0.66F);
            }
        }
        HexUtils.Hex hp = new HexUtils.Pixel(mx - (x + 169), my - (y + 83)).toHex(HEX);
        lines.clear();
        checked.clear();
        highlight.clear();
        for (HexUtils.Hex hex : note.hexes.values()) {
            ResearchNoteData.HexEntry e = note.hexEntries.get(hex.toString());
            if (e.type == 1 && e.aspect != null && k.hasDiscoveredAspect(e.aspect)) checkConnections(hex, k);
        }
        for (HexUtils.Hex[] con : lines.values()) {
            HexUtils.Pixel p1 = con[0].toPixel(HEX), p2 = con[1].toPixel(HEX);
            drawLine(x + 169 + p1.x, y + 83 + p1.y, x + 169 + p2.x, y + 83 + p2.y);
        }
        if (!note.isComplete()) {
            for (HexUtils.Hex hex : note.hexes.values()) {
                if (note.hexEntries.get(hex.toString()).type != 1) {
                    if (hex.equals(hp)) drawHexHighlight(hex, x + 169, y + 83);
                    drawHex(hex, x + 169, y + 83);
                } else {
                    drawOrb(x + 161 + hex.toPixel(HEX).x, y + 75 + hex.toPixel(HEX).y);
                }
            }
        }
        for (HexUtils.Hex hex : note.hexes.values()) {
            ResearchNoteData.HexEntry e = note.hexEntries.get(hex.toString());
            HexUtils.Pixel pix = hex.toPixel(HEX);
            if (e.aspect != null && !k.hasDiscoveredAspect(e.aspect)) {
                mc.getTextureManager().bindTexture(UNKNOWN);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.color(0, 0, 0, 0.5F);
                AspectRender.quad(x + 161 + pix.x, y + 75 + pix.y, 16, 16);
                GlStateManager.color(1, 1, 1, 1);
            } else if (e.type == 1 || highlight.contains(hex.toString())) {
                AspectRender.drawTag(x + 161 + pix.x, y + 75 + pix.y, e.aspect, 0, 0, zLevel, 771, 1.0F, false);
            } else if (e.type == 2) {
                AspectRender.drawTag(x + 161 + pix.x, y + 75 + pix.y, e.aspect, 0, 0, zLevel, 771, 0.66F, true);
            }
        }
    }

    private void checkConnections(HexUtils.Hex hex, PlayerKnowledge k) {
        checked.add(hex.toString());
        for (int a = 0; a < 6; a++) {
            HexUtils.Hex target = hex.getNeighbour(a);
            ResearchNoteData.HexEntry te = note.hexEntries.get(target.toString());
            if (!checked.contains(target.toString()) && te != null && te.type >= 1
                    && ResearchNotes.linked(k, note.hexEntries.get(hex.toString()).aspect, te.aspect)) {
                String k1 = hex + ":" + target, k2 = target + ":" + hex;
                if (!lines.containsKey(k1) && !lines.containsKey(k2)) {
                    lines.put(k1, new HexUtils.Hex[]{hex, target});
                    highlight.add(target.toString());
                }
                checkConnections(target, k);
            }
        }
    }

    private void drawRune(double x, double y, int rune, float alpha) {
        GlStateManager.pushMatrix();
        mc.getTextureManager().bindTexture(SCRIPT);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.translate(x, y, 0);
        if (rune < 16) GlStateManager.rotate(90.0F, 0, 0, -1);
        float u0 = 0.0625F * rune, u1 = u0 + 0.0625F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        bb.pos(-5, 5, zLevel).tex(u1, 1).color(0, 0, 0, alpha).endVertex();
        bb.pos(5, 5, zLevel).tex(u1, 0).color(0, 0, 0, alpha).endVertex();
        bb.pos(5, -5, zLevel).tex(u0, 0).color(0, 0, 0, alpha).endVertex();
        bb.pos(-5, -5, zLevel).tex(u0, 1).color(0, 0, 0, alpha).endVertex();
        t.draw();
        GlStateManager.popMatrix();
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        super.mouseClicked(mx, my, button);
        if (butcount1 > System.nanoTime() || butcount2 > System.nanoTime()) return;
        int gx = guiLeft, gy = guiTop;
        int dx = mx - (gx + 35), dy = my - (gy + 139);
        if (dx >= 0 && dy >= 0 && dx < 32 && dy < 16 && select1 != null && select2 != null) {
            butcount2 = System.nanoTime() + 200000000L;
            playButtonClick();
            playButtonCombine();
            TC4Network.CHANNEL.sendToServer(MsgResearchTable.combine(tileEntity.getPos(), select1, select2));
            return;
        }
        dx = mx - (gx + 27);
        dy = my - (gy + 121);
        if (page > 0 && dx >= 0 && dy >= 0 && dx < 24 && dy < 8) { page--; playButtonScroll(); return; }
        dx = mx - (gx + 51);
        if (page < lastPage && dx >= 0 && dy >= 0 && dx < 24 && dy < 8) { page++; playButtonScroll(); return; }
        if (select1 != null && mx - (gx + 11) >= 0 && my - (gy + 137) >= 0 && mx - (gx + 11) < 16 && my - (gy + 137) < 16) {
            select1 = null;
            playButtonAspect();
            return;
        }
        if (select2 != null && mx - (gx + 71) >= 0 && my - (gy + 137) >= 0 && mx - (gx + 71) < 16 && my - (gy + 137) < 16) {
            select2 = null;
            playButtonAspect();
            return;
        }
        if (note != null) {
            checkClickedHex(mx, my, gx, gy);
            if (researchDupe && note.isComplete() && mx - (gx + 37) >= 0 && my - (gy + 5) >= 0 && mx - (gx + 37) < 24 && my - (gy + 5) < 24) {
                mc.playerController.sendEnchantPacket(inventorySlots.windowId, 5);
                playButtonClick();
                return;
            }
        }
        if (isShiftKeyDown() && researcher2) {
            Aspect a = getClickedAspect(mx, my, gx, gy, true);
            if (a != null && !a.isPrimal()) {
                Aspect c0 = a.getComponents()[0], c1 = a.getComponents()[1];
                AspectList al = discovered();
                if ((al.getAmount(c0) > 0 || tileEntity.bonusAspects.getAmount(c0) > 0) && (al.getAmount(c1) > 0 || tileEntity.bonusAspects.getAmount(c1) > 0)) {
                    draggedAspect = null;
                    playButtonCombine();
                    TC4Network.CHANNEL.sendToServer(MsgResearchTable.combine(tileEntity.getPos(), c0, c1));
                }
            }
        }
    }

    private void checkClickedHex(int mx, int my, int gx, int gy) {
        HexUtils.Hex hp = new HexUtils.Pixel(mx - (gx + 169), my - (gy + 83)).toHex(HEX);
        ResearchNoteData.HexEntry e = note.hexEntries.get(hp.toString());
        if (e != null && e.type == 2 && !note.isComplete()) {
            playButtonCombine();
            playButtonErase();
            TC4Network.CHANNEL.sendToServer(MsgResearchTable.place(tileEntity.getPos(), hp.q, hp.r, null));
        }
    }

    private Aspect getClickedAspect(int mx, int my, int gx, int gy, boolean ignoreZero) {
        AspectList aspects = discovered();
        int count = 0, drawn = 0;
        for (Aspect a : aspects.getAspectsSorted()) {
            if (++count - 1 >= page * 5 && drawn < 25) {
                int dx = mx - (gx + drawn / 5 * 16 + 10), dy = my - (gy + drawn % 5 * 16 + 40);
                if ((ignoreZero || aspects.getAmount(a) > 0 || tileEntity.bonusAspects.getAmount(a) > 0) && dx >= 0 && dy >= 0 && dx < 16 && dy < 16)
                    return a;
                drawn++;
            }
        }
        return null;
    }

    private void sound(String name, float vol, float pitch) {
        TC4Sounds.local(mc.world, mc.player.posX, mc.player.posY, mc.player.posZ, name, vol, pitch);
    }

    private void playButtonClick() { sound("cameraclack", 0.4F, 1.0F); }
    private void playButtonAspect() { sound("hhoff", 0.2F, 1.0F + mc.world.rand.nextFloat() * 0.1F); }
    private void playButtonCombine() { sound("hhon", 0.3F, 1.0F); }
    private void playButtonWrite() { sound("write", 0.2F, 1.0F); }
    private void playButtonErase() { sound("erase", 0.2F, 1.0F + mc.world.rand.nextFloat() * 0.1F); }
    private void playButtonScroll() { sound("key", 0.3F, 1.0F); }

    private void drawOrb(double x, double y) {
        int count = mc.player.ticksExisted;
        float r = 0.7F + MathHelper.sin((float) ((count + x) / 10.0)) * 0.15F + 0.15F;
        float g = 0.7F + MathHelper.sin((float) ((count + x + y) / 11.0)) * 0.15F + 0.15F;
        float b = 0.7F + MathHelper.sin((float) ((count + y) / 12.0)) * 0.15F + 0.15F;
        drawOrb(x, y, new Color(Math.min(1, r), Math.min(1, g), Math.min(1, b)).getRGB());
    }

    private void drawOrb(double x, double y, int color) {
        int count = mc.player.ticksExisted;
        float r = (color >> 16 & 255) / 255.0F, g = (color >> 8 & 255) / 255.0F, b = (color & 255) / 255.0F;
        if (TC4Config.colorBlind) { r /= 1.8F; g /= 1.8F; b /= 1.8F; }
        GlStateManager.pushMatrix();
        mc.getTextureManager().bindTexture(AspectRender.PARTICLES);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.translate(x, y, 0);
        int part = count % 8;
        float u0 = 0.5F + part / 8.0F, u1 = u0 + 0.0624375F, v0 = 0.5F, v1 = v0 + 0.0624375F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        bb.pos(0, 16, zLevel).tex(u1, v1).color(r, g, b, 1).endVertex();
        bb.pos(16, 16, zLevel).tex(u1, v0).color(r, g, b, 1).endVertex();
        bb.pos(16, 0, zLevel).tex(u0, v0).color(r, g, b, 1).endVertex();
        bb.pos(0, 0, zLevel).tex(u0, v1).color(r, g, b, 1).endVertex();
        t.draw();
        GlStateManager.popMatrix();
    }

    private record Rune(int q, int r, long start, long decay, int rune) {}
}
