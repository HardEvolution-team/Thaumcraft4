package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.entities.EntityFallingTaint;
import com.electrifiedded.thaumcraft4.potions.TC4Potions;
import com.electrifiedded.thaumcraft4.world.WorldUtils;
import com.electrifiedded.thaumcraft4.world.biomes.TC4Biomes;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockTaint: 0 crusted taint (falls, slides off ledges, turns into flux goo), 1 tainted soil (biome-tinted,
 * reverts to dirt outside the taint biome), 2 flesh block (inert). Spreads the taint biome and fibrous taint.
 * TC4 BlockTaintRenderer (glowing nodules on 5% of faces) = baked overlay parts keyed by position.
 */
public class BlockTaint extends LegacyBlock {
    /** Taint spore swarmer (stage 12.2): spawn one at the block if none within 16; true = spawned (block is removed). */
    public static SporeSpawner swarmerSpawner = (world, x, y, z) -> false;

    public interface SporeSpawner { boolean spawn(World world, int x, int y, int z); }

    @SideOnly(Side.CLIENT)
    private IIcon iconCrust, iconSoil, iconFlesh;
    private SoundType gore;

    public BlockTaint() {
        super(MaterialTaint.TAINT);
        setHardness(2.0F);
        setResistance(10.0F);
        setTickRandomly(true);
        setCreativeTab(TC4Tab.TAB);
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
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m = 0; m <= 2; m++) list.add(new ItemStack(item, 1, m));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        iconCrust = ir.registerIcon("thaumcraft4:taint_crust");
        iconSoil = ir.registerIcon("thaumcraft4:taint_soil");
        iconFlesh = ir.registerIcon("thaumcraft4:fleshblock");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int md) {
        if (md == 1) return iconSoil;
        return md == 2 ? iconFlesh : iconCrust;
    }

    // ---- render: base cube + nodule overlay (TC4 pass 1, brightness 200 -> untinted, not emissive) ---------------

    @Override
    protected boolean hasWorldRenderKey() {
        return true;
    }

    /** TC4 passes these side numbers to getOverlayBlockTexture for faces DOWN..EAST. */
    static final int[] OVERLAY_ARG = {1, 0, 3, 2, 5, 4};

    /** 0 = blank, 1..3 = taint_over_N; TC4 BlockTaintFibres.getOverlayBlockTexture. */
    static int overlayAt(int x, int y, int z, int arg) {
        Random r = new Random(arg + y + (long) x * z);
        return r.nextInt(100) < 95 ? 0 : r.nextInt(3) + 1;
    }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!(state instanceof net.minecraftforge.common.property.IExtendedBlockState ext)) return state;
        int md = meta(state);
        int code = 0;
        if (md == 0 || md == 1) {
            for (int f = 0; f < 6; f++) code |= overlayAt(pos.getX(), pos.getY(), pos.getZ(), OVERLAY_ARG[f]) << (f * 2);
        }
        return ext.withProperty(LegacyMetaBlock.RENDER_KEY, md | code << 4);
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
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        int code = key >> 4;
        if (code == 0) return null;
        BlockTaintFibres fib = (BlockTaintFibres) ConfigBlocks.blockTaintFibres;
        List<ArchaicRenderPart> parts = new ArrayList<>();
        parts.add(ArchaicRenderPart.box(0, 0, 0, 1, 1, 1, getIcon(0, key & 15)));
        IIcon[] over = new IIcon[6];
        for (int f = 0; f < 6; f++) {
            int o = code >> (f * 2) & 3;
            over[f] = o == 0 ? null : fib.iconOver[o];
        }
        double e = 0.002;
        parts.add(ArchaicRenderPart.box(new net.minecraft.util.math.AxisAlignedBB(-e, -e, -e, 1 + e, 1 + e, 1 + e), over).color(0xFFFFFE));
        return parts;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getRenderLayer() {
        return net.minecraft.util.BlockRenderLayer.CUTOUT_MIPPED;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int md) {
        return md == 1 ? 7160201 : 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        if (meta(world, new BlockPos(x, y, z)) != 1) return 0xFFFFFF;
        return BlockTaintFibres.biomeGrass(world, x, y, z);
    }

    // ---- logic ----------------------------------------------------------------------------------------------------

    static boolean isTaintBiome(World world, int x, int z) {
        return world.getBiome(new BlockPos(x, 64, z)) == TC4Biomes.biomeTaint;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return;
        int md = meta(world, new BlockPos(x, y, z));
        if (md == 2) return;
        BlockTaintFibres.taintBiomeSpread(world, x, y, z, random, this);
        if (md == 0) {
            if (tryToFall(world, x, y, z, x, y, z)) return;
            if (world.isAirBlock(new BlockPos(x, y + 1, z))) {
                boolean doIt = true;
                EnumFacing dir = EnumFacing.byIndex(2 + random.nextInt(4));
                for (int a = 0; a < 4; a++) {
                    if (!world.isAirBlock(new BlockPos(x + dir.getXOffset(), y - a, z + dir.getZOffset()))) { doIt = false; break; }
                    if (world.getBlockState(new BlockPos(x, y - a, z)).getBlock() != this) { doIt = false; break; }
                }
                if (doIt && tryToFall(world, x, y, z, x + dir.getXOffset(), y, z + dir.getZOffset())) return;
            }
        }
        int xx = x + random.nextInt(3) - 1, yy = y + random.nextInt(5) - 3, zz = z + random.nextInt(3) - 1;
        BlockPos pos = new BlockPos(x, y, z);
        if (isTaintBiome(world, xx, zz)) {
            if (world.isBlockLoaded(new BlockPos(xx, yy, zz))) BlockTaintFibres.spreadFibres(world, xx, yy, zz);
            if (md == 0) {
                if (TC4Config.spawnTaintSpore && world.isAirBlock(pos.up()) && random.nextInt(200) == 0) {
                    swarmerSpawner.spawn(world, x, y, z);
                } else {
                    boolean doIt = world.getBlockState(pos.up()).getBlock() == this;
                    if (doIt) for (EnumFacing d : EnumFacing.HORIZONTALS) {
                        if (world.getBlockState(pos.offset(d)).getBlock() != this) { doIt = false; break; }
                    }
                    if (doIt) toGoo(world, pos);
                }
            }
        } else if (md == 0 && random.nextInt(20) == 0) {
            toGoo(world, pos);
        } else if (md == 1 && random.nextInt(10) == 0) {
            world.setBlockState(pos, Blocks.DIRT.getDefaultState(), 3);
        }
    }

    private static void toGoo(World world, BlockPos pos) {
        Block goo = ConfigBlocks.blockFluxGoo;
        // TC4 meta = quantaPerBlock (8, one past full in 1.12's LEVEL scale) -> full block level 7
        world.setBlockState(pos, goo.getDefaultState().withProperty(net.minecraftforge.fluids.BlockFluidBase.LEVEL, 7), 3);
    }

    @Override
    public Item getItemDropped(int md, Random rand, int fortune) {
        if (md == 1) return Item.getItemFromBlock(Blocks.DIRT);
        return md == 2 ? Items.ROTTEN_FLESH : net.minecraft.init.Items.AIR;
    }

    @Override
    public int damageDropped(int md) {
        return 0;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return new ItemStack(this, 1, meta(state));
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return meta(state) == 2 || super.canSilkHarvest(world, pos, state, player);
    }

    @Override
    protected ItemStack getSilkTouchDrop(IBlockState state) {
        return new ItemStack(this, 1, meta(state));
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        return meta == 2 ? 9 : 1;
    }

    @Override
    @SuppressWarnings("deprecation")
    public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
        int md = meta(state);
        if (md == 0) return 1.75F;
        if (md == 1) return 1.5F;
        return md == 2 ? 0.2F : super.getBlockHardness(state, world, pos);
    }

    public static boolean canFallBelow(World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        for (int xx = -1; xx <= 1; xx++)
            for (int zz = -1; zz <= 1; zz++)
                for (int yy = -1; yy <= 1; yy++)
                    if (WorldUtils.isWoodLog(world, x + xx, y + yy, z + zz)) return false;
        IBlockState st = world.getBlockState(pos);
        Block l = st.getBlock();
        if (l.isAir(st, world, pos)) return true;
        if (l == ConfigBlocks.blockFluxGoo && meta(st) >= 4) return false;
        if (l == Blocks.FIRE || l == ConfigBlocks.blockTaintFibres) return true;
        if (l.isReplaceable(world, pos)) return true;
        Material m = st.getMaterial();
        return m == Material.WATER || m == Material.LAVA;
    }

    private boolean tryToFall(World world, int x, int y, int z, int x2, int y2, int z2) {
        int md = meta(world, new BlockPos(x, y, z));
        if (y2 >= 0 && canFallBelow(world, x2, y2 - 1, z2)) {
            if (world.isAreaLoaded(new BlockPos(x2, y2, z2), 32)) {
                EntityFallingTaint e = new EntityFallingTaint(world, x2 + 0.5F, y2 + 0.5F, z2 + 0.5F, this, md, x, y, z);
                world.spawnEntity(e);
                return true;
            }
            world.setBlockToAir(new BlockPos(x, y, z));
            while (canFallBelow(world, x2, y2 - 1, z2) && y2 > 0) y2--;
            if (y2 > 0) world.setBlockState(new BlockPos(x, y, z), state(this, md), 3); // sic TC4: back in place
        }
        return false;
    }

    /** TC4 hook after a falling taint block lands (no-op in TC4). */
    public void onFinishFalling(World world, int x, int y, int z, int md) {
    }

    @Override
    public void onEntityWalking(World world, int x, int y, int z, Entity entity) {
        if (meta(world, new BlockPos(x, y, z)) == 2) return;
        if (!world.isRemote && entity instanceof EntityLivingBase living && !living.isEntityUndead() && TC4Potions.FLUX_TAINT != null) {
            if (entity instanceof EntityPlayer && world.rand.nextInt(100) == 0) {
                living.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 80, 0, false, true));
            } else if (!(entity instanceof EntityPlayer) && world.rand.nextInt(20) == 0) {
                living.addPotionEffect(new PotionEffect(TC4Potions.FLUX_TAINT, 160, 0, false, true));
            }
        }
    }

    // TC4 randomDisplayTick: purple droplets under crusted taint -> FX stage 14.3

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        if (id == 1) {
            if (world.isRemote) playRoots(world, x, y, z);
            return true;
        }
        return false;
    }

    static void playRoots(World world, int x, int y, int z) {
        SoundEvent s = BlockFluxGoo.sound("roots");
        if (s != null) world.playSound(x, y, z, s, SoundCategory.BLOCKS, 0.1F, 0.9F + world.rand.nextFloat() * 0.2F, false);
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return true;
    }
}
