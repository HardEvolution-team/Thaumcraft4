package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.tiles.TileTube;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 BlockTubeItem: the placed tube remembers the clicked side as its facing (valves / one-way valves). */
public class BlockTubeItem extends ItemBlockMeta {
    public BlockTubeItem(Block block) { super(block); }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, IBlockState newState) {
        boolean ret = super.placeBlockAt(stack, player, world, pos, side, hx, hy, hz, newState);
        if (ret && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileEssentiaCrystalizer c) { c.facing = side; c.markDirty(); }
        if (ret && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileCentrifuge c) { c.facing = side; c.markDirty(); }
        if (ret && world.getTileEntity(pos) instanceof TileTube t) {
            t.facing = side;
            t.markDirty();
        }
        return ret;
    }
}
