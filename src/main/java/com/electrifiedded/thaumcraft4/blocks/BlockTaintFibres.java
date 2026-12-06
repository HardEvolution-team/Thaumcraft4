package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockTaintFibres: 0 fibrous taint (film on solid neighbours, glowing nodules), 1/2 taint grass (2 glows),
 * 3 spore stalk, 4 mature spore stalk (carries a taint spore, glows). Spreads itself, the taint biome, crusted taint
 * (logs, gourds, cacti) and tainted soil (dirt/sand/clay) inside the taint biome; dies outside it.
 * TC4 BlockTaintFibreRenderer = baked parts keyed by (meta, solid-neighbour mask, nodule overlays, grass offset).
 */
public class BlockTaintFibres extends LegacyBlock {
    /** Stage 12.2: spawn an EntityTaintSpore on top of the stalk at x,y+1,z; true = spawned. */
    public static SporeSpawner sporeSpawner = (world, x, y, z) -> false;
    /** Stage 12.2: is there still a taint spore on the stalk (block above)? */
    public static SporeSpawner hasSpore = (world, x, y, z) -> false;

    public interface SporeSpawner { boolean spawn(World world, int x, int y, int z); }

    @SideOnly(Side.CLIENT)
    public IIcon[] iconOver;
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;
    private SoundType gore;

    public BlockTaintFibres() {
        super(MaterialTaint.TAINT);
        setHardness(1.0F);
        setResistance(5.0F);
        setTickRandomly(true);
        setCreativeTab(TC4Tab.TAB);
        float f = 0.2F;
        setBlockBounds(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, f * 3.0F, 0.5F + f);
    }

    @Override
    public SoundType getSoundType(IBlockState state, World world, BlockPos pos, @Nullable Entity entity) {
        if (gore == null) {
            SoundEvent s = BlockFluxGoo.sound("gore");
            if (s == null) return SoundType.SLIME;
            gore = new SoundType(0.5F, 0.8F, s, s, s, s, s);
        }
        return gore;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[5];
        iconOver = new IIcon[4];
        icon[0] = ir.registerIcon("thaumcraft4:taint_fibres");
        icon[1] = ir.registerIcon("thaumcraft4:taintgrass1");
        icon[2] = ir.registerIcon("thaumcraft4:taintgrass2");
        icon[3] = ir.registerIcon("thaumcraft4:taint_spore_stalk_1");
        icon[4] = ir.registerIcon("thaumcraft4:taint_spore_stalk_2");
        iconOver[0] = ir.registerIcon("thaumcraft4:blank");
        for (int a = 1; a < 4; a++) iconOver[a] = ir.registerIcon("thaumcraft4:taint_over_" + a);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int md) {
        return icon[md >= 0 && md < icon.length ? md : 0];
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m = 0; m <= 3; m++) list.add(new ItemStack(item, 1, m));
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        IBlockState st = world.getBlockState(new BlockPos(x, y, z));
        if (st.getBlock() != this) return 0;
        int md = meta(st);
        return md == 2 ? 8 : md == 4 ? 10 : 0;
    }

    // ---- colour ---------------------------------------------------------------------------------------------------

    /** TC4 colorMultiplier: 3x3 average of biome grass colours. */
    @SideOnly(Side.CLIENT)
    static int biomeGrass(IBlockAccess world, int x, int y, int z) {
        int r = 0, g = 0, b = 0;
        for (int k1 = -1; k1 <= 1; k1++) {
            for (int l1 = -1; l1 <= 1; l1++) {
                BlockPos p = new BlockPos(x + l1, y, z + k1);
                int c = world.getBiome(p).getGrassColorAtPos(p);
                r += (c & 0xFF0000) >> 16;
                g += (c & 0xFF00) >> 8;
                b += c & 0xFF;
            }
        }
        return (r / 9 & 0xFF) << 16 | (g / 9 & 0xFF) << 8 | b / 9 & 0xFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int md) {
        return net.minecraft.world.ColorizerGrass.getGrassColor(0.5, 1.0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return biomeGrass(world, x, y, z);
    }

    // ---- render ---------------------------------------------------------------------------------------------------
    // key bits: 0-2 meta, 3-8 film mask (solid non-taint neighbour per face), 9-20 nodule overlay per face (meta 0),
    // 21-28 grass offset nibbles + 1 (metas 1/2 on solid ground; 0 = not drawn)

    @Override
    protected boolean hasWorldRenderKey() {
        return true;
    }

    private static boolean film(IBlockAccess world, BlockPos pos, EnumFacing f) {
        BlockPos n = pos.offset(f);
        IBlockState s = world.getBlockState(n);
        return s.getBlock() != ConfigBlocks.blockTaint && s.isSideSolid(world, n, f.getOpposite());
    }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!(state instanceof net.minecraftforge.common.property.IExtendedBlockState ext)) return state;
        int md = meta(state);
        int key = md & 7;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (md <= 4) {
            for (EnumFacing f : EnumFacing.VALUES) {
                if (!film(world, pos, f)) continue;
                key |= 1 << (3 + f.getIndex());
                if (md == 0 && TC4Config.glowyTaint)
                    key |= BlockTaint.overlayAt(x, y, z, BlockTaint.OVERLAY_ARG[f.getIndex()]) << (9 + f.getIndex() * 2);
            }
        }
        if ((md == 1 || md == 2) && film(world, pos, EnumFacing.DOWN)) {
            long i1 = (long) x * 3129871L ^ (long) z * 116129781L ^ (long) y;
            i1 = i1 * i1 * 42317861L + i1 * 11L;
            key |= (int) ((i1 >> 16 & 15L) | (i1 >> 24 & 15L) << 4) << 21;
            key |= 1 << 29;
        }
        return ext.withProperty(LegacyMetaBlock.RENDER_KEY, key);
    }

    @Override
    public int getArchaicBaseKey(int key) {
        // the lib hands the BASE key to getArchaicRenderParts: keep every variant bit (icons mask it themselves)
        return key;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getArchaicIcon(int side, int key) {
        return getIcon(side, key & 7);
    }

    /** Items: TC4 draws no inventory block, the item is the flat icon -> a key with no parts and cross render type. */
    private static final int ITEM_KEY = 1 << 30;

    @Override
    public int getArchaicItemRenderKey(int meta) {
        return ITEM_KEY | (meta & 7);
    }

    @Override
    public int getArchaicRenderType(int key) {
        return (key & ITEM_KEY) != 0 ? RENDER_CROSS : RENDER_STANDARD;
    }

    private static final double FILM = 1 - 0.995, NODULE = 1 - 0.98;

    /** Thin slab on the wall of face f, only its inward face drawn. */
    @SideOnly(Side.CLIENT)
    private static ArchaicRenderPart wall(EnumFacing f, double d, IIcon ic) {
        AxisAlignedBB bb = switch (f) {
            case DOWN -> new AxisAlignedBB(0, 0, 0, 1, d, 1);
            case UP -> new AxisAlignedBB(0, 1 - d, 0, 1, 1, 1);
            case NORTH -> new AxisAlignedBB(0, 0, 0, 1, 1, d);
            case SOUTH -> new AxisAlignedBB(0, 0, 1 - d, 1, 1, 1);
            case WEST -> new AxisAlignedBB(0, 0, 0, d, 1, 1);
            case EAST -> new AxisAlignedBB(1 - d, 0, 0, 1, 1, 1);
        };
        IIcon[] ics = new IIcon[6];
        ics[f.getOpposite().getIndex()] = ic;
        ArchaicRenderPart p = ArchaicRenderPart.box(bb, ics);
        p.cull = false;
        return p;
    }

    @SideOnly(Side.CLIENT)
    private static double[] v(double x, double y, double z, double u, double vv) {
        return new double[]{x, y, z, u, vv};
    }

    /** 1.7 drawCrossedSquares (scale 1): two diagonal planes 0.45 from the centre. */
    @SideOnly(Side.CLIENT)
    private static void cross(List<ArchaicRenderPart> parts, IIcon ic, double ox, double oz) {
        double a = 0.5 - 0.45 + ox, b = 0.5 + 0.45 + ox, c = 0.5 - 0.45 + oz, d = 0.5 + 0.45 + oz;
        parts.add(ArchaicRenderPart.quad(ic, v(a, 1, c, 0, 0), v(a, 0, c, 0, 16), v(b, 0, d, 16, 16), v(b, 1, d, 16, 0)).doubleSided());
        parts.add(ArchaicRenderPart.quad(ic, v(a, 1, d, 0, 0), v(a, 0, d, 0, 16), v(b, 0, c, 16, 16), v(b, 1, c, 16, 0)).doubleSided());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        if ((key & ITEM_KEY) != 0) return null;
        int md = key & 7;
        List<ArchaicRenderPart> parts = new ArrayList<>();
        for (EnumFacing f : EnumFacing.VALUES) {
            if ((key >> (3 + f.getIndex()) & 1) == 0) continue;
            parts.add(wall(f, FILM, icon[0]));
            int o = key >> (9 + f.getIndex() * 2) & 3;
            if (o != 0) parts.add(wall(f, NODULE, iconOver[o]).color(0xFFFFFE));
        }
        if ((md == 1 || md == 2) && (key >> 29 & 1) != 0) {
            int off = key >> 21 & 0xFF;
            cross(parts, icon[md], ((off & 15) / 15.0 - 0.5) * 0.5, ((off >> 4 & 15) / 15.0 - 0.5) * 0.5);
        }
        if (md == 3 || md == 4) cross(parts, icon[md], 0, 0);
        if (parts.isEmpty()) parts.add(ArchaicRenderPart.box(0, 0, 0, 0, 0, 0, iconOver[0])); // TC4 "fix": nothing visible
        return parts;
    }

    @Override
    public int getRenderBlockPass() {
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

    // ---- logic ----------------------------------------------------------------------------------------------------

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (isOnlyAdjacentToTaint(world, x, y, z)) world.setBlockToAir(new BlockPos(x, y, z));
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        int md = meta(world, pos);
        taintBiomeSpread(world, x, y, z, random, this);
        if (md == 0 && isOnlyAdjacentToTaint(world, x, y, z) || !BlockTaint.isTaintBiome(world, x, z)) {
            world.setBlockToAir(pos);
            return;
        }
        int xx = x + random.nextInt(3) - 1, yy = y + random.nextInt(5) - 3, zz = z + random.nextInt(3) - 1;
        BlockPos p = new BlockPos(xx, yy, zz);
        if (!BlockTaint.isTaintBiome(world, xx, zz) || !world.isBlockLoaded(p)) return;
        if (spreadFibres(world, xx, yy, zz)) return;
        IBlockState bs = world.getBlockState(p);
        int adjacentTaint = getAdjacentTaint(world, xx, yy, zz);
        Material bm = bs.getMaterial();
        if (adjacentTaint >= 2 && (WorldUtils.isWoodLog(world, xx, yy, zz) || bm == Material.GOURD || bm == Material.CACTUS)) {
            world.setBlockState(p, state(ConfigBlocks.blockTaint, 0), 3);
            world.addBlockEvent(p, ConfigBlocks.blockTaint, 1, 0);
        }
        if (adjacentTaint >= 3 && !bs.getBlock().isAir(bs, world, p)
                && (bm == Material.SAND || bm == Material.GROUND || bm == Material.GRASS || bm == Material.CLAY)) {
            world.setBlockState(p, state(ConfigBlocks.blockTaint, 1), 3);
            world.addBlockEvent(p, ConfigBlocks.blockTaint, 1, 0);
        }
        if (md == 3 && TC4Config.spawnTaintSpore && random.nextInt(10) == 0 && world.isAirBlock(pos.up())) {
            if (sporeSpawner.spawn(world, x, y, z)) world.setBlockState(pos, state(this, 4), 3);
        } else if (md == 4 && !hasSpore.spawn(world, x, y, z)) {
            world.setBlockState(pos, state(this, 3), 3);
        }
    }

    public static boolean spreadFibres(World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        IBlockState st = world.getBlockState(pos);
        Block bi = st.getBlock();
        if (WorldUtils.isAdjacentToSolidBlock(world, x, y, z) && !isOnlyAdjacentToTaint(world, x, y, z) && !st.getMaterial().isLiquid()
                && (world.isAirBlock(pos) || bi.isReplaceable(world, pos) || bi instanceof BlockFlower || bi.isLeaves(st, world, pos))) {
            int md;
            if (world.rand.nextInt(10) != 0 || !world.isAirBlock(pos.up()) || !world.isSideSolid(pos.down(), EnumFacing.UP)) md = 0;
            else if (world.rand.nextInt(10) < 9) md = 1;
            else if (world.rand.nextInt(12) < 10) md = 2;
            else md = 3;
            world.setBlockState(pos, state(ConfigBlocks.blockTaintFibres, md), 3);
            world.addBlockEvent(pos, ConfigBlocks.blockTaintFibres, 1, 0);
            return true;
        }
        return false;
    }

    public static void taintBiomeSpread(World world, int x, int y, int z, Random rand, Block block) {
        if (TC4Config.taintSpreadRate <= 0) return;
        int xx = rand.nextInt(3) - 1, zz = rand.nextInt(3) - 1;
        if (!BlockTaint.isTaintBiome(world, x + xx, z + zz) && rand.nextInt(TC4Config.taintSpreadRate * 5) == 0
                && getAdjacentTaint(world, x, y, z) >= 2) {
            WorldUtils.setBiomeAt(world, x + xx, z + zz, TC4Biomes.biomeTaint);
            world.addBlockEvent(new BlockPos(x, y, z), block, 1, 0);
        }
    }

    public static int getAdjacentTaint(IBlockAccess world, int x, int y, int z) {
        int count = 0;
        BlockPos pos = new BlockPos(x, y, z);
        for (EnumFacing d : EnumFacing.VALUES) {
            Block bi = world.getBlockState(pos.offset(d)).getBlock();
            if (bi == ConfigBlocks.blockTaint || bi == ConfigBlocks.blockTaintFibres) count++;
        }
        return count;
    }

    public static boolean isOnlyAdjacentToTaint(World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        for (EnumFacing d : EnumFacing.VALUES) {
            BlockPos n = pos.offset(d);
            if (!world.isAirBlock(n) && world.getBlockState(n).getMaterial() != MaterialTaint.TAINT) return false;
        }
        return true;
    }

    @Override
    public Item getItemDropped(int md, Random rand, int fortune) {
        return net.minecraft.init.Items.AIR;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityLivingBase living && !living.isEntityUndead() && TC4Potions.FLUX_TAINT != null) {
            if (entity instanceof EntityPlayer && world.rand.nextInt(1000) == 0) {
                living.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 80, 0, false, true));
            } else if (!(entity instanceof EntityPlayer) && world.rand.nextInt(500) == 0) {
                living.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 160, 0, false, true));
            }
        }
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        if (id == 1) {
            if (world.isRemote) BlockTaint.playRoots(world, x, y, z);
            return true;
        }
        return false;
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        return false;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        IBlockState st = world.getBlockState(pos);
        if (st.getBlock() != this) return;
        if (meta(st) == 0) {
            float f = 0.0625F;
            for (EnumFacing side : EnumFacing.VALUES) {
                BlockPos n = pos.offset(side);
                if (!world.getBlockState(n).isSideSolid(world, n, side.getOpposite())) continue;
                switch (side) {
                    case DOWN -> setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
                    case UP -> setBlockBounds(0.0F, 1.0F - f, 0.0F, 1.0F, 1.0F, 1.0F);
                    case NORTH -> setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
                    case SOUTH -> setBlockBounds(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
                    case WEST -> setBlockBounds(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
                    case EAST -> setBlockBounds(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }
                return;
            }
            setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, f, 1.0F);
        } else {
            setBlockBounds(0.2F, 0.0F, 0.2F, 0.8F, 0.8F, 0.8F);
        }
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return false;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return BlockTaint.isTaintBiome(world, x, z) && super.canPlaceBlockAt(world, x, y, z);
    }
}
