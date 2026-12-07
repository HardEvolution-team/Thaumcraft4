package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.entities.EntitySpecialItem;
import com.electrifiedded.thaumcraft4.tiles.TileCrucible;
import com.electrifiedded.thaumcraft4.tiles.TileMagicWorkbenchCharger;
import com.electrifiedded.thaumcraft4.tiles.TileVisRelay;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockMetalDevice. Ported so far: 0 crucible. Others come with their stages: 1 alembic (8.3), 2 wand recharge
 * pedestal (6.6), 3 advanced alchemical furnace (8.4), 5/6 grate (8.4), 7/8/13 arcane lamps (9.1), 9-11 thaumatorium
 * (8.3), 12 brainbox (9.1), 14 vis relay (6.5).
 */
public class BlockMetalDevice extends LegacyBlock {
    private static final float W = 0.123F;
    @SideOnly(Side.CLIENT) public IIcon[] icon;
    public static final int GUI_THAUMATORIUM = 3;
    private int delay = 0;

    public BlockMetalDevice() {
        super(Material.IRON);
        setHardness(3.0F);
        setResistance(17.0F);
        setStepSound(SoundType.METAL);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[20];
        String[] lamp = {"lamp_side", "lamp_top", "lamp_grow_side", "lamp_grow_top", "lamp_grow_side_off", "lamp_grow_top_off", "lamp_fert_side", "lamp_fert_top", "lamp_fert_side_off", "lamp_fert_top_off"};
        for (int a = 0; a < lamp.length; a++) icon[8 + a] = ir.registerIcon("thaumcraft4:" + lamp[a]);
        icon[7] = ir.registerIcon("thaumcraft4:alchemyblock");
        icon[0] = ir.registerIcon("thaumcraft4:metalbase");
        for (int a = 1; a <= 6; a++) icon[a] = ir.registerIcon("thaumcraft4:crucible" + a);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 7 || meta == 8 || meta == 13) return getArchaicIcon(side, meta | 16);
        return meta >= 9 && meta <= 11 ? icon[7] : side == 1 ? icon[1] : side == 0 ? icon[2] : icon[3]; }

    private static boolean isLamp(int m) { return m == 7 || m == 8 || m == 13; }

    /** render key: meta + 16 when a growth/fertility lamp is charged (TC4 world getIcon) */
    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!(state instanceof net.minecraftforge.common.property.IExtendedBlockState ext)) return state;
        int key = meta(state);
        TileEntity te = world.getTileEntity(pos);
        if (key == 7 || te instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneLampEssentia l && l.charges > 0) key |= 16;
        return ext.withProperty(com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.RENDER_KEY, key);
    }

    @Override public int getArchaicBaseKey(int key) { return key; }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getArchaicIcon(int side, int key) {
        int m = key & 15;
        boolean top = side <= 1, on = (key & 16) != 0;
        if (m == 7) return icon[top ? 9 : 8];
        if (m == 8) return icon[on ? (top ? 11 : 10) : (top ? 13 : 12)];
        if (m == 13) return icon[on ? (top ? 15 : 14) : (top ? 17 : 16)];
        return getIcon(side, m);
    }

    /** TC4 renderWorldBlock meta 0 / drawFaces: 4 walls with outer side icon 3 and inner icon 5, floor of icon 6 */
    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        List<ArchaicRenderPart> parts = new ArrayList<>();
        if (isLamp(key & 15)) {
            IIcon t = getArchaicIcon(1, key), sd = getArchaicIcon(2, key);
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(W4, W2, W4, W12, W14, W12), new IIcon[]{t, t, sd, sd, sd, sd}));
            return parts;
        }
        if ((key & 15) == 9) {
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0, 0, 1, 1, 1), icon[7]));
            return parts;
        }
        IIcon top = icon[1], bottom = icon[2], side = icon[3], inner = icon[5], floor = icon[6];
        // floor slab 0..0.25: top = inner floor icon
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0, 0, 1, 0.25, 1), new IIcon[]{bottom, floor, side, side, side, side}));
        // north (z 0..W) and south walls span the full width; west/east fill between
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0.25, 0, 1, 1, W), new IIcon[]{bottom, top, side, inner, side, side}));
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0.25, 1 - W, 1, 1, 1), new IIcon[]{bottom, top, inner, side, side, side}));
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0.25, W, W, 1, 1 - W), new IIcon[]{bottom, top, side, side, side, inner}));
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(1 - W, 0.25, W, 1, 1, 1 - W), new IIcon[]{bottom, top, side, side, inner, side}));
        return parts;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
        list.add(new ItemStack(item, 1, 2));
        list.add(new ItemStack(item, 1, 7));
        list.add(new ItemStack(item, 1, 8));
        list.add(new ItemStack(item, 1, 9));
        list.add(new ItemStack(item, 1, 13));
        list.add(new ItemStack(item, 1, 14));
    }

    /** metas drawn by TESRs (charger, relay) */
    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        int m = meta(state);
                if (m == 11) return EnumBlockRenderType.INVISIBLE;
        return m == 1 || m == 2 || m == 10 || m == 14 ? EnumBlockRenderType.ENTITYBLOCK_ANIMATED : super.getRenderType(state);
    }

    private static final float W2 = 2 / 16F, W4 = 4 / 16F, W5 = 5 / 16F, W11 = 11 / 16F, W12 = 12 / 16F, W14 = 14 / 16F;

    /** TC4 setBlockBoundsBasedOnState: the relay sits on the face opposite to its orientation, the charger is a small post */
    private AxisAlignedBB boundsFor(IBlockState state, IBlockAccess world, BlockPos pos) {
        int m = meta(state);
        if (isLamp(m)) return new AxisAlignedBB(W4, W2, W4, W12, W14, W12);
        if (m == 2) return new AxisAlignedBB(W5, 0.5F, W5, W11, 1.0F, W11);
        if (m == 10) return new AxisAlignedBB(0, 0, 0, 1, 2, 1);
        if (m == 11) return new AxisAlignedBB(0, -1, 0, 1, 1, 1);
        if (m == 14 && world.getTileEntity(pos) instanceof TileVisRelay r) {
            return switch (EnumFacing.byIndex(r.orientation).getOpposite()) {
                case UP -> new AxisAlignedBB(W5, 0.5F, W5, W11, 1.0F, W11);
                case DOWN -> new AxisAlignedBB(W5, 0.0F, W5, W11, 0.5F, W11);
                case EAST -> new AxisAlignedBB(0.5F, W5, W5, 1.0F, W11, W11);
                case WEST -> new AxisAlignedBB(0.0F, W5, W5, 0.5F, W11, W11);
                case SOUTH -> new AxisAlignedBB(W5, W5, 0.5F, W11, W11, 1.0F);
                default -> new AxisAlignedBB(W5, W5, 0.0F, W11, W11, 0.5F);
            };
        }
        return FULL_BLOCK_AABB;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return boundsFor(state, world, pos); }

    @Override
    public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) { return boundsFor(state, world, pos).offset(pos); }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        int lm = meta(state);
        if (lm == 7) return 15;
        if ((lm == 8 || lm == 13) && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneLampEssentia l) return l.charges > 0 ? 15 : 8;
        if (meta(state) == 14 && world.getTileEntity(pos) instanceof TileVisRelay r)
            return com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler.isNodeValid(r.getParent()) ? 10 : 2;
        return super.getLightValue(state, world, pos);
    }

    @Override public int damageDropped(int meta) { return meta; }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return side == EnumFacing.DOWN; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return BlockFaceShape.UNDEFINED; }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return switch (meta(state)) {
            case 0 -> new TileCrucible();
            case 1 -> new com.electrifiedded.thaumcraft4.tiles.TileAlembic();
            case 2 -> new TileMagicWorkbenchCharger();
            case 10 -> new com.electrifiedded.thaumcraft4.tiles.TileThaumatorium();
            case 11 -> new com.electrifiedded.thaumcraft4.tiles.TileThaumatoriumTop();
            case 7 -> new com.electrifiedded.thaumcraft4.tiles.TileArcaneLamp();
            case 8 -> new com.electrifiedded.thaumcraft4.tiles.TileArcaneLampGrowth();
            case 13 -> new com.electrifiedded.thaumcraft4.tiles.TileArcaneLampFertility();
            case 14 -> new TileVisRelay();
            default -> null;
        };
    }

    /** TC4 addCollisionBoxesToList meta 0: floor + 4 walls (the pot is open at the top) */
    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> list, Entity entity, boolean isActualState) {
        if (meta(state) != 0) { addCollisionBoxToList(pos, entityBox, list, boundsFor(state, world, pos)); return; }
        float f = 0.125F;
        addCollisionBoxToList(pos, entityBox, list, new AxisAlignedBB(0, 0, 0, 1, 0.3125, 1));
        addCollisionBoxToList(pos, entityBox, list, new AxisAlignedBB(0, 0, 0, f, 0.85, 1));
        addCollisionBoxToList(pos, entityBox, list, new AxisAlignedBB(0, 0, 0, 1, 0.85, f));
        addCollisionBoxToList(pos, entityBox, list, new AxisAlignedBB(1 - f, 0, 0, 1, 0.85, 1));
        addCollisionBoxToList(pos, entityBox, list, new AxisAlignedBB(0, 0, 1 - f, 1, 0.85, 1));
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) != 0 || !(world.getTileEntity(pos) instanceof TileCrucible tile)) return;
        if (entity instanceof EntityItem && !(entity instanceof EntitySpecialItem) && tile.heat > 150 && tile.tank.getFluidAmount() > 0) {
            tile.attemptSmelt((EntityItem) entity);
        } else {
            if (++delay < 10) return;
            delay = 0;
            if (entity instanceof EntityLivingBase && tile.heat > 150 && tile.tank.getFluidAmount() > 0) {
                entity.attackEntityFrom(DamageSource.IN_FIRE, 1.0F);
                world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.4F, 2.0F + world.rand.nextFloat() * 0.4F);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World w, int i, int j, int k, Random r) {
        if (r.nextInt(10) == 0 && w.getTileEntity(new BlockPos(i, j, k)) instanceof TileCrucible t && t.tank.getFluidAmount() > 0 && t.heat > 150)
            w.playSound(i + 0.5, j + 0.5, k + 0.5, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, 0.1F + r.nextFloat() * 0.1F, 1.2F + r.nextFloat() * 0.2F, false);
    }

    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        TileEntity te0 = world.getTileEntity(pos);
        if (te0 instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t) return net.minecraft.inventory.Container.calcRedstoneFromInventory(t);
        if (te0 instanceof com.electrifiedded.thaumcraft4.tiles.TileAlembic a) {
            float r = (float) a.amount / a.maxAmount;
            return MathHelper.floor(r * 14.0F) + (a.amount > 0 ? 1 : 0);
        }
        if (world.getTileEntity(pos) instanceof TileCrucible c) {
            float r = c.aspects.visSize() / 100.0F;
            return MathHelper.floor(r * 14.0F) + (c.aspects.visSize() > 0 ? 1 : 0);
        }
        return 0;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileCrucible c) c.getBellows();
        if (world.isRemote) return;
        int md0 = meta(world, pos);
        if (md0 == 10) {
            if (!isThis(world, pos.up(), 11) || !isThis(world, pos.down(), 0)) {
                if (te instanceof net.minecraft.inventory.IInventory inv) InventoryHelper.dropInventoryItems(world, pos, inv);
                world.setBlockState(pos, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(this, 9), 3);
                return;
            }
            if (te instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t) t.getUpgrades();
        } else if (md0 == 11) {
            if (!isThis(world, pos.down(), 10)) { world.setBlockState(pos, com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.state(this, 9), 3); return; }
            if (world.getTileEntity(pos.down()) instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t) t.getUpgrades();
        }
        // a relay needs the block it is attached to; the pedestal needs an arcane workbench below
        if (te instanceof TileMagicWorkbenchCharger && meta(world, pos) == 2) {
            if (!(world.getTileEntity(pos.down()) instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench)) {
                dropBlockAsItem(world, pos, world.getBlockState(pos), 0);
                world.setBlockToAir(pos);
            }
        } else if (te instanceof com.electrifiedded.thaumcraft4.tiles.ILampFacing l && meta(world, pos) != 13) {
            // TC4 drops the light/growth lamp (not fertility) when the block it hangs on is gone
            if (world.isAirBlock(pos.offset(l.getFacing()))) {
                dropBlockAsItem(world, pos, world.getBlockState(pos), 0);
                world.setBlockToAir(pos);
            }
        } else if (te instanceof TileVisRelay r && meta(world, pos) == 14) {
            if (world.isAirBlock(pos.offset(EnumFacing.byIndex(r.orientation).getOpposite()))) {
                dropBlockAsItem(world, pos, world.getBlockState(pos), 0);
                world.setBlockToAir(pos);
            }
        }
    }

    private boolean isThis(World w, BlockPos p, int md) { return w.getBlockState(p).getBlock() == this && meta(w, p) == md; }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof IInventory inv && !(te instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatoriumTop)) InventoryHelper.dropInventoryItems(world, pos, inv);
        if (te instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneLamp l && !world.isRemote) l.removeLights();
        if (te instanceof TileCrucible c) c.spillRemnants();
        else if (te instanceof com.electrifiedded.thaumcraft4.tiles.TileAlembic a && a.aspectFilter != null && !world.isRemote)
            world.spawnEntity(new net.minecraft.entity.item.EntityItem(world, x + 0.5F, y + 0.5F, z + 0.5F, new ItemStack(com.electrifiedded.thaumcraft4.config.ConfigItems.itemResource, 1, 13)));
    }

    /** TC4: a held water container empties into the crucible (container item comes back) */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        BlockPos pos = new BlockPos(x, y, z);
        int md = meta(world, pos);
        if ((md == 10 || md == 11) && !player.isSneaking()) {
            BlockPos base = md == 10 ? pos : pos.down();
            if (!world.isRemote && world.getTileEntity(base) instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium)
                player.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, GUI_THAUMATORIUM, world, base.getX(), base.getY(), base.getZ());
            return true;
        }
        if ((md == 14 || md == 2) && world.getTileEntity(pos) instanceof TileVisRelay relay) {
            ItemStack hs = player.getHeldItem(EnumHand.MAIN_HAND);
            if (!world.isRemote && !player.isSneaking() && hs.getItem() instanceof com.electrifiedded.thaumcraft4.items.ItemShard) {
                byte c = (byte) hs.getMetadata();
                relay.setColor(c != relay.color && c != 6 ? c : -1);
            }
            return false;
        }
        if (md == 1 && world.getTileEntity(pos) instanceof com.electrifiedded.thaumcraft4.tiles.TileAlembic al) return alembicUse(world, pos, al, player, side);
        if (md != 0 || !(world.getTileEntity(pos) instanceof TileCrucible tile)) return false;
        ItemStack held = player.getHeldItem(EnumHand.MAIN_HAND);
        net.minecraftforge.fluids.FluidStack fs = held.isEmpty() ? null : FluidUtil.getFluidContained(held);
        if (fs == null || fs.getFluid() != FluidRegistry.WATER) return false;
        if (world.isRemote) return true;
        if (tile.tank.getFluidAmount() >= tile.tank.getCapacity()) return true;
        IFluidHandler h = tile.getFluidHandler();
        FluidActionResult r = FluidUtil.tryEmptyContainerAndStow(held, h, new PlayerMainInvWrapper(player.inventory), 1000, player, true);
        if (r.isSuccess()) {
            if (!player.capabilities.isCreativeMode) player.setHeldItem(EnumHand.MAIN_HAND, r.getResult());
            player.inventoryContainer.detectAndSendChanges();
            world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_SWIM, SoundCategory.BLOCKS, 0.33F, 1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.3F);
        }
        return true;
    }


    /** TC4 BlockMetalDevice.onBlockActivated meta 1: status chat, label (filter) on/off, sneak-empty, bottling into (void) jars */
    private boolean alembicUse(World world, BlockPos pos, com.electrifiedded.thaumcraft4.tiles.TileAlembic t, EntityPlayer player, int side) {
        ItemStack held = player.getHeldItem(EnumHand.MAIN_HAND);
        com.electrifiedded.thaumcraft4.config.ConfigItems ci = null;
        net.minecraft.item.Item resource = com.electrifiedded.thaumcraft4.config.ConfigItems.itemResource;
        net.minecraft.item.Item jarFilled = com.electrifiedded.thaumcraft4.config.ConfigItems.itemJarFilled;
        Item jarItem = Item.getItemFromBlock(com.electrifiedded.thaumcraft4.config.ConfigBlocks.blockJar);
        if (!player.isSneaking() && held.isEmpty()) {
            if (!world.isRemote) {
                String msg;
                if (t.aspect != null && t.amount != 0) {
                    msg = t.amount < t.maxAmount * 0.4 ? "tile.alembic.msg.2" : t.amount < t.maxAmount * 0.8 ? "tile.alembic.msg.3"
                            : t.amount < t.maxAmount ? "tile.alembic.msg.4" : "tile.alembic.msg.5";
                } else msg = "tile.alembic.msg.1";
                player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation(msg), true);
            }
            return true;
        }
        if (player.isSneaking() && t.aspectFilter != null) {
            t.aspectFilter = null;
            if (!world.isRemote) {
                t.sync();
                EnumFacing fd = EnumFacing.byIndex(side);
                world.spawnEntity(new net.minecraft.entity.item.EntityItem(world, pos.getX() + 0.5F + fd.getXOffset() / 3.0F, pos.getY() + 0.5F, pos.getZ() + 0.5F + fd.getZOffset() / 3.0F, new ItemStack(resource, 1, 13)));
                com.electrifiedded.thaumcraft4.util.TC4Sounds.atEntityPos(world, pos, "page", 1.0F, 1.1F);
            }
            return true;
        }
        if (player.isSneaking() && held.isEmpty()) {
            t.amount = 0;
            t.aspect = null;
            if (!world.isRemote) {
                t.sync();
                com.electrifiedded.thaumcraft4.util.TC4Sounds.atEntityPos(world, pos, "alembicknock", 0.2F, 1.0F);
            }
            return true;
        }
        if (held.isEmpty()) return false;
        if (t.aspectFilter == null && held.getItem() == resource && held.getMetadata() == 13) {
            com.electrifiedded.thaumcraft4.api.aspects.AspectList al = ((com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem) resource).getAspects(held);
            if (t.amount == 0 && al == null) return true;
            if (t.amount == 0 && al != null) t.aspect = al.getAspects()[0];
            held.shrink(1);
            t.aspectFilter = t.aspect;
            if (!world.isRemote) {
                t.sync();
                com.electrifiedded.thaumcraft4.util.TC4Sounds.atEntityPos(world, pos, "page", 1.0F, 0.9F);
            }
            return true;
        }
        boolean emptyJar = held.getItem() == jarItem && (held.getMetadata() == 0 || held.getMetadata() == 3);
        if (t.amount > 0 && (held.getItem() == jarFilled || emptyJar)) {
            boolean did = false;
            if (!emptyJar) {
                com.electrifiedded.thaumcraft4.items.ItemJarFilled ji = (com.electrifiedded.thaumcraft4.items.ItemJarFilled) held.getItem();
                com.electrifiedded.thaumcraft4.api.aspects.AspectList as = ji.getAspects(held);
                if ((as == null || as.visSize() == 0 || as.getAmount(t.aspect) > 0) && (ji.getFilter(held) == null || ji.getFilter(held) == t.aspect)) {
                    int amount = Math.min(as == null ? 64 : 64 - as.visSize(), t.amount);
                    if (held.getMetadata() == 3) amount = t.amount;
                    if (amount > 0) {
                        t.amount -= amount;
                        if (as == null) as = new com.electrifiedded.thaumcraft4.api.aspects.AspectList();
                        as.add(t.aspect, amount);
                        if (as.getAmount(t.aspect) > 64) as.reduce(t.aspect, as.getAmount(t.aspect) - 64);
                        ji.setAspects(held, as);
                        if (t.amount <= 0) t.aspect = null;
                        did = true;
                    }
                }
            } else {
                ItemStack drop = new ItemStack(jarFilled, 1, held.getMetadata());
                ((com.electrifiedded.thaumcraft4.items.ItemJarFilled) jarFilled).setAspects(drop, new com.electrifiedded.thaumcraft4.api.aspects.AspectList().add(t.aspect, t.amount));
                t.amount = 0;
                t.aspect = null;
                held.shrink(1);
                if (!player.inventory.addItemStackToInventory(drop) && !world.isRemote)
                    world.spawnEntity(new net.minecraft.entity.item.EntityItem(world, player.posX, player.posY, player.posZ, drop));
                did = true;
            }
            if (did) {
                if (!world.isRemote) {
                    t.sync();
                    world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_SWIM, SoundCategory.BLOCKS, 0.5F, 1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.3F);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        return te != null && te.receiveClientEvent(id, param);
    }
}
