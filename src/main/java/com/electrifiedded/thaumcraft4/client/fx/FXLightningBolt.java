package com.electrifiedded.thaumcraft4.client.fx;

import com.electrifiedded.thaumcraft4.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * TC4 FXLightningBolt (ported): the fractal bolt geometry is FXLightningBoltCommon verbatim; the original was an EntityFX that flushed the
 * particle tessellator, here the live bolts are ticked and drawn from RenderWorldLastEvent.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Side.CLIENT)
public class FXLightningBolt {
    private static final List<FXLightningBolt> BOLTS = new ArrayList<>();
    private static final ResourceLocation LARGE = new ResourceLocation(Reference.MOD_ID, "textures/misc/p_large.png");
    private static final ResourceLocation SMALL = new ResourceLocation(Reference.MOD_ID, "textures/misc/p_small.png");

    private int type = 0;
    private float width = 0.03F;
    private final FXLightningBoltCommon main;
    private final World world;

    public FXLightningBolt(World world, double x1, double y1, double z1, double x, double y, double z, long seed, int duration, float multi, int speed) {
        this.world = world;
        main = new FXLightningBoltCommon(world, x1, y1, z1, x, y, z, seed, duration, multi, speed);
    }

    public FXLightningBolt(World world, double x1, double y1, double z1, double x, double y, double z, long seed, int duration, float multi) {
        this(world, x1, y1, z1, x, y, z, seed, duration, multi, 1);
    }

    public void defaultFractal() { main.defaultFractal(); }
    public void fractal(int splits, float amount, float splitchance, float splitlength, float splitangle) { main.fractal(splits, amount, splitchance, splitlength, splitangle); }
    public void setType(int type) { this.type = type; main.type = type; }
    public void setMultiplier(float m) { main.multiplier = m; }
    public void setWidth(float m) { width = m; }

    public void finalizeBolt() {
        main.finalizeBolt();
        synchronized (BOLTS) { BOLTS.add(this); }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        synchronized (BOLTS) {
            for (Iterator<FXLightningBolt> it = BOLTS.iterator(); it.hasNext(); ) {
                FXLightningBolt b = it.next();
                if (Minecraft.getMinecraft().world != b.world) { it.remove(); continue; }
                b.main.onUpdate();
                if (b.main.particleAge >= b.main.particleMaxAge) it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void render(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity view = mc.getRenderViewEntity();
        if (view == null || BOLTS.isEmpty()) return;
        float pt = e.getPartialTicks();
        double ix = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt, iy = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt,
                iz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;
        float yaw = view.rotationYaw, pitch = view.rotationPitch;
        float cosyaw = (float) Math.cos(Math.toRadians(yaw)), sinyaw = (float) Math.sin(Math.toRadians(yaw));
        float cospitch = (float) Math.cos(Math.toRadians(pitch)), sinsinpitch = (float) Math.sin(Math.toRadians(pitch)) * sinyaw;
        float cossinpitch = (float) Math.sin(Math.toRadians(pitch)) * cosyaw;
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.color(1, 1, 1, 1);
        synchronized (BOLTS) {
            for (FXLightningBolt b : BOLTS) b.draw(mc, view, ix, iy, iz, pt, cosyaw, cospitch, sinyaw, cossinpitch);
        }
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.popMatrix();
    }

    private void draw(Minecraft mc, Entity view, double ix, double iy, double iz, float pt, float cosyaw, float cospitch, float sinyaw, float cossinpitch) {
        if (view.getDistance(main.start.x, main.start.y, main.start.z) > (mc.gameSettings.fancyGraphics ? 100 : 50)) return;
        float r, g, bl, ma = 1.0F;
        boolean add = true;
        switch (type) {
            case 0 -> { r = 0.6F; g = 0.3F; bl = 0.6F; }
            case 1 -> { r = 0.6F; g = 0.6F; bl = 0.1F; }
            case 2 -> { r = 0.1F; g = 0.1F; bl = 0.6F; }
            case 3 -> { r = 0.1F; g = 1.0F; bl = 0.1F; }
            case 4 -> { r = 0.6F; g = 0.1F; bl = 0.1F; }
            case 5 -> { r = 0.6F; g = 0.2F; bl = 0.6F; add = false; }
            default -> { r = 0.75F; g = 1.0F; bl = 1.0F; ma = 0.2F; add = false; }
        }
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, add ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        mc.getTextureManager().bindTexture(LARGE);
        bolt(ix, iy, iz, pt, cosyaw, cospitch, sinyaw, cossinpitch, 0, ma, r, g, bl);
        switch (type) {
            case 0 -> { r = 1.0F; g = 0.6F; bl = 1.0F; }
            case 1 -> { r = 1.0F; g = 1.0F; bl = 0.1F; }
            case 2 -> { r = 0.1F; g = 0.1F; bl = 1.0F; }
            case 3 -> { r = 0.1F; g = 0.6F; bl = 0.1F; }
            case 4 -> { r = 1.0F; g = 0.1F; bl = 0.1F; }
            case 5 -> { r = 0.0F; g = 0.0F; bl = 0.0F; }
            default -> { r = 0.75F; g = 1.0F; bl = 1.0F; }
        }
        mc.getTextureManager().bindTexture(SMALL);
        bolt(ix, iy, iz, pt, cosyaw, cospitch, sinyaw, cossinpitch, 1, ma, r, g, bl);
    }

    private void bolt(double ix, double iy, double iz, float pt, float cosyaw, float cospitch, float sinyaw, float cossinpitch, int pass, float ma, float r, float g, float bl) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        WRVector3 playervec = new WRVector3(sinyaw * -cospitch, -cossinpitch / cosyaw, cosyaw * cospitch);
        float boltage = main.particleAge >= 0 ? (float) main.particleAge / main.particleMaxAge : 0.0F;
        float mainalpha = pass == 0 ? (1.0F - boltage) * 0.4F : 1.0F - boltage * 0.5F;
        int renderlength = (int) ((main.particleAge + pt + (int) (main.length * 3.0F)) / (int) (main.length * 3.0F) * main.numsegments0);
        net.minecraft.entity.player.EntityPlayer pl = Minecraft.getMinecraft().player;
        for (FXLightningBoltCommon.Segment s : main.segments) {
            if (s.segmentno > renderlength) continue;
            double dx = pl.posX - s.startpoint.point.x, dy = pl.posY - s.startpoint.point.y, dz = pl.posZ - s.startpoint.point.z;
            float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            float w = width * (dist / 5.0F + 1.0F) * (1.0F + s.light) * 0.5F;
            WRVector3 diff1 = WRVector3.crossProduct(playervec, s.prevdiff).scale(w / s.sinprev);
            WRVector3 diff2 = WRVector3.crossProduct(playervec, s.nextdiff).scale(w / s.sinnext);
            WRVector3 sv = s.startpoint.point, ev = s.endpoint.point;
            float rx1 = (float) (sv.x - ix), ry1 = (float) (sv.y - iy), rz1 = (float) (sv.z - iz);
            float rx2 = (float) (ev.x - ix), ry2 = (float) (ev.y - iy), rz2 = (float) (ev.z - iz);
            float a = mainalpha * s.light;
            v(bb, rx2 - diff2.x, ry2 - diff2.y, rz2 - diff2.z, 0.5, 0.0, r, g, bl, a);
            v(bb, rx1 - diff1.x, ry1 - diff1.y, rz1 - diff1.z, 0.5, 0.0, r, g, bl, a);
            v(bb, rx1 + diff1.x, ry1 + diff1.y, rz1 + diff1.z, 0.5, 1.0, r, g, bl, a);
            v(bb, rx2 + diff2.x, ry2 + diff2.y, rz2 + diff2.z, 0.5, 1.0, r, g, bl, a);
            if (s.next == null) {
                WRVector3 re = s.endpoint.point.copy().add(s.diff.copy().normalize().scale(w));
                float rx3 = (float) (re.x - ix), ry3 = (float) (re.y - iy), rz3 = (float) (re.z - iz);
                v(bb, rx3 - diff2.x, ry3 - diff2.y, rz3 - diff2.z, 0.0, 0.0, r, g, bl, a);
                v(bb, rx2 - diff2.x, ry2 - diff2.y, rz2 - diff2.z, 0.5, 0.0, r, g, bl, a);
                v(bb, rx2 + diff2.x, ry2 + diff2.y, rz2 + diff2.z, 0.5, 1.0, r, g, bl, a);
                v(bb, rx3 + diff2.x, ry3 + diff2.y, rz3 + diff2.z, 0.0, 1.0, r, g, bl, a);
            }
            if (s.prev == null) {
                WRVector3 re = s.startpoint.point.copy().sub(s.diff.copy().normalize().scale(w));
                float rx3 = (float) (re.x - ix), ry3 = (float) (re.y - iy), rz3 = (float) (re.z - iz);
                v(bb, rx1 - diff1.x, ry1 - diff1.y, rz1 - diff1.z, 0.5, 0.0, r, g, bl, a);
                v(bb, rx3 - diff1.x, ry3 - diff1.y, rz3 - diff1.z, 0.0, 0.0, r, g, bl, a);
                v(bb, rx3 + diff1.x, ry3 + diff1.y, rz3 + diff1.z, 0.0, 1.0, r, g, bl, a);
                v(bb, rx1 + diff1.x, ry1 + diff1.y, rz1 + diff1.z, 0.5, 1.0, r, g, bl, a);
            }
        }
        t.draw();
    }

    private static void v(BufferBuilder bb, double x, double y, double z, double u, double vv, float r, float g, float b, float a) {
        bb.pos(x, y, z).tex(u, vv).color(r, g, b, a).endVertex();
    }
}
