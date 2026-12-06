package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;

/** TC4 BlockCustomPlantItem: placed only on the top face of a soil that sustains the meta's plant type. */
public class BlockCustomPlantItem extends ItemBlock {
    public BlockCustomPlantItem(Block block) {
        super(block);
        setMaxDamage(0);
        setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int meta) {
        return meta;
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + stack.getMetadata();
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        ItemStack stack = player.getHeldItem(hand);
        if (side != EnumFacing.UP) return EnumActionResult.FAIL;
        BlockPos up = pos.up();
        if (!player.canPlayerEdit(pos, side, stack) || !player.canPlayerEdit(up, side, stack)) return EnumActionResult.FAIL;
        int md = stack.getMetadata();
        IBlockState soil = world.getBlockState(pos);
        if (!soil.getBlock().canSustainPlant(soil, world, pos, EnumFacing.UP, new Types(md)) || !world.isAirBlock(up)) return EnumActionResult.FAIL;
        world.setBlockState(up, LegacyMetaBlock.state(block, md), 3);
        SoundType st = SoundType.PLANT;
        world.playSound(null, up, st.getPlaceSound(), SoundCategory.BLOCKS, (st.getVolume() + 1.0F) / 2.0F, st.getPitch() * 0.8F);
        stack.shrink(1);
        return EnumActionResult.SUCCESS;
    }

    private class Types implements IPlantable {
        final int md;

        Types(int md) {
            this.md = md;
        }

        @Override
        public EnumPlantType getPlantType(IBlockAccess world, BlockPos pos) {
            if (md == 3) return EnumPlantType.Desert;
            return md != 4 && md != 5 ? EnumPlantType.Plains : EnumPlantType.Cave;
        }

        @Override
        public IBlockState getPlant(IBlockAccess world, BlockPos pos) {
            return LegacyMetaBlock.state(block, md);
        }
    }
}
