package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileChestHungry;
import com.electrifiedded.thaumcraft4.util.InventoryUtils;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 blockChestHungry: a chest that eats item entities touching it. Drawn by the TESR (ModelChest + chesthungry.png). */
public class BlockChestHungry extends LegacyBlock {
    private static final AxisAlignedBB BOX = new AxisAlignedBB(0.0625, 0, 0.0625, 0.9375, 0.875, 0.9375);
    @SideOnly(Side.CLIENT) public IIcon icon;

    public BlockChestHungry() {
        super(Material.WOOD);
        setHardness(2.5F);
        setStepSound(SoundType.WOOD);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:woodplain"); }
    @Override @SideOnly(Side.CLIENT) public IIcon getIcon(int side, int meta) { return icon; }

    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return BOX; }
    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return BOX; }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileChestHungry(); }
    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        return world.getTileEntity(pos) instanceof TileChestHungry t ? Container.calcRedstoneFromInventory(t) : 0;
    }

    @Override
    public void onBlockPlacedBy(World w, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (w.getTileEntity(new BlockPos(x, y, z)) instanceof TileChestHungry t) {
            t.orientation = (byte) placer.getHorizontalFacing().getOpposite().getIndex();
            t.markDirty();
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getTileEntity(new BlockPos(x, y, z)) instanceof TileChestHungry t) InventoryHelper.dropInventoryItems(world, new BlockPos(x, y, z), t);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityItem item) || entity.isDead) return;
        if (!(world.getTileEntity(new BlockPos(x, y, z)) instanceof TileChestHungry t)) return;
        ItemStack left = InventoryUtils.placeItemStackIntoInventory(item.getItem(), t, 1, true);
        if (left == null || left.getCount() != item.getItem().getCount()) {
            world.playSound(null, entity.posX, entity.posY, entity.posZ, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.BLOCKS, 0.25F,
                    (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F + 1.0F);
            world.addBlockEvent(new BlockPos(x, y, z), this, 2, 2);
        }
        if (left != null) item.setItem(left); else entity.setDead();
        t.markDirty();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        if (!world.isRemote && world.getTileEntity(new BlockPos(x, y, z)) instanceof TileChestHungry t) player.displayGUIChest(t);
        return true;
    }
}
