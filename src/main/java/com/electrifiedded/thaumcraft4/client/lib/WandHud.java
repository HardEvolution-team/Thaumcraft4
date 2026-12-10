package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.text.DecimalFormat;
import java.util.HashMap;

/** The original TC4 wand dial (ClientTickEventsFML.renderCastingWandHud): six vis tubes on an arc, focus icon, cooldown. */
@SideOnly(Side.CLIENT)
public final class WandHud {
    public static final WandHud INSTANCE = new WandHud();
    private static final ResourceLocation HUD = new ResourceLocation("thaumcraft4", "textures/gui/hud.png");
    private static final DecimalFormat F1 = new DecimalFormat("#######.##");
    private static final DecimalFormat F2 = new DecimalFormat("#######.#");
    private final HashMap<Integer, AspectList> oldvals = new HashMap<>();
    private long nextsync = 0L;

    private WandHud() {}

    /** TC4 UtilsFX.drawTexturedQuad: 256x256 sheet. */
    private static void quad(int x, int y, int u, int v, int w, int h) {
        float s = 0.00390625F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(x, y + h, 0).tex(u * s, (v + h) * s).endVertex();
        b.pos(x + w, y + h, 0).tex((u + w) * s, (v + h) * s).endVertex();
        b.pos(x + w, y, 0).tex((u + w) * s, v * s).endVertex();
        b.pos(x, y, 0).tex(u * s, v * s).endVertex();
        t.draw();
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.player;
        if (p == null || !Minecraft.isGuiEnabled() || mc.gameSettings.hideGUI) return;
        ItemStack s = p.getHeldItemMainhand();
        if (s.isEmpty() || !(s.getItem() instanceof ItemWandCasting)) s = p.getHeldItemOffhand();
        if (s.isEmpty() || !(s.getItem() instanceof ItemWandCasting wand)) return;
        int max = wand.getMaxVis(s);
        if (max <= 0) return;
        long time = System.currentTimeMillis();
        AspectList aspects = wand.getAllVis(s);
        int slot = p.inventory.currentItem;
        if (oldvals.get(slot) == null || nextsync <= time) {
            oldvals.put(slot, aspects);
            if (nextsync <= time) nextsync = time + 1000L;
        }
        AspectList old = oldvals.get(slot);
        ScaledResolution sr = e.getResolution();
        ItemFocusBasic focus = wand.getFocus(s);
        ItemStack focusStack = wand.getFocusItem(s);

        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.translate(0.0F, TC4Config.dialBottom ? sr.getScaledHeight() - 32 : 0, 0.0F);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.enableAlpha();
        mc.getTextureManager().bindTexture(HUD);
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.5, 0.5, 0.5);
        quad(0, 0, 0, 0, 64, 64);
        GlStateManager.popMatrix();
        GlStateManager.translate(16.0F, 16.0F, 0.0F);

        int count = 0;
        for (Aspect aspect : aspects.getAspects()) {
            int amt = aspects.getAmount(aspect);
            GlStateManager.pushMatrix();
            if (!TC4Config.dialBottom) GlStateManager.rotate(90.0F, 0, 0, 1);
            GlStateManager.rotate(-15 + count * 24, 0, 0, 1);
            GlStateManager.translate(0.0F, -32.0F, 0.0F);
            GlStateManager.scale(0.5, 0.5, 0.5);
            int loc = (int) (30.0F * amt / max);
            int c = aspect.getColor();
            GlStateManager.color(((c >> 16) & 255) / 255.0F, ((c >> 8) & 255) / 255.0F, (c & 255) / 255.0F, 0.8F);
            quad(-4, 35 - loc, 104, 0, 8, loc);
            GlStateManager.color(1, 1, 1, 1);
            quad(-8, -3, 72, 0, 16, 42);
            int sh = 0;
            AspectList cost = focus != null ? focus.getVisCost(focusStack) : null;
            if (cost != null && cost.getAmount(aspect) > 0) {
                quad(-4, -8, 136, 0, 8, 8);
                sh = 8;
            }
            int was = old.getAmount(aspect);
            if (was > amt) quad(-4, -8 - sh, 128, 0, 8, 8);
            else if (was < amt) quad(-4, -8 - sh, 120, 0, 8, 8);
            if (p.isSneaking()) {
                GlStateManager.pushMatrix();
                GlStateManager.rotate(-90.0F, 0, 0, 1);
                mc.fontRenderer.drawStringWithShadow(String.valueOf(amt / 100), -32, -4, 16777215);
                GlStateManager.popMatrix();
                if (cost != null && cost.getAmount(aspect) > 0) {
                    float mod = wand.getConsumptionModifier(s, p, aspect, false);
                    GlStateManager.pushMatrix();
                    GlStateManager.rotate(-90.0F, 0, 0, 1);
                    mc.fontRenderer.drawStringWithShadow(F1.format(cost.getAmount(aspect) * mod / 100.0F), 8, -4, 16777215);
                    GlStateManager.popMatrix();
                }
                mc.getTextureManager().bindTexture(HUD);
                GlStateManager.color(1, 1, 1, 1);
            }
            GlStateManager.popMatrix();
            count++;
        }

        if (focus != null && focusStack != null && !focusStack.isEmpty()) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(-24.0F, -24.0F, 0.0F);
            GlStateManager.enableLighting();
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(focusStack, 16, 16);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableLighting();
            GlStateManager.popMatrix();
            float f = WandManager.getCooldown(p);
            if (f > 0.0F) {
                GlStateManager.pushMatrix();
                GlStateManager.scale(0.5, 0.5, 0.5);
                String secs = F2.format(f) + "s";
                int w = mc.fontRenderer.getStringWidth(secs) / 2;
                mc.fontRenderer.drawStringWithShadow(secs, -w, -4, 16777215);
                GlStateManager.popMatrix();
            }
        }
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }
}
