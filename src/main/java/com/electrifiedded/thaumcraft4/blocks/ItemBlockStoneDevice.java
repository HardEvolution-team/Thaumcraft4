package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.tiles.TileFluxScrubber;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 BlockStoneDeviceItem: the Flux Scrubber's output face is the clicked face's opposite. */
public class ItemBlockStoneDevice extends ItemBlockMeta {
    public ItemBlockStoneDevice(Block block) { super(block); }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                float hx, float hy, float hz, IBlockState state) {
        boolean ret = super.placeBlockAt(stack, player, world, pos, side, hx, hy, hz, state);
        if (ret && stack.getMetadata() == 14 && world.getTileEntity(pos) instanceof TileFluxScrubber t) {
            t.facing = side.getOpposite();
            t.markDirty();
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
        return ret;
    }
}
