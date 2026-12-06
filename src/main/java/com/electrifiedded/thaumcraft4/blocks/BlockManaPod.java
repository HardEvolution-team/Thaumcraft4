package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.ItemManaBean;
import com.electrifiedded.thaumcraft4.tiles.TileManaPod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** TC4 blockManaPod: hangs under a log in a MAGICAL biome, meta 0..7 = growth (and light), pod drawn by TileManaPodRenderer. */
public class BlockManaPod extends LegacyBlock {
    private static final float[] BOTTOM = {0.75F, 0.625F, 0.5F, 0.375F, 0.3125F, 0.25F, 0.1875F, 0.125F};
    /** Aspect of a pod broken this tick (the tile is gone before 1.7-order drops are built). */
    static final Map<String, Aspect> st = new HashMap<>();

    @SideOnly(Side.CLIENT)
    public IIcon[] icon;

    public BlockManaPod() {
        super(Material.PLANTS);
        setTickRandomly(true);
        setHardness(0.5F);
        setStepSound(SoundType.PLANT);
    }

    private static String key(World w, int x, int y, int z) {
        return w.provider.getDimension() + ":" + x + ":" + y + ":" + z;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[3];
        for (int i = 0; i < 3; i++) icon[i] = ir.registerIcon("thaumcraft4:manapod_stem_" + i);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icon[Math.min(meta, 2)];
    }

    @Override
    @SuppressWarnings("deprecation")
    public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
        return super.getBlockHardness(state, world, pos) / (8 - meta(state));
    }

    @Override
    public int getRenderType() {
        return 1;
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
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int l = meta(world, new BlockPos(x, y, z)) & 7;
        setBlockBounds(0.25F, BOTTOM[l], 0.25F, 0.75F, 1.0F, 0.75F);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!canBlockStay(world, x, y, z)) {
            BlockPos pos = new BlockPos(x, y, z);
            dropBlockAsItem(world, x, y, z, meta(world, pos), 0);
            world.setBlockToAir(pos);
        } else if (world.rand.nextInt(30) == 0) {
            TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
            if (tile instanceof TileManaPod pod) pod.checkGrowth();
            st.remove(key(world, x, y, z));
        }
    }

    public static boolean magicBiome(World world, BlockPos pos) {
        Biome b = world.getBiome(pos);
        return b != null && BiomeDictionary.hasType(b, BiomeDictionary.Type.MAGICAL);
    }

    public static boolean isLog(Block b) {
        return b == Blocks.LOG || b == Blocks.LOG2 || b == com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockMagicalLog;
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return magicBiome(world, pos) && isLog(world.getBlockState(pos.up()).getBlock());
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        return side == 0 && canBlockStay(world, x, y, z);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return meta(world, new BlockPos(x, y, z));
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canBlockStay(world, x, y, z)) {
            BlockPos pos = new BlockPos(x, y, z);
            dropBlockAsItem(world, x, y, z, meta(world, pos), 0);
            world.setBlockToAir(pos);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (tile instanceof TileManaPod pod && pod.aspect != null) st.put(key(world, x, y, z), pod.aspect);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> dropped = new ArrayList<>();
        if (meta < 2) return dropped;
        int n = meta == 7 && world.rand.nextFloat() > 0.33F ? 2 : 1;
        String k = key(world, x, y, z);
        Aspect aspect = st.get(k);
        if (aspect == null) {
            TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
            aspect = tile instanceof TileManaPod pod && pod.aspect != null ? pod.aspect : Aspect.PLANT;
        }
        for (int i = 0; i < n; i++) {
            ItemStack s = new ItemStack(ConfigItems.itemManaBean);
            ((ItemManaBean) s.getItem()).setAspects(s, new AspectList().add(aspect, 1));
            dropped.add(s);
        }
        st.remove(k);
        return dropped;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return new ItemStack(ConfigItems.itemManaBean);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return null;
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileManaPod();
    }
}
