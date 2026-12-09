package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlockRotatedPillar;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.function.Supplier;

/**
 * TC4 blockMagicalLog: type 0 greatwood, 1 silverwood, 2 silverwood knot (holds an aura node; drops silverwood);
 * meta = type | axis (4 east/west, 8 north/south) like vanilla 1.7 logs.
 */
public class BlockMagicalLog extends LegacyBlockRotatedPillar {
    public static final String[] woodType = {"greatwood", "silverwood", "silverwoodknot"};
    
    /** Knot harvest: wisp essence drops from the node aspects (stage 4.3/ItemWispEssence). */
    public static KnotHarvest knotHarvest = (world, pos, tile) -> { };

    public interface KnotHarvest {
        void harvest(World world, BlockPos pos, TileEntity tile);
    }

    @SideOnly(Side.CLIENT)
    private IIcon[] treeSide;
    @SideOnly(Side.CLIENT)
    private IIcon[] treeTop;

    public BlockMagicalLog() {
        super(Material.WOOD);
        setCreativeTab(TC4Tab.TAB);
        setHardness(2.5F);
        setStepSound(SoundType.WOOD);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        treeSide = new IIcon[woodType.length];
        treeTop = new IIcon[woodType.length];
        for (int i = 0; i < woodType.length; i++) {
            treeSide[i] = ir.registerIcon("thaumcraft4:" + woodType[i] + "side");
            treeTop[i] = ir.registerIcon("thaumcraft4:" + woodType[i] + "top");
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getTopIcon(int type) {
        return treeTop[type % treeTop.length];
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getSideIcon(int type) {
        return treeSide[type % treeSide.length];
    }

    public static int limitToValidMetadata(int meta) {
        return meta & 3;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!world.isAreaLoaded(pos.add(-5, -5, -5), pos.add(5, 5, 5))) return;
        for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-4, -4, -4), pos.add(4, 4, 4))) {
            IBlockState s = world.getBlockState(p);
            if (!s.getBlock().isAir(s, world, p)) s.getBlock().beginLeavesDecay(s, world, p.toImmutable());
        }
    }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (limitToValidMetadata(meta(state)) == 2 && !world.isRemote) knotHarvest.harvest(world, pos, world.getTileEntity(pos));
        super.onBlockHarvested(world, pos, state, player);
    }

    @Override
    public int damageDropped(int meta) {
        return (meta & 3) == 2 ? 1 : meta & 3;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
    }

    @Override
    public boolean canSustainLeaves(IBlockState state, IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canBeReplacedByLeaves(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean isWood(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    /** TC4 checks (meta & 2) == 2: knots glow (7), plain silverwood does not. */
    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return (meta(world, new BlockPos(x, y, z)) & 2) == 2 ? 7 : 0;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return limitToValidMetadata(meta(state)) == 2;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return limitToValidMetadata(meta(state)) == 2 ? new com.electrifiedded.thaumcraft4.tiles.TileNode() : null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(World world, BlockPos pos, ParticleManager manager) {
        if (limitToValidMetadata(meta(world, pos)) == 2) {
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.burst(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0F);
            SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "craftfail"));
            if (s != null) world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
        return super.addDestroyEffects(world, pos, manager);
    }

    @Override
    public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
        return 5;
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
        return 5;
    }
}
