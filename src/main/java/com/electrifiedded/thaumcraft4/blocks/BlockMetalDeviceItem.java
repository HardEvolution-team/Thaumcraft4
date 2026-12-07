package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.tiles.TileVisRelay;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 BlockMetalDeviceItem: the vis relay (meta 14) remembers the clicked side as its orientation. */
public class BlockMetalDeviceItem extends ItemBlockMeta {
    public BlockMetalDeviceItem(Block block) { super(block); }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                float hitX, float hitY, float hitZ, IBlockState newState) {
        boolean placed = super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, newState);
        if (placed && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.ILampFacing l) {
            l.setFacing(side.getOpposite());
            world.getTileEntity(pos).markDirty();
            world.notifyBlockUpdate(pos, newState, newState, 3);
        }
        if (placed && stack.getMetadata() == 14) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof TileVisRelay r) {
                r.orientation = (short) side.getIndex();
                r.markDirty();
                world.notifyBlockUpdate(pos, newState, newState, 3);
            }
        }
        return placed;
    }
}
