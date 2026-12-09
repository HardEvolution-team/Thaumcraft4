package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.entities.golems.ItemGolemBell;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.armor.Hover;
import com.electrifiedded.thaumcraft4.items.armor.ItemHoverHarness;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.WandManager;
import com.electrifiedded.thaumcraft4.network.MsgFocusChange;
import com.electrifiedded.thaumcraft4.network.MsgItemKey;
import com.electrifiedded.thaumcraft4.network.TC4Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * TC4 KeyHandler + the focus radial of REHWandHandler + the Thaumostatic Harness HUD of ClientTickEventsFML:
 * F = hold for the focus wheel (sneak: take the focus out; golem bell: reset markers), G = wand architect / shovel orientation,
 * H = toggle hover. Select a focus by hovering it and releasing F (or left click).
 */
@SideOnly(Side.CLIENT)
public final class TC4Keys {
    public static final TC4Keys INSTANCE = new TC4Keys();
    public static final KeyBinding keyF = new KeyBinding("Change Wand Focus", 33, "key.categories.misc");
    public static final KeyBinding keyH = new KeyBinding("Activate Hover Harness", 35, "key.categories.misc");
    public static final KeyBinding keyG = new KeyBinding("Misc Wand Toggle", 34, "key.categories.misc");

    private boolean pressedF, pressedH, pressedG;
    static boolean radialActive;
    static float radialScale;
    private final TreeMap<String, ItemStack> foci = new TreeMap<>();
    private String hovered;

    private TC4Keys() {}

    public static void install() {
        ClientRegistry.registerKeyBinding(keyF);
        ClientRegistry.registerKeyBinding(keyH);
        ClientRegistry.registerKeyBinding(keyG);
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    private static ItemStack held(EntityPlayer p) { return p.getHeldItemMainhand(); }

    private static boolean isWand(ItemStack s) { return s.getItem() instanceof ItemWandCasting w && !w.isSceptre(s); }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null) return;
        boolean focus = mc.inGameHasFocus || radialActive;
        // F
        if (keyF.isKeyDown() && focus && mc.currentScreen == null) {
            ItemStack h = held(player);
            if (!pressedF) {
                if (isWand(h)) {
                    if (player.isSneaking()) TC4Network.CHANNEL.sendToServer(new MsgFocusChange("REMOVE"));
                    else openRadial(mc, player);
                } else if (h.getItem() instanceof ItemGolemBell) TC4Network.CHANNEL.sendToServer(new MsgItemKey(0));
            }
            pressedF = true;
        } else {
            if (pressedF) closeRadial(mc, true);
            pressedF = false;
        }
        if (radialActive && (mc.currentScreen != null || !isWand(held(player)))) closeRadial(mc, false);
        // H
        if (keyH.isKeyDown() && mc.inGameHasFocus) {
            ItemStack chest = player.inventory.armorInventory.get(2);
            if (!pressedH && chest.getItem() instanceof ItemHoverHarness) Hover.toggleHover(player, player.getEntityId(), chest);
            pressedH = true;
        } else pressedH = false;
        // G
        if (keyG.isKeyDown() && mc.inGameHasFocus) {
            if (!pressedG) TC4Network.CHANNEL.sendToServer(new MsgItemKey(1));
            pressedG = true;
        } else pressedG = false;
        // radial animation
        if (radialActive && radialScale < 1.0F) radialScale = Math.min(1.0F, radialScale + 0.05F);
        else if (!radialActive && radialScale > 0.0F) radialScale = Math.max(0.0F, radialScale - 0.05F);
        if (radialActive && Mouse.isButtonDown(0) && hovered != null) { select(mc); }
    }

    private void openRadial(Minecraft mc, EntityPlayer player) {
        foci.clear();
        TreeMap<String, Integer> found = WandManager.collectFoci(player, new java.util.HashMap<>());
        for (Map.Entry<String, Integer> en : found.entrySet()) {
            ItemStack s = focusAt(player, en.getValue());
            if (!s.isEmpty()) foci.put(en.getKey(), s);
        }
        if (foci.isEmpty()) return;
        radialActive = true;
        hovered = null;
        mc.inGameHasFocus = false;
        mc.mouseHelper.ungrabMouseCursor();
    }

    private static ItemStack focusAt(EntityPlayer player, int where) {
        if (where < 1000 && where >= 0) return player.inventory.mainInventory.get(where);
        return WandManager.pouchSource == null ? ItemStack.EMPTY : WandManager.pouchSource.peek(player, where);
    }

    private void select(Minecraft mc) {
        TC4Network.CHANNEL.sendToServer(new MsgFocusChange(hovered));
        hovered = null;
        closeRadial(mc, false);
    }

    private void closeRadial(Minecraft mc, boolean confirm) {
        if (!radialActive) return;
        if (confirm && hovered != null) TC4Network.CHANNEL.sendToServer(new MsgFocusChange(hovered));
        radialActive = false;
        hovered = null;
        if (mc.currentScreen == null && !mc.inGameHasFocus) mc.setIngameFocus();
    }

    @SubscribeEvent
    public void overlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || !Minecraft.isGuiEnabled()) return;
        ScaledResolution sr = e.getResolution();
        if (mc.currentScreen == null && radialScale > 0.0F && !foci.isEmpty()) renderRadial(mc, player, sr);
        ItemStack chest = player.inventory.armorInventory.get(2);
        if (mc.inGameHasFocus && chest.getItem() instanceof ItemHoverHarness) renderHoverHud(mc, sr, chest);
    }

    private void renderRadial(Minecraft mc, EntityPlayer player, ScaledResolution sr) {
        double sw = sr.getScaledWidth_double(), sh = sr.getScaledHeight_double();
        int mx = (int) (Mouse.getX() * sw / mc.displayWidth - sw / 2.0);
        int my = (int) (sh - Mouse.getY() * sh / mc.displayHeight - 1.0 - sh / 2.0);
        float width = 16.0F + foci.size() * 2.5F;
        ItemStack tooltip = ItemStack.EMPTY;
        GlStateManager.pushMatrix();
        GlStateManager.translate(sw / 2.0, sh / 2.0, 100.0);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        // two slowly counter-rotating rings behind the icons
        float rot = player.ticksExisted % 720 / 2.0F;
        mc.getTextureManager().bindTexture(new net.minecraft.util.ResourceLocation("thaumcraft4", "textures/misc/radial.png"));
        ring(width * 2.75F * radialScale, rot);
        mc.getTextureManager().bindTexture(new net.minecraft.util.ResourceLocation("thaumcraft4", "textures/misc/radial2.png"));
        ring(width * 2.55F * radialScale, -rot);
        ItemStack cur = held(player).getItem() instanceof ItemWandCasting w ? w.getFocusItem(held(player)) : null;
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableRescaleNormal();
        if (cur != null && !cur.isEmpty()) {
            ItemStack plain = cur.copy(); plain.setTagCompound(null);
            mc.getRenderItem().renderItemIntoGUI(plain, -8, -8);
            if (mx >= -10 && mx <= 10 && my >= -10 && my <= 10) tooltip = cur;
        }
        float currentRot = -90.0F * radialScale;
        float slice = 360.0F / foci.size();
        hovered = null;
        for (Map.Entry<String, ItemStack> en : foci.entrySet()) {
            double xx = MathHelper.cos(currentRot / 180.0F * (float) Math.PI) * width * radialScale;
            double yy = MathHelper.sin(currentRot / 180.0F * (float) Math.PI) * width * radialScale;
            currentRot += slice;
            boolean over = radialActive && Math.abs(mx - xx) <= 10 && Math.abs(my - yy) <= 10;
            if (over) { hovered = en.getKey(); tooltip = en.getValue(); }
            GlStateManager.pushMatrix();
            GlStateManager.translate(xx, yy, 0);
            float sc = over ? 1.3F : 1.0F;
            GlStateManager.scale(sc, sc, sc);
            ItemStack plain = en.getValue().copy(); plain.setTagCompound(null);
            mc.getRenderItem().renderItemIntoGUI(plain, -8, -8);
            GlStateManager.popMatrix();
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
        if (!tooltip.isEmpty()) {
            List<String> lines = new ArrayList<>(tooltip.getTooltip(player, net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL));
            int y = (int) (sh / 2.0) + 20;
            for (String s : lines) {
                int w = mc.fontRenderer.getStringWidth(s);
                Gui.drawRect((int) (sw / 2.0) - w / 2 - 2, y - 1, (int) (sw / 2.0) + w / 2 + 2, y + 9, 0xAA000000);
                mc.fontRenderer.drawStringWithShadow(s, (int) (sw / 2.0) - w / 2, y, 0xFFFFFF);
                y += 10;
            }
        }
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void ring(float size, float rot) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(rot, 0, 0, 1);
        GlStateManager.color(0.5F, 0.5F, 0.5F, 0.5F);
        float h = size / 2.0F;
        net.minecraft.client.renderer.Tessellator t = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder b = t.getBuffer();
        b.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
        b.pos(-h, h, 0).tex(0, 1).endVertex();
        b.pos(h, h, 0).tex(1, 1).endVertex();
        b.pos(h, -h, 0).tex(1, 0).endVertex();
        b.pos(-h, -h, 0).tex(0, 0).endVertex();
        t.draw();
        GlStateManager.popMatrix();
    }

    private void renderHoverHud(Minecraft mc, ScaledResolution sr, ItemStack armor) {
        int l = sr.getScaledHeight();
        int fuel = Hover.fuel(armor);
        int level = Math.round(fuel / 64.0F * 48.0F);
        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableAlpha();
        mc.getTextureManager().bindTexture(NotifyHud.PARTICLES);
        GlStateManager.color(0.0F, 1.0F, 0.75F, 1.0F);
        Gui.drawModalRectWithCustomSizedTexture(6, l / 2 + 24 - level, 224, 48 - level, 8, level, 256, 256);
        GlStateManager.color(1, 1, 1, 1);
        Gui.drawModalRectWithCustomSizedTexture(5, l / 2 - 28, 240, 0, 10, 56, 256, 256);
        if (armor.hasTagCompound() && armor.getTagCompound().getByte("hover") == 1) {
            GlStateManager.color(1, 1, 1, 0.66F);
            Gui.drawModalRectWithCustomSizedTexture(2, l / 2 - 43, 16 * ((int) (Minecraft.getSystemTime() % 700L) / 50), 32, 16, 16, 256, 256);
            GlStateManager.color(1, 1, 1, 1);
        }
        GlStateManager.enableAlpha();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemIntoGUI(new ItemStack(armor.getItem()), 2, l / 2 - 43);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }
}
