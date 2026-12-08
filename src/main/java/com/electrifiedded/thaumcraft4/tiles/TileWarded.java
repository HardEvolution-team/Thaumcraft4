package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** TC4 TileWarded: the block a Focus of Warding disguised (kept by registry name + meta), its light level and the owner (name hash). */
public class TileWarded extends TileThaumcraft {
    public int owner = 0;
    public IBlockState block = Blocks.STONE.getDefaultState();
    public byte light;
    public boolean safeToRemove = false;

    @SuppressWarnings("deprecation")
    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(tag.getString("bn")));
        if (b == null || b == Blocks.AIR) b = Blocks.STONE;
        block = b.getStateFromMeta(tag.getByte("md"));
        light = tag.getByte("ll");
        owner = tag.getInteger("oi");
    }

    @SuppressWarnings("deprecation")
    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        tag.setString("bn", String.valueOf(block.getBlock().getRegistryName()));
        tag.setByte("md", (byte) block.getBlock().getMetaFromState(block));
        tag.setByte("ll", light);
        tag.setInteger("oi", owner);
    }
}
