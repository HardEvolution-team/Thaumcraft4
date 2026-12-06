package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.archaiclib.client.model.LegacyObjModel;
import com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

/** TC4 TileAlchemyFurnaceAdvancedRenderer: adv_alch_furnace.obj (base + 4 tanks), essentia level windows, flames and the goo on top. */
public class TileAlchemyFurnaceAdvancedRenderer extends TileEntitySpecialRenderer<TileAlchemyFurnaceAdvanced> {
    private static final LegacyObjModel MODEL = LegacyObjModel.load(new ResourceLocation("thaumcraft4", "textures/models/adv_alch_furnace.obj"));
    private static final ResourceLocation BASE = new ResourceLocation("thaumcraft4", "textures/models/alch_furnace.png");
    private static final ResourceLocation BASE_ON = new ResourceLocation("thaumcraft4", "textures/models/alch_furnace_on.png");
    private static final ResourceLocation TANK = new ResourceLocation("thaumcraft4", "textures/models/alch_furnace_tank.png");
    private static final ResourceLocation TANK_ON = new ResourceLocation("thaumcraft4", "textures/models/alch_furnace_tank_on.png");

    private static TextureAtlasSprite sprite(String name) {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(name);
    }

    @Override
    public void render(TileAlchemyFurnaceAdvanced tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        TextureAtlasSprite goo = sprite("thaumcraft4:blocks/fluxgoo"), metal = sprite("thaumcraft4:blocks/metalbase"), fire = sprite("minecraft:blocks/fire_layer_0");
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GlStateManager.rotate(90.0F, -1, 0, 0);
        GlStateManager.color(1, 1, 1, 1);
        bindTexture(tile.heat <= 100 ? BASE : BASE_ON);
        MODEL.renderPart("Base");
        bindTexture(tile.vis <= 0 ? TANK : TANK_ON);
        for (int a = 0; a < 4; a++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90 * a, 0, 0, 1);
            MODEL.renderPart("Tank");
            GlStateManager.popMatrix();
        }
        if (tile.vis > 0) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.5F, -0.5F, 1.1F);
            GlStateManager.rotate(180.0F, 0, 1, 0);
            quad(goo, 190, 0.0F);
            GlStateManager.popMatrix();
            float f = 1.0F - (float) tile.vis / tile.maxVis;
            for (int a = 0; a < 4; a++) {
                GlStateManager.pushMatrix();
                GlStateManager.pushMatrix();
                GlStateManager.rotate(90 * a, 0, 0, 1);
                GlStateManager.rotate(90.0F, -1, 0, 0);
                GlStateManager.translate(0.85F, -1.8F, -1.4F);
                GlStateManager.scale(0.3, 0.6, 1.0);
                quad(metal, 150, 0.0F);
                GlStateManager.translate(0.0F, 0.0F, -0.01F);
                quad(goo, 190, f);
                GlStateManager.popMatrix();
                GlStateManager.pushMatrix();
                GlStateManager.rotate(90 * a, 0, 0, -1);
                GlStateManager.rotate(90.0F, 1, 0, 0);
                GlStateManager.translate(1.15F, 1.8F, -1.4F);
                GlStateManager.scale(-0.3, -0.6, -1.0);
                quad(metal, 150, 0.0F);
                GlStateManager.translate(0.0F, 0.0F, 0.01F);
                quad(goo, 190, f);
                GlStateManager.popMatrix();
                GlStateManager.popMatrix();
            }
        }
        if (tile.heat > 100) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 1.0F);
            for (int a = 0; a < 4; a++) {
                GlStateManager.pushMatrix();
                GlStateManager.rotate(90 * a, 0, 0, 1);
                GlStateManager.rotate(135.0F, 1, 0, 0);
                GlStateManager.rotate(180.0F, 0, 0, 1);
                GlStateManager.translate(-0.5F, 0.0F, -1.0F);
                quad(fire, 220, 1.0F - Math.min(1.0F, (float) tile.heat / tile.maxPower));
                GlStateManager.translate(0.0F, 0.0F, 0.05F);
                quad(metal, 150, 0.0F);
                GlStateManager.popMatrix();
            }
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.popMatrix();
    }

    /** TC4 renderQuadCenteredFromIcon: unit quad from y=1 down to y=width, atlas sprite, fixed brightness */
    private void quad(TextureAtlasSprite icon, int brightness, float width) {
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        float lx = OpenGlHelper.lastBrightnessX, ly = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, Math.min(240, brightness), Math.min(240, brightness));
        float u1 = icon.getMaxU(), v2 = icon.getMinV(), u3 = icon.getMinU(), v4 = icon.getMaxV();
        Tessellator t = Tessellator.getInstance();
        BufferBuilder bb = t.getBuffer();
        bb.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        bb.pos(0.0, 1.0, 0.0).tex(u1, v4).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bb.pos(1.0, 1.0, 0.0).tex(u3, v4).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bb.pos(1.0, width, 0.0).tex(u3, v2).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bb.pos(0.0, width, 0.0).tex(u1, v2).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        t.draw();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lx, ly);
        GlStateManager.disableBlend();
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableLighting();
        RenderHelper.enableStandardItemLighting();
    }
}
