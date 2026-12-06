package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.crafting.IInfusionStabiliser;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.tiles.TileCrystal;
import com.electrifiedded.thaumcraft4.tiles.TileEldritchCrystal;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockCrystal: meta 0-5 primal clusters, 6 mixed (balanced) cluster, 7 eldritch crystal. Drawn only by
 * TileCrystalRenderer / TileEldritchCrystalRenderer (TC4 BlockCrystalRenderer drew nothing in the world).
 * Attached to the side it was placed on ({@link TileCrystal#orientation}), stabilises infusion.
 */
public class BlockCrystal extends LegacyBlock implements IInfusionStabiliser {
    /** TC4 CustomStepSound("crystal"): every sound is thaumcraft:crystal (looked up lazily, sounds register after blocks). */
    public static final SoundType CRYSTAL = new SoundType(1.0F, 1.0F, SoundEvents.BLOCK_GLASS_BREAK, SoundEvents.BLOCK_GLASS_STEP,
            SoundEvents.BLOCK_GLASS_PLACE, SoundEvents.BLOCK_GLASS_HIT, SoundEvents.BLOCK_GLASS_FALL) {
        private SoundEvent s;

        private SoundEvent s() {
            if (s == null) s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "crystal"));
            return s != null ? s : SoundEvents.BLOCK_GLASS_STEP;
        }

        @Override public SoundEvent getBreakSound() { return s(); }
        @Override public SoundEvent getStepSound() { return s(); }
        @Override public SoundEvent getPlaceSound() { return s(); }
        @Override public SoundEvent getHitSound() { return s(); }
        @Override public SoundEvent getFallSound() { return s(); }
    };

    @SideOnly(Side.CLIENT)
    public IIcon icon;

    public BlockCrystal() {
        super(Material.GLASS);
        setHardness(0.7F);
        setResistance(1.0F);
        setLightLevel(0.5F);
        setStepSound(CRYSTAL);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i <= 6; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:crystal");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return meta(state) <= 7;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        int md = meta(state);
        return md <= 6 ? new TileCrystal() : md == 7 ? new TileEldritchCrystal() : null;
    }

    /** Hook for the spark FX (FXSpark, stage 14.3): (world, pos, colour). */
    public static TriConsumer sparkFx = null;

    @FunctionalInterface
    public interface TriConsumer {
        void spark(World world, double x, double y, double z, int color);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int md = meta(world, new BlockPos(x, y, z));
        if (md <= 6 && random.nextInt(17) == 0 && sparkFx != null) {
            int c = md == 6 ? BlockCustomOreItem.colors[random.nextInt(6) + 1] : BlockCustomOreItem.colors[md + 1];
            sparkFx.spark(world, x + 0.3 + world.rand.nextFloat() * 0.4F, y + 0.3 + world.rand.nextFloat() * 0.4F,
                    z + 0.3 + world.rand.nextFloat() * 0.4F, c);
        }
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int md, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<>();
        if (md < 6) {
            for (int t = 0; t < 6; t++) ret.add(new ItemStack(ConfigItems.itemShard, 1, md));
        } else if (md == 6) {
            for (int t = 0; t < 6; t++) ret.add(new ItemStack(ConfigItems.itemShard, 1, t));
        } else if (md == 7) {
            ret.add(new ItemStack(ConfigItems.itemShard, 1, 6));
        } else {
            return super.getDrops(world, x, y, z, md, fortune);
        }
        return ret;
    }

    private static boolean solid(World world, int x, int y, int z, int side) {
        BlockPos p = new BlockPos(x, y, z);
        return world.getBlockState(p).isSideSolid(world, p, EnumFacing.byIndex(side));
    }

    @Override
    public void onNeighborBlockChange(World world, int i, int j, int k, Block l) {
        BlockPos pos = new BlockPos(i, j, k);
        int md = meta(world, pos);
        TileEntity te = world.getTileEntity(pos);
        if (md <= 6) {
            if (!canPlaceBlockAt(world, i, j, k)) {
                drop(world, i, j, k, md);
                return;
            }
            if (!(te instanceof TileCrystal tc)) return;
            int o = tc.orientation;
            boolean flag = o == 5 && !solid(world, i - 1, j, k, 5) || o == 4 && !solid(world, i + 1, j, k, 4)
                    || o == 3 && !solid(world, i, j, k - 1, 3) || o == 2 && !solid(world, i, j, k + 1, 2)
                    || o == 1 && !solid(world, i, j - 1, k, 1) || o == 0 && !solid(world, i, j + 1, k, 0);
            if (flag) drop(world, i, j, k, md);
        } else if (md == 7 && te instanceof TileCrystal tc) {
            EnumFacing fd = EnumFacing.byIndex(tc.orientation).getOpposite();
            if (world.isAirBlock(pos.offset(fd))) drop(world, i, j, k, md);
        }
    }

    private void drop(World world, int x, int y, int z, int md) {
        dropBlockAsItem(world, x, y, z, md, 0);
        world.setBlockToAir(new BlockPos(x, y, z));
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int i, int j, int k, int l) {
        return l == 0 && solid(world, i, j + 1, k, 0) || l == 1 && solid(world, i, j - 1, k, 1)
                || l == 2 && solid(world, i, j, k + 1, 2) || l == 3 && solid(world, i, j, k - 1, 3)
                || l == 4 && solid(world, i + 1, j, k, 4) || l == 5 && solid(world, i - 1, j, k, 5);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int i, int j, int k) {
        return solid(world, i - 1, j, k, 5) || solid(world, i + 1, j, k, 4) || solid(world, i, j, k - 1, 3)
                || solid(world, i, j, k + 1, 2) || solid(world, i, j - 1, k, 1) || solid(world, i, j + 1, k, 0);
    }

    @Override
    public boolean canStabaliseInfusion(World world, int x, int y, int z) {
        return true;
    }
}
