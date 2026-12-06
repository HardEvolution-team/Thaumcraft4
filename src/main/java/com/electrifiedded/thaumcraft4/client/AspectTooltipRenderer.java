package com.electrifiedded.thaumcraft4.client;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Mouse;

/** TC4 renderAspectsInGui: aspects of the hovered slot (scanned objects only) with Shift (or always, config showTags). */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Side.CLIENT)
public final class AspectTooltipRenderer {
    static final ResourceLocation BACK = new ResourceLocation(Reference.MOD_ID, "textures/aspects/_back.png");
    static final ResourceLocation UNKNOWN = new ResourceLocation(Reference.MOD_ID, "textures/aspects/_unknown.png");

    private AspectTooltipRenderer() {}

    @SubscribeEvent
    public static void draw(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (!(e.getGui() instanceof GuiContainer) || GuiScreen.isShiftKeyDown() == TC4Config.showTags || Mouse.isGrabbed()) return;
        Minecraft mc = Minecraft.getMinecraft();
        Slot slot = ((GuiContainer) e.getGui()).getSlotUnderMouse();
        if (mc.player == null || slot == null || !slot.getHasStack()) return;
        if (!ScanManager.isObjectScanned(mc.player, slot.getStack())) return;
        AspectList tags = AspectGenerator.getAspects(slot.getStack());
        if (tags == null || tags.size() == 0) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, 400);
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        int index = 0;
        for (Aspect tag : tags.getAspectsSortedAmount()) {
            int x = e.getMouseX() + 17 + index * 18 - 8;
            int y = e.getMouseY() + 7 - 33 - 8;
            mc.getTextureManager().bindTexture(BACK);
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x - 2, y - 2, 0);
            GlStateManager.scale(1.25, 1.25, 1);
            AspectRender.quad(0, 0, 16, 16);
            GlStateManager.popMatrix();
            if (KnowledgeCap.get(mc.player).hasDiscoveredAspect(tag)) {
                AspectRender.drawTag(x, y, tag, tags.getAmount(tag), true);
            } else {
                mc.getTextureManager().bindTexture(UNKNOWN);
                GlStateManager.color(1, 1, 1, 1);
                AspectRender.quad(x, y, 16, 16);
            }
            index++;
        }
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }
}
