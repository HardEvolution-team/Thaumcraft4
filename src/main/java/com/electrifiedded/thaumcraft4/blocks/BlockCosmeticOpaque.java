package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.tiles.TileOwned;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;

/** TC4 blockCosmeticOpaque: 0 amber block, 1 amber bricks, 2 warded glass (owned, connected texture, unbreakable by default). */
public class BlockCosmeticOpaque extends LegacyBlock {
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;
    @SideOnly(Side.CLIENT)
    public static IIcon[] wardedGlassIcon;

    /** TC4 UtilsFX.connectedTextureRefByID: 8-neighbour mask -> warded_glass_N index. */
    public static final int[] connectedTextureRefByID = {0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 4, 4, 5, 5, 4, 4, 5, 5, 17, 17, 22, 26, 17, 17, 22, 26, 16, 16, 20, 20, 16, 16, 28, 28, 21, 21, 46, 42, 21, 21, 43, 38, 4, 4, 5, 5, 4, 4, 5, 5, 9, 9, 30, 12, 9, 9, 30, 12, 16, 16, 20, 20, 16, 16, 28, 28, 25, 25, 45, 37, 25, 25, 40, 32, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 4, 4, 5, 5, 4, 4, 5, 5, 17, 17, 22, 26, 17, 17, 22, 26, 7, 7, 24, 24, 7, 7, 10, 10, 29, 29, 44, 41, 29, 29, 39, 33, 4, 4, 5, 5, 4, 4, 5, 5, 9, 9, 30, 12, 9, 9, 30, 12, 7, 7, 24, 24, 7, 7, 10, 10, 8, 8, 36, 35, 8, 8, 34, 11};

    public BlockCosmeticOpaque() {
        super(Material.ROCK);
        setResistance(5.0F);
        setHardness(1.5F);
        setStepSound(SoundType.STONE);
        setCreativeTab(TC4Tab.TAB);
        opaque = false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[3];
        icon[0] = ir.registerIcon("thaumcraft4:amberblock");
        icon[1] = ir.registerIcon("thaumcraft4:amberbrick");
        icon[2] = ir.registerIcon("thaumcraft4:amberblock_top");
        wardedGlassIcon = new IIcon[47];
        for (int a = 0; a < 47; a++) wardedGlassIcon[a] = ir.registerIcon("thaumcraft4:warded_glass_" + (a + 1));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 0 && side < 2) return icon[2];
        return meta == 2 ? wardedGlassIcon[0] : icon[Math.min(meta, 2)];
    }

    private boolean glass(IBlockAccess w, int x, int y, int z) {
        IBlockState s = w.getBlockState(new BlockPos(x, y, z));
        return s.getBlock() == this && LegacyMetaBlock.meta(s) == 2;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        if (LegacyMetaBlock.meta(world, new BlockPos(x, y, z)) != 2) return getIcon(side, LegacyMetaBlock.meta(world, new BlockPos(x, y, z)));
        boolean[] b = new boolean[8];
        if (side == 0 || side == 1) {
            b[0] = glass(world, x - 1, y, z - 1); b[1] = glass(world, x, y, z - 1); b[2] = glass(world, x + 1, y, z - 1);
            b[3] = glass(world, x - 1, y, z); b[4] = glass(world, x + 1, y, z);
            b[5] = glass(world, x - 1, y, z + 1); b[6] = glass(world, x, y, z + 1); b[7] = glass(world, x + 1, y, z + 1);
        } else if (side == 2 || side == 3) {
            int a = side == 2 ? 1 : -1, c = side == 3 ? 1 : -1;
            b[0] = glass(world, x + a, y + 1, z); b[1] = glass(world, x, y + 1, z); b[2] = glass(world, x + c, y + 1, z);
            b[3] = glass(world, x + a, y, z); b[4] = glass(world, x + c, y, z);
            b[5] = glass(world, x + a, y - 1, z); b[6] = glass(world, x, y - 1, z); b[7] = glass(world, x + c, y - 1, z);
        } else {
            int a = side == 5 ? 1 : -1, c = side == 4 ? 1 : -1;
            b[0] = glass(world, x, y + 1, z + a); b[1] = glass(world, x, y + 1, z); b[2] = glass(world, x, y + 1, z + c);
            b[3] = glass(world, x, y, z + a); b[4] = glass(world, x, y, z + c);
            b[5] = glass(world, x, y - 1, z + a); b[6] = glass(world, x, y - 1, z); b[7] = glass(world, x, y - 1, z + c);
        }
        int id = 0;
        for (int i = 0; i <= 7; i++) if (b[i]) id |= 1 << i;
        return wardedGlassIcon[connectedTextureRefByID[id]];
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) {
        return LegacyMetaBlock.meta(state) <= 1 ? 3 : super.getLightOpacity(state, world, pos);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m = 0; m <= 2; m++) list.add(new ItemStack(item, 1, m));
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isNormalCube(IBlockState state, IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return true;
    }

    /** 1.7 semantics: x,y,z is the neighbour; faces between different metas are drawn, between equal ones hidden. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        BlockPos n = new BlockPos(x, y, z);
        BlockPos self = n.offset(EnumFacing.byIndex(side).getOpposite());
        IBlockState ns = world.getBlockState(n);
        if (LegacyMetaBlock.meta(ns) != LegacyMetaBlock.meta(world.getBlockState(self))) return true;
        return ns.getBlock() != this && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random rand) {
        return 1;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return LegacyMetaBlock.meta(state) == 2;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return LegacyMetaBlock.meta(state) == 2 ? new TileOwned() : null;
    }

    @Override
    public boolean canEntityDestroy(IBlockState state, IBlockAccess world, BlockPos pos, Entity entity) {
        return LegacyMetaBlock.meta(state) != 2 && super.canEntityDestroy(state, world, pos, entity);
    }

    @Override
    public void onBlockExploded(World world, BlockPos pos, Explosion explosion) {
        if (LegacyMetaBlock.meta(world, pos) != 2) super.onBlockExploded(world, pos, explosion);
    }

    @Override
    public boolean canDropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public void onBlockPlacedBy(World w, int x, int y, int z, EntityLivingBase p, ItemStack is) {
        TileEntity tile = w.getTileEntity(new BlockPos(x, y, z));
        if (tile instanceof TileOwned owned && p instanceof EntityPlayer player) {
            owned.owner = player.getName();
            tile.markDirty();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
        if (LegacyMetaBlock.meta(state) == 2) return TC4Config.wardedStone ? -1.0F : 5.0F;
        return super.getBlockHardness(state, world, pos);
    }

    @Override
    public float getExplosionResistance(World world, BlockPos pos, Entity exploder, Explosion explosion) {
        return LegacyMetaBlock.meta(world, pos) == 2 ? 999.0F : super.getExplosionResistance(world, pos, exploder, explosion);
    }
}
