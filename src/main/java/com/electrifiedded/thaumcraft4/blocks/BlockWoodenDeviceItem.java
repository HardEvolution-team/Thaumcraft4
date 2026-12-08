package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.tiles.TileBellows;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** TC4 BlockWoodenDeviceItem (banners: facing/wall from the clicked side, colour + emblem from NBT) : a bellows points at the block it was placed against (a vanilla furnace there gets sped up). */
public class BlockWoodenDeviceItem extends ItemBlockMeta {
    public BlockWoodenDeviceItem(Block block) { super(block); }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey("color")
                ? super.getTranslationKey(stack) + "." + stack.getTagCompound().getByte("color") : super.getTranslationKey(stack);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                float hitX, float hitY, float hitZ, IBlockState newState) {
        boolean placed = super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, newState);
        if (placed && stack.getMetadata() == 0) {
            TileEntity te = world.getTileEntity(pos);
            if (te instanceof TileBellows b) {
                EnumFacing dir = side.getOpposite();
                b.orientation = (byte) dir.getIndex();
                Block target = world.getBlockState(pos.offset(dir)).getBlock();
                if (target == Blocks.FURNACE || target == Blocks.LIT_FURNACE) b.onVanillaFurnace = true;
                b.markDirty();
                world.notifyBlockUpdate(pos, newState, newState, 3);
            }
        }
        if (placed && stack.getMetadata() == 8 && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileBanner t) {
            if (side.getIndex() <= 1) t.setFacing((byte) (net.minecraft.util.math.MathHelper.floor((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15));
            else {
                t.setWall(true);
                t.setFacing((byte) (side.getIndex() == 2 ? 8 : side.getIndex() == 4 ? 4 : side.getIndex() == 5 ? 12 : 0));
            }
            if (stack.hasTagCompound()) {
                String a = stack.getTagCompound().getString("aspect");
                if (!a.isEmpty()) t.setAspect(com.electrifiedded.thaumcraft4.api.aspects.Aspect.getAspect(a));
                if (stack.getTagCompound().hasKey("color")) t.setColor(stack.getTagCompound().getByte("color"));
            }
            t.markDirty();
            world.notifyBlockUpdate(pos, newState, newState, 3);
        }
        return placed;
    }
}
