package com.electrifiedded.thaumcraft4.client.lib;

import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.blocks.BlockWarded;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;
import org.lwjgl.util.vector.Vector3f;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Random;

/** Model of BlockWarded: the quads of the block it mimics, plus a rune border on the faces that are not next to other warded blocks. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Side.CLIENT)
public class WardedModel implements IBakedModel {
    static final ResourceLocation RUNES = new ResourceLocation(Reference.MOD_ID, "blocks/runeborder");
    private static final FaceBakery BAKERY = new FaceBakery();
    private final IBakedModel fallback;
    private final EnumMap<EnumFacing, BakedQuad> runeQuads = new EnumMap<>(EnumFacing.class);

    public WardedModel(IBakedModel fallback) { this.fallback = fallback; }

    @SubscribeEvent
    public static void stitch(TextureStitchEvent.Pre e) { e.getMap().registerSprite(RUNES); }

    @SubscribeEvent
    public static void bake(ModelBakeEvent e) {
        ModelResourceLocation mrl = new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, "blockwarded"), "normal");
        IBakedModel old = e.getModelRegistry().getObject(mrl);
        e.getModelRegistry().putObject(mrl, new WardedModel(old));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        IBlockState mimic = Blocks.STONE.getDefaultState();
        int runes = 0;
        if (state instanceof IExtendedBlockState ext) {
            if (ext.getValue(BlockWarded.MIMIC) != null) mimic = ext.getValue(BlockWarded.MIMIC);
            if (ext.getValue(BlockWarded.RUNES) != null) runes = ext.getValue(BlockWarded.RUNES);
        }
        BlockRenderLayer layer = MinecraftForgeClient.getRenderLayer();
        List<BakedQuad> out = new ArrayList<>();
        if (layer == null || mimic.getBlock().canRenderInLayer(mimic, layer)) {
            IBakedModel m = Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(mimic);
            out.addAll(m.getQuads(mimic, side, rand));
        }
        if (side != null && (layer == null || layer == BlockRenderLayer.CUTOUT) && (runes & (1 << side.getIndex())) != 0) out.add(runeQuad(side));
        return out;
    }

    private BakedQuad runeQuad(EnumFacing side) {
        return runeQuads.computeIfAbsent(side, f -> {
            TextureAtlasSprite sprite = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(RUNES.toString());
            BlockFaceUV uv = new BlockFaceUV(new float[]{0, 0, 16, 16}, 0);
            BlockPartFace face = new BlockPartFace(f, -1, "", uv);
            return BAKERY.makeBakedQuad(new Vector3f(-0.01F, -0.01F, -0.01F), new Vector3f(16.01F, 16.01F, 16.01F), face, sprite, f,
                    ModelRotation.X0_Y0, null, true, true);
        });
    }

    @Override public boolean isAmbientOcclusion() { return true; }
    @Override public boolean isGui3d() { return true; }
    @Override public boolean isBuiltInRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleTexture() { return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite("minecraft:blocks/stone"); }
    @Override public ItemCameraTransforms getItemCameraTransforms() { return ItemCameraTransforms.DEFAULT; }
    @Override public ItemOverrideList getOverrides() { return ItemOverrideList.NONE; }
}
