package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.nodes.INode;
import com.electrifiedded.thaumcraft4.api.nodes.IRevealer;
import com.electrifiedded.thaumcraft4.api.nodes.NodeModifier;
import com.electrifiedded.thaumcraft4.api.nodes.NodeType;
import com.electrifiedded.thaumcraft4.items.ItemThaumometer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

/**
 * TC4 TileNodeRenderer: camera-facing animated strips of misc/nodes.png (32x32 frames; row 0 = aspect layer,
 * rows 1-6 = core per node type), one rotating layer per aspect in its colour and blend. Visible with Goggles
 * (IRevealer helmet, through walls) or a held Thaumometer looking roughly at it; otherwise a faint purple shimmer.
 * The wand drain beam comes with the wands (stage 6).
 */
public class TileNodeRenderer extends TileEntitySpecialRenderer<TileEntity> {
    public static final ResourceLocation NODETEX = new ResourceLocation("thaumcraft4", "textures/misc/nodes.png");
    private static final int FRAMES = 32;

    @Override
    public boolean isGlobalRenderer(TileEntity te) {
        return true; // goggles show nodes through walls; keep drawing when the block is off screen
    }

    @Override
    public void render(TileEntity tile, double x, double y, double z, float partialTicks, int destroyStage, float alphaIn) {
        if (!(tile instanceof INode node)) return;
        Minecraft mc = Minecraft.getMinecraft();
        Entity viewer = mc.getRenderViewEntity();
        if (viewer == null) return;
        double viewDistance = 64.0;
        boolean visible = false, depthIgnore = false;
        float size = 1.0F;
        if (tile instanceof com.electrifiedded.thaumcraft4.tiles.TileJarNode) {
            // TC4: a jarred node is always visible, smaller and a bit lower (TileJarRenderer translate -0.1)
            visible = true;
            size = 0.7F;
            y -= 0.1;
        } else if (viewer instanceof EntityPlayer p) {
            ItemStack head = p.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
            if (!head.isEmpty() && head.getItem() instanceof IRevealer r && r.showNodes(head, p)) {
                visible = true;
                depthIgnore = true;
            } else if ((p.getHeldItemMainhand().getItem() instanceof ItemThaumometer || p.getHeldItemOffhand().getItem() instanceof ItemThaumometer)
                    && isVisibleTo(0.44F, p, tile.getPos().getX(), tile.getPos().getY(), tile.getPos().getZ())) {
                visible = true;
                depthIgnore = true;
                viewDistance = 48.0;
            }
        }
        renderNode(viewer, viewDistance, visible, depthIgnore, size, x, y, z, tile.getPos().getX(), node.getAspects(), node.getNodeType(),
                node.getNodeModifier(), partialTicks);
        if (tile instanceof com.electrifiedded.thaumcraft4.tiles.TileNode tn && tn.drainEntity != null && tn.drainCollision != null) {
            if (!(tn.drainEntity instanceof EntityPlayer dp) || !dp.isHandActive()) {
                tn.stopDrain();
                return;
            }
            int iiud = dp.getItemInUseMaxCount();
            float f10 = net.minecraft.util.math.MathHelper.sin(iiud / 10.0F) * 10.0F;
            float pitch = dp.prevRotationPitch + (dp.rotationPitch - dp.prevRotationPitch) * partialTicks;
            float yaw = dp.prevRotationYaw + (dp.rotationYaw - dp.prevRotationYaw) * partialTicks;
            Vec3d v = new Vec3d(-0.1, -0.1, 0.5).rotatePitch(-pitch * (float) Math.PI / 180.0F).rotateYaw(-yaw * (float) Math.PI / 180.0F)
                    .rotateYaw(-f10 * 0.01F).rotatePitch(-f10 * 0.015F);
            double sx = dp.prevPosX + (dp.posX - dp.prevPosX) * partialTicks + v.x;
            double sy = dp.prevPosY + (dp.posY - dp.prevPosY) * partialTicks + v.y + (dp == mc.player ? 0.0 : dp.getEyeHeight());
            double sz = dp.prevPosZ + (dp.posZ - dp.prevPosZ) * partialTicks + v.z;
            BlockPos np = tile.getPos();
            drawFloatyLine(x + 0.5, y + 0.5, z + 0.5, sx - (np.getX() + 0.5), sy - (np.getY() + 0.5), sz - (np.getZ() + 0.5),
                    np.getX() + 0.5, np.getY() + 0.5, np.getZ() + 0.5, tn.color.getRGB(), -0.02F, Math.min(iiud, 10) / 10.0F, 0.15F);
        }
    }

    private static final net.minecraft.util.ResourceLocation WISPY = new net.minecraft.util.ResourceLocation("thaumcraft4", "textures/misc/wispy.png");

    /**
     * TC4 UtilsFX.drawFloatyLine: two crossed wavy ribbons from (rx,ry,rz) camera-relative end point towards an offset (dx,dy,dz);
     * (wx,wy,wz) = world end point (seeds the wave like TC4). Link quality 16 = TC4 default golem_link_quality.
     */
    public static void drawFloatyLine(double rx, double ry, double rz, double dc1x, double dc1y, double dc1z, double wx, double wy, double wz,
                                      int color, float speed, float distance, float width) {
        final float q = 16.0F;
        GlStateManager.pushMatrix();
        GlStateManager.translate(rx, ry, rz);
        float time = (float) (System.nanoTime() / 30000000L);
        java.awt.Color co = new java.awt.Color(color);
        float r = co.getRed() / 255.0F, g = co.getGreen() / 255.0F, b = co.getBlue() / 255.0F;
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 1);
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        Minecraft.getMinecraft().getTextureManager().bindTexture(WISPY);
        float dist = (float) Math.sqrt(dc1x * dc1x + dc1y * dc1y + dc1z * dc1z);
        float length = Math.round(dist) * (q / 2.0F);
        net.minecraft.client.renderer.Tessellator t = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder buf = t.getBuffer();
        for (int pass = 0; pass < 2 && length > 0; pass++) {
            buf.begin(5, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX_COLOR);
            for (int i = 0; i <= length * distance; i++) {
                float f2 = i / length;
                float f3 = 1.0F - Math.abs(i - length / 2.0F) / (length / 2.0F);
                float ph = dist * (1.0F - f2) * q / 2.0F - time % 32767.0F / 5.0F;
                double dx = dc1x + net.minecraft.util.math.MathHelper.sin((float) ((wz % 16.0 + ph) / 4.0)) * 0.5F * f3;
                double dy = dc1y + net.minecraft.util.math.MathHelper.sin((float) ((wx % 16.0 + ph) / 3.0)) * 0.5F * f3;
                double dz = dc1z + net.minecraft.util.math.MathHelper.sin((float) ((wy % 16.0 + ph) / 2.0)) * 0.5F * f3;
                float u = (1.0F - f2) * dist - time * speed;
                if (pass == 0) {
                    buf.pos(dx * f2, dy * f2 - width, dz * f2).tex(u, 1).color(r, g, b, f3).endVertex();
                    buf.pos(dx * f2, dy * f2 + width, dz * f2).tex(u, 0).color(r, g, b, f3).endVertex();
                } else {
                    buf.pos(dx * f2 - width, dy * f2, dz * f2).tex(u, 1).color(r, g, b, f3).endVertex();
                    buf.pos(dx * f2 + width, dy * f2, dz * f2).tex(u, 0).color(r, g, b, f3).endVertex();
                }
            }
            t.draw();
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.enableCull();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    /**
     * @param x,y,z camera-relative block corner; {@code seed} offsets the animation frame (TC4 used the block x)
     */
    public static void renderNode(Entity viewer, double viewDistance, boolean visible, boolean depthIgnore, float size, double x, double y, double z,
                                  int seed, AspectList aspects, NodeType type, NodeModifier mod, float partialTicks) {
        long nt = System.nanoTime();
        Minecraft.getMinecraft().getTextureManager().bindTexture(NODETEX);
        double cx = x + 0.5, cy = y + 0.5, cz = z + 0.5;
        int frame = (int) Math.floorMod(nt / 40000000L + seed, (long) FRAMES);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        savedX = OpenGlHelper.lastBrightnessX; savedY = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003921569F);
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.disableCull();
        if (aspects.size() > 0 && visible) {
            double distance = Math.sqrt(cx * cx + cy * cy + cz * cz);
            if (distance > viewDistance) {
                restore(false);
                return;
            }
            float alpha = (float) ((viewDistance - distance) / viewDistance);
            if (mod != null) {
                switch (mod) {
                    case BRIGHT -> alpha *= 1.5F;
                    case PALE -> alpha *= 0.66F;
                    case FADING -> alpha *= MathHelper.sin(viewer.ticksExisted / 3.0F) * 0.25F + 0.33F;
                }
            }
            if (depthIgnore) GlStateManager.disableDepth();
            long time = nt / 5000000L;
            float bscale = 0.25F, rad = (float) (Math.PI * 2);
            int count = 0;
            float scale, angle = 0.0F, average = 0.0F;
            for (Aspect aspect : aspects.getAspects()) {
                if (aspect.getBlend() == 771) alpha *= 1.5F;
                average += aspects.getAmount(aspect);
                GlStateManager.blendFunc(770, aspect.getBlend());
                scale = MathHelper.sin(viewer.ticksExisted / (14.0F - count)) * bscale + bscale * 2.0F;
                scale = 0.2F + scale * (aspects.getAmount(aspect) / 50.0F);
                scale *= size;
                angle = (float) (time % (5000 + 500L * count)) / (5000.0F + 500 * count) * rad;
                renderFacingStrip(cx, cy, cz, angle, scale, alpha / Math.max(1.0F, aspects.size() / 2.0F), 0, frame, aspect.getColor());
                count++;
                if (aspect.getBlend() == 771) alpha /= 1.5F;
            }
            average /= aspects.size();
            scale = (0.1F + average / 150.0F) * size;
            int strip = 1;
            switch (type) {
                case NORMAL -> GlStateManager.blendFunc(770, 1);
                case UNSTABLE -> { GlStateManager.blendFunc(770, 1); strip = 6; angle = 0.0F; }
                case DARK -> { GlStateManager.blendFunc(770, 771); strip = 2; }
                case TAINTED -> { GlStateManager.blendFunc(770, 771); strip = 5; }
                case PURE -> { GlStateManager.blendFunc(770, 1); strip = 4; }
                case HUNGRY -> { scale *= 0.75F; GlStateManager.blendFunc(770, 1); strip = 3; }
            }
            renderFacingStrip(cx, cy, cz, angle, scale, alpha, strip, frame, 0xFFFFFF);
            restore(depthIgnore);
        } else {
            GlStateManager.blendFunc(770, 1);
            renderFacingStrip(cx, cy, cz, 0.0F, 0.5F, 0.1F, 1, frame, 0xFFFFFF);
            restore(false);
        }
    }

    private static float savedX, savedY;

    private static void restore(boolean depthIgnore) {
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, savedX, savedY);
        if (depthIgnore) GlStateManager.enableDepth();
        GlStateManager.enableCull();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    /** Rodrigues rotation of v around unit axis k. */
    private static Vec3d rotate(Vec3d v, Vec3d k, float angle) {
        double c = Math.cos(angle), s = Math.sin(angle);
        Vec3d kxv = k.crossProduct(v);
        double kdv = k.dotProduct(v) * (1 - c);
        return new Vec3d(v.x * c + kxv.x * s + k.x * kdv, v.y * c + kxv.y * s + k.y * kdv, v.z * c + kxv.z * s + k.z * kdv);
    }

    /** TC4 UtilsFX.renderFacingStrip with camera-relative centre (px, py, pz). */
    public static void renderFacingStrip(double px, double py, double pz, float angle, float scale, float alpha, int strip, int frame, int color) {
        float arX = ActiveRenderInfo.getRotationX(), arZ = ActiveRenderInfo.getRotationZ(), arYZ = ActiveRenderInfo.getRotationYZ();
        float arXY = ActiveRenderInfo.getRotationXY(), arXZ = ActiveRenderInfo.getRotationXZ();
        Vec3d v1 = new Vec3d(-arX * scale - arYZ * scale, -arXZ * scale, -arZ * scale - arXY * scale);
        Vec3d v2 = new Vec3d(-arX * scale + arYZ * scale, arXZ * scale, -arZ * scale + arXY * scale);
        Vec3d v3 = new Vec3d(arX * scale + arYZ * scale, arXZ * scale, arZ * scale + arXY * scale);
        Vec3d v4 = new Vec3d(arX * scale - arYZ * scale, -arXZ * scale, arZ * scale - arXY * scale);
        if (angle != 0.0F) {
            // spin in the billboard plane (around its normal). TC4 spun around the feet->node line, which is off the view
            // axis for anything not dead centre and tilted the strip into a flat ellipse ("a 2D texture turning oddly")
            Vec3d q = v1.subtract(v3).crossProduct(v2.subtract(v4));
            if (q.lengthSquared() > 1.0E-12) {
                q = q.normalize();
                v1 = rotate(v1, q, angle);
                v2 = rotate(v2, q, angle);
                v3 = rotate(v3, q, angle);
                v4 = rotate(v4, q, angle);
            }
        }
        float f2 = (float) frame / FRAMES, f3 = (frame + 1.0F) / FRAMES, f4 = (float) strip / FRAMES, f5 = (strip + 1.0F) / FRAMES;
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255, a = MathHelper.clamp((int) (alpha * 255.0F), 0, 255);
        Tessellator tes = Tessellator.getInstance();
        BufferBuilder buf = tes.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        buf.pos(px + v1.x, py + v1.y, pz + v1.z).tex(f3, f5).color(r, g, b, a).endVertex();
        buf.pos(px + v2.x, py + v2.y, pz + v2.z).tex(f3, f4).color(r, g, b, a).endVertex();
        buf.pos(px + v3.x, py + v3.y, pz + v3.z).tex(f2, f4).color(r, g, b, a).endVertex();
        buf.pos(px + v4.x, py + v4.y, pz + v4.z).tex(f2, f5).color(r, g, b, a).endVertex();
        tes.draw();
    }

    /** TC4 UtilsFX.isVisibleTo: is the block within the view cone (fov + half the FOV setting, radians as in TC4)? */
    public static boolean isVisibleTo(float fov, Entity ent, double x, double y, double z) {
        double dist = ent.getDistance(x, y, z);
        if (dist < 2.0) return true;
        Minecraft mc = Minecraft.getMinecraft();
        double vT = fov + mc.gameSettings.fovSetting / 2.0F;
        double rD = 400;
        float f1 = MathHelper.cos(-ent.rotationYaw * 0.01745329F - 3.141593F);
        float f3 = MathHelper.sin(-ent.rotationYaw * 0.01745329F - 3.141593F);
        float f5 = -MathHelper.cos(-ent.rotationPitch * 0.01745329F);
        float f7 = MathHelper.sin(-ent.rotationPitch * 0.01745329F);
        double lx = f3 * f5, ly = f7, lz = f1 * f5;
        double dx = x + 0.5 - ent.posX, dy = y + 0.5 - ent.posY - ent.getEyeHeight(), dz = z + 0.5 - ent.posZ;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double angle = Math.acos((dx / len * lx + dy / len * ly + dz / len * lz));
        return angle < vT && mc.gameSettings.thirdPersonView == 0 && dist < rD || mc.gameSettings.thirdPersonView > 0 && dist < rD;
    }
}
