package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.world.ThaumcraftWorldGenerator;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;
import java.util.function.IntFunction;
import java.util.function.Supplier;

/**
 * TC4 blockAiry (invisible, drawn by tiles/FX): 0 aura node, 1 nitor light, 2 glimmering light (counts as leaves),
 * 3 arcane lamp light, 4 warding fence (blocks mobs unless the warding stone is powered), 5 energized node,
 * 10 energy field (hurts, fades), 11 eldritch field (weakness, slows), 12 barrier (unbreakable).
 */
public class BlockAiry extends LegacyBlock {
    /** 0 TileNode, 1 TileNitor (FX only), 4 TileWardingStoneFence, 5 TileNodeEnergized */
    static TileEntity tile(int md) {
        return md == 0 ? new com.electrifiedded.thaumcraft4.tiles.TileNode() : md == 1 ? new com.electrifiedded.thaumcraft4.tiles.TileNitor() : md == 5 ? new com.electrifiedded.thaumcraft4.tiles.TileNodeEnergized()
                : md == 4 ? new com.electrifiedded.thaumcraft4.tiles.TileWardingStoneFence() : null;
    }
    /** TC4: warding stone 1-2 blocks under a fence block; the fence is open (passable) while that stone is powered. */
    private static boolean fencePowered(IBlockAccess access, BlockPos pos) {
        if (!(access instanceof World world)) return false;
        int a = world.getBlockState(pos.down()).getBlock() == com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockCosmeticSolid ? 1 : 2;
        return world.isBlockPowered(pos.down(a));
    }

    @SideOnly(Side.CLIENT)
    public IIcon blankIcon;

    public BlockAiry() {
        super(MaterialAiry.AIRY);
        setResistance(10.0F);
        setStepSound(new SoundType(0.0F, 1.0F, SoundType.CLOTH.getBreakSound(), SoundType.CLOTH.getStepSound(),
                SoundType.CLOTH.getPlaceSound(), SoundType.CLOTH.getHitSound(), SoundType.CLOTH.getFallSound()));
        setCreativeTab(TC4Tab.TAB);
        setTickRandomly(true);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        blankIcon = ir.registerIcon("thaumcraft4:blank");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return blankIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(World world, BlockPos pos, ParticleManager manager) {
        int meta = meta(world, pos);
        if (meta == 0 || meta == 5) {
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.burst(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0F);
            SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "craftfail"));
            if (s != null) world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addHitEffects(IBlockState state, World world, RayTraceResult target, ParticleManager manager) {
        return true; // nodes: infusedStoneSparkle -> 14.3
    }

    @Override
    @SuppressWarnings("deprecation")
    public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
        int md = meta(state);
        if (md == 0 || md == 5) return 2.0F;
        if (md == 10 || md == 11) return 100.0F;
        return md == 12 ? -1.0F : super.getBlockHardness(state, world, pos);
    }

    @Override
    public float getExplosionResistance(World world, BlockPos pos, @Nullable Entity exploder, Explosion explosion) {
        int md = meta(world, pos);
        if (md == 0 || md == 5) return 200.0F;
        if (md == 10 || md == 11) return 50.0F;
        return md == 12 ? Float.MAX_VALUE : super.getExplosionResistance(world, pos, exploder, explosion);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        int md = meta(world, new BlockPos(x, y, z));
        if (md == 1 || md == 2 || md == 3) return 15;
        if (md == 0 || md == 5 || md == 10 || md == 11) return 8;
        return 0;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int md = meta(world, new BlockPos(x, y, z));
        if (md != 3 && md != 4 && md != 10 && md != 11 && md != 12) setBlockBounds(0.3F, 0.3F, 0.3F, 0.7F, 0.7F, 0.7F);
        else setBlockBounds(0, 0, 0, 0, 0, 0);
    }

    @Override
    @SuppressWarnings("deprecation")
    public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) {
        int md = meta(state);
        if (md == 1) return super.getSelectedBoundingBox(state, world, pos);
        return new AxisAlignedBB(pos, pos);
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        int md = meta(world, pos);
        return md == 2 || md == 3 || md == 4 || md == 10 || md == 11;
    }

    @Override
    public boolean canBeReplacedByLeaves(IBlockAccess world, int x, int y, int z) {
        int md = meta(world, new BlockPos(x, y, z));
        return md == 2 || md == 3 || md == 4 || super.canBeReplacedByLeaves(world, x, y, z);
    }

    @Override
    public boolean isLeaves(IBlockAccess world, int x, int y, int z) {
        int md = meta(world, new BlockPos(x, y, z));
        return md == 2 || md == 3;
    }

    @Override
    public boolean isAir(IBlockState state, IBlockAccess world, BlockPos pos) {
        int md = meta(state);
        return md == 2 || md == 3 || md == 10 || md == 11;
    }

    private boolean fenceBlocks(World world, BlockPos pos, @Nullable Entity entity) {
        if (!(entity instanceof EntityLivingBase) || entity instanceof EntityPlayer) return false;
        return !fencePowered(world, pos);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB box, List<AxisAlignedBB> list,
                                      @Nullable Entity entity, boolean actual) {
        int md = meta(state);
        if (md == 4 && fenceBlocks(world, pos, entity) || md == 12) addCollisionBoxToList(pos, box, list, FULL_BLOCK_AABB);
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        if (meta(world, pos) == 4) {
            for (int a = 1; a < 3; a++) {
                if (world.getTileEntity(pos.down(a)) instanceof com.electrifiedded.thaumcraft4.tiles.TileWardingStone ws) return ws.gettingPower();
            }
        }
        return true;
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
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
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (meta(state) == 0 && !world.isRemote && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.api.nodes.INode n
                && n.getAspects().size() > 0) {
            for (com.electrifiedded.thaumcraft4.api.aspects.Aspect aspect : n.getAspects().getAspects()) {
                for (int a = 0; a <= n.getAspects().getAmount(aspect) / 10; a++) {
                    if (n.getAspects().getAmount(aspect) >= 5) {
                        ItemStack ess = new ItemStack(ConfigItems.itemWispEssence);
                        ((com.electrifiedded.thaumcraft4.items.ItemWispEssence) ess.getItem()).setAspects(ess, new com.electrifiedded.thaumcraft4.api.aspects.AspectList().add(aspect, 2));
                        spawnAsEntity(world, pos, ess);
                    }
                }
            }
        }
        super.onBlockHarvested(world, pos, state, player);
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return meta == 1 ? ConfigItems.itemResource : null;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return meta(state) == 1 ? new ItemStack(ConfigItems.itemResource, 1, 1) : ItemStack.EMPTY;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        if (stack.getMetadata() == 0 && entity instanceof EntityPlayer) {
            ThaumcraftWorldGenerator.createRandomNodeAt(world, x, y, z, world.rand, false, false, false);
        }
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        int md = meta(state);
        return md == 0 || md == 1 || md == 5;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return tile(meta(state));
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) == 5 && !energizedStable(world, pos)) explodify(world, x, y, z);
    }

    /** TC4: an energized node needs an unpowered node stabilizer below and a node transducer above. */
    private static boolean energizedStable(World world, BlockPos pos) {
        return !world.isBlockPowered(pos.down()) && world.getTileEntity(pos.down()) instanceof com.electrifiedded.thaumcraft4.tiles.TileNodeStabilizer
                && world.getTileEntity(pos.up()) instanceof com.electrifiedded.thaumcraft4.tiles.TileNodeConverter;
    }

    public static void explodify(World world, int x, int y, int z) {
        if (world.isRemote) return;
        world.setBlockToAir(new BlockPos(x, y, z));
        world.createExplosion(null, x + 0.5, y + 0.5, z + 0.5, 3.0F, false);
        Block goo = com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockFluxGoo, gas = com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockFluxGas;
        for (int a = 0; a < 50; a++) {
            BlockPos p = new BlockPos(x + world.rand.nextInt(8) - world.rand.nextInt(8), y + world.rand.nextInt(8) - world.rand.nextInt(8),
                    z + world.rand.nextInt(8) - world.rand.nextInt(8));
            if (world.isAirBlock(p)) world.setBlockState(p, state(p.getY() < y ? goo : gas, 8), 3);
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        int md = meta(world, new BlockPos(x, y, z));
        if (md == 10) {
            entity.attackEntityFrom(DamageSource.MAGIC, 1 + world.rand.nextInt(2));
            entity.motionX *= 0.8;
            entity.motionZ *= 0.8;
            if (!world.isRemote && world.rand.nextInt(100) == 0) world.setBlockToAir(new BlockPos(x, y, z));
        } else if (md == 11 && !(entity instanceof com.electrifiedded.thaumcraft4.api.entities.IEldritchMob)) {
            if (world.rand.nextInt(100) == 0) entity.attackEntityFrom(DamageSource.WITHER, 1.0F);
            entity.motionX *= 0.66;
            entity.motionZ *= 0.66;
            if (entity instanceof EntityPlayer player) player.addExhaustion(0.05F);
            if (entity instanceof EntityLivingBase living) living.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 100, 1, true, true));
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        int md = meta(world, new BlockPos(x, y, z));
        if ((md == 10 || md == 11) && !world.isRemote) world.setBlockToAir(new BlockPos(x, y, z));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World w, int i, int j, int k, Random r) {
        int md = meta(w, new BlockPos(i, j, k));
        if (md == 1) {
            w.getTileEntity(new BlockPos(i, j, k)); // Nitor placed before TileNitor existed has no tile saved: this creates it
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.sparkle(w, i + 0.5F, j + 0.5F, k + 0.5F, i + 0.5F + (r.nextFloat() - r.nextFloat()) / 3.0F, j + 0.5F + (r.nextFloat() - r.nextFloat()) / 3.0F,
                    k + 0.5F + (r.nextFloat() - r.nextFloat()) / 3.0F, true, 1.0F, 6, 3, 0.05F);
        } else if (md == 2 && r.nextInt(500) == 0) {
            int x1 = i + r.nextInt(3) - r.nextInt(3), y1 = j + r.nextInt(3) - r.nextInt(3), z1 = k + r.nextInt(3) - r.nextInt(3);
            int x2 = x1 + r.nextInt(3) - r.nextInt(3), y2 = y1 + r.nextInt(3) - r.nextInt(3), z2 = z1 + r.nextInt(3) - r.nextInt(3);
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.wisp(w, x1, y1, z1, x2, y2, z2, 0.1F + r.nextFloat() * 0.1F, 7, false, r.nextBoolean() ? -0.033F : 0.033F);
        } else if (md == 10 || md == 11) {
            float h = r.nextFloat() * 0.33F;
            if (md == 10) com.electrifiedded.thaumcraft4.client.fx.TC4Particles.spark(w, i + w.rand.nextFloat(), j + 0.1515F + h / 2.0F, k + w.rand.nextFloat(), 0.33F + h, 0.65F + w.rand.nextFloat() * 0.1F, 1.0F, 1.0F, 0.8F);
            else com.electrifiedded.thaumcraft4.client.fx.TC4Particles.spark(w, i + w.rand.nextFloat(), j + 0.1515F + h / 2.0F, k + w.rand.nextFloat(), 0.33F + h, 0.3F - w.rand.nextFloat() * 0.1F, 0.0F, 0.5F + w.rand.nextFloat() * 0.2F, 0.5F);
        }
        if ((md == 10 || md == 11) && r.nextInt(50) == 0) {
            SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("thaumcraft4", "jacobs"));
            if (s != null) w.playSound(i, j, k, s, SoundCategory.BLOCKS, 0.5F, 1.0F + (r.nextFloat() - r.nextFloat()) * 0.2F, false);
        }
    }
}
