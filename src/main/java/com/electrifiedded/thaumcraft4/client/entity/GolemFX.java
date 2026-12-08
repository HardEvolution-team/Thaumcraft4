package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.archaiclib.legacy.client.LegacyItemIcons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

/** Client helpers for the golem/trunk renderers (TC4 UtilsFX bits). */
public final class GolemFX {
    private GolemFX() {}

    public static void bind(String path) { Minecraft.getMinecraft().getTextureManager().bindTexture(new ResourceLocation("thaumcraft4", path)); }

    /** 1.7 item icon of item/meta on the block atlas (bound here). */
    public static IIcon icon(Item item, int meta) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        return LegacyItemIcons.icon(item, meta);
    }

    /** TC4 flat unit quad (0..1) with the icon, double-sided. */
    public static void quad(IIcon i) {
        float f1 = i.getMaxU(), f2 = i.getMinV(), f3 = i.getMinU(), f4 = i.getMaxV();
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        GlStateManager.disableCull();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(0, 0, 0).tex(f1, f4).endVertex();
        b.pos(1, 0, 0).tex(f3, f4).endVertex();
        b.pos(1, 1, 0).tex(f3, f2).endVertex();
        b.pos(0, 1, 0).tex(f1, f2).endVertex();
        t.draw();
        GlStateManager.enableCull();
    }
}
