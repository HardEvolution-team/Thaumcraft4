package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import java.util.Random;
import java.util.function.Supplier;

/**
 * TC4 BlockCosmeticStoneSlab / BlockCosmeticWoodSlab on the 1.12 BlockSlab: meta = type (0..1) | 8 for the upper half,
 * as in 1.7; the double block keeps the type only. Translation key "<key>.<type>" like 1.7 getFullSlabName.
 */
public abstract class BlockCosmeticSlab extends BlockSlab {
    public static final PropertyInteger TYPE = PropertyInteger.create("type", 0, 1);
    private final String[] types;
    private final Supplier<Block> single;

    protected BlockCosmeticSlab(Material material, SoundType sound, String[] types, Supplier<Block> single) {
        super(material);
        this.types = types;
        this.single = single;
        setSoundType(sound);
        setCreativeTab(TC4Tab.TAB);
        setLightOpacity(0);
        useNeighborBrightness = !isDouble();
        IBlockState s = blockState.getBaseState().withProperty(TYPE, 0);
        if (!isDouble()) s = s.withProperty(HALF, EnumBlockHalf.BOTTOM);
        setDefaultState(s);
    }

    /** isDouble() is used by the Block constructor (state container, fullBlock): it must be a constant per class. */
    public static class Half extends BlockCosmeticSlab {
        public Half(Material m, SoundType s, String[] types, Supplier<Block> single) { super(m, s, types, single); }
        @Override public boolean isDouble() { return false; }
    }

    public static class Double extends BlockCosmeticSlab {
        public Double(Material m, SoundType s, String[] types, Supplier<Block> single) { super(m, s, types, single); }
        @Override public boolean isDouble() { return true; }
    }

    @Override
    public IProperty<?> getVariantProperty() {
        return TYPE;
    }

    @Override
    public Comparable<?> getTypeForItem(ItemStack stack) {
        return stack.getMetadata() & 1;
    }

    @Override
    public String getTranslationKey(int meta) {
        int t = meta & 7;
        if (t >= types.length) t = 0;
        return super.getTranslationKey() + "." + types[t];
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return isDouble() ? new BlockStateContainer(this, TYPE) : new BlockStateContainer(this, HALF, TYPE);
    }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getStateFromMeta(int meta) {
        IBlockState s = getDefaultState().withProperty(TYPE, meta & 1);
        if (!isDouble()) s = s.withProperty(HALF, (meta & 8) != 0 ? EnumBlockHalf.TOP : EnumBlockHalf.BOTTOM);
        return s;
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        int m = state.getValue(TYPE);
        if (!isDouble() && state.getValue(HALF) == EnumBlockHalf.TOP) m |= 8;
        return m;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return Item.getItemFromBlock(single.get());
    }

    @Override
    public int damageDropped(IBlockState state) {
        return state.getValue(TYPE);
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return new ItemStack(single.get(), 1, state.getValue(TYPE));
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isDouble()) for (int i = 0; i < types.length; i++) items.add(new ItemStack(this, 1, i));
    }
}
