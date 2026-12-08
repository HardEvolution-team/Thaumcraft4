package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.thaumcraft4.tiles.TileWarded;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

import javax.annotation.Nullable;

/** TC4 BlockWarded: unbreakable mimic of the block the wand warded (the model draws the mimic + rune borders, see client WardedModel). */
public class BlockWarded extends Block {
    public static final IUnlistedProperty<IBlockState> MIMIC = new IUnlistedProperty<IBlockState>() {
        @Override public String getName() { return "mimic"; }
        @Override public boolean isValid(IBlockState value) { return value != null; }
        @Override public Class<IBlockState> getType() { return IBlockState.class; }
        @Override public String valueToString(IBlockState value) { return String.valueOf(value); }
    };
    /** bit per EnumFacing index: draw the rune border on that face */
    public static final IUnlistedProperty<Integer> RUNES = new IUnlistedProperty<Integer>() {
        @Override public String getName() { return "runes"; }
        @Override public boolean isValid(Integer value) { return value != null; }
        @Override public Class<Integer> getType() { return Integer.class; }
        @Override public String valueToString(Integer value) { return String.valueOf(value); }
    };

    public BlockWarded() {
        super(Material.ROCK);
        setSoundType(SoundType.STONE);
        disableStats();
        setResistance(999.0F);
        setBlockUnbreakable();
    }

    @Override protected BlockStateContainer createBlockState() { return new ExtendedBlockState(this, new net.minecraft.block.properties.IProperty[0], new IUnlistedProperty[]{MIMIC, RUNES}); }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        IBlockState mimic = mimic(world, pos);
        int runes = 0;
        for (EnumFacing f : EnumFacing.values()) if (!(world.getBlockState(pos.offset(f)).getBlock() instanceof BlockWarded)) runes |= 1 << f.getIndex();
        return ((IExtendedBlockState) state).withProperty(MIMIC, mimic).withProperty(RUNES, runes);
    }

    public static IBlockState mimic(IBlockAccess world, BlockPos pos) {
        TileEntity t = world.getTileEntity(pos);
        return t instanceof TileWarded w ? w.block : Blocks.STONE.getDefaultState();
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileWarded(); }

    @Override public boolean canRenderInLayer(IBlockState state, BlockRenderLayer layer) { return true; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public boolean doesSideBlockRendering(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing face) { return mimic(world, pos).doesSideBlockRendering(world, pos, face); }
    @Override public boolean isNormalCube(IBlockState state, IBlockAccess world, BlockPos pos) { return mimic(world, pos).isNormalCube(); }
    @Override public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return mimic(world, pos).isSideSolid(world, pos, side); }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return mimic(world, pos).getBlockFaceShape(world, pos, face); }
    @Override public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) { return mimic(world, pos).getLightOpacity(world, pos); }
    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return mimic(world, pos).getBoundingBox(world, pos); }
    @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return mimic(world, pos).getCollisionBoundingBox(world, pos); }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        TileEntity t = world.getTileEntity(pos);
        return t instanceof TileWarded w ? w.light : 0;
    }

    @Override public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        IBlockState m = mimic(world, pos);
        return m.getBlock().getPickBlock(m, target, world, pos, player);
    }

    @Override public Item getItemDropped(IBlockState state, java.util.Random rand, int fortune) { return net.minecraft.init.Items.AIR; }
    @Override public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) { }
    @Override public EnumPushReaction getPushReaction(IBlockState state) { return EnumPushReaction.BLOCK; }
    @Override public boolean canEntityDestroy(IBlockState state, IBlockAccess world, BlockPos pos, Entity entity) { return false; }
    @Override public boolean canCreatureSpawn(IBlockState state, IBlockAccess world, BlockPos pos, EntityLiving.SpawnPlacementType type) { return false; }
    @Override public boolean canHarvestBlock(IBlockAccess world, BlockPos pos, EntityPlayer player) { return true; }
    @Override public void onBlockExploded(World world, BlockPos pos, Explosion explosion) { }
    @Override public boolean canBeReplacedByLeaves(IBlockState state, IBlockAccess world, BlockPos pos) { return false; }
    @Override public boolean isLadder(IBlockState state, IBlockAccess world, BlockPos pos, net.minecraft.entity.EntityLivingBase entity) { return mimic(world, pos).getBlock().isLadder(mimic(world, pos), world, pos, entity); }
}
