package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.golems.EntityGolemBase;
import com.electrifiedded.thaumcraft4.entities.golems.GolemUtils;
import com.electrifiedded.thaumcraft4.entities.golems.ItemGolemBell;
import com.electrifiedded.thaumcraft4.entities.golems.Marker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * TC4 RenderEventHandler.renderMarkedBlocks (simplified): holding a golem bell (or any item with "markers") shows the marked block faces as
 * pulsing coloured squares (white-pulse = any colour), the six faces of a marked air block, the golem home, and lines golem -> marker.
 */
@SideOnly(Side.CLIENT)
public final class MarkerOverlay {
    public static final MarkerOverlay INSTANCE = new MarkerOverlay();

    private MarkerOverlay() {}

    @SubscribeEvent
    public void render(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.player;
        if (p == null || mc.world == null) return;
        ItemStack stack = p.getHeldItem(EnumHand.MAIN_HAND);
        if (!(stack.getItem() instanceof ItemGolemBell) || !stack.hasTagCompound() || !stack.getTagCompound().hasKey("markers")) return;
        Entity golem = null;
        int gid = ItemGolemBell.getGolemId(stack);
        if (gid > -1) golem = mc.world.getEntityByID(gid);
        if (!(golem instanceof EntityGolemBase)) golem = null;
        List<Marker> markers = ItemGolemBell.getMarkers(stack);
        BlockPos home = ItemGolemBell.getGolemHomeCoords(stack);
        int homeFace = ItemGolemBell.getGolemHomeFace(stack);
        float pt = e.getPartialTicks();
        double ix = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt, iy = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt,
                iz = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt;
        float time = (float) (System.nanoTime() / 30000000L) % 32767.0F;
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GlStateManager.translate(-ix, -iy, -iz);
        Tessellator ts = Tessellator.getInstance();
        BufferBuilder b = ts.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        if (golem != null && home != null && homeFace > -1 && p.getDistanceSq(home) < 4096.0) {
            EnumFacing f = EnumFacing.byIndex(homeFace);
            square(b, home.getX() + 0.5 + f.getXOffset() * 0.51, home.getY() + 0.5 + f.getYOffset() * 0.51, home.getZ() + 0.5 + f.getZOffset() * 0.51, f, 0.5, 0.4F, 1.0F, 0.4F, 0.35F);
        }
        for (Marker m : markers) {
            if (m.dim != mc.world.provider.getDimension()) continue;
            EnumFacing f = EnumFacing.byIndex(m.side);
            double x = m.x + f.getXOffset(), y = m.y + f.getYOffset(), z = m.z + f.getZOffset();
            if (p.getDistanceSq(x, y, z) >= 4096.0) continue;
            float r, g, bl;
            if (m.color == -1) {
                r = MathHelper.sin(time / 12.0F + m.side) * 0.2F + 0.8F;
                g = MathHelper.sin(time / 14.0F + m.side) * 0.2F + 0.8F;
                bl = MathHelper.sin(time / 16.0F + m.side) * 0.2F + 0.8F;
            } else {
                int c = GolemUtils.colors[m.color & 15];
                r = (c >> 16 & 255) / 255.0F; g = (c >> 8 & 255) / 255.0F; bl = (c & 255) / 255.0F;
            }
            double pulse = 0.4 + MathHelper.sin(time / 6.0F) * 0.05;
            square(b, m.x + 0.5 + f.getXOffset() * 0.51, m.y + 0.5 + f.getYOffset() * 0.51, m.z + 0.5 + f.getZOffset() * 0.51, f, pulse, r, g, bl, 0.45F);
            if (mc.world.isAirBlock(new BlockPos(m.x, m.y, m.z))) {
                for (EnumFacing a : EnumFacing.values())
                    square(b, m.x + 0.5 + a.getXOffset() * 0.49, m.y + 0.5 + a.getYOffset() * 0.49, m.z + 0.5 + a.getZOffset() * 0.49, a, 0.5, r, g, bl, 0.15F);
            }
        }
        ts.draw();
        if (golem != null && TC4Config.golemLinkQuality > 3) {
            double gx = golem.lastTickPosX + (golem.posX - golem.lastTickPosX) * pt, gy = golem.lastTickPosY + (golem.posY - golem.lastTickPosY) * pt + golem.height / 2,
                    gz = golem.lastTickPosZ + (golem.posZ - golem.lastTickPosZ) * pt;
            GL11.glLineWidth(2.0F);
            b.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
            for (Marker m : markers) {
                if (m.dim != mc.world.provider.getDimension()) continue;
                EnumFacing f = EnumFacing.byIndex(m.side);
                double x = m.x + 0.5 + f.getXOffset() * 0.5, y = m.y + 0.5 + f.getYOffset() * 0.5, z = m.z + 0.5 + f.getZOffset() * 0.5;
                if (p.getDistanceSq(x, y, z) >= 4096.0) continue;
                int c = m.color == -1 ? 0xFFFFFF : GolemUtils.colors[m.color & 15];
                float r = (c >> 16 & 255) / 255.0F, g = (c >> 8 & 255) / 255.0F, bl = (c & 255) / 255.0F;
                b.pos(gx, gy, gz).color(r, g, bl, 0.1F).endVertex();
                b.pos(x, y, z).color(r, g, bl, 0.6F).endVertex();
            }
            ts.draw();
        }
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    /** a square of half-size h centred on (cx,cy,cz), facing along f */
    private static void square(BufferBuilder b, double cx, double cy, double cz, EnumFacing f, double h, float r, float g, float bl, float a) {
        double[] u, v;
        switch (f.getAxis()) {
            case X -> { u = new double[]{0, h, 0}; v = new double[]{0, 0, h}; }
            case Y -> { u = new double[]{h, 0, 0}; v = new double[]{0, 0, h}; }
            default -> { u = new double[]{h, 0, 0}; v = new double[]{0, h, 0}; }
        }
        b.pos(cx - u[0] - v[0], cy - u[1] - v[1], cz - u[2] - v[2]).color(r, g, bl, a).endVertex();
        b.pos(cx + u[0] - v[0], cy + u[1] - v[1], cz + u[2] - v[2]).color(r, g, bl, a).endVertex();
        b.pos(cx + u[0] + v[0], cy + u[1] + v[1], cz + u[2] + v[2]).color(r, g, bl, a).endVertex();
        b.pos(cx - u[0] + v[0], cy - u[1] + v[1], cz - u[2] + v[2]).color(r, g, bl, a).endVertex();
    }
}
