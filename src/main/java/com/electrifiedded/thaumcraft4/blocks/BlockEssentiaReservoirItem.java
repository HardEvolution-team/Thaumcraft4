package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 BlockEssentiaReservoirItem: key "tile.blockEssentiaReservoir.name" (no meta suffix); the tube face points at the clicked block. */
public class BlockEssentiaReservoirItem extends ItemBlock {
    public BlockEssentiaReservoirItem(Block block) {
        super(block);
        setMaxDamage(0);
        setHasSubtypes(true);
    }

    @Override public int getMetadata(int damage) { return damage; }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, IBlockState state) {
        boolean placed = super.placeBlockAt(stack, player, world, pos, side, hx, hy, hz, state);
        if (placed && world.getTileEntity(pos) instanceof TileEssentiaReservoir t) {
            t.facing = side.getOpposite();
            t.markDirty();
            world.notifyBlockUpdate(pos, state, state, 3);
        }
        return placed;
    }
}
