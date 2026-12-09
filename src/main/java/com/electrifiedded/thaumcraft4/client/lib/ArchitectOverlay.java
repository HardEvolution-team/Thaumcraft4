package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.api.IArchitect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * TC4 REHWandHandler.handleArchitectOverlay: with an IArchitect item in hand (wand with an architect-upgraded focus, elemental shovel)
 * the blocks the next use would affect glow as a translucent pulsing overlay. Simplified: outer faces only, flat colour (no connected texture).
 */
@SideOnly(Side.CLIENT)
public final class ArchitectOverlay {
    public static final ArchitectOverlay INSTANCE = new ArchitectOverlay();
    private int lastHash;
    private ArrayList<BlockPos> blocks = new ArrayList<>();
    private final Set<BlockPos> set = new HashSet<>();

    private ArchitectOverlay() {}

    @SubscribeEvent
    public void render(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.player;
        if (p == null || mc.world == null) return;
        RayTraceResult t = mc.objectMouseOver;
        if (t == null || t.typeOfHit != RayTraceResult.Type.BLOCK) return;
        ItemStack stack = p.getHeldItem(EnumHand.MAIN_HAND);
        if (!(stack.getItem() instanceof IArchitect af)) return;
        BlockPos pos = t.getBlockPos();
        int side = t.sideHit.getIndex();
        int hc = (pos.hashCode() * 31 + side) * 31 + p.ticksExisted / 5;
        if (hc != lastHash) {
            lastHash = hc;
            ArrayList<BlockPos> l = af.getArchitectBlocks(stack, mc.world, pos.getX(), pos.getY(), pos.getZ(), side, p);
            blocks = l == null ? new ArrayList<>() : l;
            set.clear();
            set.addAll(blocks);
        }
        if (blocks.isEmpty()) return;
        float pt = e.getPartialTicks();
        double ix = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt;
        double iy = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt;
        double iz = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt;
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GlStateManager.translate(-ix, -iy, -iz);
        int ticks = p.ticksExisted;
        Tessellator ts = Tessellator.getInstance();
        BufferBuilder b = ts.getBuffer();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (BlockPos c : blocks) {
            float r = MathHelper.sin(ticks / 2.0F + c.getX()) * 0.2F + 0.3F;
            float g = MathHelper.sin(ticks / 3.0F + c.getY()) * 0.2F + 0.3F;
            float bl = MathHelper.sin(ticks / 4.0F + c.getZ()) * 0.2F + 0.8F;
            double x0 = c.getX() - 0.001, y0 = c.getY() - 0.001, z0 = c.getZ() - 0.001;
            double x1 = c.getX() + 1.001, y1 = c.getY() + 1.001, z1 = c.getZ() + 1.001;
            if (!set.contains(c.down())) face(b, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r, g, bl);
            if (!set.contains(c.up())) face(b, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, r, g, bl);
            if (!set.contains(c.north())) face(b, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, r, g, bl);
            if (!set.contains(c.south())) face(b, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, bl);
            if (!set.contains(c.west())) face(b, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r, g, bl);
            if (!set.contains(c.east())) face(b, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, r, g, bl);
        }
        ts.draw();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    private static void face(BufferBuilder b, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz,
                             double dx, double dy, double dz, float r, float g, float bl) {
        b.pos(ax, ay, az).color(r, g, bl, 0.3F).endVertex();
        b.pos(bx, by, bz).color(r, g, bl, 0.3F).endVertex();
        b.pos(cx, cy, cz).color(r, g, bl, 0.3F).endVertex();
        b.pos(dx, dy, dz).color(r, g, bl, 0.3F).endVertex();
    }
}
