package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** TC4 TileMemory: remembers the block a disguising block replaced (Portable Hole). Stored by registry name + meta (not by numeric id). */
public class TileMemory extends TileThaumcraft {
    public IBlockState oldstate = Blocks.AIR.getDefaultState();

    public TileMemory() {}

    public TileMemory(IBlockState old) { oldstate = old; }

    @SuppressWarnings("deprecation")
    @Override
    public void readLegacyNBT(NBTTagCompound tag) {
        super.readLegacyNBT(tag);
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(tag.getString("oldname")));
        if (b == null) b = Blocks.AIR;
        oldstate = b.getStateFromMeta(tag.getInteger("oldmeta"));
    }

    @SuppressWarnings("deprecation")
    @Override
    public void writeLegacyNBT(NBTTagCompound tag) {
        super.writeLegacyNBT(tag);
        tag.setString("oldname", String.valueOf(oldstate.getBlock().getRegistryName()));
        tag.setInteger("oldmeta", oldstate.getBlock().getMetaFromState(oldstate));
    }
}
