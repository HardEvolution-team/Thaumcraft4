package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** TC4 BlockEldritchNothing: the Outer Lands "void" — hurts anything inside it; exposed ones (meta 1) are drawn by a TESR. */
public class BlockEldritchNothing extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon icon;
    private static final AxisAlignedBB INNER = new AxisAlignedBB(0.125, 0.125, 0.125, 0.875, 0.875, 0.875);

    public BlockEldritchNothing() {
        super(Material.ROCK);
        setBlockUnbreakable();
        setResistance(6000000.0F);
        setStepSound(SoundType.CLOTH);
        setLightLevel(0.2F);
        setLightOpacity(255); // 1.12 light engine: translucent emitting blocks filling the whole dimension made every block break recalculate light through the void (freeze)
        setTickRandomly(true);
    }

    @Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:blank"); }
    @Override @SideOnly(Side.CLIENT) public IIcon getIcon(int side, int meta) { return icon; }
    @Override public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) { return ItemStack.EMPTY; }
    @Override public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) { return new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ()); }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return meta(state) == 1 ? EnumBlockRenderType.ENTITYBLOCK_ANIMATED : EnumBlockRenderType.INVISIBLE; }
    @Override public boolean hasTileEntity(IBlockState state) { return meta(state) == 1; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return meta(state) == 1 ? new com.electrifiedded.thaumcraft4.tiles.TileEldritchNothing() : null; }
    @Override public Item getItemDropped(int meta, Random rand, int fortune) { return net.minecraft.init.Items.AIR; }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        BlockPos p = new BlockPos(x, y, z);
        boolean exposed = false;
        for (EnumFacing f : EnumFacing.values()) if (!world.getBlockState(p.offset(f)).isOpaqueCube() && world.getBlockState(p.offset(f)).getBlock() != this) exposed = true;
        int want = exposed ? 1 : 0;
        if (meta(world, p) != want) world.setBlockState(p, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(this, want), 3);
        super.onNeighborBlockChange(world, x, y, z, block);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (entity.ticksExisted > 20 && (!(entity instanceof EntityPlayer p) || !p.capabilities.isCreativeMode))
            entity.attackEntityFrom(DamageSource.OUT_OF_WORLD, 8.0F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return INNER; }
}
