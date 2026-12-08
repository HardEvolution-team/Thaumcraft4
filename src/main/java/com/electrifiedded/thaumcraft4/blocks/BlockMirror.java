package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.tiles.TileMirror;
import com.electrifiedded.thaumcraft4.tiles.TileMirrorEssentia;
import com.electrifiedded.thaumcraft4.tiles.TileMirrorLink;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

/**
 * TC4 blockMirror: a 1/16-thick pane stuck to a block face. Meta 0-5 = item mirror (side), 6-11 = essentia mirror (6 + side);
 * the whole pane (frame + glowing portal) is drawn by the TESR. Items 0/6 are unlinked, 1/7 carry a link.
 */
public class BlockMirror extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon icon, iconEss;

    public BlockMirror() {
        super(Material.GLASS);
        setHardness(1.0F);
        setResistance(10.0F);
        setStepSound(SoundType.GLASS);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:mirrorframe");
        iconEss = ir.registerIcon("thaumcraft4:mirrorframe2");
    }
    @Override @SideOnly(Side.CLIENT) public IIcon getIcon(int side, int meta) { return meta < 6 ? icon : iconEss; }
    @Override public int damageDropped(int meta) { return meta; }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 6));
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) {
        return LegacyMetaBlock.meta(state) > 5 ? new TileMirrorEssentia() : new TileMirror();
    }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return false; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }
    @Override @SideOnly(Side.CLIENT) public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }

    /** the link goes into the dropped item; the partner is un-linked (TC4 does this in getDrops and in onBlockHarvested, before the tile is gone) */
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int md, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (!(te instanceof TileMirrorLink tm)) return drops;
        boolean ess = md > 5;
        if (ess != (tm instanceof TileMirrorEssentia)) return drops;
        ItemStack drop = new ItemStack(this, 1, ess ? 6 : 0);
        if (tm.linked) {
            drop.setTagInfo("linkX", new NBTTagInt(tm.linkX));
            drop.setTagInfo("linkY", new NBTTagInt(tm.linkY));
            drop.setTagInfo("linkZ", new NBTTagInt(tm.linkZ));
            drop.setTagInfo("linkDim", new NBTTagInt(tm.linkDim));
            drop.setTagInfo("dimname", new NBTTagString(DimensionManager.getProvider(world.provider.getDimension()).getDimensionType().getName()));
            drop.setItemDamage(ess ? 7 : 1);
            tm.invalidateLink();
        }
        drops.add(drop);
        return drops;
    }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (!world.isRemote)
            for (ItemStack s : getDrops(world, pos.getX(), pos.getY(), pos.getZ(), LegacyMetaBlock.meta(state), 0)) spawnAsEntity(world, pos, s);
        super.onBlockHarvested(world, pos, state, player);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        BlockPos pos = new BlockPos(x, y, z);
        if (LegacyMetaBlock.meta(world, pos) < 6 && !world.isRemote && entity instanceof EntityItem ei && !entity.isDead && ei.timeUntilPortal == 0
                && world.getTileEntity(pos) instanceof TileMirror tm) tm.transport(ei);
    }

    /** 1.7 onBlockPlaced: item meta 0/1 -> item mirror, 6/7 -> essentia mirror; + the clicked side */
    @Override
    protected int legacyPlacementMeta(World world, BlockPos pos, int side, float hx, float hy, float hz, int itemMeta) {
        int m = itemMeta > 6 ? 6 : (itemMeta > 0 && itemMeta < 6 ? 0 : itemMeta);
        return m + side;
    }

    private static boolean solid(World w, BlockPos p, EnumFacing face) { return w.isSideSolid(p, face); }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        int m = LegacyMetaBlock.meta(world, pos);
        EnumFacing side = EnumFacing.byIndex(m % 6);
        if (!solid(world, pos.offset(side.getOpposite()), side)) {
            dropBlockAsItem(world, pos, world.getBlockState(pos), 0);
            world.setBlockToAir(pos);
        }
    }

    /** 1.7 canPlaceBlockOnSide: the block behind the clicked face must be solid on that face */
    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        EnumFacing s = EnumFacing.byIndex(side);
        return solid(world, new BlockPos(x, y, z).offset(s.getOpposite()), s);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        for (EnumFacing s : EnumFacing.values()) if (solid(world, p.offset(s.getOpposite()), s)) return true;
        return false;
    }

    @Override public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) { return true; }

    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return NULL_AABB; }

    public static AxisAlignedBB bounds(int meta) {
        float w = 0.0625F;
        return switch (meta % 6) {
            case 0 -> new AxisAlignedBB(0, 1 - w, 0, 1, 1, 1);
            case 1 -> new AxisAlignedBB(0, 0, 0, 1, w, 1);
            case 2 -> new AxisAlignedBB(0, 0, 1 - w, 1, 1, 1);
            case 3 -> new AxisAlignedBB(0, 0, 0, 1, 1, w);
            case 4 -> new AxisAlignedBB(1 - w, 0, 0, 1, 1, 1);
            default -> new AxisAlignedBB(0, 0, 0, w, 1, 1);
        };
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return bounds(LegacyMetaBlock.meta(state)); }
    @Override public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) { return bounds(LegacyMetaBlock.meta(state)).offset(pos); }
}
