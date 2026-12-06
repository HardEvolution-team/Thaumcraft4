package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * TC4 blockWoodenDevice. Ported so far: 6 greatwood planks, 7 silverwood planks. Devices come with their stages:
 * 0 arcane bellows, 1 arcane ear, 2/3 arcane pressure plate, 4 bore base, 5 arcane bore (stage 9), 8 banners (9.3).
 */
public class BlockWoodenDevice extends LegacyBlock {
    @SideOnly(Side.CLIENT)
    public IIcon iconDefault, iconSilverwood, iconGreatwood;

    public BlockWoodenDevice() {
        super(Material.WOOD);
        setHardness(2.5F);
        setResistance(10.0F);
        setStepSound(SoundType.WOOD);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        iconDefault = ir.registerIcon("thaumcraft4:woodplain");
        iconSilverwood = ir.registerIcon("thaumcraft4:planks_silverwood");
        iconGreatwood = ir.registerIcon("thaumcraft4:planks_greatwood");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 6) return iconGreatwood;
        if (meta == 7) return iconSilverwood;
        return iconDefault;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 6));
        list.add(new ItemStack(item, 1, 7));
    }

    private static final AxisAlignedBB BELLOWS_BOX = new AxisAlignedBB(0.1, 0, 0.1, 0.9, 1, 0.9);

    /** meta 0 = arcane bellows (TESR, thin box, not opaque); every other meta is a plain cube */
    @Override public boolean isOpaqueCube(IBlockState state) { return meta(state) != 0; }
    @Override public boolean isFullCube(IBlockState state) { return meta(state) != 0; }
    @Override public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) { return meta(state) == 0 ? 0 : 255; }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return meta(state) == 0 ? EnumBlockRenderType.ENTITYBLOCK_ANIMATED : super.getRenderType(state);
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return meta(state) == 0 ? BlockFaceShape.UNDEFINED : BlockFaceShape.SOLID;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return meta(state) == 0 ? BELLOWS_BOX : FULL_BLOCK_AABB;
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) {
        return getBoundingBox(state, world, pos).offset(pos);
    }

    @Override public boolean hasTileEntity(IBlockState state) { return meta(state) == 0; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return meta(state) == 0 ? new com.electrifiedded.thaumcraft4.tiles.TileBellows() : null;
    }

    @Override
    public boolean canConnectRedstone(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return meta(state) != 0 && super.canConnectRedstone(state, world, pos, side);
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return te != null && te.receiveClientEvent(id, param);
    }

    @Override
    public int damageDropped(int meta) {
        return meta == 3 ? 2 : meta;
    }

    @Override
    public boolean isSideSolid(net.minecraft.block.state.IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return true;
    }

    @Override
    public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
        int m = meta(world, pos);
        return m == 6 || m == 7 ? 20 : 0;
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
        int m = meta(world, pos);
        return m == 6 || m == 7 ? 5 : 0;
    }
}
