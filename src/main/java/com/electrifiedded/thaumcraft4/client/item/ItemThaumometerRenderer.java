package com.electrifiedded.thaumcraft4.client.item;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.research.ScanResult;
import com.electrifiedded.thaumcraft4.client.AspectRender;
import com.electrifiedded.thaumcraft4.items.ItemThaumometer;
import com.electrifiedded.thaumcraft4.research.ScanManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

/** TC4 ItemThaumometerRenderer: scanner.obj with a glowing screen; held in both hands in first person, the screen shows the target's name and known aspects. */
public class ItemThaumometerRenderer implements IItemRenderer {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/scanner.obj"));
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/scanner.png");
    private static final ResourceLocation SCREEN = new ResourceLocation("thaumcraft4", "textures/models/scanscreen.png");

    /** Draws both arms itself: ArchaicLib gives the off hand the same unmirrored transform as the main hand. */
    @Override
    public boolean ignoresHandSide() {
        return true;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    private static float equipped(ItemRenderer ir, float pt) {
        try {
            float prev = ObfuscationReflectionHelper.getPrivateValue(ItemRenderer.class, ir, "field_187470_g");
            float cur = ObfuscationReflectionHelper.getPrivateValue(ItemRenderer.class, ir, "field_187469_f");
            return prev + (cur - prev) * pt;
        } catch (Exception e) {
            return 1.0F;
        }
    }

    private static void quadCentered(float scale, int brightness, float opacity) {
        GlStateManager.scale(scale, scale, scale);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, brightness % 65536, brightness / 65536);
        GlStateManager.color(1, 1, 1, opacity);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(-0.5, 0.5, 0).tex(0, 1).endVertex();
        b.pos(0.5, 0.5, 0).tex(1, 1).endVertex();
        b.pos(0.5, -0.5, 0).tex(1, 0).endVertex();
        b.pos(-0.5, -0.5, 0).tex(0, 0).endVertex();
        t.draw();
        GlStateManager.disableBlend();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        boolean fp = type == ItemRenderType.EQUIPPED_FIRST_PERSON && player != null && mc.getRenderViewEntity() == player
                && mc.gameSettings.thirdPersonView == 0;
        float pt = mc.getRenderPartialTicks();
        float var7 = 0.8F;
        GlStateManager.pushMatrix();
        if (fp) {
            GlStateManager.translate(1.0F, 0.75F, -1.0F);
            GlStateManager.rotate(135.0F, 0.0F, -1.0F, 0.0F);
            float f3 = player.prevRenderArmPitch + (player.renderArmPitch - player.prevRenderArmPitch) * pt;
            float f4 = player.prevRenderArmYaw + (player.renderArmYaw - player.prevRenderArmYaw) * pt;
            GlStateManager.rotate((player.rotationPitch - f3) * 0.1F, 1, 0, 0);
            GlStateManager.rotate((player.rotationYaw - f4) * 0.1F, 0, 1, 0);
            float f1 = equipped(mc.getItemRenderer(), pt);
            GlStateManager.translate(-0.7F * var7, 0.65F * var7 + (1.0F - f1) * 1.5F, 0.9F * var7);
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.translate(0.0F, 0.0F, -0.9F * var7);
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            GlStateManager.scale(5.0F, 5.0F, 5.0F);
            mc.getTextureManager().bindTexture(player.getLocationSkin());
            RenderPlayer rp = (RenderPlayer) mc.getRenderManager().<net.minecraft.client.entity.AbstractClientPlayer>getEntityRenderObject(player);
            for (int i = 0; i < 2; i++) {
                int s = i * 2 - 1;
                GlStateManager.pushMatrix();
                GlStateManager.translate(0.0F, -0.6F, 1.1F * s);
                GlStateManager.rotate(-45 * s, 1, 0, 0);
                GlStateManager.rotate(-90.0F, 0, 0, 1);
                GlStateManager.rotate(59.0F, 0, 0, 1);
                GlStateManager.rotate(-65 * s, 0, 1, 0);
                if (rp != null) rp.renderRightArm(player);
                GlStateManager.popMatrix();
            }
            GlStateManager.popMatrix();
            GlStateManager.rotate(90.0F, 0, 0, 1);
            GlStateManager.translate(0.4F, -0.4F, 0.0F);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scale(2.0F, 2.0F, 2.0F);
        } else {
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            if (type == ItemRenderType.EQUIPPED) {
                GlStateManager.translate(1.6F, 0.3F, 2.0F);
                GlStateManager.rotate(90.0F, -1, 0, 0);
                GlStateManager.rotate(30.0F, 0, 0, -1);
            } else if (type == ItemRenderType.INVENTORY) {
                GlStateManager.rotate(60.0F, 1, 0, 0);
                GlStateManager.rotate(30.0F, 0, 0, -1);
                GlStateManager.rotate(248.0F, 0, -1, 0);
            }
        }
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(TEX);
        MODEL.renderAll();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.11F, 0.0F);
        GlStateManager.rotate(90.0F, 1, 0, 0);
        GlStateManager.rotate(90.0F, 0, 0, 1);
        int ticks = player != null ? player.ticksExisted : 0;
        java.util.Random rnd = player != null ? player.world.rand : new java.util.Random();
        mc.getTextureManager().bindTexture(SCREEN);
        quadCentered(2.5F, (int) (190.0F + MathHelper.sin(ticks - rnd.nextInt(2)) * 10.0F + 10.0F), 1.0F);
        if (fp) drawScreen(mc, player, ticks, rnd);
        GlStateManager.popMatrix();
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    private static void drawScreen(Minecraft mc, EntityPlayerSP player, int ticks, java.util.Random rnd) {
        RenderHelper.disableStandardItemLighting();
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        int j = (int) (190.0F + MathHelper.sin(ticks - rnd.nextInt(2)) * 10.0F + 10.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
        ScanResult scan = ItemThaumometer.target(player.getHeldItemMainhand(), player.world, player);
        if (scan != null) {
            AspectList aspects = null;
            GlStateManager.translate(0.0F, 0.0F, -0.01F);
            String text = "?";
            ItemStack stack = null;
            if (scan.id > 0) {
                stack = new ItemStack(Item.getItemById(scan.id), 1, scan.meta);
                if (ScanManager.hasBeenScanned(player, scan)) aspects = ScanManager.getScanAspects(scan, player.world);
            }
            if (scan.type == 2) {
                Entity e = scan.entity;
                if (e instanceof EntityItem ei) stack = ei.getItem();
                else text = e.getName();
                if (ScanManager.hasBeenScanned(player, scan)) aspects = ScanManager.getScanAspects(scan, player.world);
            }
            if (scan.type == 3 && scan.phenomena.startsWith("NODE") && ScanManager.hasBeenScanned(player, scan)) {
                net.minecraft.util.math.RayTraceResult mop = ItemThaumometer.rayTraceFromPlayer(player.world, player, true);
                if (mop != null && mop.typeOfHit == net.minecraft.util.math.RayTraceResult.Type.BLOCK
                        && player.world.getTileEntity(mop.getBlockPos()) instanceof com.electrifiedded.thaumcraft4.api.nodes.INode node) {
                    aspects = node.getAspects();
                    String t = net.minecraft.client.resources.I18n.format("nodetype." + node.getNodeType() + ".name");
                    if (node.getNodeModifier() != null) t += ", " + net.minecraft.client.resources.I18n.format("nodemod." + node.getNodeModifier() + ".name");
                    GlStateManager.pushMatrix();
                    GlStateManager.enableBlend();
                    GlStateManager.blendFunc(770, 1);
                    int sw0 = mc.fontRenderer.getStringWidth(t);
                    GlStateManager.scale(0.004F, 0.004F, 0.004F);
                    mc.fontRenderer.drawString(t, -sw0 / 2, -40, 15642134);
                    GlStateManager.disableBlend();
                    GlStateManager.blendFunc(770, 771);
                    GlStateManager.popMatrix();
                }
            }
            if (stack != null && !stack.isEmpty()) {
                try {
                    text = stack.getDisplayName();
                } catch (Exception ignored) {
                }
            }
            FontRenderer fr = mc.fontRenderer;
            if (aspects != null) {
                int posX = 0, posY = 0;
                int aa = aspects.size();
                int baseX = Math.min(5, aa) * 8;
                for (Aspect aspect : aspects.getAspectsSorted()) {
                    GlStateManager.pushMatrix();
                    GlStateManager.scale(0.0075F, 0.0075F, 0.0075F);
                    j = (int) (190.0F + MathHelper.sin(posX + ticks - rnd.nextInt(2)) * 10.0F + 10.0F);
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
                    GlStateManager.translate(0, 0, 0.01);
                    AspectRender.drawTag(-baseX + posX * 16, -8 + posY * 16, aspect, aspects.getAmount(aspect), false);
                    GlStateManager.popMatrix();
                    if (++posX >= 5 - posY) {
                        posX = 0;
                        posY++;
                        aa -= 5 - posY;
                        baseX = Math.min(5 - posY, aa) * 8;
                    }
                }
            }
            if (text == null) text = "?";
            if (!text.isEmpty()) {
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 1);
                GlStateManager.translate(0.0F, -0.25F, 0.0F);
                int sw = fr.getStringWidth(text);
                float scale = 0.005F;
                if (sw > 90) scale -= 2.5E-5F * (sw - 90);
                GlStateManager.scale(scale, scale, scale);
                fr.drawString(text, -sw / 2, 0, 0xFFFFFF);
                GlStateManager.disableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.popMatrix();
            }
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        RenderHelper.enableGUIStandardItemLighting();
    }
}
