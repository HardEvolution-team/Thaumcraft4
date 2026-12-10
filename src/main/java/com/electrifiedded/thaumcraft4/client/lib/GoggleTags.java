package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.api.IGoggles;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IAspectContainer;
import com.electrifiedded.thaumcraft4.research.KnowledgeCap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.awt.Color;

/**
 * TC4 RenderEventHandler.blockHighlight + drawTagsOnContainer: while wearing Goggles of Revealing (IGoggles.showIngamePopups), the aspects
 * inside the looked-at container (jar, crucible, alembic, ...) float next to the block as tag icons with their amounts.
 */
@SideOnly(Side.CLIENT)
public final class GoggleTags {
    public static final GoggleTags INSTANCE = new GoggleTags();
    private static final ResourceLocation UNKNOWN = new ResourceLocation("thaumcraft4", "textures/aspects/_unknown.png");
    private float tagscale;

    private GoggleTags() {}

    private static boolean wearing(EntityPlayer p) {
        ItemStack head = p.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        return head.getItem() instanceof IGoggles g && g.showIngamePopups(head, p);
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (tagscale > 0.0F) tagscale -= 0.005F;
        EntityPlayer player = mc.player;
        if (player == null || mc.world == null || !wearing(player)) return;
        RayTraceResult t = mc.objectMouseOver;
        if (t == null || t.typeOfHit != RayTraceResult.Type.BLOCK) return;
        BlockPos pos = t.getBlockPos();
        TileEntity te = mc.world.getTileEntity(pos);
        if (te instanceof net.minecraft.tileentity.TileEntityNote n) {
            drawText(pos.getX(), pos.getY() + 1, pos.getZ(), e.getPartialTicks(), "Note: " + n.note, player);
            return;
        }
        if (!(te instanceof IAspectContainer c) || c.getAspects() == null || c.getAspects().size() == 0) return;
        boolean above = mc.world.isAirBlock(pos.up());
        float shift = te instanceof com.electrifiedded.thaumcraft4.tiles.TileWandPedestal ? 0.6F : 0.0F;
        if (tagscale < 0.3F) tagscale += 0.031F - tagscale / 10.0F;
        EnumFacing dir = above ? EnumFacing.UP : t.sideHit;
        // full-bright and a clean colour/blend state: the last TESR/translucent draw leaves its lightmap behind (grey tags)
        float lx = net.minecraft.client.renderer.OpenGlHelper.lastBrightnessX, ly = net.minecraft.client.renderer.OpenGlHelper.lastBrightnessY;
        net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GlStateManager.disableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.alphaFunc(org.lwjgl.opengl.GL11.GL_GREATER, 0.003921569F);
        draw(pos.getX(), pos.getY() + (above ? 0.4F : 0.0F) + shift, pos.getZ(), c.getAspects(), dir, e.getPartialTicks(), player);
        GlStateManager.alphaFunc(org.lwjgl.opengl.GL11.GL_GREATER, 0.1F);
        net.minecraft.client.renderer.OpenGlHelper.setLightmapTextureCoords(net.minecraft.client.renderer.OpenGlHelper.lightmapTexUnit, lx, ly);
    }

    /** TC4 drawTextInAir: shadowed label billboarded above the block */
    private void drawText(double x, double y, double z, float pt, String text, EntityPlayer player) {
        Minecraft mc = Minecraft.getMinecraft();
        double ipx = player.prevPosX + (player.posX - player.prevPosX) * pt, ipy = player.prevPosY + (player.posY - player.prevPosY) * pt,
                ipz = player.prevPosZ + (player.posZ - player.prevPosZ) * pt;
        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.translate(-ipx + x + 0.5, -ipy + y + 0.5, -ipz + z + 0.5);
        GlStateManager.rotate((float) (Math.atan2(ipx - (x + 0.5), ipz - (z + 0.5)) * 180.0 / Math.PI) + 180.0F, 0, 1, 0);
        GlStateManager.rotate(180.0F, 0, 0, 1);
        GlStateManager.scale(0.02F, 0.02F, 0.02F);
        int sw = mc.fontRenderer.getStringWidth(text);
        GlStateManager.enableBlend();
        mc.fontRenderer.drawString(text, 1 - sw / 2, 1, 1118481);
        GlStateManager.translate(0.0, 0.0, -0.1);
        mc.fontRenderer.drawString(text, -sw / 2, 0, 16777215);
        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }

    private void draw(double x, double y, double z, AspectList tags, EnumFacing dir, float pt, EntityPlayer player) {
        Minecraft mc = Minecraft.getMinecraft();
        double ipx = player.prevPosX + (player.posX - player.prevPosX) * pt, ipy = player.prevPosY + (player.posY - player.prevPosY) * pt,
                ipz = player.prevPosZ + (player.posZ - player.prevPosZ) * pt;
        int rowsize = 5, current = 0, left = tags.size();
        float shifty = 0.0F;
        for (Aspect tag : tags.getAspects()) {
            int div = Math.min(left, rowsize);
            if (current >= rowsize) {
                current = 0;
                shifty -= tagscale * 1.05F;
                left -= rowsize;
                if (left < rowsize) div = left % rowsize;
            }
            float shift = (current - div / 2.0F + 0.5F) * tagscale * 4.0F * tagscale;
            Color color = new Color(tag.getColor());
            GlStateManager.pushMatrix();
            GlStateManager.disableDepth();
            GlStateManager.translate(-ipx + x + 0.5 + tagscale * 2.0F * dir.getXOffset(), -ipy + y - shifty + 0.5 + tagscale * 2.0F * dir.getYOffset(),
                    -ipz + z + 0.5 + tagscale * 2.0F * dir.getZOffset());
            float xd = (float) (ipx - (x + 0.5)), zd = (float) (ipz - (z + 0.5));
            GlStateManager.rotate((float) (Math.atan2(xd, zd) * 180.0 / Math.PI) + 180.0F, 0, 1, 0);
            GlStateManager.translate(shift, 0.0, 0.0);
            GlStateManager.rotate(180.0F, 0, 0, 1);
            GlStateManager.scale(tagscale, tagscale, tagscale);
            boolean known = KnowledgeCap.get(player).hasDiscoveredAspect(tag);
            mc.getTextureManager().bindTexture(known ? tag.getImage() : UNKNOWN);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 0.75F);
            com.electrifiedded.thaumcraft4.client.AspectRender.quad(-0.5, -0.5, 1.0, 1.0);
            GlStateManager.color(1, 1, 1, 1);
            if (tags.getAmount(tag) >= 0) {
                String am = "" + tags.getAmount(tag);
                GlStateManager.scale(0.04F, 0.04F, 0.04F);
                GlStateManager.translate(0.0, 6.0, -0.1);
                int sw = mc.fontRenderer.getStringWidth(am);
                mc.fontRenderer.drawString(am, 14 - sw, 1, 1118481);
                GlStateManager.translate(0.0, 0.0, -0.1);
                mc.fontRenderer.drawString(am, 13 - sw, 0, 16777215);
            }
            GlStateManager.enableDepth();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            current++;
        }
    }
}
