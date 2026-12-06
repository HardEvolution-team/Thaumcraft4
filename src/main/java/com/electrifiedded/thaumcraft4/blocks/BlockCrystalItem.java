package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.tiles.TileCrystal;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 BlockCrystalItem: stores the clicked side as the cluster orientation. */
public class BlockCrystalItem extends ItemBlockMeta {
    public BlockCrystalItem(Block block) {
        super(block);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                float hitX, float hitY, float hitZ, IBlockState newState) {
        boolean placed = super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, newState);
        if (placed && stack.getMetadata() <= 7) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof TileCrystal tc) {
                tc.orientation = (short) side.getIndex();
                tc.markDirty();
                world.notifyBlockUpdate(pos, newState, newState, 3);
            }
        }
        return placed;
    }
}
