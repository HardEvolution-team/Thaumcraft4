package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.IArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionEnchantmentRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.ShapedArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.crafting.ShapelessArcaneRecipe;
import com.electrifiedded.thaumcraft4.api.research.ResearchCategories;
import com.electrifiedded.thaumcraft4.api.research.ResearchItem;
import com.electrifiedded.thaumcraft4.api.research.ResearchPage;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.PlayerKnowledge;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTBase;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

/**
 * TC4 GuiResearchRecipe: the open Thaumonomicon pages of a research. Text pages (TCFontRenderer &lt;BR&gt;/&lt;LINE&gt;/
 * &lt;IMG&gt; inserts, vanilla font for wrapping), aspect pages (ASPECTS research, items of scanned objects on hover),
 * workbench (vanilla/ore, shaped/shapeless via IShapedRecipe + Ingredient), arcane, crucible, infusion, infusion
 * enchantment, smelting and compound (construct) pages; tooltips with click-through to the research of an ingredient
 * (history + return button), page turning with the book sound. Pages without a recipe yet are skipped.
 */
@SideOnly(Side.CLIENT)
public class GuiResearchRecipe extends GuiScreen {
    public static final ResourceLocation TEX1 = new ResourceLocation("thaumcraft4", "textures/gui/gui_researchbook.png");
    public static final ResourceLocation TEX2 = new ResourceLocation("thaumcraft4", "textures/gui/gui_researchbook_overlay.png");
    public static final ResourceLocation ASPECT_BACK = new ResourceLocation("thaumcraft4", "textures/aspects/_back.png");
    private static final int TITLE = 0x303030, HEAD = 0x505050;

    public static final LinkedList<Object[]> history = new LinkedList<>();
    /** TC4 GuiResearchRecipe.cache: item hash -&gt; stack, for the ASPECTS pages (built lazily from all sub-items) */
    private static HashMap<Integer, ItemStack> hashCache;

    protected int paneWidth = 256, paneHeight = 181;
    protected double guiMapX, guiMapY;
    private final ResearchItem research;
    private ResearchPage[] pages;
    private int page, maxPages;
    private final HashMap<Aspect, ArrayList<ItemStack>> aspectItems = new HashMap<>();
    private List<String> tooltip;
    private int tipX, tipY;
    private Object[] hoverRef; // research key, page of the hovered ingredient (click-through)
    private long lastCycle = 0L;
    private int cycle = -1;
    private final List<String> inserts = new ArrayList<>();

    public static void open(ResearchItem ri, double x, double y) {
        history.clear();
        Minecraft.getMinecraft().displayGuiScreen(new GuiResearchRecipe(ri, 0, x, y));
    }

    public GuiResearchRecipe(ResearchItem research, int page, double x, double y) {
        this.research = research;
        this.guiMapX = x;
        this.guiMapY = y;
        this.mc = Minecraft.getMinecraft();
        List<ResearchPage> p2 = new ArrayList<>();
        if (research.getPages() != null) for (ResearchPage pp : research.getPages()) {
            if (pp == null || pp.isMissingRecipe()) continue;
            if (pp.type == ResearchPage.PageType.TEXT_CONCEALED && !ThaumcraftApiHelper.isResearchComplete(mc.player, pp.research)) continue;
            p2.add(pp);
        }
        if (research.key.equals("ASPECTS")) buildAspectPages(p2);
        if (p2.isEmpty()) p2.add(new ResearchPage(research.getText()));
        this.pages = p2.toArray(new ResearchPage[0]);
        this.maxPages = pages.length;
        if (page % 2 == 1) page--;
        this.page = Math.max(0, Math.min(page, maxPages - 1 - (maxPages - 1) % 2));
    }

    private void buildAspectPages(List<ResearchPage> out) {
        PlayerKnowledge k = KnowledgeCap.get(mc.player);
        HashMap<Integer, ItemStack> cache = hashCache();
        for (String s : k.objectsScanned) {
            try {
                ItemStack is = cache.get(Integer.parseInt(s.substring(1)));
                if (is == null) continue;
                AspectList tags = AspectGenerator.getAspects(is);
                if (tags == null || tags.size() == 0) continue;
                for (Aspect a : tags.getAspects()) {
                    ItemStack is2 = is.copy();
                    is2.setCount(tags.getAmount(a));
                    aspectItems.computeIfAbsent(a, q -> new ArrayList<>()).add(is2);
                }
            } catch (NumberFormatException ignored) { }
        }
        AspectList known = k.getAspectsDiscovered();
        AspectList tal = new AspectList();
        int count = 0;
        for (Aspect aspect : known.getAspectsSorted()) {
            count++;
            tal.add(aspect, known.getAmount(aspect));
            if (count == 4) { count = 0; out.add(new ResearchPage(tal.copy())); tal = new AspectList(); }
        }
        if (count > 0) out.add(new ResearchPage(tal));
    }

    private static HashMap<Integer, ItemStack> hashCache() {
        if (hashCache == null) {
            hashCache = new HashMap<>();
            for (Item item : ForgeRegistries.ITEMS) {
                NonNullList<ItemStack> subs = NonNullList.create();
                try { item.getSubItems(CreativeTabs.SEARCH, subs); } catch (Throwable ignored) { }
                if (subs.isEmpty()) subs.add(new ItemStack(item));
                for (ItemStack s : subs) {
                    if (s.isEmpty()) continue;
                    try { hashCache.putIfAbsent(ScanManager.generateItemHash(s.getItem(), s.getMetadata()), s); }
                    catch (Throwable ignored) { }
                }
            }
        }
        return hashCache;
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == mc.gameSettings.keyBindInventory.getKeyCode() || key == 1) {
            history.clear();
            mc.displayGuiScreen(new GuiResearchBrowser(guiMapX, guiMapY));
        } else super.keyTyped(c, key);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        genResearchBackground(mx, my);
        int sw = (width - paneWidth) / 2, sh = (height - paneHeight) / 2;
        if (!history.isEmpty()) {
            int x = mx - (sw + 118), y = my - (sh + 189);
            if (x >= 0 && y >= 0 && x < 20 && y < 12) fontRenderer.drawStringWithShadow(I18n.format("recipe.return"), mx, my, 0xFFFFFF);
        }
    }

    protected void genResearchBackground(int mx, int my) {
        int sw = (width - paneWidth) / 2, sh = (height - paneHeight) / 2;
        float bx = (width - paneWidth * 1.3F) / 2.0F, by = (height - paneHeight * 1.3F) / 2.0F;
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX1);
        GlStateManager.pushMatrix();
        GlStateManager.translate(bx, by, 0);
        GlStateManager.enableBlend();
        GlStateManager.scale(1.3F, 1.3F, 1.0F);
        drawTexturedModalRect(0, 0, 0, 0, paneWidth, paneHeight);
        GlStateManager.popMatrix();
        tooltip = null;
        hoverRef = null;
        if (lastCycle < System.currentTimeMillis()) {
            cycle++;
            lastCycle = System.currentTimeMillis() + 1000L;
        }
        for (int a = page; a <= page + 1 && a < maxPages; a++) drawPage(pages[a], a % 2, sw, sh, mx, my);

        mc.getTextureManager().bindTexture(TEX1);
        GlStateManager.color(1, 1, 1, 1);
        float bob = MathHelper.sin(mc.player.ticksExisted / 3.0F) * 0.2F + 0.1F;
        GlStateManager.enableBlend();
        if (!history.isEmpty()) drawTexturedModalRectScaled(sw + 118, sh + 189, 38, 202, 20, 12, bob);
        if (page > 0) drawTexturedModalRectScaled(sw - 16, sh + 190, 0, 184, 12, 8, bob);
        if (page < maxPages - 2) drawTexturedModalRectScaled(sw + 262, sh + 190, 12, 184, 12, 8, bob);

        if (tooltip != null) {
            GlStateManager.disableDepth();
            drawHoveringText(tooltip, tipX, tipY);
            GlStateManager.enableDepth();
            RenderHelper.disableStandardItemLighting();
        }
    }

    private void tip(List<String> lines, int x, int y) { tooltip = lines; tipX = x; tipY = y; }

    private void aspectTip(Aspect a, int mx, int my) { tip(Arrays.asList(a.getName(), a.getLocalizedDescription()), mx, my); }

    private void itemTip(ItemStack s, int mx, int my, boolean ref) {
        if (s.isEmpty()) return;
        List<String> t = s.getTooltip(mc.player, mc.gameSettings.advancedItemTooltips ? ITooltipFlag.TooltipFlags.ADVANCED : ITooltipFlag.TooltipFlags.NORMAL);
        if (ref) {
            Object[] r = ThaumcraftApi.getCraftingRecipeKey(mc.player, s);
            if (r != null && !r[0].equals(research.key)) {
                t.add("§8§o" + I18n.format("recipe.clickthrough"));
                hoverRef = r;
            }
        }
        tip(t, mx, my);
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }

    private void headline(String key, int x, int y) {
        String text = I18n.format(key);
        fontRenderer.drawString(text, x + 56 - fontRenderer.getStringWidth(text) / 2, y, HEAD);
    }

    /** item + overlay at z+100 (TC4 renderItemAndEffectIntoGUI + renderItemOverlayIntoGUI); single = hide the stack count */
    private void item(ItemStack s, int x, int y, boolean single) {
        if (s == null || s.isEmpty()) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, 100);
        GlStateManager.color(1, 1, 1, 1);
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableDepth();
        GlStateManager.enableRescaleNormal();
        mc.getRenderItem().renderItemAndEffectIntoGUI(s, x, y);
        mc.getRenderItem().renderItemOverlayIntoGUI(fontRenderer, s, x, y, single ? "" : null);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        GlStateManager.popMatrix();
    }

    /** TC4 InventoryUtils.cycleItemStack over ItemStack / ore List / Ingredient / ItemStack[] (one entry per second) */
    static ItemStack cycle(Object o) {
        if (o == null) return ItemStack.EMPTY;
        if (o instanceof ItemStack s) return s.isEmpty() ? s : GuiResearchBrowser.cycleItemStack(s);
        List<ItemStack> opts;
        if (o instanceof Ingredient ing) opts = Arrays.asList(ing.getMatchingStacks());
        else if (o instanceof ItemStack[] arr) opts = Arrays.asList(arr);
        else if (o instanceof List<?> l) {
            opts = new ArrayList<>();
            for (Object e : l) if (e instanceof ItemStack s) opts.add(s);
        } else return ItemStack.EMPTY;
        if (opts.isEmpty()) return ItemStack.EMPTY;
        ItemStack s = opts.get((int) (System.currentTimeMillis() / 1000L % opts.size()));
        return GuiResearchBrowser.cycleItemStack(s);
    }

    private static ItemStack one(ItemStack s) {
        if (s.isEmpty() || s.getCount() == 1) return s;
        ItemStack c = s.copy();
        c.setCount(1);
        return c;
    }

    private Object pick(ResearchPage p) {
        if (p.recipe instanceof Object[] arr) {
            if (arr.length == 0) return null;
            if (cycle < 0 || cycle >= arr.length) cycle = 0;
            return arr[cycle];
        }
        return p.recipe;
    }

    private void drawPage(ResearchPage p, int side, int x, int y, int mx, int my) {
        GlStateManager.pushMatrix();
        mc.getTextureManager().bindTexture(TEX1);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        if (page == 0 && side == 0) {
            drawTexturedModalRect(x + 4, y - 13, 24, 184, 96, 4);
            drawTexturedModalRect(x + 4, y + 4, 24, 184, 96, 4);
            String name = research.getName();
            int w = fontRenderer.getStringWidth(name);
            if (w <= 130) fontRenderer.drawString(name, x + 52 - w / 2, y - 6, TITLE);
            else {
                float vv = 130.0F / w;
                GlStateManager.pushMatrix();
                GlStateManager.translate(x + 52 - w / 2 * vv, y - 6.0F * vv, 0);
                GlStateManager.scale(vv, vv, vv);
                fontRenderer.drawString(name, 0, 0, TITLE);
                GlStateManager.popMatrix();
            }
            y += 25;
        }
        GlStateManager.alphaFunc(516, 0.003921569F);
        switch (p.type) {
            case TEXT, TEXT_CONCEALED -> drawTextPage(side, x, y - 10, p.getTranslatedText());
            case ASPECTS -> drawAspectPage(side, x - 8, y - 8, mx, my, p.aspects);
            case CRUCIBLE_CRAFTING -> drawCruciblePage(side, x - 4, y - 8, mx, my, p);
            case NORMAL_CRAFTING -> drawCraftingPage(side, x - 4, y - 8, mx, my, p);
            case ARCANE_CRAFTING -> drawArcanePage(side, x - 4, y - 8, mx, my, p);
            case COMPOUND_CRAFTING -> drawCompoundPage(side, x - 4, y - 8, mx, my, p);
            case INFUSION_CRAFTING -> drawInfusionPage(side, x - 4, y - 8, mx, my, p);
            case INFUSION_ENCHANTMENT -> drawInfusionEnchantPage(side, x - 4, y - 8, mx, my, p);
            case SMELTING -> drawSmeltingPage(side, x - 4, y - 8, mx, my, p);
            default -> { }
        }
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    // ---- text (TCFontRenderer.drawSplitString with <BR>, <LINE>, <IMG>domain:path:u:v:w:h:scale</IMG>) ----

    private void drawTextPage(int side, int x, int y, String text) {
        int px = x - 15 + side * 152, width = 139;
        GlStateManager.enableBlend();
        boolean uni = fontRenderer.getUnicodeFlag();
        fontRenderer.setUnicodeFlag(true); // TC4 TCFontRenderer(..., unicode=true)
        try { drawLines(text, px, y, width); } finally { fontRenderer.setUnicodeFlag(uni); }
    }

    private void drawLines(String text, int px, int y, int width) {
        for (String line : split(text, width)) {
            int i1 = line.indexOf('@'), i2 = i1 < 0 ? -1 : line.indexOf('@', i1 + 1);
            int idx = -1;
            if (i2 > i1) try { idx = Integer.parseInt(line.substring(i1 + 1, i2)); } catch (NumberFormatException ignored) { }
            if (idx >= 0 && idx < inserts.size()) {
                String ins = inserts.get(idx);
                if (ins.startsWith("<LINE")) {
                    mc.getTextureManager().bindTexture(TEX1);
                    GlStateManager.color(1, 1, 1, 1);
                    drawTexturedModalRect(px + width / 2 - 48, y + 2, 24, 184, 96, 4);
                } else y = drawImg(ins, px, y, width);
            } else fontRenderer.drawString(line, px, y, 0);
            y += fontRenderer.FONT_HEIGHT;
        }
    }

    private List<String> split(String s, int width) {
        inserts.clear();
        s = s.replace("<BR>", "\n").replace("<BR/>", "\n");
        int count = 0;
        while (true) {
            int li = s.indexOf("<LINE>"), li2 = s.indexOf("<LINE/>"), ii = s.indexOf("<IMG>");
            if (li >= 0 || li2 >= 0) {
                inserts.add("<LINE>");
                s = li >= 0 ? s.replaceFirst("<LINE>", "\n@" + count + "@\n") : s.replaceFirst("<LINE/>", "\n@" + count + "@\n");
                count++;
            } else if (ii >= 0) {
                int end = s.indexOf("</IMG>", ii);
                if (end < 0) break;
                inserts.add(s.substring(ii, end + 6));
                s = s.substring(0, ii) + "\n@" + count + "@\n" + s.substring(end + 6);
                count++;
            } else break;
        }
        while (s.endsWith("\n")) s = s.substring(0, s.length() - 1);
        return fontRenderer.listFormattedStringToWidth(s, width);
    }

    private int drawImg(String ins, int px, int y, int width) {
        String[] c = ins.replace("<IMG>", "").replace("</IMG>", "").split(":");
        if (c.length < 7) return y;
        try {
            String domain = c[0].equals("thaumcraft") ? "thaumcraft4" : c[0];
            mc.getTextureManager().bindTexture(new ResourceLocation(domain, c[1]));
            float scale = Float.parseFloat(c[6]);
            int u = Integer.parseInt(c[2]), v = Integer.parseInt(c[3]), w = Integer.parseInt(c[4]), h = Integer.parseInt(c[5]);
            GlStateManager.pushMatrix();
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.enableBlend();
            GlStateManager.translate(px - 3 + width / 2 - w / 2 * scale, y, 0);
            GlStateManager.scale(scale, scale, scale);
            drawTexturedModalRect(0, 0, u, v, w, h);
            GlStateManager.popMatrix();
            return (int) (y + (h * scale - fontRenderer.FONT_HEIGHT));
        } catch (RuntimeException e) {
            return y;
        }
    }

    // ---- aspects ----

    private void drawAspectPage(int side, int x, int y, int mx, int my, AspectList aspects) {
        if (aspects == null || aspects.size() == 0) return;
        int start = side * 152, count = 0;
        for (Aspect a : aspects.getAspectsSorted()) {
            int tx = x + start, ty = y + count * 50;
            if (in(mx, my, tx, ty, 40, 40)) {
                mc.getTextureManager().bindTexture(ASPECT_BACK);
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.color(1, 1, 1, 1);
                GlStateManager.translate(tx - 5, ty - 5, 0);
                GlStateManager.scale(2.5, 2.5, 1);
                AspectRender.quad(0, 0, 16, 16);
                GlStateManager.popMatrix();
            }
            GlStateManager.pushMatrix();
            GlStateManager.scale(2.0F, 2.0F, 1.0F);
            AspectRender.drawTag(tx / 2, ty / 2, a, aspects.getAmount(a), true);
            GlStateManager.popMatrix();
            boolean uni = fontRenderer.getUnicodeFlag();
            fontRenderer.setUnicodeFlag(true);
            String text = a.getName();
            fontRenderer.drawString(text, tx + 16 - fontRenderer.getStringWidth(text) / 2, y + 33 + count * 50, HEAD);
            Aspect[] comp = a.getComponents();
            if (comp != null && comp.length == 2) {
                GlStateManager.pushMatrix();
                GlStateManager.scale(1.5F, 1.5F, 1.0F);
                AspectRender.drawTag((int) ((tx + 54) / 1.5F), (int) ((y + 4 + count * 50) / 1.5F), comp[0], 0, false);
                AspectRender.drawTag((int) ((tx + 96) / 1.5F), (int) ((y + 4 + count * 50) / 1.5F), comp[1], 0, false);
                GlStateManager.popMatrix();
                text = comp[0].getName();
                fontRenderer.drawString("§o" + text, tx + 16 - fontRenderer.getStringWidth(text) / 2 + 50, y + 30 + count * 50, HEAD);
                text = comp[1].getName();
                fontRenderer.drawString("§o" + text, tx + 16 - fontRenderer.getStringWidth(text) / 2 + 92, y + 30 + count * 50, HEAD);
                fontRenderer.setUnicodeFlag(uni);
                fontRenderer.drawString("=", tx + 7 + 32, y + 12 + count * 50, 0x999999);
                fontRenderer.drawString("+", tx + 4 + 79, y + 12 + count * 50, 0x999999);
            } else {
                fontRenderer.drawString(I18n.format("tc.aspect.primal"), tx + 48, y + 12 + count * 50, 0x444444);
                fontRenderer.setUnicodeFlag(uni);
            }
            count++;
        }
        count = 0;
        for (Aspect a : aspects.getAspectsSorted()) {
            int tx = x + start, ty = y + count * 50;
            if (in(mx, my, tx, ty, 40, 40)) {
                ArrayList<ItemStack> items = aspectItems.get(a);
                if (items != null) {
                    int xc = 0, yc = 0;
                    for (ItemStack it : items) {
                        item(it, mx + 8 + xc * 17, 17 * yc + (my - (4 + items.size() / 8 * 8)), false);
                        if (++xc >= 8) { xc = 0; yc++; }
                    }
                }
            }
            count++;
        }
    }

    private void aspectRow(AspectList tags, int x0, int y, int mx, int my) {
        if (tags == null || tags.size() == 0) return;
        int count = 0;
        for (Aspect tag : tags.getAspectsSortedAmount()) {
            int tx = x0 + 18 * count + (5 - tags.size()) * 8;
            AspectRender.drawTag(tx, y, tag, tags.getAmount(tag), true);
            if (in(mx, my, tx, y, 16, 16)) aspectTip(tag, mx, my - 8);
            count++;
        }
    }

    /** crucible/infusion aspect block: perRow columns, last row centred */
    private void aspectGrid(AspectList tags, int perRow, int sx, int sy0, int mx, int my, int mult) {
        int rows = (tags.size() - 1) / perRow, shift = (perRow - tags.size() % perRow) * 10, sy = sy0 - 10 * rows, total = 0;
        for (Aspect tag : tags.getAspectsSorted()) {
            int m = total / perRow >= rows && (rows > 1 || tags.size() < perRow) ? 1 : 0;
            int vx = sx + total % perRow * 20 + shift * m, vy = sy + total / perRow * 20;
            AspectRender.drawTag(vx, vy, tag, tags.getAmount(tag) * mult, true);
            if (in(mx, my, vx, vy, 16, 16)) aspectTip(tag, mx, my);
            total++;
        }
    }

    private void costBack(int x, int y) {
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 0.4F);
        GlStateManager.enableBlend();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        drawTexturedModalRect(0, 0, 68, 76, 12, 12);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    /** 3x3 grid of inputs; shaped: w/h from the recipe; shapeless: w = -1 */
    private void grid(List<?> items, int w, int h, int gx, int gy, int mx, int my) {
        int n = w < 0 ? Math.min(9, items.size()) : 0;
        if (w < 0) {
            for (int i = 0; i < n; i++) {
                ItemStack s = cycle(items.get(i));
                item(one(s), gx + i % 3 * 32, gy + i / 3 * 32, true);
                if (!s.isEmpty() && in(mx, my, gx + i % 3 * 32, gy + i / 3 * 32, 16, 16)) itemTip(s, mx, my, true);
            }
            return;
        }
        for (int i = 0; i < w && i < 3; i++) for (int j = 0; j < h && j < 3; j++) {
            int idx = i + j * w;
            if (idx >= items.size()) continue;
            ItemStack s = cycle(items.get(idx));
            item(one(s), gx + i * 32, gy + j * 32, true);
            if (!s.isEmpty() && in(mx, my, gx + i * 32, gy + j * 32, 16, 16)) itemTip(s, mx, my, true);
        }
    }

    // ---- arcane ----

    private void drawArcanePage(int side, int x, int y, int mx, int my, ResearchPage p) {
        Object tr = pick(p);
        if (!(tr instanceof IArcaneRecipe recipe)) return;
        int start = side * 152;
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.translate(x + start, y, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        drawTexturedModalRect(2, 27, 112, 15, 52, 52);
        drawTexturedModalRect(20, 7, 20, 3, 16, 16);
        GlStateManager.popMatrix();
        costBack(x + start, y + 164);
        aspectRow(recipe.getAspects(), x + start + 14, y + 172, mx, my);
        ItemStack out = cycle(recipe.getRecipeOutput());
        item(out, x + 48 + start, y + 22, false);
        if (in(mx, my, x + 48 + start, y + 27, 16, 16)) itemTip(out, mx, my, false);
        headline("recipe.type.arcane", x + start, y);
        if (recipe instanceof ShapedArcaneRecipe sr) grid(Arrays.asList(sr.getInput()), sr.width, sr.height, x + start + 16, y + 66, mx, my);
        else if (recipe instanceof ShapelessArcaneRecipe sl) grid(sl.getInput(), -1, 0, x + start + 16, y + 66, mx, my);
    }

    // ---- workbench ----

    private void drawCraftingPage(int side, int x, int y, int mx, int my, ResearchPage p) {
        Object tr = pick(p);
        if (!(tr instanceof IRecipe recipe)) return;
        int start = side * 152;
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.translate(x + start, y, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        drawTexturedModalRect(2, 32, 60, 15, 52, 52);
        drawTexturedModalRect(20, 12, 20, 3, 16, 16);
        GlStateManager.popMatrix();
        ItemStack out = cycle(recipe.getRecipeOutput());
        item(out, x + 48 + start, y + 32, false);
        if (in(mx, my, x + 48 + start, y + 32, 16, 16)) itemTip(out, mx, my, false);
        List<Ingredient> ings = recipe.getIngredients();
        if (recipe instanceof IShapedRecipe sr) {
            headline("recipe.type.workbench", x + start, y);
            grid(ings, sr.getRecipeWidth(), sr.getRecipeHeight(), x + start + 16, y + 76, mx, my);
        } else {
            headline("recipe.type.workbenchshapeless", x + start, y);
            grid(ings, -1, 0, x + start + 16, y + 76, mx, my);
        }
    }

    // ---- crucible ----

    private void drawCruciblePage(int side, int x, int y, int mx, int my, ResearchPage p) {
        Object tr = pick(p);
        if (!(tr instanceof CrucibleRecipe rc)) return;
        int start = side * 152;
        headline("recipe.type.crucible", x + start, y);
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.translate(x + start, y + 28, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        drawTexturedModalRect(0, 0, 0, 3, 56, 17);
        GlStateManager.translate(0, 32, 0);
        drawTexturedModalRect(0, 0, 0, 20, 56, 48);
        GlStateManager.translate(21, -8, 0);
        drawTexturedModalRect(0, 0, 100, 84, 11, 13);
        GlStateManager.popMatrix();
        aspectGrid(rc.aspects, 3, x + start + 28, y + 96 + 32, mx, my, 1);
        ItemStack out = rc.getRecipeOutput();
        item(out, x + 48 + start, y + 36, false);
        ItemStack cat = cycle(rc.catalyst);
        item(one(cat), x + 26 + start, y + 72, true);
        if (in(mx, my, x + 48 + start, y + 36, 16, 16)) itemTip(out, mx, my, false);
        if (in(mx, my, x + 26 + start, y + 72, 16, 16)) itemTip(cat, mx, my, true);
    }

    // ---- smelting ----

    private void drawSmeltingPage(int side, int x, int y, int mx, int my, ResearchPage p) {
        if (!(p.recipe instanceof ItemStack in) || in.isEmpty()) return;
        ItemStack out = FurnaceRecipes.instance().getSmeltingResult(in);
        if (out.isEmpty()) return;
        int start = side * 152;
        headline("recipe.type.smelting", x + start, y);
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.translate(x + start, y + 28, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        drawTexturedModalRect(0, 0, 0, 192, 56, 64);
        GlStateManager.popMatrix();
        item(in, x + 48 + start, y + 64, false);
        item(out, x + 48 + start, y + 144, false);
        if (in(mx, my, x + 48 + start, y + 64, 16, 16)) itemTip(in, mx, my, true);
        if (in(mx, my, x + 48 + start, y + 144, 16, 16)) itemTip(out, mx, my, false);
    }

    // ---- infusion ----

    private static List<int[]> ring(int n) {
        List<int[]> coords = new ArrayList<>();
        if (n <= 0) return coords;
        float slice = 360 / n, rot = -90.0F;
        for (int a = 0; a < n; a++) {
            coords.add(new int[]{(int) (MathHelper.cos(rot / 180.0F * (float) Math.PI) * 40.0F) - 8,
                    (int) (MathHelper.sin(rot / 180.0F * (float) Math.PI) * 40.0F) - 8});
            rot += slice;
        }
        return coords;
    }

    private void ringItems(ItemStack[] comps, int sx, int sy, int mx, int my) {
        List<int[]> coords = ring(comps.length);
        for (int i = 0; i < comps.length; i++) {
            ItemStack s = cycle(comps[i]);
            int vx = sx + coords.get(i)[0], vy = sy + coords.get(i)[1];
            item(one(s), vx, vy, true);
            if (!s.isEmpty() && in(mx, my, vx, vy, 16, 16)) itemTip(s, mx, my, true);
        }
    }

    private void instability(int inst, int x, int y) {
        String text = I18n.format("tc.inst") + " " + I18n.format("tc.inst." + Math.min(5, inst / 2));
        fontRenderer.drawString(text, x + 56 - fontRenderer.getStringWidth(text) / 2, y, HEAD);
    }

    private void drawInfusionPage(int side, int x, int y, int mx, int my, ResearchPage p) {
        Object tr = pick(p);
        if (!(tr instanceof InfusionRecipe ri)) return;
        int start = side * 152;
        headline("recipe.type.infusion", x + start, y);
        instability(ri.getInstability(), x + start, y + 194);
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.translate(x + start, y + 20, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        drawTexturedModalRect(0, 0, 0, 3, 56, 17);
        GlStateManager.translate(0, 19, 0);
        drawTexturedModalRect(0, 0, 200, 77, 60, 44);
        GlStateManager.popMatrix();
        if (ri.getAspects() != null) aspectGrid(ri.getAspects(), 5, x + start + 8, y + 164, mx, my, 1);
        ItemStack centre = cycle(ri.getRecipeInput());
        ItemStack disp;
        if (ri.getRecipeOutput() instanceof ItemStack os) disp = cycle(os);
        else {
            disp = centre.copy();
            if (ri.getRecipeOutput() instanceof Object[] obj && obj.length >= 2 && obj[1] instanceof NBTBase nbt)
                disp.setTagInfo((String) obj[0], nbt.copy());
        }
        item(disp, x + 48 + start, y + 28, false);
        item(one(centre), x + 48 + start, y + 94, true);
        ringItems(ri.getComponents(), x + 56 + start, y + 102, mx, my);
        if (in(mx, my, x + 48 + start, y + 28, 16, 16)) itemTip(disp, mx, my, false);
        if (in(mx, my, x + 48 + start, y + 94, 16, 16)) itemTip(centre, mx, my, true);
    }

    private void drawInfusionEnchantPage(int side, int x, int y, int mx, int my, ResearchPage p) {
        if (!(p.recipe instanceof InfusionEnchantmentRecipe ri) || ri.enchantment == null) return;
        int start = side * 152;
        int level = (int) (1L + System.currentTimeMillis() / 1000L % Math.max(1, ri.enchantment.getMaxLevel()));
        headline("recipe.type.infusionenchantment", x + start, y);
        instability(ri.instability, x + start, y + 194);
        String text = ri.enchantment.getTranslatedName(level);
        fontRenderer.drawString(text, x + start + 56 - fontRenderer.getStringWidth(text) / 2, y + 24, 0x705090);
        text = ri.recipeXP * level + " levels";
        fontRenderer.drawString(text, x + start + 56 - fontRenderer.getStringWidth(text) / 2, y + 40, 0x508850);
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.translate(x + start, y + 20, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        GlStateManager.translate(0, 19, 0);
        drawTexturedModalRect(0, 0, 200, 77, 60, 44);
        GlStateManager.popMatrix();
        aspectGrid(ri.aspects, 5, x + start + 8, y + 164, mx, my, level);
        ringItems(ri.components, x + 56 + start, y + 102, mx, my);
    }

    // ---- compound (mystical construct: List{AspectList, dx, dy, dz, List<ItemStack>}) ----

    @SuppressWarnings("unchecked")
    private void drawCompoundPage(int side, int x, int y, int mx, int my, ResearchPage p) {
        if (!(p.recipe instanceof List<?> r) || r.size() < 5) return;
        AspectList aspects = (AspectList) r.get(0);
        int dx = (Integer) r.get(1), dy = (Integer) r.get(2), dz = (Integer) r.get(3);
        List<ItemStack> items = (List<ItemStack>) r.get(4);
        int xoff = 64 - (dx * 16 + dz * 16) / 2, yoff = -dy * 25;
        int start = side * 152;
        headline("recipe.type.construct", x + start, y);
        if (aspects != null && aspects.size() > 0) {
            costBack(x + start, y + 174);
            aspectRow(aspects, x + start + 14, y + 182, mx, my);
        }
        float sz = dy > 3 ? (dy - 3) * 0.2F : 0.0F;
        GlStateManager.pushMatrix();
        if (dy > 3) {
            GlStateManager.translate(x + start + xoff * (1.0F + sz), y + 108 + yoff * (1.0F - sz), 0);
            GlStateManager.scale(1.0F - sz, 1.0F - sz, 1.0F - sz);
        } else GlStateManager.translate(x + start + xoff, y + 108 + yoff, 0);
        mc.getTextureManager().bindTexture(TEX2);
        GlStateManager.pushMatrix();
        GlStateManager.color(1, 1, 1, 0.5F);
        GlStateManager.enableBlend();
        GlStateManager.translate(-8 - xoff, -119 + Math.max(3 - dx, 3 - dz) * 8 + dx * 4 + dz * 4 + dy * 50, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        drawTexturedModalRect(0, 0, 0, 72, 64, 44);
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
        int count = 0;
        for (int j = 0; j < dy; j++) for (int k = dz - 1; k >= 0; k--) for (int i = dx - 1; i >= 0; i--) {
            if (count < items.size() && items.get(count) != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(0, 0, 60 - j * 10);
                item(one(cycle(items.get(count))), i * 16 + k * 16, -i * 8 + k * 8 + j * 50, true);
                GlStateManager.popMatrix();
            }
            count++;
        }
        GlStateManager.popMatrix();
        count = 0;
        for (int j = 0; j < dy; j++) for (int k = dz - 1; k >= 0; k--) for (int i = dx - 1; i >= 0; i--) {
            int px = (int) (x + start + xoff * (1.0F + sz) + i * 16 * (1.0F - sz) + k * 16 * (1.0F - sz));
            int py = (int) (y + 108 + yoff * (1.0F - sz) - i * 8 * (1.0F - sz) + k * 8 * (1.0F - sz) + j * 50 * (1.0F - sz));
            if (count < items.size() && items.get(count) != null && mx >= px && my >= py
                    && mx < px + 16.0F * (1.0F - sz) && my < py + 16.0F * (1.0F - sz))
                itemTip(cycle(items.get(count)), mx, my, true);
            count++;
        }
    }

    // ---- input ----

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        int sw = (width - paneWidth) / 2, sh = (height - paneHeight) / 2;
        if (page < maxPages - 2 && in(mx, my, sw + 261, sh + 189, 14, 10)) {
            page += 2;
            lastCycle = 0L;
            cycle = -1;
            pageSound();
        }
        if (page >= 2 && in(mx, my, sw - 17, sh + 189, 14, 10)) {
            page -= 2;
            lastCycle = 0L;
            cycle = -1;
            pageSound();
        }
        if (!history.isEmpty() && in(mx, my, sw + 118, sh + 189, 20, 12)) {
            pageSound();
            Object[] o = history.pop();
            ResearchItem ri = ResearchCategories.getResearch((String) o[0]);
            if (ri != null) { mc.displayGuiScreen(new GuiResearchRecipe(ri, (Integer) o[1], guiMapX, guiMapY)); return; }
        }
        if (hoverRef != null) {
            ResearchItem ri = ResearchCategories.getResearch((String) hoverRef[0]);
            if (ri != null) {
                pageSound();
                history.push(new Object[]{research.key, page});
                mc.displayGuiScreen(new GuiResearchRecipe(ri, (Integer) hoverRef[1], guiMapX, guiMapY));
                return;
            }
        }
        super.mouseClicked(mx, my, button);
    }

    private void pageSound() {
        SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "page"));
        if (s != null) mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(s, 1.0F));
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }

    /** test/automation */
    public int getPage() { return page; }
    public int getMaxPages() { return maxPages; }
    public void setPage(int p) { page = Math.max(0, Math.min(p - p % 2, maxPages - 1)); }

    private void drawTexturedModalRectScaled(int x, int y, int u, int v, int w, int h, float scale) {
        GlStateManager.pushMatrix();
        float f = 0.00390625F;
        GlStateManager.translate(x + w / 2.0F, y + h / 2.0F, 0);
        GlStateManager.scale(1.0F + scale, 1.0F + scale, 1.0F);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(-w / 2.0F, h / 2.0F, zLevel).tex(u * f, (v + h) * f).endVertex();
        b.pos(w / 2.0F, h / 2.0F, zLevel).tex((u + w) * f, (v + h) * f).endVertex();
        b.pos(w / 2.0F, -h / 2.0F, zLevel).tex((u + w) * f, v * f).endVertex();
        b.pos(-w / 2.0F, -h / 2.0F, zLevel).tex(u * f, v * f).endVertex();
        t.draw();
        GlStateManager.popMatrix();
    }
}
