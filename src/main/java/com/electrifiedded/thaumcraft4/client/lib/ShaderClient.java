package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

/** TC4 post-effects (death gaze desaturation, blurred vision, unnatural hunger, sun scorned) + warp vignette. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Side.CLIENT)
public final class ShaderClient {
    private static final String[] NAMES = {"desaturate", "blur", "hunger", "sunscorned"};
    private static final ShaderGroup[] groups = new ShaderGroup[4];
    private static int w, h;
    private static float vignette;
    private static final ResourceLocation VIGNETTE = new ResourceLocation(Reference.MOD_ID, "textures/misc/vignette.png");

    private ShaderClient() {}

    private static Potion[] potions() {
        return new Potion[]{TC4Potions.DEATH_GAZE, TC4Potions.BLURRED_VISION, TC4Potions.UNNATURAL_HUNGER, TC4Potions.SUN_SCORNED};
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) { for (int i = 0; i < 4; i++) drop(i); return; }
        Potion[] ps = potions();
        for (int i = 0; i < 4; i++) {
            boolean on = ps[i] != null && mc.player.isPotionActive(ps[i]) && OpenGlHelper.shadersSupported;
            if (on && groups[i] == null) {
                try {
                    groups[i] = new ShaderGroup(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), new ResourceLocation(Reference.MOD_ID, "shaders/post/" + NAMES[i] + ".json"));
                    groups[i].createBindFramebuffers(mc.displayWidth, mc.displayHeight);
                } catch (Exception ex) { groups[i] = null; }
            } else if (!on && groups[i] != null) drop(i);
        }
        if (ps[0] != null && mc.player.isPotionActive(ps[0])) WarpClient.warpVignette = Math.max(WarpClient.warpVignette, 10);
    }

    private static void drop(int i) {
        if (groups[i] != null) { groups[i].deleteShaderGroup(); groups[i] = null; }
    }

    @SubscribeEvent
    public static void overlay(RenderGameOverlayEvent.Pre e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        boolean any = false;
        for (ShaderGroup g : groups) if (g != null) any = true;
        if (any) {
            if (mc.displayWidth != w || mc.displayHeight != h) {
                for (ShaderGroup g : groups) if (g != null) g.createBindFramebuffers(mc.displayWidth, mc.displayHeight);
                w = mc.displayWidth; h = mc.displayHeight;
            }
            GlStateManager.matrixMode(GL11.GL_TEXTURE);
            GlStateManager.loadIdentity();
            for (ShaderGroup g : groups) {
                if (g == null) continue;
                GlStateManager.pushMatrix();
                try { g.render(e.getPartialTicks()); } catch (Exception ex) { }
                GlStateManager.popMatrix();
            }
            mc.getFramebuffer().bindFramebuffer(true);
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        }
        // vignette: slowly fades in while a warp event timer runs, and out afterwards (TC4 0.01 lerp)
        float target = WarpClient.warpVignette > 0 ? 1.0F : 0.0F;
        vignette += (target - vignette) * 0.01F;
        if (vignette > 0.002F && mc.player != null) {
            float b = vignette * (1.0F + MathHelper.sin(mc.player.ticksExisted / 2.0F) * 0.1F);
            int sw = e.getResolution().getScaledWidth(), sh = e.getResolution().getScaledHeight();
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            GlStateManager.color(b, b, b, 1.0F);
            mc.getTextureManager().bindTexture(VIGNETTE);
            Tessellator t = Tessellator.getInstance();
            t.getBuffer().begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
            t.getBuffer().pos(0, sh, -90).tex(0, 1).endVertex();
            t.getBuffer().pos(sw, sh, -90).tex(1, 1).endVertex();
            t.getBuffer().pos(sw, 0, -90).tex(1, 0).endVertex();
            t.getBuffer().pos(0, 0, -90).tex(0, 0).endVertex();
            t.draw();
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        }
    }
}
