package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.Thaumcraft4;
import com.electrifiedded.thaumcraft4.tiles.TileResearchTable;
import com.electrifiedded.thaumcraft4.tiles.TileTable;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.function.IntFunction;

/**
 * TC4 blockTable. Metas: 0/1 plain table (rotation), 2-5 research table facing its second half, 6-9 that second half
 * (facing back + 4), 14 deconstruction table, 15 arcane worktable. Drawn by TESRs only.
 */
public class BlockTable extends LegacyBlock implements com.electrifiedded.thaumcraft4.api.wands.IWandable {
    /** Tiles of later stages: meta 14 deconstruction table (7.x), 15 arcane worktable (6.x); null = plain TileTable. */
    public static IntFunction<TileEntity> extraTiles = md -> null;
    /** GUI ids opened for metas 14/15 (TC4 8 / 13), -1 = none yet */
    public static IntFunction<Integer> extraGuis = md -> -1;
    public static final int GUI_RESEARCH_TABLE = 10;
    public static final int GUI_ARCANE_WORKBENCH = 13;
    public static final int GUI_DECONSTRUCTION_TABLE = 8;

    /** Which tile a meta needs: 0 plain/second half (TileTable), 1 research table, 14/15 their own tiles. */
    public static int tileKind(int md) { return md >= 14 ? md : md >= 2 && md <= 5 ? 1 : 0; }

    /** 1.12: the tile must be replaced when the meta switches tile kind (same block, so Forge keeps it by default;
     * on the client the stale TileTable stayed and the research table TESR drew nothing). */
    public static boolean tileChanges(IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock() || tileKind(meta(oldState)) != tileKind(meta(newState));
    }

    @SideOnly(Side.CLIENT) public IIcon icon;
    @SideOnly(Side.CLIENT) public IIcon iconQuill;

    public BlockTable() {
        super(Material.WOOD);
        setHardness(2.5F);
        setStepSound(SoundType.WOOD);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = ir.registerIcon("thaumcraft4:woodplain");
        iconQuill = ir.registerIcon("thaumcraft4:tablequill");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) { return icon; }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return side == EnumFacing.UP || super.isSideSolid(state, world, pos, side);
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return face == EnumFacing.UP ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        if (extraTiles.apply(14) != null) list.add(new ItemStack(item, 1, 14));
        if (extraTiles.apply(15) != null) list.add(new ItemStack(item, 1, 15));
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        int md = meta(state);
        if ((md <= 1 || md >= 6) && md < 14) return new TileTable();
        if (md >= 14) {
            TileEntity t = extraTiles.apply(md);
            return t != null ? t : new TileTable();
        }
        return new TileResearchTable();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) < 14) {
            int r = MathHelper.floor(placer.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
            setMeta(world, pos, r == 1 || r == 3 ? 1 : 0, 3);
        }
    }

    @Override
    public boolean isOpaqueCube() { return false; }

    @Override
    public boolean renderAsNormalBlock() { return false; }

    @Override
    public int getRenderType() { return -1; }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        dropItems(world, new BlockPos(x, y, z));
    }

    private static void dropItems(World world, BlockPos pos) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof IInventory inv) InventoryHelper.dropInventoryItems(world, pos, inv);
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        int md = meta(world, new BlockPos(x, y, z));
        return md >= 2 && md <= 9 ? 2 : super.getDamageValue(world, x, y, z);
    }

    @Override
    public int damageDropped(int md) { return md == 14 ? 14 : md == 15 ? 15 : 0; }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntity tile = world.getTileEntity(pos);
        int md = meta(world, pos);
        if (tile instanceof TileResearchTable && md >= 2 && md <= 5) {
            BlockPos other = pos.offset(EnumFacing.byIndex(md));
            IBlockState os = world.getBlockState(other);
            if (os.getBlock() != this || meta(os) < 6) {
                dropItems(world, pos);
                world.setBlockState(pos, state(this, 0), 3);
                world.setTileEntity(pos, new TileTable());
            }
        } else if (md >= 6 && md < 14) {
            TileEntity t2 = world.getTileEntity(pos.offset(EnumFacing.byIndex(md - 4)));
            if (!(t2 instanceof TileResearchTable)) world.setBlockState(pos, state(this, 0), 3);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntity te = world.getTileEntity(pos);
        int md = meta(world, pos);
        if (md <= 1 || te == null || player.isSneaking()) return false;
        if (world.isRemote) return true;
        if (md >= 14) {
            int gui = extraGuis.apply(md);
            if (gui >= 0) player.openGui(Thaumcraft4.instance, gui, world, x, y, z);
            return true;
        }
        if (te instanceof TileResearchTable) {
            player.openGui(Thaumcraft4.instance, GUI_RESEARCH_TABLE, world, x, y, z);
        } else {
            for (int a = 2; a < 6; a++) {
                BlockPos p = pos.offset(EnumFacing.byIndex(a));
                if (world.getTileEntity(p) instanceof TileResearchTable) {
                    player.openGui(Thaumcraft4.instance, GUI_RESEARCH_TABLE, world, p.getX(), p.getY(), p.getZ());
                    break;
                }
            }
        }
        return true;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return te != null && te.receiveClientEvent(id, param);
    }

    @Override
    @SuppressWarnings("deprecation")
    public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) {
        AxisAlignedBB b = new AxisAlignedBB(pos);
        return switch (meta(state)) {
            case 2, 6 -> b.expand(0, 0, -1);
            case 3, 7 -> b.expand(0, 0, 1);
            case 4, 8 -> b.expand(-1, 0, 0);
            case 5, 9 -> b.expand(1, 0, 0);
            default -> b;
        };
    }

    /** TC4 ItemInkwell.onItemUseFirst: scribing tools on a plain table next to another plain table -> research table (tools go in). */
    public static boolean makeResearchTable(World world, BlockPos pos, EntityPlayer player, ItemStack tools) {
        IBlockState st = world.getBlockState(pos);
        if (!(st.getBlock() instanceof BlockTable) || !(world.getTileEntity(pos) instanceof TileTable) || meta(st) >= 2) return false;
        if (world.isRemote) return true;
        Block bi = st.getBlock();
        for (int a = 2; a < 6; a++) {
            EnumFacing f = EnumFacing.byIndex(a);
            BlockPos p2 = pos.offset(f);
            IBlockState s2 = world.getBlockState(p2);
            if (s2.getBlock() == bi && world.getTileEntity(p2) instanceof TileTable && meta(s2) < 2) {
                world.setBlockState(pos, state(bi, a), 2);
                world.setTileEntity(pos, new TileResearchTable());
                world.setBlockState(p2, state(bi, f.getOpposite().getIndex() + 4), 2);
                if (world.getTileEntity(pos) instanceof TileResearchTable rt) {
                    ItemStack in = tools.copy();
                    in.setCount(1);
                    rt.setInventorySlotContents(0, in);
                    if (!player.capabilities.isCreativeMode) tools.shrink(1);
                    player.inventory.markDirty();
                }
                IBlockState now = world.getBlockState(pos);
                world.notifyBlockUpdate(pos, now, now, 3);
                IBlockState now2 = world.getBlockState(p2);
                world.notifyBlockUpdate(p2, now2, now2, 3);
                return true;
            }
        }
        return false;
    }

    /** 7.1 hook: new TileArcaneWorkbench (null = arcane workbench not ported yet, wand click does nothing) */
    public static java.util.function.Supplier<TileEntity> arcaneWorkbenchTile = () -> null;

    /** TC4: wand on a plain table (md 0/1) -> Arcane Workbench (md 15); a non-staff wand goes into slot 10. */
    @Override
    public int onWandRightClick(World world, ItemStack wandstack, EntityPlayer player, int x, int y, int z, int side, int md) {
        if (md > 1) return -1;
        TileEntity tawb = arcaneWorkbenchTile.get();
        if (tawb == null) return -1;
        if (world.isRemote) return 0;
        BlockPos pos = new BlockPos(x, y, z);
        world.setBlockState(pos, state(this, 15), 3);
        world.setTileEntity(pos, tawb);
        tawb = world.getTileEntity(pos);
        com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting wand = (com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting) wandstack.getItem();
        if (tawb instanceof IInventory inv && !wand.isStaff(wandstack)) {
            inv.setInventorySlotContents(10, wandstack.copy());
            player.inventory.setInventorySlotContents(player.inventory.currentItem, ItemStack.EMPTY);
        }
        if (tawb != null) tawb.markDirty();
        world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
        world.playSound(null, x + 0.5, y + 0.1, z + 0.5, net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, net.minecraft.util.SoundCategory.BLOCKS, 0.15F, 0.5F);
        return 0;
    }

    @Override public ItemStack onWandRightClick(World world, ItemStack wandstack, EntityPlayer player) { return null; }
    @Override public void onUsingWandTick(ItemStack wandstack, EntityPlayer player, int count) {}
    @Override public void onWandStoppedUsing(ItemStack wandstack, World world, EntityPlayer player, int count) {}
}
