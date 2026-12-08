package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.config.TC4Config;
import com.electrifiedded.thaumcraft4.tiles.TileArcanePressurePlate;
import com.electrifiedded.thaumcraft4.tiles.TileBanner;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneBore;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneBoreBase;
import com.electrifiedded.thaumcraft4.tiles.TileOwned;
import com.electrifiedded.thaumcraft4.tiles.TileSensor;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockWoodenDevice. Ported so far: 0 arcane bellows, 1 arcane ear, 2/3 arcane pressure plate (off/on), 6 greatwood planks,
 * 7 silverwood planks. Still to come: 4 bore base, 5 arcane bore, 8 banners.
 */
public class BlockWoodenDevice extends LegacyBlock {
    @SideOnly(Side.CLIENT)
    public IIcon iconDefault, iconSilverwood, iconGreatwood;
    public static final int GUI_BORE = 15;
    public IIcon[] iconAPPlate = new IIcon[3], iconAEar = new IIcon[7];

    public BlockWoodenDevice() {
        super(Material.WOOD);
        setHardness(2.5F);
        setResistance(10.0F);
        setStepSound(SoundType.WOOD);
        setCreativeTab(TC4Tab.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        iconDefault = ir.registerIcon("thaumcraft4:woodplain");
        iconSilverwood = ir.registerIcon("thaumcraft4:planks_silverwood");
        iconGreatwood = ir.registerIcon("thaumcraft4:planks_greatwood");
        for (int i = 0; i < 3; i++) iconAPPlate[i] = ir.registerIcon("thaumcraft4:applate" + (i + 1));
        String[] ear = {"arcaneearsideon", "arcaneearsideoff", "arcaneearbottom", "arcaneeartopon", "arcaneeartopoff", "arcaneearbellside", "arcaneearbelltop"};
        for (int i = 0; i < 7; i++) iconAEar[i] = ir.registerIcon("thaumcraft4:" + ear[i]);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta == 6) return iconGreatwood;
        if (meta == 7) return iconSilverwood;
        if (meta == 2 || meta == 3) return iconAPPlate[0];
        if (meta == 1) return earIcon(side, 0);
        return iconDefault;
    }

    /** TC4 getIcon with renderState: 0 = ear off, 1 = ear on, 2 = the bell */
    @SideOnly(Side.CLIENT)
    private IIcon earIcon(int side, int state) {
        if (state == 2) return side <= 1 ? iconAEar[6] : iconAEar[5];
        if (side == 0) return iconAEar[2];
        if (side == 1) return iconAEar[state == 1 ? 3 : 4];
        return iconAEar[0];
    }

    // ---- render keys: meta | extra << 4 (ear: signal, plate: trigger mode) ---------------------------------------

    @Override protected boolean hasWorldRenderKey() { return true; }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!(state instanceof net.minecraftforge.common.property.IExtendedBlockState ext)) return state;
        int md = meta(state), key = md;
        TileEntity te = world.getTileEntity(pos);
        if (md == 1 && te instanceof TileSensor s && s.redstoneSignal > 0) key |= 16;
        else if ((md == 2 || md == 3) && te instanceof TileArcanePressurePlate p) key |= (p.setting & 3) << 4;
        return ext.withProperty(LegacyMetaBlock.RENDER_KEY, key);
    }

    @Override public int getArchaicBaseKey(int key) { return key; }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getArchaicIcon(int side, int key) {
        int md = key & 15;
        if (md == 1) return earIcon(side, (key >> 4) & 1);
        if (md == 2 || md == 3) return iconAPPlate[Math.min(2, (key >> 4) & 3)];
        return getIcon(side, md);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        int md = key & 15;
        List<ArchaicRenderPart> parts = new ArrayList<>();
        if (md == 2 || md == 3) {
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0.0625, 0, 0.0625, 0.9375, md == 2 ? 0.0625 : 0.03125, 0.9375), getArchaicIcon(1, key)));
            return parts;
        }
        if (md != 1) return null;
        int on = (key >> 4) & 1;
        double w1 = 1 / 16.0, w3 = 3 / 16.0, w4 = 4 / 16.0, w5 = 5 / 16.0, w11 = 11 / 16.0, w12 = 12 / 16.0, w13 = 13 / 16.0, w15 = 15 / 16.0;
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0, 0, 1, w3, 1), icons(on)));
        parts.add(ArchaicRenderPart.box(new AxisAlignedBB(w4, w3, w4, w12, 1, w12), icons(on)));
        IIcon[] bell = icons(2);
        double[][] b = {{w4, .5, w1, w12, 1, w3}, {w5, .5, w3, w11, w15, w4}, {w1, .5, w4, w3, 1, w12}, {w3, .5, w5, w4, w15, w11},
                {w4, .5, w13, w12, 1, w15}, {w5, .5, w12, w11, w15, w13}, {w13, .5, w4, w15, 1, w12}, {w12, .5, w5, w13, w15, w11}};
        for (double[] a : b) parts.add(ArchaicRenderPart.box(new AxisAlignedBB(a[0], a[1], a[2], a[3], a[4], a[5]), bell));
        return parts;
    }

    @SideOnly(Side.CLIENT)
    private IIcon[] icons(int state) {
        IIcon[] r = new IIcon[6];
        for (int s = 0; s < 6; s++) r[s] = earIcon(s, state);
        return r;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int m : new int[]{0, 1, 2, 4, 5, 6, 7, 8}) list.add(new ItemStack(item, 1, m));
        for (int a = 0; a < 16; a++) {
            ItemStack banner = new ItemStack(item, 1, 8);
            banner.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
            banner.getTagCompound().setByte("color", (byte) a);
            list.add(banner);
        }
    }

    private static final int TICK_RATE = 20;

    // ---- shape ---------------------------------------------------------------------------------------------------

    private static final AxisAlignedBB BELLOWS_BOX = new AxisAlignedBB(0.1, 0, 0.1, 0.9, 1, 0.9);
    private static final AxisAlignedBB PLATE_OFF = new AxisAlignedBB(0.0625, 0, 0.0625, 0.9375, 0.0625, 0.9375);
    private static final AxisAlignedBB PLATE_ON = new AxisAlignedBB(0.0625, 0, 0.0625, 0.9375, 0.03125, 0.9375);

    private static boolean planks(int m) { return m == 6 || m == 7; }

    /** the bellows (TESR), ear and plate are not cubes; only the planks are opaque */
    @Override public boolean isOpaqueCube(IBlockState state) { return planks(meta(state)); }
    @Override public boolean isFullCube(IBlockState state) { return planks(meta(state)); }
    @Override public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) { return planks(meta(state)) ? 255 : 0; }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return meta(state) == 0 || meta(state) == 4 || meta(state) == 5 || meta(state) == 8 ? EnumBlockRenderType.ENTITYBLOCK_ANIMATED : super.getRenderType(state);
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        int m = meta(state);
        return planks(m) ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    private static AxisAlignedBB bannerBox(IBlockAccess world, BlockPos pos) {
        if (!(world.getTileEntity(pos) instanceof TileBanner t)) return FULL_BLOCK_AABB;
        if (!t.getWall()) return new AxisAlignedBB(0.33, 0, 0.33, 0.66, 2, 0.66);
        return switch (t.getFacing()) {
            case 0 -> new AxisAlignedBB(0, 0, 0, 1, 2, 0.25);
            case 4 -> new AxisAlignedBB(0.75, 0, 0, 1, 2, 1);
            case 8 -> new AxisAlignedBB(0, 0, 0.75, 1, 2, 1);
            default -> new AxisAlignedBB(0, 0, 0, 0.25, 2, 1);
        };
    }

    /** the bore also occupies the block in front of it (TC4 setBlockBounds extends towards its orientation) */
    private static AxisAlignedBB boreBox(IBlockAccess world, BlockPos pos) {
        EnumFacing d = world.getTileEntity(pos) instanceof TileArcaneBore b ? b.orientation : null;
        if (d == null) return FULL_BLOCK_AABB;
        return new AxisAlignedBB(d.getXOffset() < 0 ? -1 : 0, d.getYOffset() < 0 ? -1 : 0, d.getZOffset() < 0 ? -1 : 0,
                1 + (d.getXOffset() > 0 ? 1 : 0), 1 + (d.getYOffset() > 0 ? 1 : 0), 1 + (d.getZOffset() > 0 ? 1 : 0));
    }

    private static AxisAlignedBB boundsFor(int m) {
        return switch (m) {
            case 0 -> BELLOWS_BOX;
            case 2 -> PLATE_OFF;
            case 3 -> PLATE_ON;
            default -> FULL_BLOCK_AABB;
        };
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return meta(state) == 8 ? bannerBox(world, pos) : meta(state) == 5 ? boreBox(world, pos) : boundsFor(meta(state)); }
    @Override public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) { return (meta(state) == 8 ? bannerBox(world, pos) : meta(state) == 5 ? boreBox(world, pos) : boundsFor(meta(state))).offset(pos); }

    /** plates and (later) banners can be walked through */
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        int m = meta(state);
        if (m == 2 || m == 3) return NULL_AABB;
        if (m == 8) return bannerBox(world, pos);
        if (m == 5) return boreBox(world, pos);
        return m == 0 ? BELLOWS_BOX : FULL_BLOCK_AABB;
    }

    @Override
    public net.minecraft.block.material.EnumPushReaction getPushReaction(IBlockState state) {
        int m = meta(state);
        return m == 2 || m == 3 ? net.minecraft.block.material.EnumPushReaction.DESTROY : super.getPushReaction(state);
    }

    // ---- tiles ---------------------------------------------------------------------------------------------------

    @Override
    public boolean hasTileEntity(IBlockState state) {
        int m = meta(state);
        return (m >= 0 && m <= 5) || m == 8;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return switch (meta(state)) {
            case 0 -> new com.electrifiedded.thaumcraft4.tiles.TileBellows();
            case 1 -> new TileSensor();
            case 2, 3 -> new TileArcanePressurePlate();
            case 4 -> new TileArcaneBoreBase();
            case 5 -> new TileArcaneBore();
            case 8 -> new TileBanner();
            default -> null;
        };
    }

    @Override
    public void onBlockPlacedBy(World w, int x, int y, int z, EntityLivingBase p, ItemStack s) {
        TileEntity tile = w.getTileEntity(new BlockPos(x, y, z));
        if (tile instanceof TileOwned owned && p instanceof EntityPlayer player) {
            owned.owner = player.getName();
            tile.markDirty();
        }
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) == 1 && world.getTileEntity(pos) instanceof TileSensor s) {
            s.updateTone();
            s.markDirty();
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) == 1 && world.getTileEntity(pos) instanceof TileSensor s) s.updateTone();
        else if (meta(world, pos) == 5 && !world.isRemote && world.getTileEntity(pos) instanceof TileArcaneBore bore) {
            BlockPos sp = pos.offset(bore.baseOrientation.getOpposite());
            IBlockState ss = world.getBlockState(sp);
            if (ss.getBlock() != this || !ss.getBlock().isSideSolid(ss, world, sp, bore.baseOrientation)) {
                net.minecraft.inventory.InventoryHelper.dropInventoryItems(world, pos, bore);
                dropBlockAsItem(world, pos, world.getBlockState(pos), 0);
                world.setBlockToAir(pos);
            }
        }
    }

    // ---- redstone ------------------------------------------------------------------------------------------------

    @Override public boolean canProvidePower(IBlockState state) { return true; }

    @Override
    public boolean canConnectRedstone(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        int m = meta(state);
        if (m == 0) return false;
        return m >= 1 && m <= 5 || super.canConnectRedstone(state, world, pos, side);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        int m = meta(state);
        if (m == 1) return world.getTileEntity(pos) instanceof TileSensor s && s.redstoneSignal > 0 ? 15 : 0;
        return m == 3 ? 15 : 0;
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getStrongPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        int m = meta(state);
        if (m == 1) return getWeakPower(state, world, pos, side);
        return m == 3 && side == EnumFacing.UP ? 15 : 0;
    }

    // ---- interaction ---------------------------------------------------------------------------------------------

    @Override
    public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int side, float hx, float hy, float hz) {
        BlockPos pos = new BlockPos(x, y, z);
        int m = meta(w, pos);
        if (m == 8) return bannerActivated(w, pos, p);
        if (m == 5) {
            if (!w.isRemote && !(p.getHeldItem(net.minecraft.util.EnumHand.MAIN_HAND).getItem() instanceof com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting))
                p.openGui(com.electrifiedded.thaumcraft4.Thaumcraft4.instance, GUI_BORE, w, x, y, z);
            return true;
        }
        if (m != 1 && m != 2 && m != 3) return false;
        if (w.isRemote) return true;
        TileEntity te = w.getTileEntity(pos);
        if (m == 1 && te instanceof TileSensor s) {
            s.changePitch();
            s.triggerNote(w, pos, true);
        } else if (te instanceof TileArcanePressurePlate pl && (pl.owner.equals(p.getName()) || pl.accessList.contains("1" + p.getName()))) {
            pl.setting = (byte) ((pl.setting + 1) % 3);
            p.sendStatusMessage(new TextComponentString(switch (pl.setting) {
                case 0 -> "It will now trigger on everything.";
                case 1 -> "It will now trigger on everything except you.";
                default -> "It will now trigger on just you.";
            }), false);
            w.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK, SoundCategory.BLOCKS, 0.1F, 0.9F);
            pl.markDirty();
            IBlockState st = w.getBlockState(pos);
            w.notifyBlockUpdate(pos, st, st, 3);
        }
        return true;
    }

    /** TC4: sneak-click removes the emblem, an essence in hand sets it (only on dyed banners) */
    private boolean bannerActivated(World w, BlockPos pos, EntityPlayer p) {
        ItemStack held = p.getHeldItem(net.minecraft.util.EnumHand.MAIN_HAND);
        if (!p.isSneaking() && !(held.getItem() instanceof com.electrifiedded.thaumcraft4.items.ItemEssence)) return false;
        if (w.isRemote) return true;
        if (w.getTileEntity(pos) instanceof TileBanner te && te.getColor() >= 0) {
            if (p.isSneaking()) te.setAspect(null);
            else {
                com.electrifiedded.thaumcraft4.api.aspects.AspectList al = ((com.electrifiedded.thaumcraft4.items.ItemEssence) held.getItem()).getAspects(held);
                if (al != null && al.size() > 0) { te.setAspect(al.getAspects()[0]); held.shrink(1); }
            }
            IBlockState st = w.getBlockState(pos);
            w.notifyBlockUpdate(pos, st, st, 3);
            te.markDirty();
            w.playSound(null, pos, SoundEvents.BLOCK_CLOTH_STEP, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        return true;
    }

    /** banner drops carry colour + emblem (made before the tile goes away, like TC4 onBlockHarvested) */
    @Override
    public void onBlockHarvested(World w, BlockPos pos, IBlockState state, EntityPlayer p) {
        if (meta(state) == 8 && !w.isRemote && !p.capabilities.isCreativeMode && w.getTileEntity(pos) instanceof TileBanner t) {
            ItemStack drop = new ItemStack(this, 1, 8);
            if (t.getColor() >= 0 || t.getAspect() != null) {
                drop.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
                if (t.getAspect() != null) drop.getTagCompound().setString("aspect", t.getAspect().getTag());
                drop.getTagCompound().setByte("color", t.getColor());
            }
            net.minecraft.inventory.InventoryHelper.spawnItemStack(w, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
        }
        super.onBlockHarvested(w, pos, state, p);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return meta == 8 ? new ArrayList<>() : super.getDrops(world, x, y, z, meta, fortune);
    }

    /** TC4 block events: id -1..4 = note (tone), param = note 0..24 */
    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        BlockPos pos = new BlockPos(x, y, z);
        if (id >= -1 && id <= 4 && meta(world, pos) == 1) {
            if (id >= 0) {
                SoundEvent snd = switch (id) {
                    case 1 -> SoundEvents.BLOCK_NOTE_BASEDRUM;
                    case 2 -> SoundEvents.BLOCK_NOTE_SNARE;
                    case 3 -> SoundEvents.BLOCK_NOTE_HAT;
                    case 4 -> SoundEvents.BLOCK_NOTE_BASS;
                    default -> SoundEvents.BLOCK_NOTE_HARP;
                };
                world.playSound(null, pos, snd, SoundCategory.BLOCKS, 3.0F, (float) Math.pow(2.0, (param - 12) / 12.0));
            }
            world.spawnParticle(EnumParticleTypes.NOTE, x + 0.5, y + 1.2, z + 0.5, param / 24.0, 0.0, 0.0);
            return true;
        }
        TileEntity te = world.getTileEntity(pos);
        return te != null && te.receiveClientEvent(id, param);
    }

    // ---- pressure plate ------------------------------------------------------------------------------------------

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && meta(world, new BlockPos(x, y, z)) == 2) checkPlate(world, new BlockPos(x, y, z));
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!world.isRemote && meta(world, new BlockPos(x, y, z)) == 3) checkPlate(world, new BlockPos(x, y, z));
    }

    private void checkPlate(World world, BlockPos pos) {
        boolean wasOn = meta(world, pos) == 3, on = false;
        byte setting = 0;
        String owner = "";
        List<String> access = new ArrayList<>();
        if (world.getTileEntity(pos) instanceof TileArcanePressurePlate t) {
            setting = t.setting;
            owner = t.owner;
            access = t.accessList;
        }
        double e = 0.125;
        AxisAlignedBB box = new AxisAlignedBB(pos.getX() + e, pos.getY(), pos.getZ() + e, pos.getX() + 1 - e, pos.getY() + 0.25, pos.getZ() + 1 - e);
        List<? extends Entity> found = setting == 2 ? world.getEntitiesWithinAABB(EntityPlayer.class, box) : world.getEntitiesWithinAABB(Entity.class, box);
        for (Entity en : found) {
            if (en.doesEntityNotTriggerPressurePlate()) continue;
            if (en instanceof EntityPlayer pl && setting != 0) {
                boolean allowed = pl.getName().equals(owner) || access.contains("0" + pl.getName()) || access.contains("1" + pl.getName());
                if (setting == 1 && allowed || setting == 2 && !allowed) continue;
            }
            on = true;
            break;
        }
        if (on != wasOn) {
            LegacyMetaBlock.setMeta(world, pos, on ? 3 : 2, 2);
            world.notifyNeighborsOfStateChange(pos, this, false);
            world.notifyNeighborsOfStateChange(pos.down(), this, false);
            world.markBlockRangeForRenderUpdate(pos, pos);
            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, SoundEvents.UI_BUTTON_CLICK, SoundCategory.BLOCKS, 0.2F, on ? 0.6F : 0.5F);
        }
        if (on) world.scheduleUpdate(pos, this, TICK_RATE);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (meta == 5 && world.getTileEntity(new BlockPos(x, y, z)) instanceof TileArcaneBore bore)
            net.minecraft.inventory.InventoryHelper.dropInventoryItems(world, new BlockPos(x, y, z), bore);
        if (meta == 3) {
            BlockPos pos = new BlockPos(x, y, z);
            world.notifyNeighborsOfStateChange(pos, this, false);
            world.notifyNeighborsOfStateChange(pos.down(), this, false);
        }
    }

    @Override
    public boolean canEntityDestroy(IBlockState state, IBlockAccess world, BlockPos pos, Entity entity) {
        int m = meta(state);
        return m != 2 && m != 3 && super.canEntityDestroy(state, world, pos, entity);
    }

    // ---- warded plate / misc -------------------------------------------------------------------------------------

    @Override
    @SuppressWarnings("deprecation")
    public float getBlockHardness(IBlockState state, World world, BlockPos pos) {
        int m = meta(state);
        if (m == 2 || m == 3) return TC4Config.wardedStone ? -1.0F : 2.0F;
        return super.getBlockHardness(state, world, pos);
    }

    @Override
    public float getExplosionResistance(World world, BlockPos pos, Entity exploder, Explosion explosion) {
        int m = meta(world, pos);
        return m == 2 || m == 3 ? 999.0F : super.getExplosionResistance(world, pos, exploder, explosion);
    }

    @Override
    public void onBlockExploded(World world, BlockPos pos, Explosion explosion) {
        int m = meta(world, pos);
        if (m != 2 && m != 3) super.onBlockExploded(world, pos, explosion);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        if (TC4Config.wardedStone && (meta == 2 || meta == 3)) return net.minecraft.init.Items.AIR;
        return super.getItemDropped(meta, rand, fortune);
    }

    @Override
    public int damageDropped(int meta) {
        return meta == 3 ? 2 : meta;
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        int m = meta(state);
        return m == 4 || planks(m);
    }

    @Override
    public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
        return planks(meta(world, pos)) ? 20 : 0;
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
        return planks(meta(world, pos)) ? 5 : 0;
    }
}
