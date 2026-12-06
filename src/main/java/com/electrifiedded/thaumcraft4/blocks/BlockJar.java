package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.ItemJarFilled;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillable;
import com.electrifiedded.thaumcraft4.tiles.TileJarFillableVoid;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

/**
 * TC4 blockJar: 0 Warded Jar, 3 Void Jar. Metas 1 (brain in a jar, 9.x) and 2 (jarred node, 9.x) come later. Breaking a jar keeps its
 * content (filled-jar item); a Label right-clicked on the jar locks it to its aspect, a sneak click on the label side removes it.
 */
public class BlockJar extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon iconLiquid, iconJarBottom, iconJarSide, iconJarTop, iconJarTopVoid, iconJarSideVoid;

    public BlockJar() {
        super(Material.GLASS);
        setHardness(0.3F);
        setStepSound(SoundType.GLASS);
        setCreativeTab(TC4Tab.TAB);
        setLightLevel(0.66F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        iconLiquid = ir.registerIcon("thaumcraft4:animatedglow");
        iconJarSide = ir.registerIcon("thaumcraft4:jar_side");
        iconJarTop = ir.registerIcon("thaumcraft4:jar_top");
        iconJarTopVoid = ir.registerIcon("thaumcraft4:jar_top_void");
        iconJarSideVoid = ir.registerIcon("thaumcraft4:jar_side_void");
        iconJarBottom = ir.registerIcon("thaumcraft4:jar_bottom");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 3) return side == 0 ? iconJarBottom : side == 1 ? iconJarTopVoid : iconJarSideVoid;
        return side == 0 ? iconJarBottom : side == 1 ? iconJarTop : iconJarSide;
    }

    /** TC4 BlockJarRenderer: body 3..13 x 0..12 and neck 5..11 x 12..14 (sixteenths), glass textures */
    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        List<ArchaicRenderPart> parts = new ArrayList<>();
        boolean v = key == 3;
        IIcon top = v ? iconJarTopVoid : iconJarTop, side = v ? iconJarSideVoid : iconJarSide;
        IIcon[] f = {iconJarBottom, top, side, side, side, side};
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(3 / 16.0, 0, 3 / 16.0, 13 / 16.0, 12 / 16.0, 13 / 16.0), f));
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(5 / 16.0, 12 / 16.0, 5 / 16.0, 11 / 16.0, 14 / 16.0, 11 / 16.0), f));
        return parts;
    }

    @Override public int getRenderBlockPass() { return 1; }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 3));
    }

    @Override public boolean hasTileEntity(IBlockState state) { int m = meta(state); return m == 0 || m == 3; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return meta(state) == 3 ? new TileJarFillableVoid() : meta(state) == 0 ? new TileJarFillable() : null;
    }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }

    /** the TESR draws liquid + label, the glass comes from the baked parts */
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return super.getRenderType(state); }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) dropBlockAsItem(world, pos, state, 0);
        super.onBlockHarvested(world, pos, state, player);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (world == null) return drops;
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof TileJarFillable jar) {
            ItemStack drop = new ItemStack(ConfigItems.itemJarFilled);
            if (jar.amount <= 0 && jar.aspectFilter == null) drop = new ItemStack(this);
            if (te instanceof TileJarFillableVoid) drop.setItemDamage(3);
            if (jar.amount > 0) ((ItemJarFilled) ConfigItems.itemJarFilled).setAspects(drop, new AspectList().add(jar.aspect, jar.amount));
            if (jar.aspectFilter != null) {
                if (!drop.hasTagCompound()) drop.setTagCompound(new NBTTagCompound());
                drop.getTagCompound().setString("AspectFilter", jar.aspectFilter.getTag());
            }
            drops.add(drop);
        }
        return drops;
    }

    @Override public int damageDropped(int meta) { return meta; }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(World world, BlockPos pos, net.minecraft.client.particle.ParticleManager manager) { return false; }

    /** TC4 onBlockPlacedBy: the label faces the player */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase ent, ItemStack stack) {
        int l = MathHelper.floor(ent.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
        if (world.getTileEntity(new BlockPos(x, y, z)) instanceof TileJarFillable jar) {
            jar.facing = l == 0 ? 2 : l == 1 ? 5 : l == 2 ? 3 : 4;
            jar.markDirty();
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!(world.getTileEntity(pos) instanceof TileJarFillable jar)) return true;
        ItemStack held = player.getHeldItem(EnumHand.MAIN_HAND);
        if (player.isSneaking() && jar.aspectFilter != null && side == jar.facing) {
            // take the label off again
            jar.aspectFilter = null;
            if (!world.isRemote) {
                EnumFacing fd = EnumFacing.byIndex(side);
                world.spawnEntity(new EntityItem(world, x + 0.5F + fd.getXOffset() / 3.0F, y + 0.5F, z + 0.5F + fd.getZOffset() / 3.0F,
                        new ItemStack(ConfigItems.itemResource, 1, 13)));
                TC4Sounds.atEntityPos(world, pos, "page", 1.0F, 1.0F);
                jar.sync();
            }
        } else if (player.isSneaking() && held.isEmpty()) {
            // empty the jar
            jar.amount = 0;
            if (jar.aspectFilter == null) jar.aspect = null;
            if (!world.isRemote) {
                TC4Sounds.atEntityPos(world, pos, "jar", 0.4F, 1.0F);
                world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_SWIM, SoundCategory.BLOCKS, 0.5F, 1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.3F);
                jar.sync();
            }
        } else if (!held.isEmpty() && jar.aspectFilter == null && held.getItem() == ConfigItems.itemResource && held.getMetadata() == 13) {
            // a label: lock the jar to the label's aspect (or the jar's own content)
            AspectList la = ((com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem) held.getItem()).getAspects(held);
            if (jar.amount == 0 && la == null) return true;
            if (jar.amount == 0) jar.aspect = la.getAspects()[0];
            held.shrink(1);
            onBlockPlacedBy(world, x, y, z, player, ItemStack.EMPTY);
            jar.aspectFilter = jar.aspect;
            if (!world.isRemote) {
                TC4Sounds.atEntityPos(world, pos, "jar", 0.4F, 1.0F);
                jar.sync();
            }
        }
        return true;
    }

    private static final AxisAlignedBB BOX = new AxisAlignedBB(0.1875, 0, 0.1875, 0.8125, 0.75, 0.8125);

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return BOX; }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        if (world.getTileEntity(pos) instanceof TileJarFillable t) {
            float r = (float) t.amount / t.maxAmount;
            return MathHelper.floor(r * 14.0F) + (t.amount > 0 ? 1 : 0);
        }
        return 0;
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) { return meta(state) == 2 ? 11 : super.getLightValue(state, world, pos); }
}
