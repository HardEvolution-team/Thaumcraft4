package com.electrifiedded.thaumcraft4.client.entity;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.thaumcraft4.entities.EntityFallingTaint;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 RenderFallingTaint (renderBlockSandFalling) as the 1.12 RenderFallingBlock way: the block's baked model. */
@SideOnly(Side.CLIENT)
public class RenderFallingTaint extends Render<EntityFallingTaint> {
    public RenderFallingTaint(RenderManager rm) {
        super(rm);
        shadowSize = 0.5F;
    }

    @Override
    public void doRender(EntityFallingTaint e, double x, double y, double z, float yaw, float pt) {
        if (e.block == null) return;
        IBlockState state = LegacyMetaBlock.state(e.block, e.metadata);
        World world = e.world;
        BlockPos pos = new BlockPos(e.posX, e.getEntityBoundingBox().maxY, e.posZ);
        if (world.getBlockState(pos) == state) return;
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.BLOCK);
        GlStateManager.translate((float) (x - pos.getX() - 0.5), (float) (y - pos.getY()), (float) (z - pos.getZ() - 0.5));
        BlockRendererDispatcher d = Minecraft.getMinecraft().getBlockRendererDispatcher();
        d.getBlockModelRenderer().renderModel(world, d.getModelForState(state), state, pos, b, false, 0L);
        t.draw();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        super.doRender(e, x, y, z, yaw, pt);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityFallingTaint e) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }
}
