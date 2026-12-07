package com.electrifiedded.thaumcraft4.client.lib;

import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ClientTickEventsFML.renderRunicArmorBar: golden runic-shield pips above the health bar. */
@SideOnly(Side.CLIENT)
public final class RunicHud {
    public static final RunicHud INSTANCE = new RunicHud();
    static final HashMap<Integer, int[]> charge = new HashMap<>();

    private RunicHud() {}

    public static void set(int id, int amount, int max) { charge.put(id, new int[]{amount, max}); }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || player.capabilities.isCreativeMode || !Minecraft.isGuiEnabled()) return;
        int[] c = charge.get(player.getEntityId());
        if (c == null || c[0] <= 0 || c[1] <= 0) return;
        ScaledResolution sr = e.getResolution();
        float fill = (float) c[0] / c[1];
        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableAlpha();
        GlStateManager.translate(sr.getScaledWidth() / 2 - 91, sr.getScaledHeight() - 39, 0.0F);
        mc.getTextureManager().bindTexture(NotifyHud.PARTICLES);
        for (int a = 0; a < fill * 10.0F; a++) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            Gui.drawModalRectWithCustomSizedTexture(a * 8, 0, 160, 16, 9, 9, 256, 256);
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.5, 0.5, 0.5);
            GlStateManager.color(1.0F, 0.75F, 0.24F, MathHelper.sin(player.ticksExisted / 4.0F + a) * 0.4F + 0.6F);
            Gui.drawModalRectWithCustomSizedTexture(a * 16, 0, a * 16, 96, 16, 16, 256, 256);
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableAlpha();
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }

    @SubscribeEvent
    public void tooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent event) {
        int charge = com.electrifiedded.thaumcraft4.events.RunicEvents.getFinalCharge(event.getItemStack());
        if (charge > 0) event.getToolTip().add(net.minecraft.util.text.TextFormatting.GOLD + net.minecraft.client.resources.I18n.format("item.runic.charge") + " +" + charge);
        net.minecraft.item.ItemStack s = event.getItemStack();
        if (!s.isEmpty() && s.getItem() instanceof com.electrifiedded.thaumcraft4.api.IWarpingGear g && event.getEntityPlayer() != null) {
            int w = g.getWarp(s, event.getEntityPlayer());
            if (w > 0) event.getToolTip().add(net.minecraft.util.text.TextFormatting.DARK_PURPLE + net.minecraft.client.resources.I18n.format("item.warping") + " " + w);
        }
    }

}
