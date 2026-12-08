package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneBore;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneBoreBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 TileArcaneBoreRenderer / TileArcaneBoreBaseRenderer + ModelBore, ModelBoreBase, ModelBoreEmit. */
public class TileArcaneBoreRenderer extends TileEntitySpecialRenderer<TileArcaneBore> {
    static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/models/Bore.png");
    static final ResourceLocation VORTEX = new ResourceLocation("thaumcraft4", "textures/misc/vortex.png");
    static final Bore BORE = new Bore();
    static final Emit EMIT = new Emit();
    static final BaseModel BASE = new BaseModel();

    private static ModelRenderer box(ModelBase m, int u, int v, float x, float y, float z, int w, int h, int d, float px, float py, float pz, int tw, int th) {
        ModelRenderer r = new ModelRenderer(m, u, v);
        r.addBox(x, y, z, w, h, d);
        r.setRotationPoint(px, py, pz);
        r.setTextureSize(tw, th);
        r.mirror = true;
        return r;
    }

    static class Bore extends ModelBase {
        final ModelRenderer base, side1, side2, cross, front, mid;

        Bore() {
            textureWidth = 128;
            textureHeight = 64;
            base = box(this, 0, 32, -6, 0, -6, 12, 2, 12, 0, 0, 0, 64, 32);
            side1 = box(this, 0, 0, -2, 2, -5.5F, 4, 8, 1, 0, 0, 0, 64, 32);
            side2 = box(this, 0, 0, -2, 2, 4.5F, 4, 8, 1, 0, 0, 0, 64, 32);
            cross = box(this, 0, 48, -1, -1, -6, 2, 2, 12, 0, 8, 0, 64, 32);
            front = box(this, 30, 14, 4, -2.5F, -2.5F, 4, 5, 5, 0, 8, 0, 64, 32);
            mid = box(this, 0, 14, -2, -4, -4, 6, 8, 8, 0, 8, 0, 64, 32);
        }

        void renderBase() { base.render(0.0625F); side1.render(0.0625F); side2.render(0.0625F); cross.render(0.0625F); }
        void renderNozzle() { front.render(0.0625F); mid.render(0.0625F); }
    }

    static class Emit extends ModelBase {
        final ModelRenderer knob, cross1, cross3, cross2, rod;

        Emit() {
            textureWidth = 128;
            textureHeight = 64;
            knob = box(this, 66, 0, -2, 12, -2, 4, 4, 4, 0, 0, 0, 128, 64);
            cross1 = box(this, 56, 16, -2, 0, -2, 4, 1, 4, 0, 8, 0, 128, 64);
            cross3 = box(this, 56, 16, -2, 0, -2, 4, 1, 4, 0, 0, 0, 128, 64);
            cross2 = box(this, 56, 24, -3, 4, -3, 6, 1, 6, 0, 0, 0, 128, 64);
            rod = box(this, 56, 0, -1, 1, -1, 2, 11, 2, 0, 0, 0, 128, 64);
        }

        void render(boolean focus) {
            if (focus) knob.render(0.0625F);
            cross1.render(0.0625F); cross3.render(0.0625F); cross2.render(0.0625F); rod.render(0.0625F);
        }
    }

    static class BaseModel extends ModelBase {
        final ModelRenderer base1, base2, mid, p1, p2, p3, p4, n1, n2;

        BaseModel() {
            textureWidth = 128;
            textureHeight = 64;
            base1 = box(this, 64, 24, -8, 0, -8, 16, 2, 16, 0, 0, 0, 128, 64);
            base2 = box(this, 64, 24, -8, 0, -8, 16, 2, 16, 0, 14, 0, 128, 64);
            mid = box(this, 84, 42, -2.5F, 0, -2.5F, 5, 12, 5, 0, 2, 0, 128, 64);
            p2 = box(this, 64, 42, -2, 0, -2, 4, 12, 4, -5, 2, -5, 128, 64);
            p3 = box(this, 64, 42, -2, 0, -2, 4, 12, 4, -5, 2, 5, 128, 64);
            p4 = box(this, 64, 42, -2, 0, -2, 4, 12, 4, 5, 2, 5, 128, 64);
            p1 = box(this, 64, 42, -2, 0, -2, 4, 12, 4, 5, 2, -5, 128, 64);
            n1 = box(this, 106, 42, 2.5F, -2, -2, 5, 4, 4, 0, 8, 0, 128, 64);
            n2 = box(this, 106, 51, 7, -2.5F, -2.5F, 1, 5, 5, 0, 8, 0, 128, 64);
        }

        void render() { for (ModelRenderer r : new ModelRenderer[]{base1, base2, mid, p2, p3, p4, p1}) r.render(0.0625F); }
        void renderNozzle() { n1.render(0.0625F); n2.render(0.0625F); }
    }

    /** TC4 UtilsFX.renderQuadCenteredFromTexture(vortex.png, scale, 1,1,1, 200 light, blend 771, alpha) lying in the XY plane */
    private static void vortex(float scale, float alpha) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(VORTEX);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 200.0F, 200.0F);
        GlStateManager.color(1, 1, 1, alpha);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        float h = scale / 2;
        b.pos(-h, h, 0).tex(0, 1).endVertex();
        b.pos(h, h, 0).tex(1, 1).endVertex();
        b.pos(h, -h, 0).tex(1, 0).endVertex();
        b.pos(-h, -h, 0).tex(0, 0).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.color(1, 1, 1, 1);
    }

    @Override
    public void render(TileArcaneBore bore, double x, double y, double z, float fq, int destroyStage, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
        GlStateManager.rotate(bore.rotX - bore.vRadX + fq * bore.speedX, 0, 1, 0);
        GlStateManager.pushMatrix();
        if (bore.baseOrientation.getIndex() == 0) GlStateManager.rotate(180.0F, 0, 0, 1);
        GlStateManager.translate(0.0F, -0.5F, 0.0F);
        BORE.renderBase();
        GlStateManager.popMatrix();
        GlStateManager.rotate(bore.rotZ - bore.vRadZ + fq * bore.speedZ, 0, 0, 1);
        GlStateManager.pushMatrix();
        GlStateManager.rotate(90.0F, 0, 0, 1);
        GlStateManager.translate(0.0F, -0.5F, 0.0F);
        BORE.renderNozzle();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.rotate(bore.topRotation, 0, 1, 0);
        GlStateManager.translate(0.0F, 0.5F, 0.0F);
        EMIT.render(bore.hasFocus);
        GlStateManager.popMatrix();
        float ticks = (mc.getRenderViewEntity() == null ? 0 : mc.getRenderViewEntity().ticksExisted) % 45 + fq;
        float[][] vs = {{-0.17F, 0.4F, 1.0F, -1, 10}, {-0.21F, 0.3F, 0.8F, 1, 10}, {-0.25F, 0.2F, 0.8F, -1, -10}};
        for (float[] v : vs) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, v[0], 0.0F);
            GlStateManager.rotate(-90.0F, 1, 0, 0);
            GlStateManager.rotate(v[3] * ticks * 8.0F, 0, 0, 1);
            GlStateManager.rotate(v[4], 0, 1, 0);
            vortex(v[1], v[2]);
            GlStateManager.popMatrix();
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    public static class Base extends TileEntitySpecialRenderer<TileArcaneBoreBase> {
        @Override
        public void render(TileArcaneBoreBase bore, double x, double y, double z, float fq, int destroyStage, float alpha) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.translate((float) x + 0.5F, (float) y, (float) z + 0.5F);
            GlStateManager.pushMatrix();
            BASE.render();
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            float rot = switch (bore.orientation.getIndex()) { case 2 -> 90.0F; case 3 -> 270.0F; case 4 -> 180.0F; default -> 0.0F; };
            GlStateManager.rotate(rot, 0, 1, 0);
            BASE.renderNozzle();
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
        }
    }

    /** inventory form of the base (meta 4) and the bore (meta 5), see BlockWoodenDeviceRenderer.renderInventoryBlock */
    public static void renderItem(boolean bore) {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(180.0F, 0, 1, 0);
        GlStateManager.translate(-0.5F, bore ? -0.75F : -0.5F, -0.5F);
        Object dummy = bore ? new TileArcaneBore() : new TileArcaneBoreBase();
        TileEntitySpecialRenderer r = TileEntityRendererDispatcher.instance.getRenderer((net.minecraft.tileentity.TileEntity) dummy);
        if (r != null) r.render((net.minecraft.tileentity.TileEntity) dummy, 0, 0, 0, 0.0F, -1, 1.0F);
        GlStateManager.popMatrix();
    }
}
