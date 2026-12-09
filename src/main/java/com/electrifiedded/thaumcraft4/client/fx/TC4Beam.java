package com.electrifiedded.thaumcraft4.client.fx;

import com.electrifiedded.thaumcraft4.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.util.function.Supplier;

/** TC4 FXBeamWand/FXBeamBore: three textured scrolling quads from a source to a target, kept alive by repeated update() calls. */
public class TC4Beam extends TC4Fx.P {
    private static final ResourceLocation[] TEX = new ResourceLocation[4];

    static {
        TEX[0] = new ResourceLocation(Reference.MOD_ID, "textures/misc/beam.png");
        for (int i = 1; i < 4; i++) TEX[i] = new ResourceLocation(Reference.MOD_ID, "textures/misc/beam" + i + ".png");
    }

    private final Supplier<Vec3d> source;
    public double tX, tY, tZ;
    public int type;
    public float endMod = 1.0F;
    public boolean reverse;
    public int impact;
    private float size, prevSize;

    public TC4Beam(World w, Supplier<Vec3d> source, double tx, double ty, double tz, int color, int type, boolean reverse, int age) {
        super(w, source.get().x, source.get().y, source.get().z);
        this.source = source;
        this.tX = tx; this.tY = ty; this.tZ = tz;
        this.r = (color >> 16 & 255) / 255.0F; this.g = (color >> 8 & 255) / 255.0F; this.b = (color & 255) / 255.0F;
        this.type = type; this.reverse = reverse; this.max = age;
    }

    public void update(double x, double y, double z) {
        tX = x; tY = y; tZ = z;
        if (max - age < 4) age = max - 4;
    }

    @Override
    public void tick() {
        if (impact > 0) impact--;
        if (age++ >= max) dead = true;
        prevSize = size;
        size = Math.min(age / 4.0F, 1.0F);
    }

    @Override public int layer() { return 2; }

    @Override
    public void custom(float pt, double ix, double iy, double iz) {
        Vec3d s = source.get();
        double dx = s.x - tX, dy = s.y - tY, dz = s.z - tZ;
        float length = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
        float yaw = (float) (Math.atan2(dx, dz) * 180.0 / Math.PI), pitch = (float) (Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI);
        float sz = prevSize + (size - prevSize) * pt;
        float op = max - age <= 4 ? 0.4F - (4 - (max - age)) * 0.1F : 0.4F;
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(TEX[type & 3]);
        GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        float slide = mc.player.ticksExisted + pt;
        if (reverse) slide = -slide;
        float scroll = -slide * 0.2F - MathHelper.floor(-slide * 0.1F);
        float rot = (world.getTotalWorldTime() % 72 * 5) + 5 * pt;
        GlStateManager.pushMatrix();
        GlStateManager.translate(s.x - ix, s.y - iy, s.z - iz);
        GlStateManager.rotate(90.0F, 1, 0, 0);
        GlStateManager.rotate(180.0F + yaw, 0, 0, -1);
        GlStateManager.rotate(pitch, 1, 0, 0);
        GlStateManager.rotate(rot, 0, 1, 0);
        double w0 = -0.15 * sz, w1 = 0.15 * sz, e0 = w0 * endMod, e1 = w1 * endMod;
        for (int t = 0; t < 3; t++) {
            double l = length * sz, v0 = -1.0F + scroll + t / 3.0F, v1 = l + v0;
            GlStateManager.rotate(60.0F, 0, 1, 0);
            BufferBuilder bb = Tessellator.getInstance().getBuffer();
            bb.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
            bb.pos(e0, l, 0).tex(1, v1).color(r, g, b, op).endVertex();
            bb.pos(w0, 0, 0).tex(1, v0).color(r, g, b, op).endVertex();
            bb.pos(w1, 0, 0).tex(0, v0).color(r, g, b, op).endVertex();
            bb.pos(e1, l, 0).tex(0, v1).color(r, g, b, op).endVertex();
            Tessellator.getInstance().draw();
        }
        GlStateManager.popMatrix();
        GlStateManager.color(1, 1, 1, 1);
    }

    /** the wand tip of a player (first person: lower right of the view, third person: hand height) */
    public static Vec3d handPos(EntityPlayer p) {
        boolean me = p == Minecraft.getMinecraft().getRenderViewEntity() && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0;
        double off = me ? 0.0 : p.height / 2.0F + 0.25;
        double side = p.getPrimaryHand() == EnumHandSide.RIGHT ? 1 : -1;
        double yawR = Math.toRadians(p.rotationYaw);
        Vec3d look = p.getLook(1.0F);
        return new Vec3d(p.posX - Math.cos(yawR) * 0.066 * side + look.x * 0.3, p.posY + off - 0.06 + look.y * 0.3,
                p.posZ - Math.sin(yawR) * 0.04 + look.z * 0.3);
    }

    /** TC4 proxy.beamCont: reuse or spawn the player's wand beam */
    public static TC4Beam wand(World w, EntityPlayer p, double tx, double ty, double tz, int type, int color, boolean reverse, float endMod, TC4Beam prev, int impact) {
        if (prev != null && !prev.dead) {
            prev.update(tx, ty, tz); prev.endMod = endMod; prev.impact = impact;
            return prev;
        }
        TC4Beam b = new TC4Beam(w, () -> handPos(p), tx, ty, tz, color, type, reverse, 8);
        b.endMod = endMod; b.impact = impact;
        TC4Fx.add(b);
        return b;
    }

    /** TC4 proxy.beamBore: beam from a fixed source */
    public static TC4Beam bore(World w, double sx, double sy, double sz, double tx, double ty, double tz, int type, int color, boolean reverse, float endMod, TC4Beam prev, int impact) {
        if (prev != null && !prev.dead) {
            prev.update(tx, ty, tz); prev.endMod = endMod; prev.impact = impact;
            return prev;
        }
        Vec3d s = new Vec3d(sx, sy, sz);
        TC4Beam b = new TC4Beam(w, () -> s, tx, ty, tz, color, type, reverse, 8);
        b.endMod = endMod; b.impact = impact;
        TC4Fx.add(b);
        return b;
    }
}
