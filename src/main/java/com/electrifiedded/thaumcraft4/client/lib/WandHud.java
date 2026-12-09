package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Vis bars of the held wand (6 primals, left screen edge), like the TC4 wand HUD. */
@SideOnly(Side.CLIENT)
public final class WandHud {
    public static final WandHud INSTANCE = new WandHud();
    private WandHud() {}

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.player;
        if (p == null || !Minecraft.isGuiEnabled() || mc.gameSettings.hideGUI) return;
        ItemStack s = p.getHeldItemMainhand();
        if (s.isEmpty() || !(s.getItem() instanceof ItemWandCasting w)) s = p.getHeldItemOffhand();
        if (s.isEmpty() || !(s.getItem() instanceof ItemWandCasting wand)) return;
        int max = wand.getMaxVis(s);
        if (max <= 0) return;
        ScaledResolution sr = e.getResolution();
        int x = 4, y0 = sr.getScaledHeight() / 2 - 33;
        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        int row = 0;
        for (Aspect a : Aspect.getPrimalAspects()) {
            int y = y0 + row++ * 11;
            int vis = wand.getVis(s, a);
            int c = a.getColor();
            int bw = 40;
            int fill = Math.min(bw, Math.round(bw * (float) vis / max));
            Gui.drawRect(x + 11, y + 1, x + 13 + bw, y + 8, 0xA0000000);
            Gui.drawRect(x + 12, y + 2, x + 12 + fill, y + 7, 0xFF000000 | c);
        }
        GlStateManager.enableTexture2D();
        row = 0;
        for (Aspect a : Aspect.getPrimalAspects()) {
            int y = y0 + row++ * 11;
            GlStateManager.color(1, 1, 1, 1);
            mc.getTextureManager().bindTexture(a.getImage());
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, 0);
            GlStateManager.scale(0.5, 0.5, 1);
            Gui.drawModalRectWithCustomSizedTexture(0, 0, 0, 0, 16, 16, 16, 16);
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }
}
