package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.config.TC4Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;

/** TC4 REHNotifyHandler (+ the research popup tick from ClientTickEventsFML), drawn after the vanilla HUD. */
@SideOnly(Side.CLIENT)
public final class NotifyHud {
    public static final NotifyHud INSTANCE = new NotifyHud();
    public static final ResourceLocation PARTICLES = new ResourceLocation("thaumcraft4", "textures/misc/particles.png");
    public static final ResourceLocation BOOK = new ResourceLocation("thaumcraft4", "textures/items/thaumonomicon.png");
    public static GuiResearchPopup popup;

    private NotifyHud() {}

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution r = e.getResolution();
        render(mc, r.getScaledWidth(), r.getScaledHeight());
    }

    /** also called by GUIs that hide the HUD (TC4 GuiResearchTable) */
    public static void render(Minecraft mc, int sw, int sh) {
        long time = System.nanoTime() / 1000000L;
        if (!PlayerNotifications.getListAndUpdate(time).isEmpty()) renderNotify(mc, sw, sh, time);
        if (!PlayerNotifications.getAspectListAndUpdate(time).isEmpty()) renderAspects(mc, sw, sh, time);
        if (popup == null) popup = new GuiResearchPopup(mc);
        popup.updateResearchWindow(sw, sh);
    }

    static void quad(double x, double y, double w, double h, int u, int v, int tw, int th, double z) {
        float f = 1F / 256F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(x, y + h, z).tex(u * f, (v + th) * f).endVertex();
        b.pos(x + w, y + h, z).tex((u + tw) * f, (v + th) * f).endVertex();
        b.pos(x + w, y, z).tex((u + tw) * f, v * f).endVertex();
        b.pos(x, y, z).tex(u * f, v * f).endVertex();
        t.draw();
    }

    private static void begin() {
        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.disableAlpha();
        GlStateManager.disableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
    }

    private static void end() {
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    static void renderNotify(Minecraft mc, int k, int l, long time) {
        begin();
        int delay = Math.max(1, TC4Config.notificationDelay);
        ArrayList<PlayerNotifications.Notification> list = PlayerNotifications.getListAndUpdate(time);
        float shift = -8.0F;
        for (int entry = 0; entry < list.size() && entry < TC4Config.notificationMax; entry++) {
            PlayerNotifications.Notification li = list.get(entry);
            int size = mc.fontRenderer.getStringWidth(li.text) / 2;
            int alpha = 255;
            if (entry == list.size() - 1 && li.created > time) alpha = 255 - (int) ((float) (li.created - time) / (delay / 4F) * 240.0F);
            if (li.expire < time + delay) {
                alpha = (int) (255.0F - (float) (time + delay - li.expire) / delay * 240.0F);
                shift = -8.0F * (alpha / 255.0F);
            }
            alpha = Math.max(16, Math.min(255, alpha));
            int color = ((alpha / 2) << 24) | 0xFFFFFF;
            GlStateManager.pushMatrix();
            GlStateManager.translate(k - size - 10, l - entry * 8 + shift, 0.0F);
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            mc.fontRenderer.drawStringWithShadow(li.text, -4, -8, color);
            GlStateManager.popMatrix();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            if (li.image != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(k - 9, l - entry * 8 + shift - 6.0F, 0.0F);
                mc.getTextureManager().bindTexture(li.image);
                GlStateManager.color((li.color >> 16 & 255) / 255F, (li.color >> 8 & 255) / 255F, (li.color & 255) / 255F, alpha / 511.0F);
                quad(0, 0, 8, 8, 0, 0, 256, 256, 0);
                GlStateManager.popMatrix();
            }
            if (entry == list.size() - 1 && li.created > time) {
                float scale = (float) (li.created - time) / (delay / 4F);
                int a2 = 255 - (int) (scale * 240.0F);
                GlStateManager.pushMatrix();
                GlStateManager.translate(k - 5 - 8.0F * scale - (1.0F - scale) * (1.0F - scale) * (1.0F - scale) * size * 3.0F,
                        l - entry * 8 + shift - 2.0F - 8.0F * scale, 0.0F);
                GlStateManager.scale(scale, scale, scale);
                GlStateManager.color(1, 1, 1, 0.5F - a2 / 511.0F);
                mc.getTextureManager().bindTexture(PARTICLES);
                int px = 16 * (((mc.player != null ? mc.player.ticksExisted : 0) + entry * 3) % 16);
                quad(0, 0, 16, 16, px, 80, 16, 16, 0);
                GlStateManager.popMatrix();
            }
            GlStateManager.color(1, 1, 1, 1);
        }
        end();
    }

    static void renderAspects(Minecraft mc, int k, int l, long time) {
        begin();
        float mainAlpha = 0.0F;
        for (PlayerNotifications.AspectNotification li : PlayerNotifications.getAspectListAndUpdate(time)) {
            if (li.created > time || li.aspect.getImage() == null) continue;
            double startX = k * li.startX, startY = l * li.startY, endY = -8;
            double bx = k * (0.25F + li.startX), by = l * li.startY;
            double t = (double) (time - li.created) / (li.expire - li.created);
            double x = (1 - t) * (1 - t) * startX + 2 * (1 - t) * t * bx + t * t * k;
            double y = (1 - t) * (1 - t) * startY + 2 * (1 - t) * t * by + t * t * endY;
            float alpha = 1.0F;
            if (t < 0.3F) alpha = (float) (t / 0.3F);
            else if (t > 0.66F) alpha = (float) (1.0 - (t - 0.66F) / 0.34F);
            mainAlpha = Math.max(mainAlpha, alpha);
            mc.getTextureManager().bindTexture(li.aspect.getImage());
            int c = li.aspect.getColor();
            GlStateManager.color((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F, alpha * 0.66F);
            double s = 256 * 0.075 * alpha;
            quad(x, y, s, s, 0, 0, 256, 256, 0);
        }
        if (mainAlpha > 0.0F) {
            mc.getTextureManager().bindTexture(BOOK);
            GlStateManager.color(1, 1, 1, mainAlpha);
            quad(k - 16, 0, 16, 16, 0, 0, 256, 256, 0);
        }
        end();
    }
}
