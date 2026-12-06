package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaTransport;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.tiles.TileTube;
import com.electrifiedded.thaumcraft4.tiles.TileTubeBuffer;
import com.electrifiedded.thaumcraft4.tiles.TileTubeFilter;
import com.electrifiedded.thaumcraft4.tiles.TileTubeOneway;
import com.electrifiedded.thaumcraft4.tiles.TileTubeRestrict;
import com.electrifiedded.thaumcraft4.tiles.TileTubeValve;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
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
 * TC4 blockTube: 0 essentia tube, 1 valve, 3 filter, 4 buffer, 5 restrictor, 6 one-way valve (2 centrifuge and 7 crystalliser come
 * with 8.3). The model is rebuilt from the connections to neighbouring {@link IEssentiaTransport}s (render key = meta | connections).
 */
public class BlockTube extends LegacyBlock {
    private static final double W1 = 1 / 16.0, W4 = 4 / 16.0, W6 = 6 / 16.0, W7 = 7 / 16.0, W9 = 9 / 16.0, W10 = 10 / 16.0, W12 = 12 / 16.0;
    @SideOnly(Side.CLIENT) public IIcon[] icon;
    @SideOnly(Side.CLIENT) public IIcon iconValve;

    public BlockTube() {
        super(Material.IRON);
        setHardness(0.5F);
        setResistance(5.0F);
        setStepSound(SoundType.METAL);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[8];
        String[] n = {"pipe_1", "pipe_2", "pipe_3", "pipe_filter", "pipe_filter_core", "pipe_buffer", "pipe_restrict", "pipe_oneway"};
        for (int i = 0; i < 8; i++) icon[i] = ir.registerIcon("thaumcraft4:" + n[i]);
        iconValve = ir.registerIcon("thaumcraft4:pipe_valve");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int md) { return md == 4 ? icon[5] : md == 5 ? icon[6] : icon[0]; }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m : new int[]{0, 1, 2, 3, 4, 5, 6, 7}) list.add(new ItemStack(item, 1, m));
    }

    @Override
    public net.minecraft.util.EnumBlockRenderType getRenderType(IBlockState state) {
        return meta(state) == 2 || meta(state) == 7 ? net.minecraft.util.EnumBlockRenderType.ENTITYBLOCK_ANIMATED : super.getRenderType(state);
    }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }

    // ---- connections ------------------------------------------------------------------------------------------

    private static TileEntity connectable(IBlockAccess world, BlockPos pos, EnumFacing face) {
        TileEntity te = world.getTileEntity(pos.offset(face));
        return te instanceof IEssentiaTransport t && t.isConnectable(face.getOpposite()) ? te : null;
    }

    /** bit i = connected towards side i */
    static int connections(IBlockAccess world, BlockPos pos) {
        int c = 0;
        TileEntity self = world.getTileEntity(pos);
        IEssentiaTransport tube = self instanceof IEssentiaTransport t ? t : null;
        for (EnumFacing f : EnumFacing.VALUES)
            if ((tube == null || tube.isConnectable(f)) && connectable(world, pos, f) != null) c |= 1 << f.getIndex();
        return c;
    }

    private AxisAlignedBB boundsFor(IBlockAccess world, BlockPos pos, int md) {
        if (md == 2) return new AxisAlignedBB(0.25, 0, 0.25, 0.75, 1, 0.75);
        if (md == 7) return FULL_BLOCK_AABB;
        if (md == 4) return new AxisAlignedBB(0.25, 0.25, 0.25, 0.75, 0.75, 0.75);
        double minx = W6, maxx = W10, miny = W6, maxy = W10, minz = W6, maxz = W10;
        for (EnumFacing f : EnumFacing.VALUES) {
            if (connectable(world, pos, f) == null) continue;
            switch (f.getIndex()) {
                case 0 -> miny = 0;
                case 1 -> maxy = 1;
                case 2 -> minz = 0;
                case 3 -> maxz = 1;
                case 4 -> minx = 0;
                default -> maxx = 1;
            }
        }
        return new AxisAlignedBB(minx, miny, minz, maxx, maxy, maxz);
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return boundsFor(world, pos, meta(state)); }
    @Override public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) { return boundsFor(world, pos, meta(state)).grow(0.002).offset(pos); }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> list, Entity entity, boolean isActualState) {
        addCollisionBoxToList(pos, entityBox, list, meta(state) == 2 || meta(state) == 7 ? FULL_BLOCK_AABB : boundsFor(world, pos, meta(state)));
    }

    // ---- tiles ------------------------------------------------------------------------------------------------

    @Override public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return switch (meta(state)) {
            case 0 -> new TileTube();
            case 1 -> new TileTubeValve();
            case 2 -> new com.electrifiedded.thaumcraft4.tiles.TileCentrifuge();
            case 3 -> new TileTubeFilter();
            case 7 -> new com.electrifiedded.thaumcraft4.tiles.TileEssentiaCrystalizer();
            case 4 -> new TileTubeBuffer();
            case 5 -> new TileTubeRestrict();
            case 6 -> new TileTubeOneway();
            default -> null;
        };
    }

    @Override public int damageDropped(int meta) { return meta; }

    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        if (world.getTileEntity(pos) instanceof TileTubeBuffer b) {
            float r = b.aspects.visSize() / 8.0F;
            return MathHelper.floor(r * 14.0F) + (b.aspects.visSize() > 0 ? 1 : 0);
        }
        return 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof TileTubeFilter f && f.aspectFilter != null && !world.isRemote)
            world.spawnEntity(new EntityItem(world, x + 0.5F, y + 0.5F, z + 0.5F, new ItemStack(ConfigItems.itemResource, 1, 13)));
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        BlockPos pos = new BlockPos(x, y, z);
        int md = meta(world, pos);
        ItemStack held = player.getHeldItem(EnumHand.MAIN_HAND);
        if (md == 1) {
            if (!held.isEmpty() && (held.getItem() instanceof ItemWandCasting || held.getItem() == Item.getItemFromBlock(this))) return false;
            if (world.getTileEntity(pos) instanceof TileTubeValve v) {
                if (!world.isRemote) v.flip(!v.allowFlow);
                return true;
            }
        }
        if (md == 3 && world.getTileEntity(pos) instanceof TileTubeFilter f) {
            if (player.isSneaking() && f.aspectFilter != null) {
                f.aspectFilter = null;
                if (!world.isRemote) {
                    EnumFacing fd = EnumFacing.byIndex(side);
                    world.spawnEntity(new EntityItem(world, x + 0.5F + fd.getXOffset() / 3.0F, y + 0.5F, z + 0.5F + fd.getZOffset() / 3.0F, new ItemStack(ConfigItems.itemResource, 1, 13)));
                    TC4Sounds.atEntityPos(world, pos, "page", 1.0F, 1.0F);
                    notifyUpdate(world, pos);
                }
                return true;
            }
            if (!held.isEmpty() && f.aspectFilter == null && held.getItem() == ConfigItems.itemResource && held.getMetadata() == 13) {
                com.electrifiedded.thaumcraft4.api.aspects.AspectList al = ((IEssentiaContainerItem) held.getItem()).getAspects(held);
                if (al != null) {
                    f.aspectFilter = al.getAspects()[0];
                    held.shrink(1);
                    if (!world.isRemote) {
                        TC4Sounds.atEntityPos(world, pos, "page", 1.0F, 1.0F);
                        notifyUpdate(world, pos);
                    }
                }
                return true;
            }
        }
        return false;
    }

    private static void notifyUpdate(World world, BlockPos pos) {
        IBlockState s = world.getBlockState(pos);
        world.notifyBlockUpdate(pos, s, s, 3);
        if (world.getTileEntity(pos) != null) world.getTileEntity(pos).markDirty();
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return te != null && te.receiveClientEvent(id, param);
    }

    // ---- model: key = meta | connections << 4 | notConduit << 16 | extended << 17 (6 bits) | filter aspect + 1 << 23 ---------------

    @Override protected boolean hasWorldRenderKey() { return true; }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!(state instanceof net.minecraftforge.common.property.IExtendedBlockState ext)) return state;
        int md = meta(state);
        int conn = connections(world, pos);
        int notConduit = 0, extended = 0;
        for (EnumFacing f : EnumFacing.VALUES) {
            if ((conn & 1 << f.getIndex()) == 0) continue;
            TileEntity te = world.getTileEntity(pos.offset(f));
            if (!(te instanceof TileTube)) notConduit = 1;
            if (te instanceof IEssentiaTransport t && t.renderExtendedTube()) extended |= 1 << f.getIndex();
        }
        int aspect = 0;
        if (md == 3 && world.getTileEntity(pos) instanceof TileTubeFilter f && f.aspectFilter != null) aspect = TileTube.aspectIndex(f.aspectFilter) + 1;
        return ext.withProperty(LegacyMetaBlock.RENDER_KEY, md | conn << 4 | notConduit << 10 | extended << 11 | aspect << 17);
    }

    @Override public int getArchaicBaseKey(int key) { return key; }

    /** inventory: a straight tube along Y */
    @Override public int getArchaicItemRenderKey(int meta) { return meta | 3 << 4; }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getArchaicIcon(int side, int key) { return getIcon(side, key & 15); }

    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        List<ArchaicRenderPart> parts = new ArrayList<>();
        int md = key & 15, conn = key >> 4 & 63;
        boolean notConduit = (key >> 10 & 1) != 0;
        int ext = key >> 11 & 63, aspect = key >> 17;
        if (md == 2 || md == 7) return parts;
        IIcon main = getIcon(0, md);
        double e = W6; // the extended tube end of a jar etc.
        double[] lo = {W7, W7, W7}, hi = {W9, W9, W9};
        boolean drawn = false;
        // per axis arm (X, Y, Z): extent from the side bits
        for (int axis = 0; axis < 3; axis++) {
            int minSide = axis == 0 ? 4 : axis == 1 ? 0 : 2, maxSide = minSide + 1;
            boolean any = false;
            double mn = W7, mx = W9;
            if ((conn >> minSide & 1) != 0) { mn = (ext >> minSide & 1) != 0 ? -e : 0; any = true; }
            if ((conn >> maxSide & 1) != 0) { mx = (ext >> maxSide & 1) != 0 ? 1 + e : 1; any = true; }
            if (!any) continue;
            drawn = true;
            double[] a = {W7, W7, W7}, b = {W9, W9, W9};
            a[axis] = mn;
            b[axis] = mx;
            parts.add(ArchaicRenderPart.box(a[0], a[1], a[2], b[0], b[1], b[2], main));
        }
        if (md == 3) {
            double q = 1 / 32.0;
            parts.add(ArchaicRenderPart.box(W6 - q, W6 - q, W6 - q, W10 + q, W10 + q, W10 + q, icon[3]));
            ArchaicRenderPart core = ArchaicRenderPart.box(W6 - q, W6 - q, W6 - q, W10 + q, W10 + q, W10 + q, icon[4]);
            if (aspect > 0 && aspect - 1 < TileTube.aspectOrder.size()) core = core.color(TileTube.aspectOrder.get(aspect - 1).getColor());
            parts.add(core);
        } else if (md == 4) {
            parts.add(ArchaicRenderPart.box(W4, W4, W4, W12, W12, W12, main));
        } else if (drawn && !notConduit && md != 1) {
            double q = 1 / 32.0;
            parts.add(ArchaicRenderPart.box(W7 - q, W7 - q, W7 - q, W9 + q, W9 + q, W9 + q, md == 5 ? main : icon[2]));
        } else {
            parts.add(ArchaicRenderPart.box(W6, W6, W6, W10, W10, W10, icon[1]));
        }
        if (md == 6) { /* oneway valve rings: TESR */ }
        return parts;
    }

    /** TC4 BlockTube.getSelectedBoundingBox keeps the full block for the crystalliser (7) - n/a yet */
    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getRenderLayer() { return net.minecraft.util.BlockRenderLayer.CUTOUT; }
}
