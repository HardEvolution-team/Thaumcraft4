package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileEldritchPortal;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** TC4 BlockEldritchPortal: invisible, passable, unbreakable portal block between two eldritch blocks (drawn by a TESR). */
public class BlockEldritchPortal extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon blankIcon;

    public BlockEldritchPortal() {
        super(MaterialAiry.AIRY);
        setBlockUnbreakable();
        setResistance(200000.0F);
        setLightLevel(1.0F);
    }

    @Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister ir) { blankIcon = ir.registerIcon("thaumcraft4:blank"); }
    @Override @SideOnly(Side.CLIENT) public IIcon getIcon(int side, int meta) { return blankIcon; }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public boolean isReplaceable(IBlockAccess world, BlockPos pos) { return false; }
    @Override public boolean canBeReplacedByLeaves(IBlockAccess world, int x, int y, int z) { return false; }
    @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return NULL_AABB; }
    @Override public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) { return new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ()); }
    @Override public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return false; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public Item getItemDropped(int meta, Random rand, int fortune) { return net.minecraft.init.Items.AIR; }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileEldritchPortal(); }
    @Override public float getExplosionResistance(World world, BlockPos pos, Entity exploder, Explosion explosion) { return 200000.0F; }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.getBlockState(new BlockPos(x, y + 1, z)).getBlock() != ConfigBlocks.blockEldritch
                || world.getBlockState(new BlockPos(x, y - 1, z)).getBlock() != ConfigBlocks.blockEldritch)
            world.setBlockToAir(new BlockPos(x, y, z));
        super.onNeighborBlockChange(world, x, y, z, neighbor);
    }
}
