package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 blockEssentiaReservoir: drawn entirely by the TESR (reservoir.obj + the glowing liquid); breaking a filled one spews flux. */
public class BlockEssentiaReservoir extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon icon;

    public BlockEssentiaReservoir() {
        super(Material.IRON);
        setHardness(2.0F);
        setResistance(17.0F);
        setStepSound(SoundType.METAL);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override @SideOnly(Side.CLIENT) public void registerBlockIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:essentiareservoir"); }
    @Override @SideOnly(Side.CLIENT) public IIcon getIcon(int side, int meta) { return icon; }

    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }
    @Override public int damageDropped(int meta) { return meta; }
    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileEssentiaReservoir(); }
    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        if (world.getTileEntity(pos) instanceof TileEssentiaReservoir t) {
            float r = (float) t.essentia.visSize() / t.maxAmount;
            return MathHelper.floor(r * 14.0F) + (t.essentia.visSize() > 0 ? 1 : 0);
        }
        return 0;
    }

    /** breaking a filled reservoir blows out one flux block per 16 essentia (goo below, gas above) */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getTileEntity(new BlockPos(x, y, z)) instanceof TileEssentiaReservoir t && !world.isRemote) {
            int sz = t.essentia.visSize() / 16, q = 0;
            if (sz > 0) {
                world.createExplosion(null, x + 0.5, y + 0.5, z + 0.5, 1.0F, false);
                for (int a = 0; a < 50; a++) {
                    BlockPos p = new BlockPos(x + world.rand.nextInt(5) - world.rand.nextInt(5), y + world.rand.nextInt(5) - world.rand.nextInt(5), z + world.rand.nextInt(5) - world.rand.nextInt(5));
                    if (world.isAirBlock(p)) {
                        Block b = p.getY() < y ? ConfigBlocks.blockFluxGoo : ConfigBlocks.blockFluxGas;
                        world.setBlockState(p, b.getDefaultState().withProperty(BlockFluidBase.LEVEL, 7), 3);
                        if (q++ >= sz) break;
                    }
                }
            }
        }
    }

    @Override @SideOnly(Side.CLIENT) public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.TRANSLUCENT; }
}
