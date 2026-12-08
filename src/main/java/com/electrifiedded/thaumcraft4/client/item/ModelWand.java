package com.electrifiedded.thaumcraft4.client.item;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** TC4 ModelWand: rod + caps (+ sceptre/staff extra caps), focus cube, sceptre ring runes, primal staff runes. */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = com.electrifiedded.thaumcraft4.Reference.MOD_ID, value = net.minecraftforge.fml.relauncher.Side.CLIENT)
public class ModelWand extends ModelBase {
    private static final ResourceLocation FOCUS_TEX = new ResourceLocation("thaumcraft4", "textures/models/wand.png");
    private static final ResourceLocation SCRIPT = new ResourceLocation("thaumcraft4", "textures/misc/script.png");
    private final ModelRenderer rod, focus, cap, capBottom;

    public ModelWand() {
        textureWidth = 32;
        textureHeight = 32;
        cap = box(0, 0, -1, -1, -1, 2, 2, 2, 0);
        capBottom = box(0, 0, -1, -1, -1, 2, 2, 2, 20);
        rod = box(0, 8, -1, -1, -1, 2, 18, 2, 2);
        focus = box(0, 0, -3, -6, -3, 6, 6, 6, 0);
    }

    private ModelRenderer box(int u, int v, float x, float y, float z, int w, int h, int d, float py) {
        ModelRenderer m = new ModelRenderer(this, u, v);
        m.addBox(x, y, z, w, h, d);
        m.setRotationPoint(0, py, 0);
        m.setTextureSize(64, 32);
        m.mirror = true;
        return m;
    }

    private static void light(int j) {
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j % 65536, j / 65536);
    }

    public void render(ItemStack stack) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemWandCasting wand = (ItemWandCasting) stack.getItem();
        ItemStack focusStack = wand.getFocusItem(stack);
        ItemFocusBasic f = wand.getFocus(stack);
        EntityPlayer player = mc.player;
        int ticks = player != null ? player.ticksExisted : 0;
        boolean staff = wand.isStaff(stack);
        boolean sceptre = wand.isSceptre(stack);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        mc.getTextureManager().bindTexture(wand.getRod(stack).getTexture());
        GlStateManager.pushMatrix();
        if (staff) GlStateManager.translate(0, 0.2, 0);
        GlStateManager.pushMatrix();
        boolean glow = wand.getRod(stack).isGlowing();
        if (glow) light((int) (200.0F + MathHelper.sin(ticks) * 5.0F + 5.0F));
        if (staff) {
            GlStateManager.translate(0, -0.1, 0);
            GlStateManager.scale(1.2, 2.0, 1.2);
        }
        rod.render(0.0625F);
        if (glow) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.popMatrix();

        mc.getTextureManager().bindTexture(wand.getCap(stack).getTexture());
        GlStateManager.pushMatrix();
        if (staff) GlStateManager.scale(1.3, 1.1, 1.3);
        else GlStateManager.scale(1.2, 1.0, 1.2);
        if (sceptre) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(1.3, 1.3, 1.3);
            cap.render(0.0625F);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.translate(0, 0.3, 0);
            GlStateManager.scale(1.0, 0.66, 1.0);
            cap.render(0.0625F);
            GlStateManager.popMatrix();
        } else {
            cap.render(0.0625F);
        }
        if (staff) {
            GlStateManager.translate(0, 0.225, 0);
            GlStateManager.pushMatrix();
            GlStateManager.scale(1.0, 0.66, 1.0);
            cap.render(0.0625F);
            GlStateManager.popMatrix();
            GlStateManager.translate(0, 0.65, 0);
        }
        capBottom.render(0.0625F);
        GlStateManager.popMatrix();

        if (f != null) {
            IIcon orn = f.getOrnament(focusStack);
            if (orn != null) {
                mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
                GlStateManager.pushMatrix();
                GlStateManager.rotate(180.0F, 1, 0, 0);
                for (int i = 0; i < 2; i++) {
                    GlStateManager.pushMatrix();
                    if (i == 1) GlStateManager.rotate(90.0F, 0, 1, 0);
                    GlStateManager.translate(-0.25F, -0.1F, 0.0275F);
                    GlStateManager.scale(0.5, 0.5, 0.5);
                    flat(real(orn));
                    GlStateManager.popMatrix();
                }
                GlStateManager.popMatrix();
            }
            float alpha = 0.95F;
            IIcon depth = f.getFocusDepthLayerIcon(focusStack);
            if (depth != null) {
                GlStateManager.pushMatrix();
                if (staff) {
                    GlStateManager.translate(0.0F, -0.15F, 0.0F);
                    GlStateManager.scale(0.165, 0.1765, 0.165);
                } else {
                    GlStateManager.translate(0.0F, -0.09F, 0.0F);
                    GlStateManager.scale(0.16, 0.16, 0.16);
                }
                mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
                cube(real(depth));
                GlStateManager.popMatrix();
                alpha = 0.6F;
            }
            mc.getTextureManager().bindTexture(FOCUS_TEX);
            GlStateManager.pushMatrix();
            if (staff) {
                GlStateManager.translate(0.0F, -0.0475F, 0.0F);
                GlStateManager.scale(0.525, 0.5525, 0.525);
            } else {
                GlStateManager.scale(0.5, 0.5, 0.5);
            }
            Color c = new Color(f.getFocusColor(focusStack));
            GlStateManager.color(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, alpha);
            light((int) (195.0F + MathHelper.sin(ticks / 3.0F) * 10.0F + 10.0F));
            focus.render(0.0625F);
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }

        if (sceptre || wand.hasRunes(stack)) {
            light(200);
            GlStateManager.blendFunc(770, 1);
            GlStateManager.depthMask(false);
            mc.getTextureManager().bindTexture(SCRIPT);
            if (sceptre) {
                for (int r = 0; r < 10; r++) {
                    GlStateManager.pushMatrix();
                    GlStateManager.rotate(36 * r + ticks, 0, 1, 0);
                    drawRune(0.16, -0.01F, -0.125, r, ticks);
                    GlStateManager.popMatrix();
                }
            }
            if (wand.hasRunes(stack)) {
                GlStateManager.pushMatrix();
                for (int r = 0; r < 4; r++) {
                    GlStateManager.rotate(90.0F, 0, 1, 0);
                    for (int a = 0; a < 14; a++) drawRune(0.36 + a * 0.14, -0.01F, -0.08, (a + r * 3) % 16, ticks);
                }
                GlStateManager.popMatrix();
            }
            GlStateManager.depthMask(true);
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color(1, 1, 1, 1);
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.popMatrix();
    }

    private static void drawRune(double x, double y, double z, int rune, int ticks) {
        float r = MathHelper.sin((ticks + rune * 5) / 5.0F) * 0.1F + 0.88F;
        float g = MathHelper.sin((ticks + rune * 5) / 7.0F) * 0.1F + 0.63F;
        float alpha = MathHelper.sin((ticks + rune * 5) / 10.0F) * 0.2F;
        GlStateManager.pushMatrix();
        GlStateManager.rotate(90.0F, 0, 0, 1);
        GlStateManager.translate(x, y, z);
        float u0 = 0.0625F * rune, u1 = u0 + 0.0625F;
        double s = 0.06 + alpha / 40.0F;
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        float a = alpha + 0.6F;
        b.pos(-s, s, 0).tex(u1, 1).color(r, g, 0.2F, a).endVertex();
        b.pos(s, s, 0).tex(u1, 0).color(r, g, 0.2F, a).endVertex();
        b.pos(s, -s, 0).tex(u0, 0).color(r, g, 0.2F, a).endVertex();
        b.pos(-s, -s, 0).tex(u0, 1).color(r, g, 0.2F, a).endVertex();
        t.draw();
        GlStateManager.popMatrix();
    }

    private static final String[] FOCUS_TEXTURES = {"focus_hellbat_orn", "focus_trade_orn", "focus_warding_orn",
            "focus_pech_depth", "focus_portablehole_depth", "focus_primal_depth", "focus_warding_depth"};

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public static void stitch(net.minecraftforge.client.event.TextureStitchEvent.Pre e) {
        for (String n : FOCUS_TEXTURES) e.getMap().registerSprite(new ResourceLocation("thaumcraft4", "items/" + n));
    }

    /** Lib icons from registerIcon are name-only (UV 0..1 = the whole atlas): resolve the real atlas sprite. */
    private static IIcon real(IIcon i) {
        String n = i.getIconName();
        if (n.indexOf(':') >= 0 && n.indexOf('/') < 0) n = n.replace(":", ":items/");
        net.minecraft.client.renderer.texture.TextureAtlasSprite sp = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(n);
        return new com.electrifiedded.archaiclib.v1710.client.ArchaicIcon(sp);
    }

    /** Ornament: flat double-sided sprite in the 0..1 square (1.7 renderItemIn2D without the edge strips). */
    private static void flat(IIcon i) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        GlStateManager.disableCull();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(0, 0, 0).tex(i.getMaxU(), i.getMaxV()).endVertex();
        b.pos(1, 0, 0).tex(i.getMinU(), i.getMaxV()).endVertex();
        b.pos(1, 1, 0).tex(i.getMinU(), i.getMinV()).endVertex();
        b.pos(0, 1, 0).tex(i.getMaxU(), i.getMinV()).endVertex();
        t.draw();
        GlStateManager.enableCull();
    }

    /** Depth layer: unit cube centred on the origin with the icon on all faces (TC4 BlockRenderer.drawFaces). */
    private static void cube(IIcon i) {
        float u0 = i.getMinU(), u1 = i.getMaxU(), v0 = i.getMinV(), v1 = i.getMaxV();
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        double[][] faces = {
                {-.5, -.5, -.5, .5, -.5, -.5, .5, .5, -.5, -.5, .5, -.5},
                {-.5, .5, .5, .5, .5, .5, .5, -.5, .5, -.5, -.5, .5},
                {-.5, -.5, .5, -.5, -.5, -.5, -.5, .5, -.5, -.5, .5, .5},
                {.5, .5, .5, .5, .5, -.5, .5, -.5, -.5, .5, -.5, .5},
                {-.5, -.5, .5, .5, -.5, .5, .5, -.5, -.5, -.5, -.5, -.5},
                {-.5, .5, -.5, .5, .5, -.5, .5, .5, .5, -.5, .5, .5}};
        float[][] uv = {{u0, v1}, {u1, v1}, {u1, v0}, {u0, v0}};
        for (double[] q : faces)
            for (int k = 0; k < 4; k++) b.pos(q[k * 3], q[k * 3 + 1], q[k * 3 + 2]).tex(uv[k][0], uv[k][1]).endVertex();
        GlStateManager.disableCull();
        t.draw();
        GlStateManager.enableCull();
    }
}
