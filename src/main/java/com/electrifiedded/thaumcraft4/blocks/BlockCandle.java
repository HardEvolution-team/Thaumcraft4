package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.crafting.IInfusionStabiliser;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockCandle: 16 dye colours, stabilises infusion. TC4 BlockCandleRenderer as a baked model: tinted wax body,
 * 1-5 tinted wax drips placed by a position seed (render key = meta + 16 * variant), untinted wick.
 */
public class BlockCandle extends LegacyBlock implements IInfusionStabiliser {
    /** TC4 Utils.colors (dye colours by meta). */
    public static final int[] colors = {15790320, 15435844, 12801229, 6719955, 14602026, 4312372, 14188952, 4408131,
            10526880, 2651799, 8073150, 2437522, 5320730, 3887386, 11743532, 1973019};
    private static final int VARIANTS = 8;
    private static final float W1 = 1 / 16F, W5 = 5 / 16F, W6 = 6 / 16F, W10 = 10 / 16F, W11 = 11 / 16F;

    @SideOnly(Side.CLIENT)
    public IIcon icon, iconStub;

    public BlockCandle() {
        super(Material.CIRCUITS);
        setHardness(0.1F);
        setStepSound(SoundType.CLOTH);
        setCreativeTab(TC4Tab.TAB);
        setLightLevel(0.95F);
        setBlockBounds(W6, 0.0F, W6, W10, 0.5F, W10);
    }

    @Override
    protected boolean hasWorldRenderKey() {
        return true;
    }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!(state instanceof net.minecraftforge.common.property.IExtendedBlockState ext)) return state;
        int variant = Math.floorMod(pos.getX() + pos.getY() * pos.getZ(), VARIANTS);
        return ext.withProperty(LegacyMetaBlock.RENDER_KEY, meta(state) + 16 * (variant + 1));
    }

    @Override
    public int getArchaicBaseKey(int key) {
        // the lib hands the BASE key to getArchaicRenderParts: keep every variant bit (icons mask it themselves)
        return key;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getArchaicIcon(int side, int key) {
        return getIcon(side, key & 15);
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < 16; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:candle");
        iconStub = ir.registerIcon("thaumcraft4:candlestub");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    /** Colour is baked into the model parts (the wick stays white), so no block tint. */
    @Override
    public boolean hasArchaicTint() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        int meta = key & 15, variant = key >> 4;
        int c = colors[meta];
        List<ArchaicRenderPart> parts = new ArrayList<>();
        parts.add(ArchaicRenderPart.box(W6, 0, W6, W10, 0.5, W10, icon).color(c));
        if (variant > 0) {
            Random rr = new Random(variant - 1);
            int q = 1 + rr.nextInt(5);
            for (int a = 0; a < q; a++) {
                boolean side = rr.nextBoolean();
                int loc = 2 + rr.nextInt(2);
                double h = W1 * (1 + rr.nextInt(3));
                if (a % 2 == 0) parts.add(ArchaicRenderPart.box(W5 + W1 * loc, 0, side ? W5 : W10, W6 + W1 * loc, h, side ? W6 : W11, icon).color(c));
                else parts.add(ArchaicRenderPart.box(side ? W5 : W10, 0, W5 + W1 * loc, side ? W6 : W11, h, W6 + W1 * loc, icon).color(c));
            }
        }
        parts.add(ArchaicRenderPart.box(0.475, 0.5, 0.475, 0.525, W10, 0.525, iconStub));
        return parts;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getRenderLayer() {
        return net.minecraft.util.BlockRenderLayer.CUTOUT;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        BlockPos below = new BlockPos(x, y - 1, z);
        return world.getBlockState(below).isSideSolid(world, below, EnumFacing.UP);
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        return canPlaceBlockAt(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canPlaceBlockAt(world, x, y, z)) {
            BlockPos pos = new BlockPos(x, y, z);
            dropBlockAsItem(world, x, y, z, meta(world, pos), 0);
            world.setBlockToAir(pos);
        }
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return false;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x + 0.5, y + 0.7, z + 0.5, 0, 0, 0);
        world.spawnParticle(EnumParticleTypes.FLAME, x + 0.5, y + 0.7, z + 0.5, 0, 0, 0);
    }

    @Override
    public boolean canStabaliseInfusion(World world, int x, int y, int z) {
        return true;
    }
}
