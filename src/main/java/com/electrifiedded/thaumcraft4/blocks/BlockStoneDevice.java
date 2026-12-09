package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix;
import com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar;
import com.electrifiedded.thaumcraft4.tiles.TilePedestal;
import com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockStoneDevice. Ported so far: 1 pedestal, 2 infusion matrix (7.3), 3/4 altar pillar (lower half with the tile / upper half).
 * 5 wand pedestal + 8 its vis focus, 9/10 node stabilizer (normal/advanced), 11 node transducer. Later: 12 spa, 13 focal
 * manipulator (9.4), 14 flux scrubber (8.5).
 */
public class BlockStoneDevice extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon[] iconPedestal;
    @SideOnly(Side.CLIENT) public IIcon[] iconFurnace;
    @SideOnly(Side.CLIENT) public IIcon[] iconWandPedestal, iconWandPedestalFocus;
    public static final int GUI_ALCHEMY_FURNACE = 9, GUI_FOCAL_MANIPULATOR = 20, GUI_SPA = 19;
    @SideOnly(Side.CLIENT) public IIcon[] iconSpa;

    public BlockStoneDevice() {
        super(Material.ROCK);
        setHardness(3.0F);
        setResistance(25.0F);
        setStepSound(SoundType.STONE);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        iconPedestal = new IIcon[]{ir.registerIcon("thaumcraft4:pedestal_side"), ir.registerIcon("thaumcraft4:pedestal_top")};
        String[] f = {"al_furnace_side", "al_furnace_top", "al_furnace_front_off", "al_furnace_front_on", "al_furnace_top_filled"};
        iconFurnace = new IIcon[5];
        for (int i = 0; i < 5; i++) iconFurnace[i] = ir.registerIcon("thaumcraft4:" + f[i]);
        iconSpa = new IIcon[]{ir.registerIcon("thaumcraft4:spa_side"), ir.registerIcon("thaumcraft4:spa_top")};
        iconWandPedestal = new IIcon[]{ir.registerIcon("thaumcraft4:wandpedestal_side"), ir.registerIcon("thaumcraft4:wandpedestal_top")};
        iconWandPedestalFocus = new IIcon[]{ir.registerIcon("thaumcraft4:wandpedestal_focus_side"), ir.registerIcon("thaumcraft4:wandpedestal_focus_top"),
                ir.registerIcon("thaumcraft4:wandpedestal_focus_bot")};
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 0) return side == 1 ? iconFurnace[1] : side > 1 ? iconFurnace[2] : iconFurnace[0];
        if (meta == 5) return side == 0 ? iconPedestal[1] : side == 1 ? iconWandPedestal[1] : iconWandPedestal[0];
        if (meta == 8) return side == 0 ? iconWandPedestalFocus[2] : side == 1 ? iconWandPedestalFocus[1] : iconWandPedestalFocus[0];
        if (meta == 12) return side == 0 ? iconPedestal[1] : side == 1 ? iconSpa[1] : iconSpa[0];
        return side <= 1 ? iconPedestal[1] : iconPedestal[0];
    }

    // key = meta | burning << 4 | filled << 5 (the furnace swaps its front and top icon)
    @Override protected boolean hasWorldRenderKey() { return true; }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!(state instanceof net.minecraftforge.common.property.IExtendedBlockState ext)) return state;
        int md = meta(state), key = md;
        if (md == 0 && world.getTileEntity(pos) instanceof TileAlchemyFurnace f) key |= (f.isBurning() ? 16 : 0) | (f.vis > 0 ? 32 : 0);
        return ext.withProperty(com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.RENDER_KEY, key);
    }

    @Override public int getArchaicBaseKey(int key) { return key; }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getArchaicIcon(int side, int key) {
        if ((key & 15) == 0) return side == 1 ? iconFurnace[(key & 32) != 0 ? 4 : 1] : side > 1 ? iconFurnace[(key & 16) != 0 ? 3 : 2] : iconFurnace[0];
        return getIcon(side, key & 15);
    }

    /** TC4 renderWorldBlock meta 1: base slab, post, cap */
    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        List<ArchaicRenderPart> parts = new ArrayList<>();
        if ((key & 15) == 0) {
            IIcon t = getArchaicIcon(1, key), fr = getArchaicIcon(2, key);
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0, 0, 1, 1, 1), new IIcon[]{iconFurnace[0], t, fr, fr, fr, fr}));
            return parts;
        }
        int md = key & 15;
        if (md == 5) {
            // TC4 BlockStoneDeviceRenderer meta 5: base, middle, column
            IIcon[] w = {iconPedestal[1], iconWandPedestal[1], iconWandPedestal[0], iconWandPedestal[0], iconWandPedestal[0], iconWandPedestal[0]};
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0, 0, 1, 0.25, 1), w));
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0.125, 0.25, 0.125, 0.875, 0.5, 0.875), w));
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0.25, 0.5, 0.25, 0.75, 1, 0.75), w));
            return parts;
        }
        if (md == 8) {
            // TC4 meta 8: centre plate, 4 feet and 4 uprights holding the top ring
            IIcon[] w = {iconWandPedestalFocus[2], iconWandPedestalFocus[1], iconWandPedestalFocus[0], iconWandPedestalFocus[0], iconWandPedestalFocus[0], iconWandPedestalFocus[0]};
            double w1 = 1 / 16.0, w3 = 3 / 16.0, w5 = 5 / 16.0, w7 = 7 / 16.0, w9 = 9 / 16.0, w11 = 11 / 16.0, w13 = 13 / 16.0, w15 = 15 / 16.0;
            double[][] boxes = {{w5, 0, w5, w11, w1, w11}, {w1, 0, w7, w5, w1, w9}, {w11, 0, w7, w15, w1, w9}, {w7, 0, w1, w9, w1, w5}, {w7, 0, w11, w9, w1, w15},
                    {w1, w1, w7, w3, w7, w9}, {w7, w1, w1, w9, w7, w3}, {w13, w1, w7, w15, w7, w9}, {w7, w1, w13, w9, w7, w15}};
            for (double[] b : boxes) parts.add(ArchaicRenderPart.box(new AxisAlignedBB(b[0], b[1], b[2], b[3], b[4], b[5]), w));
            return parts;
        }
        IIcon[] f = {iconPedestal[1], iconPedestal[1], iconPedestal[0], iconPedestal[0], iconPedestal[0], iconPedestal[0]};
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0, 0, 1, 0.25, 1), f));
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0.25, 0.25, 0.25, 0.75, 0.75, 0.75), f));
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0.125, 0.75, 0.125, 0.875, 1, 0.875), f));
        return parts;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
        list.add(new ItemStack(item, 1, 2));
        list.add(new ItemStack(item, 1, 5));
        list.add(new ItemStack(item, 1, 8));
        list.add(new ItemStack(item, 1, 9));
        list.add(new ItemStack(item, 1, 10));
        list.add(new ItemStack(item, 1, 11));
        list.add(new ItemStack(item, 1, 12));
        list.add(new ItemStack(item, 1, 13));
        list.add(new ItemStack(item, 1, 14));
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        int m = meta(state);
        return m == 2 || m == 3 || m == 4 || (m >= 9 && m <= 11) || m == 13 ? EnumBlockRenderType.ENTITYBLOCK_ANIMATED : super.getRenderType(state);
    }

    private static AxisAlignedBB boundsFor(int m) {
        return switch (m) {
            case 1 -> new AxisAlignedBB(0.25, 0, 0.25, 0.75, 0.99, 0.75);
            case 5 -> new AxisAlignedBB(0.25, 0, 0.25, 0.75, 1, 0.75);
            case 8 -> new AxisAlignedBB(0.0625, 0, 0.0625, 0.9375, 0.4375, 0.9375);
            case 3 -> new AxisAlignedBB(0, 0, 0, 1, 0.5, 1);
            case 4 -> new AxisAlignedBB(0, -1, 0, 1, -0.5, 1);
            default -> FULL_BLOCK_AABB;
        };
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return boundsFor(meta(state)); }
    @Override public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) { return boundsFor(meta(state)).offset(pos); }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        int m = meta(state);
        if (m == 0) return world.getTileEntity(pos) instanceof TileAlchemyFurnace f && f.isBurning() ? 12 : 0;
        return m == 2 ? 10 : super.getLightValue(state, world, pos);
    }

    /** the pillar halves drop the arcane stone blocks they were made of (cosmetic solid 7 / 6) */
    @Override
    public int damageDropped(int meta) { return meta == 3 ? 7 : meta == 4 ? 6 : meta; }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return (meta == 3 || meta == 4) && ConfigBlocks.blockCosmeticSolid != null ? Item.getItemFromBlock(ConfigBlocks.blockCosmeticSolid) : super.getItemDropped(meta, rand, fortune);
    }

    @Override public boolean hasTileEntity(IBlockState state) { int m = meta(state); return m <= 3 || m == 5 || (m >= 9 && m <= 11) || m == 12 || m == 13 || m == 14; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return switch (meta(state)) {
            case 0 -> new TileAlchemyFurnace();
            case 1 -> new TilePedestal();
            case 2 -> new TileInfusionMatrix();
            case 3 -> new TileInfusionPillar();
            case 5 -> new com.electrifiedded.thaumcraft4.tiles.TileWandPedestal();
            case 9, 10 -> new com.electrifiedded.thaumcraft4.tiles.TileNodeStabilizer();
            case 11 -> new com.electrifiedded.thaumcraft4.tiles.TileNodeConverter();
            case 12 -> new com.electrifiedded.thaumcraft4.tiles.TileSpa();
            case 13 -> new com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator();
            case 14 -> new com.electrifiedded.thaumcraft4.tiles.TileFluxScrubber();
            default -> null;
        };
    }

    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TilePedestal p) return net.minecraft.inventory.Container.calcRedstoneFromInventory(p);
        if (te instanceof com.electrifiedded.thaumcraft4.tiles.TileWandPedestal wp) {
            // TC4 InventoryUtils.calcRedstoneFromInventory-like: wand/amulet vis fill level
            ItemStack s = wp.getStackInSlot(0);
            if (s.getItem() instanceof com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting w) {
                float r = 0; int n = 0;
                for (com.electrifiedded.thaumcraft4.api.aspects.Aspect a : com.electrifiedded.thaumcraft4.api.aspects.Aspect.getPrimalAspects()) { r += w.getVis(s, a) / (float) w.getMaxVis(s); n++; }
                return net.minecraft.util.math.MathHelper.floor(r / n * 14.0F) + 1;
            }
            return s.isEmpty() ? 0 : 1;
        }
        return 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TilePedestal p) p.dropContents();
        if (te instanceof com.electrifiedded.thaumcraft4.tiles.TileSpa sp) InventoryHelper.dropInventoryItems(world, pos, sp);
        if (te instanceof com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator fm) InventoryHelper.dropInventoryItems(world, pos, fm);
        if (te instanceof com.electrifiedded.thaumcraft4.tiles.TileWandPedestal wp) wp.dropContents();
        if (te instanceof TileAlchemyFurnace f) net.minecraft.inventory.InventoryHelper.dropInventoryItems(world, pos, f);
        if (te instanceof TileInfusionMatrix m && m.crafting) world.createExplosion(null, x + 0.5, y + 0.5, z + 0.5, 2.0F, true);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        if (world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileNodeConverter c) { c.checkStatus(); return; }
        int m = meta(world, pos);
        if (m == 1) {
            if (!world.isAirBlock(pos.up()) && world.getTileEntity(pos) instanceof TilePedestal p) p.dropContents();
        } else if (m == 5) {
            if (!world.isAirBlock(pos.up()) && !isDevice(world, pos.up(), 8) && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileWandPedestal wp) wp.dropContents();
        } else if (m == 3) {
            if (!isDevice(world, pos.up(), 4)) { dropBlockAsItem(world, pos, world.getBlockState(pos), 0); world.setBlockToAir(pos); }
        } else if (m == 4) {
            if (!isDevice(world, pos.down(), 3)) { dropBlockAsItem(world, pos, world.getBlockState(pos), 0); world.setBlockToAir(pos); }
        }
    }

    private boolean isDevice(World w, BlockPos p, int md) { return w.getBlockState(p).getBlock() == this && meta(w, p) == md; }

    /** TC4: right click a pedestal puts the held item on it (one) / takes it back */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        if (world.isRemote) return true;
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) == 0 && world.getTileEntity(pos) instanceof TileAlchemyFurnace && !player.isSneaking()) {
            player.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, GUI_ALCHEMY_FURNACE, world, x, y, z);
            return true;
        }
        if (meta(world, pos) == 12 && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileSpa spa && !player.isSneaking()) {
            if (net.minecraftforge.fluids.FluidUtil.interactWithFluidHandler(player, EnumHand.MAIN_HAND, world, pos, EnumFacing.byIndex(side))) {
                world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_SWIM, SoundCategory.BLOCKS, 0.33F, 1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.3F);
            } else player.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, GUI_SPA, world, x, y, z);
            return true;
        }
        if (meta(world, pos) == 13 && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator && !player.isSneaking()) {
            if (com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper.isResearchComplete(player, "FOCALMANIPULATION"))
                player.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, GUI_FOCAL_MANIPULATOR, world, x, y, z);
            else player.sendMessage(new net.minecraft.util.text.TextComponentTranslation("tc.researchmissing").setStyle(new net.minecraft.util.text.Style().setColor(net.minecraft.util.text.TextFormatting.RED)));
            return true;
        }
        if (meta(world, pos) == 8 && isDevice(world, pos.down(), 5)) pos = pos.down();
        if (meta(world, pos) == 5 && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileWandPedestal wp) {
            ItemStack held = player.getHeldItem(EnumHand.MAIN_HAND);
            if (held.getItem() == Item.getItemFromBlock(this) && held.getMetadata() == 8) return false; // placing the focus on top
            if (!wp.getStackInSlot(0).isEmpty()) {
                ItemStack back = wp.getStackInSlot(0);
                wp.setInventorySlotContents(0, ItemStack.EMPTY);
                if (!player.inventory.addItemStackToInventory(back)) InventoryHelper.spawnItemStack(world, player.posX, player.posY + 0.5, player.posZ, back);
                player.inventoryContainer.detectAndSendChanges();
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.2F, ((world.rand.nextFloat() - world.rand.nextFloat()) * 0.7F + 1.0F) * 1.5F);
                return true;
            }
            if (com.electrifiedded.thaumcraft4.tiles.TileWandPedestal.accepts(held)) {
                ItemStack one = held.copy();
                one.setCount(1);
                wp.setInventorySlotContents(0, one);
                held.shrink(1);
                player.inventory.markDirty();
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.2F, ((world.rand.nextFloat() - world.rand.nextFloat()) * 0.7F + 1.0F) * 1.6F);
                return true;
            }
            return false;
        }
        if (meta(world, pos) == 1 && world.getTileEntity(pos) instanceof TilePedestal ped) {
            if (!ped.getStackInSlot(0).isEmpty()) {
                ItemStack back = ped.getStackInSlot(0);
                ped.setInventorySlotContents(0, ItemStack.EMPTY);
                if (!player.inventory.addItemStackToInventory(back)) InventoryHelper.spawnItemStack(world, player.posX, player.posY + 0.5, player.posZ, back);
                player.inventoryContainer.detectAndSendChanges();
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.2F, ((world.rand.nextFloat() - world.rand.nextFloat()) * 0.7F + 1.0F) * 1.5F);
                return true;
            }
            ItemStack held = player.getHeldItem(EnumHand.MAIN_HAND);
            if (!held.isEmpty()) {
                ItemStack one = held.copy();
                one.setCount(1);
                ped.setInventorySlotContents(0, one);
                held.shrink(1);
                player.inventory.markDirty();
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.2F, ((world.rand.nextFloat() - world.rand.nextFloat()) * 0.7F + 1.0F) * 1.6F);
                return true;
            }
        }
        return false;
    }

    /** TC4 block event 1: the altar was built (sparkles + stone break), 11/12 are forwarded to the pedestal tile */
    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        BlockPos pos = new BlockPos(x, y, z);
        if (id == 1) {
            if (world.isRemote) {
                MsgBlockSparkle.clientSparkle(world, pos, 11960575);
                world.playEvent(2001, pos, Block.getStateId(net.minecraft.init.Blocks.STONEBRICK.getDefaultState()));
            }
            return true;
        }
        TileEntity te = world.getTileEntity(pos);
        return te != null && te.receiveClientEvent(id, param);
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        int m = meta(state);
        if (m == 11 && side == EnumFacing.UP || m == 12) return true;
        return m == 2 || m == 4 ? side == EnumFacing.DOWN : false;
    }
}
